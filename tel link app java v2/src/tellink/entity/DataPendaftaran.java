package tellink.entity;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import tellink.model.Pendaftar;
import tellink.model.Pendaftaran;
import tellink.util.Database;

import static tellink.util.Database.p;

/**
 * Entity: DataPendaftaran — pendaftaran online UKM (UC #2, #13; FR-03, FR-13).
 * Memuat Query #3 dan #9 dari DPPL Bab 3.
 */
public final class DataPendaftaran {

    private DataPendaftaran() { }

    // Query #3 — Menyimpan data pendaftaran UKM (DPPL Bab 3;
    // :pendaftaran_id = NULL -> auto increment, sama seperti sql/00-schema.sql)
    private static final String SQL_SIMPAN =
          "INSERT INTO pendaftaran (pendaftaran_id, user_id, ukm_id,\n"
        + "                         tanggal_daftar, status, kontak, motivasi)\n"
        + "VALUES (:pendaftaran_id, :user_id, :ukm_id, CURRENT_DATE,\n"
        + "        'Menunggu Verifikasi', :kontak, :motivasi);";

    // Query #9 — Memperbarui status verifikasi pendaftaran (DPPL Bab 3, FR-13, P016).
    // Predicate UKM dipertahankan untuk kompatibilitas dengan pemanggil lama.
    private static final String SQL_VERIFIKASI =
          "UPDATE pendaftaran\n"
        + "SET status           = :status,\n"
        + "    verified_by      = :verified_by,\n"
        + "    alasan_penolakan = :alasan\n"
        + "WHERE pendaftaran_id = :pendaftaran_id\n"
        + "  AND ukm_id = :ukm_id\n"
        + "  AND status = 'Menunggu Verifikasi';";

    // Query #9 tanpa predicate UKM; pemanggil controller sudah memastikan
    // pendaftaran memang milik UKM aktif pengguna.
    private static final String SQL_VERIFIKASI_STATUS =
          "UPDATE pendaftaran\n"
        + "SET status           = :status,\n"
        + "    verified_by      = :verified_by,\n"
        + "    alasan_penolakan = :alasan\n"
        + "WHERE pendaftaran_id = :pendaftaran_id\n"
        + "  AND status = 'Menunggu Verifikasi';";

    private static final Database.Pemeta<Pendaftar> PEMETA_PENDAFTAR =
            new Database.Pemeta<Pendaftar>() {
        @Override public Pendaftar dari(ResultSet rs) throws SQLException {
            int vb = rs.getInt("verified_by");
            boolean vbNull = rs.wasNull();
            return new Pendaftar(rs.getInt("pendaftaran_id"), rs.getInt("user_id"),
                    rs.getInt("ukm_id"), rs.getString("nama_UKM"), rs.getString("tanggal_daftar"),
                    rs.getString("status"), vbNull ? null : Integer.valueOf(vb),
                    rs.getString("nama_pendaftar"), rs.getString("email"), rs.getString("NIM"),
                    rs.getString("fakultas"), rs.getString("angkatan"),
                    rs.getString("kontak"), rs.getString("motivasi"),
                    rs.getString("alasan_penolakan"), rs.getString("riwayat_status"));
        }
    };

    /** Query #3 — kompatibilitas tanpa data formulir. */
    public static int simpan(int userId, int ukmId) throws SQLException {
        return simpan(userId, ukmId, null, null);
    }

    /** Query #3 — simpan pendaftaran beserta kontak dan motivasi P004. */
    public static int simpan(int userId, int ukmId, String kontak, String motivasi)
            throws SQLException {
        return Database.eksekusiKunci(SQL_SIMPAN,
                p("pendaftaran_id", null, "user_id", userId, "ukm_id", ukmId,
                  "kontak", kontak, "motivasi", motivasi));
    }

    /**
     * Daftar ulang memakai baris pendaftaran lama yang berstatus Ditolak.
     * Status, tanggal, verifikator, dan alasan direset; ringkasan keputusan
     * lama disimpan pada {@code riwayat_status} tanpa menghapus histori.
     *
     * @return id pendaftaran yang di-reset, atau -1 bila status sudah berubah.
     */
    public static int simpanUlang(Pendaftaran sebelumnya, String kontak, String motivasi)
            throws SQLException {
        String keputusanLama = susunRiwayatTolak(sebelumnya);
        String riwayat = gabungRiwayat(sebelumnya.riwayatStatus, keputusanLama);
        int berubah = Database.eksekusi(
                  "UPDATE pendaftaran\n"
                + "   SET status = 'Menunggu Verifikasi',\n"
                + "       tanggal_daftar = CURRENT_DATE,\n"
                + "       verified_by = NULL,\n"
                + "       alasan_penolakan = NULL,\n"
                + "       riwayat_status = :riwayat,\n"
                + "       kontak = :kontak,\n"
                + "       motivasi = :motivasi\n"
                + " WHERE pendaftaran_id = :id\n"
                + "   AND status = 'Ditolak'",
                p("id", Integer.valueOf(sebelumnya.pendaftaranId),
                  "riwayat", riwayat, "kontak", kontak, "motivasi", motivasi));
        return berubah == 1 ? sebelumnya.pendaftaranId : -1;
    }

    /**
     * Query #9 dalam connection transaksi. Predicate UKM + status pending
     * membuat verifikasi aman terhadap akses lintas UKM dan klik ganda.
     *
     * @deprecated Gunakan {@link #verifikasiStatus(int, int, String, String)}.
     */
    @Deprecated
    public static int verifikasi(Connection c, int pendaftaranId, int ukmId,
                                 int verifiedBy, String status) throws SQLException {
        if ("Ditolak".equals(status)) {
            throw new IllegalArgumentException(
                    "Alasan penolakan wajib diisi (minimal 10 karakter).");
        }
        return verifikasi(c, pendaftaranId, ukmId, verifiedBy, status, null);
    }

    /** Query #9 dengan alasan penolakan dan connection transaksi. */
    public static int verifikasi(Connection c, int pendaftaranId, int ukmId,
                                 int verifiedBy, String status, String alasan)
            throws SQLException {
        String alasanBersih = normalisasiAlasan(status, alasan);
        return Database.eksekusi(c, SQL_VERIFIKASI,
                p("pendaftaran_id", Integer.valueOf(pendaftaranId),
                  "ukm_id", Integer.valueOf(ukmId),
                  "verified_by", Integer.valueOf(verifiedBy),
                  "status", status, "alasan", alasanBersih));
    }

    /**
     * Memperbarui keputusan verifikasi pada pendaftaran yang masih menunggu.
     * Penolakan wajib memiliki alasan 10–255 karakter; penerimaan selalu
     * menyimpan alasan NULL. Predicate status membuat operasi idempoten.
     */
    public static void verifikasiStatus(int pendaftaranId, int verifikatorId,
                                        String statusBaru, String alasan)
            throws SQLException {
        String alasanBersih = normalisasiAlasan(statusBaru, alasan);
        Database.eksekusi(SQL_VERIFIKASI_STATUS,
                p("pendaftaran_id", Integer.valueOf(pendaftaranId),
                  "verified_by", Integer.valueOf(verifikatorId),
                  "status", statusBaru, "alasan", alasanBersih));
    }

    /** Ambil satu pendaftar UKM untuk verifikasi (tanpa scan seluruh antrean). */
    public static Pendaftar detailVerifikasi(Connection c, int pendaftaranId, int ukmId)
            throws SQLException {
        try (PreparedStatement ps = Database.siapkan(c,
                "SELECT p.pendaftaran_id, p.user_id, p.ukm_id, u.nama_UKM,\n"
              + "       p.tanggal_daftar, p.status, p.verified_by,\n"
              + "       p.alasan_penolakan, p.riwayat_status,\n"
              + "       usr.name AS nama_pendaftar, usr.email,\n"
              + "       mhs.NIM, mhs.fakultas, mhs.angkatan, p.kontak, p.motivasi\n"
              + "  FROM pendaftaran p\n"
              + "       JOIN ukm u ON u.ukm_id = p.ukm_id\n"
              + "       JOIN users usr ON usr.user_id = p.user_id\n"
              + "       LEFT JOIN mahasiswa mhs ON mhs.user_id = p.user_id\n"
              + " WHERE p.pendaftaran_id = :id AND p.ukm_id = :ukm",
                p("id", Integer.valueOf(pendaftaranId), "ukm", Integer.valueOf(ukmId)));
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? PEMETA_PENDAFTAR.dari(rs) : null;
        }
    }

    /**
     * Daftar pendaftar satu UKM (P016) + pencarian nama/NIM + filter status.
     * SQL dibangun bersyarat seperti versi Node.js.
     */
    public static List<Pendaftar> antrean(int ukmId, String status, String cari)
            throws SQLException {
        StringBuilder sql = new StringBuilder(
              "SELECT p.pendaftaran_id, p.user_id, p.ukm_id, u.nama_UKM,\n"
            + "       p.tanggal_daftar, p.status, p.verified_by,\n"
            + "       p.alasan_penolakan, p.riwayat_status,\n"
            + "       usr.name AS nama_pendaftar, usr.email,\n"
            + "       mhs.NIM, mhs.fakultas, mhs.angkatan, p.kontak, p.motivasi\n"
            + "  FROM pendaftaran p\n"
            + "       JOIN ukm u     ON u.ukm_id = p.ukm_id\n"
            + "       JOIN users usr ON usr.user_id = p.user_id\n"
            + "       LEFT JOIN mahasiswa mhs ON mhs.user_id = p.user_id\n"
            + " WHERE p.ukm_id = :ukm_id");
        java.util.Map<String, Object> params = p("ukm_id", Integer.valueOf(ukmId));
        if (status != null && !"Semua".equals(status)) {
            sql.append(" AND p.status = :status");
            params.put("status", status);
        }
        if (cari != null && !cari.isEmpty()) {
            sql.append(" AND (usr.name LIKE CONCAT('%', :cari, '%')"
                     + " OR mhs.NIM LIKE CONCAT('%', :cari, '%'))");
            params.put("cari", cari);
        }
        sql.append(" ORDER BY p.tanggal_daftar DESC, p.pendaftaran_id DESC;");
        return Database.daftar(sql.toString(), params, PEMETA_PENDAFTAR);
    }

    /** Riwayat pendaftaran milik satu mahasiswa (P005). */
    public static List<Pendaftaran> statusSaya(int userId) throws SQLException {
        return Database.daftar(
              "SELECT p.pendaftaran_id, p.ukm_id, u.nama_UKM, p.tanggal_daftar, p.status,\n"
            + "       p.verified_by, ver.name AS nama_verifikator,\n"
            + "       p.alasan_penolakan, p.riwayat_status\n"
            + "  FROM pendaftaran p\n"
            + "       JOIN ukm u ON u.ukm_id = p.ukm_id\n"
            + "       LEFT JOIN users ver ON ver.user_id = p.verified_by\n"
            + " WHERE p.user_id = :id\n"
            + " ORDER BY p.pendaftaran_id DESC",
            p("id", Integer.valueOf(userId)), new Database.Pemeta<Pendaftaran>() {
                @Override public Pendaftaran dari(ResultSet rs) throws SQLException {
                    int vb = rs.getInt("verified_by");
                    boolean vbNull = rs.wasNull();
                    return new Pendaftaran(rs.getInt("pendaftaran_id"), rs.getInt("ukm_id"),
                            rs.getString("nama_UKM"), rs.getString("tanggal_daftar"),
                            rs.getString("status"), vbNull ? null : Integer.valueOf(vb),
                            rs.getString("nama_verifikator"),
                            rs.getString("alasan_penolakan"), rs.getString("riwayat_status"));
                }
            });
    }

    /** Status pendaftaran user pada satu UKM (P003/P004). */
    public static Pendaftaran punyaPendaftaran(int userId, int ukmId) throws SQLException {
        return Database.satu(
              "SELECT pendaftaran_id, user_id, ukm_id, tanggal_daftar, status,\n"
            + "       verified_by, alasan_penolakan, riwayat_status\n"
            + "  FROM pendaftaran\n"
            + " WHERE user_id = :u AND ukm_id = :k LIMIT 1",
            p("u", Integer.valueOf(userId), "k", Integer.valueOf(ukmId)),
            new Database.Pemeta<Pendaftaran>() {
                @Override public Pendaftaran dari(ResultSet rs) throws SQLException {
                    int vb = rs.getInt("verified_by");
                    boolean vbNull = rs.wasNull();
                    return new Pendaftaran(rs.getInt("pendaftaran_id"),
                            rs.getInt("ukm_id"), null, rs.getString("tanggal_daftar"),
                            rs.getString("status"), vbNull ? null : Integer.valueOf(vb), null,
                            rs.getString("alasan_penolakan"), rs.getString("riwayat_status"));
                }
            });
    }

    /** Validasi dan normalisasi alasan sesuai aturan FR-13. */
    private static String normalisasiAlasan(String status, String alasan) {
        if (!"Diterima".equals(status) && !"Ditolak".equals(status)) {
            throw new IllegalArgumentException("Status verifikasi harus Diterima atau Ditolak.");
        }
        if ("Diterima".equals(status)) return null;

        String bersih = alasan == null ? null : alasan.trim();
        if (bersih == null || bersih.length() < 10) {
            throw new IllegalArgumentException(
                    "Alasan penolakan wajib diisi (minimal 10 karakter).");
        }
        if (bersih.length() > 255) {
            throw new IllegalArgumentException("Alasan penolakan maksimal 255 karakter.");
        }
        return bersih;
    }

    /** Ringkasan keputusan tolak untuk disimpan pada riwayat baris yang sama. */
    private static String susunRiwayatTolak(Pendaftaran sebelumnya) {
        StringBuilder hasil = new StringBuilder("Ditolak sebelum daftar ulang pada ")
                .append(LocalDate.now(ZoneId.of("Asia/Jakarta")))
                .append(" oleh user #")
                .append(sebelumnya.verifiedBy == null ? "?" : String.valueOf(sebelumnya.verifiedBy));
        if (sebelumnya.alasanPenolakan != null
                && !sebelumnya.alasanPenolakan.trim().isEmpty()) {
            hasil.append(": ").append(sebelumnya.alasanPenolakan.trim());
        }
        return hasil.toString();
    }

    /** Gabungkan riwayat lama dan baru tanpa melampaui VARCHAR(255). */
    private static String gabungRiwayat(String lama, String baru) {
        String gabungan = lama == null || lama.trim().isEmpty()
                ? baru : lama.trim() + " | " + baru;
        return gabungan.length() <= 255 ? gabungan : gabungan.substring(0, 255);
    }
}
