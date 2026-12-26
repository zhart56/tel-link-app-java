package tellink.entity;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import tellink.model.Notifikasi;
import tellink.util.Database;

import static tellink.util.Database.p;

/**
 * Entity: DataNotifikasi — pusat notifikasi (UC #8; FR-09).
 * Memuat Query #7 dari DPPL Bab 3.
 */
public final class DataNotifikasi {

    private DataNotifikasi() { }

    // Query #7 — Menyimpan data notifikasi (DPPL Bab 3, P008).
    private static final String SQL_SIMPAN =
          "INSERT INTO notifikasi (user_id, judul, pesan, tanggal, kategori)\n"
        + "VALUES (:user_id, :judul, :pesan, CURRENT_TIMESTAMP, :kategori);";

    /** Fallback untuk instalasi lama yang belum memiliki kolom kategori. */
    private static final String SQL_SIMPAN_TANPA_KATEGORI =
          "INSERT INTO notifikasi (user_id, judul, pesan, tanggal)\n"
        + "VALUES (:user_id, :judul, :pesan, CURRENT_TIMESTAMP);";

    /**
     * Outbox memakai ON DUPLICATE KEY UPDATE, bukan INSERT IGNORE. Dengan
     * begitu hanya duplikasi dedupe_key yang diabaikan; FOREIGN KEY, data
     * terpotong, dan galat lain tetap terlihat oleh pemanggil.
     */
    private static final String SQL_OUTBOX =
          "INSERT INTO notification_outbox\n"
        + "  (recipient_id, dedupe_key, judul, pesan)\n"
        + "VALUES (:user_id, :dedupe, :judul, :pesan)\n"
        + "ON DUPLICATE KEY UPDATE outbox_id = outbox_id;";

    private static final Database.Pemeta<Notifikasi> PEMETA = new Database.Pemeta<Notifikasi>() {
        @Override public Notifikasi dari(ResultSet rs) throws SQLException {
            String kategori = Database.teksOpsional(rs, "kategori");
            return new Notifikasi(rs.getInt("notifikasi_id"), rs.getString("judul"),
                    rs.getString("pesan"), rs.getString("tanggal"),
                    rs.getInt("isRead") == 1, normalisasiKategori(kategori));
        }
    };

    /** Query #7. Notifikasi tanpa kategori eksplisit memakai Sistem. */
    public static void simpan(int userId, String judul, String pesan) throws SQLException {
        simpan(Database.koneksi(), userId, judul, pesan, "Sistem");
    }

    /** Query #7 memakai connection transaksi yang sama. */
    public static void simpan(Connection c, int userId, String judul, String pesan)
            throws SQLException {
        simpan(c, userId, judul, pesan, "Sistem");
    }

    /**
     * Simpan notifikasi dengan kategori kontrak. Kategori di-normalisasi
     * agar nilai di luar ENUM tidak menggagalkan INSERT.
     */
    public static void simpan(int userId, String judul, String pesan, String kategori)
            throws SQLException {
        simpan(Database.koneksi(), userId, judul, pesan, kategori);
    }

    /** Simpan notifikasi berkategori pada connection transaksi yang sama. */
    public static void simpan(Connection c, int userId, String judul, String pesan,
                               String kategori) throws SQLException {
        try {
            Database.eksekusi(c, SQL_SIMPAN,
                    p("user_id", Integer.valueOf(userId), "judul", judul,
                      "pesan", pesan, "kategori", normalisasiKategori(kategori)));
        } catch (SQLException e) {
            if (e.getErrorCode() != 1054) throw e; // Unknown column 'kategori'
            Database.eksekusi(c, SQL_SIMPAN_TANPA_KATEGORI,
                    p("user_id", Integer.valueOf(userId), "judul", judul, "pesan", pesan));
        }
    }

    /**
     * Masukkan notifikasi ke outbox transaksional (NFR-07). Dedupe key
     * membuat pengiriman ulang tidak menghasilkan duplikat.
     */
    public static void enqueue(Connection c, String dedupeKey, int userId,
                               String judul, String pesan) throws SQLException {
        Database.eksekusi(c, SQL_OUTBOX,
                p("user_id", Integer.valueOf(userId), "dedupe", dedupeKey,
                  "judul", judul, "pesan", pesan));
    }

    /**
     * Proses outbox yang jatuh tempo. Notifikasi dimasukkan ke inbox dan
     * status outbox diubah menjadi SENT dalam satu transaksi. Kegagalan
     * menaikkan attempt_count dan menerapkan backoff sederhana.
     *
     * <p>Pemrosesan adalah best-effort: galat retry dicatat ke log tetapi
     * tidak diteruskan, sehingga pusat notifikasi tetap dapat dibuka.</p>
     *
     * @return jumlah notifikasi yang berhasil dikirim.
     */
    public static synchronized int prosesRetry(int maxAttempts) {
        int terkirim = 0;
        try {
            List<Integer> antrean = ambilOutboxJatuhTempo();
            for (Integer id : antrean) {
                try {
                    if (prosesSatuOutbox(id.intValue(), maxAttempts)) terkirim++;
                } catch (SQLException e) {
                    logRetry("outbox #" + id + " tidak dapat diproses", e);
                } catch (RuntimeException e) {
                    logRetry("outbox #" + id + " tidak dapat diproses", e);
                }
            }
        } catch (SQLException e) {
            logRetry("proses retry dihentikan", e);
        } catch (RuntimeException e) {
            logRetry("proses retry dihentikan", e);
        }
        return terkirim;
    }

    /** Ambil daftar id kandidat; baris aktual dikunci saat diproses. */
    private static List<Integer> ambilOutboxJatuhTempo() throws SQLException {
        List<Integer> hasil = new ArrayList<Integer>();
        try (PreparedStatement ps = Database.siapkan(Database.koneksi(),
                "SELECT outbox_id\n"
              + "  FROM notification_outbox\n"
              + " WHERE delivery_status IN ('PENDING','FAILED')\n"
              + "   AND next_retry_at <= CURRENT_TIMESTAMP\n"
              + " ORDER BY outbox_id LIMIT 50", null);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) hasil.add(Integer.valueOf(rs.getInt("outbox_id")));
        }
        return hasil;
    }

    /**
     * Kunci dan proses satu baris dalam transaksi. SELECT FOR UPDATE
     * memastikan dua pemanggil retry tidak mengirim baris yang sama.
     */
    private static boolean prosesSatuOutbox(int outboxId, int maxAttempts)
            throws SQLException {
        final boolean[] terkirim = new boolean[] {false};
        final int batasPercobaan = Math.max(1, maxAttempts);
        Database.transaksi(new Database.TugasTransaksi() {
            @Override public void jalankan(Connection c) throws SQLException {
                Outbox outbox = kunciOutbox(c, outboxId);
                if (outbox == null) return; // sudah diproses pemanggil lain

                try {
                    simpan(c, outbox.recipientId, outbox.judul, outbox.pesan,
                            kategoriDariDedupe(outbox.dedupeKey));
                } catch (SQLException deliveryError) {
                    tandaiGagal(c, outbox, batasPercobaan, deliveryError);
                    logRetry("pengiriman outbox #" + outbox.id + " gagal", deliveryError);
                    return;
                }

                Database.eksekusi(c,
                        "UPDATE notification_outbox\n"
                      + "   SET delivery_status = 'SENT', sent_at = CURRENT_TIMESTAMP\n"
                      + " WHERE outbox_id = :id", p("id", Integer.valueOf(outbox.id)));
                terkirim[0] = true;
            }
        });
        return terkirim[0];
    }

    /** Ambil outbox yang masih pending/failed dan kunci barisnya. */
    private static Outbox kunciOutbox(Connection c, int outboxId) throws SQLException {
        try (PreparedStatement ps = Database.siapkan(c,
                  "SELECT outbox_id, recipient_id, dedupe_key, judul, pesan, attempt_count\n"
                + "  FROM notification_outbox\n"
                + " WHERE outbox_id = :id\n"
                + "   AND delivery_status IN ('PENDING','FAILED')\n"
                + "   AND next_retry_at <= CURRENT_TIMESTAMP\n"
                + " FOR UPDATE", p("id", Integer.valueOf(outboxId)));
             ResultSet rs = ps.executeQuery()) {
            if (!rs.next()) return null;
            Outbox outbox = new Outbox();
            outbox.id = rs.getInt("outbox_id");
            outbox.recipientId = rs.getInt("recipient_id");
            outbox.dedupeKey = rs.getString("dedupe_key");
            outbox.judul = rs.getString("judul");
            outbox.pesan = rs.getString("pesan");
            outbox.attemptCount = rs.getInt("attempt_count");
            return outbox;
        }
    }

    /** Tandai kegagalan dan pasang batas dead-letter bila attempt habis. */
    private static void tandaiGagal(Connection c, Outbox outbox, int maxAttempts,
                                    SQLException error) throws SQLException {
        int attemptBaru = outbox.attemptCount + 1;
        int jedaMenit = Math.min(30, 1 << Math.min(attemptBaru - 1, 5));
        String galat = error.getMessage() == null
                ? "delivery failed" : error.getMessage();
        Database.eksekusi(c,
                "UPDATE notification_outbox\n"
              + "   SET attempt_count = :attempt,\n"
              + "       delivery_status = 'FAILED',\n"
              + "       next_retry_at = CASE WHEN :attempt >= :max\n"
              + "            THEN '9999-12-31 23:59:59'\n"
              + "            ELSE DATE_ADD(CURRENT_TIMESTAMP, INTERVAL :jeda MINUTE) END,\n"
              + "       last_error = LEFT(:galat, 500)\n"
              + " WHERE outbox_id = :id",
                p("attempt", Integer.valueOf(attemptBaru),
                  "max", Integer.valueOf(maxAttempts),
                  "jeda", Integer.valueOf(jedaMenit), "galat", galat,
                  "id", Integer.valueOf(outbox.id)));
    }

    /** Data minimal outbox yang diperlukan untuk delivery. */
    private static final class Outbox {
        int id;
        int recipientId;
        String dedupeKey;
        String judul;
        String pesan;
        int attemptCount;
    }

    public static List<Notifikasi> untukUser(int userId) throws SQLException {
        return Database.daftar(
              "SELECT notifikasi_id, judul, pesan, tanggal, isRead, kategori\n"
            + "  FROM notifikasi WHERE user_id = :id\n"
            + " ORDER BY notifikasi_id DESC",
            p("id", userId), PEMETA);
    }

    public static void tandaiBaca(int userId, int notifId) throws SQLException {
        Database.eksekusi(
            "UPDATE notifikasi SET isRead = 1 WHERE notifikasi_id = :id AND user_id = :u",
            p("id", notifId, "u", userId));
    }

    public static void tandaiSemuaBaca(int userId) throws SQLException {
        Database.eksekusi(
            "UPDATE notifikasi SET isRead = 1 WHERE user_id = :u", p("u", userId));
    }

    /** Hapus satu notifikasi milik pengguna tertentu. */
    public static void hapus(int userId, int notifId) throws SQLException {
        Database.eksekusi(
                "DELETE FROM notifikasi WHERE notifikasi_id = :id AND user_id = :u",
                p("id", notifId, "u", userId));
    }

    /** Hapus seluruh notifikasi milik pengguna tertentu. */
    public static void hapusSemua(int userId) throws SQLException {
        Database.eksekusi("DELETE FROM notifikasi WHERE user_id = :u", p("u", userId));
    }

    public static int belumBaca(int userId) throws SQLException {
        return Database.angka(
            "SELECT COUNT(*) AS n FROM notifikasi WHERE user_id = :u AND isRead = 0",
            p("u", userId));
    }

    /** Kategori outbox diturunkan dari awalan dedupe_key domain. */
    private static String kategoriDariDedupe(String dedupeKey) {
        String kunci = dedupeKey == null ? "" : dedupeKey.toLowerCase(Locale.ROOT);
        if (kunci.startsWith("pendaftaran:")) return "Pendaftaran";
        if (kunci.startsWith("event:")) return "Event";
        if (kunci.startsWith("badge:")) return "Badge";
        return "Sistem";
    }

    /** Normalisasi kategori ke nilai ENUM yang diizinkan kontrak. */
    private static String normalisasiKategori(String kategori) {
        if ("Pendaftaran".equals(kategori)) return "Pendaftaran";
        if ("Event".equals(kategori)) return "Event";
        if ("Badge".equals(kategori)) return "Badge";
        return "Sistem";
    }

    /** Catat ringkas agar P008 tidak gagal hanya karena masalah retry. */
    private static void logRetry(String pesan, Exception error) {
        String detail = error.getMessage();
        if (detail == null || detail.trim().isEmpty()) {
            detail = error.getClass().getSimpleName();
        }
        detail = detail.replace('\r', ' ').replace('\n', ' ').trim();
        if (detail.length() > 180) detail = detail.substring(0, 180) + "...";
        System.err.println("[Notifikasi] " + pesan + ": " + detail);
    }
}
