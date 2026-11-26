package tellink.entity;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import tellink.model.Notifikasi;
import tellink.util.Database;

import static tellink.util.Database.p;

/**
 * Entity: DataNotifikasi — pusat notifikasi (UC #8; FR-09).
 * Memuat Query #7 dari DPPL Bab 3.
 */
public final class DataNotifikasi {

    private DataNotifikasi() { }

    // Query #7 — Menyimpan data notifikasi (DPPL Bab 3, P008)
    private static final String SQL_SIMPAN =
          "INSERT INTO notifikasi (user_id, judul, pesan, tanggal)\n"
        + "VALUES (:user_id, :judul, :pesan, CURRENT_TIMESTAMP);";

    private static final String SQL_OUTBOX =
          "INSERT IGNORE INTO notification_outbox\n"
        + "  (recipient_id, dedupe_key, judul, pesan)\n"
        + "VALUES (:user_id, :dedupe, :judul, :pesan);";

    private static final Database.Pemeta<Notifikasi> PEMETA = new Database.Pemeta<Notifikasi>() {
        @Override public Notifikasi dari(ResultSet rs) throws SQLException {
            return new Notifikasi(rs.getInt("notifikasi_id"), rs.getString("judul"),
                    rs.getString("pesan"), rs.getString("tanggal"), rs.getInt("isRead") == 1);
        }
    };

    /** Query #7. */
    public static void simpan(int userId, String judul, String pesan) throws SQLException {
        Database.eksekusi(SQL_SIMPAN, p("user_id", userId, "judul", judul, "pesan", pesan));
    }

    /** Query #7 memakai connection transaksi yang sama. */
    public static void simpan(Connection c, int userId, String judul, String pesan)
            throws SQLException {
        Database.eksekusi(c, SQL_SIMPAN,
                p("user_id", Integer.valueOf(userId), "judul", judul, "pesan", pesan));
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
     * menaikkan attempt dan menerapkan backoff sederhana.
     *
     * @return jumlah notifikasi yang berhasil dikirim.
     */
    public static int prosesRetry(int maxAttempts) throws SQLException {
        int terkirim = 0;
        java.util.List<Object[]> antrean = new java.util.ArrayList<Object[]>();
        try (PreparedStatement ps = Database.siapkan(Database.koneksi(),
                "SELECT outbox_id, recipient_id, judul, pesan, attempt_count\n"
              + "  FROM notification_outbox\n"
              + " WHERE delivery_status IN ('PENDING','FAILED')\n"
              + "   AND next_retry_at <= CURRENT_TIMESTAMP\n"
              + " ORDER BY outbox_id LIMIT 50", null);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                antrean.add(new Object[] {
                    Integer.valueOf(rs.getInt("outbox_id")),
                    Integer.valueOf(rs.getInt("recipient_id")),
                    rs.getString("judul"), rs.getString("pesan"),
                    Integer.valueOf(rs.getInt("attempt_count")) });
            }
        }
        for (Object[] baris : antrean) {
            final int id = ((Integer) baris[0]).intValue();
            final int userId = ((Integer) baris[1]).intValue();
            final String judul = (String) baris[2];
            final String pesan = (String) baris[3];
            final int percobaan = ((Integer) baris[4]).intValue();
            try {
                Database.transaksi(new Database.TugasTransaksi() {
                    @Override public void jalankan(Connection c) throws SQLException {
                        Database.eksekusi(c, SQL_SIMPAN,
                                p("user_id", Integer.valueOf(userId), "judul", judul, "pesan", pesan));
                        Database.eksekusi(c,
                                "UPDATE notification_outbox\n"
                              + "   SET delivery_status = 'SENT', sent_at = CURRENT_TIMESTAMP\n"
                              + " WHERE outbox_id = :id", p("id", Integer.valueOf(id)));
                    }
                });
                terkirim++;
            } catch (SQLException e) {
                int baru = percobaan + 1;
                int jedaMenit = Math.min(30, 1 << Math.min(baru - 1, 5));
                Database.eksekusi(
                        "UPDATE notification_outbox\n"
                      + "   SET attempt_count = :attempt,\n"
                      + "       delivery_status = 'FAILED',\n"
                      + "       next_retry_at = CASE WHEN :attempt >= :max THEN '9999-12-31 23:59:59'\n"
                      + "            ELSE DATE_ADD(CURRENT_TIMESTAMP, INTERVAL :jeda MINUTE) END,\n"
                      + "       last_error = LEFT(:galat, 500)\n"
                      + " WHERE outbox_id = :id",
                        p("attempt", Integer.valueOf(baru),
                          "max", Integer.valueOf(maxAttempts),
                          "jeda", Integer.valueOf(jedaMenit),
                          "galat", e.getMessage() == null ? "delivery failed" : e.getMessage(),
                          "id", Integer.valueOf(id)));
            }
        }
        return terkirim;
    }

    public static List<Notifikasi> untukUser(int userId) throws SQLException {
        return Database.daftar(
              "SELECT notifikasi_id, judul, pesan, tanggal, isRead\n"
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

    public static int belumBaca(int userId) throws SQLException {
        return Database.angka(
            "SELECT COUNT(*) AS n FROM notifikasi WHERE user_id = :u AND isRead = 0",
            p("u", userId));
    }
}
