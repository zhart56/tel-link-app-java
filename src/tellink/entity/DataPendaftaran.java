package tellink.entity;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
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
    // :pendaftaran_id = NULL -> auto increment, sama seperti tel-link.sql)
    private static final String SQL_SIMPAN =
          "INSERT INTO pendaftaran (pendaftaran_id, user_id, ukm_id,\n"
        + "                         tanggal_daftar, status, kontak, motivasi)\n"
        + "VALUES (:pendaftaran_id, :user_id, :ukm_id, CURRENT_DATE,\n"
        + "        'Menunggu Verifikasi', :kontak, :motivasi);";

    // Query #9 — Memperbarui status verifikasi pendaftaran (DPPL Bab 3, FR-13, P016)
    private static final String SQL_VERIFIKASI =
          "UPDATE pendaftaran\n"
        + "SET status      = :status,\n"
        + "    verified_by = :verified_by\n"
        + "WHERE pendaftaran_id = :pendaftaran_id\n"
        + "  AND ukm_id = :ukm_id\n"
        + "  AND status = 'Menunggu Verifikasi';";

    private static final Database.Pemeta<Pendaftar> PEMETA_PENDAFTAR =
            new Database.Pemeta<Pendaftar>() {
        @Override public Pendaftar dari(ResultSet rs) throws SQLException {
            int vb = rs.getInt("verified_by");
            return new Pendaftar(rs.getInt("pendaftaran_id"), rs.getInt("user_id"),
                    rs.getInt("ukm_id"), rs.getString("nama_UKM"), rs.getString("tanggal_daftar"),
                    rs.getString("status"), rs.wasNull() ? null : Integer.valueOf(vb),
                    rs.getString("nama_pendaftar"), rs.getString("email"), rs.getString("NIM"),
                    rs.getString("fakultas"), rs.getString("angkatan"),
                    rs.getString("kontak"), rs.getString("motivasi"));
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
     * Query #9 dalam connection transaksi. Predicate UKM + status pending
     * membuat verifikasi aman terhadap akses lintas UKM dan klik ganda.
     * @return 1 bila berubah, 0 bila sudah diproses/tidak ditemukan.
     */
    public static int verifikasi(Connection c, int pendaftaranId, int ukmId,
                                 int verifiedBy, String status) throws SQLException {
        return Database.eksekusi(c, SQL_VERIFIKASI,
                p("pendaftaran_id", pendaftaranId, "ukm_id", ukmId,
                  "verified_by", verifiedBy, "status", status));
    }

    /** Ambil satu pendaftar UKM untuk verifikasi (tanpa scan seluruh antrean). */
    public static Pendaftar detailVerifikasi(Connection c, int pendaftaranId, int ukmId)
            throws SQLException {
        try (PreparedStatement ps = Database.siapkan(c,
                "SELECT p.pendaftaran_id, p.user_id, p.ukm_id, u.nama_UKM,\n"
              + "       p.tanggal_daftar, p.status, p.verified_by,\n"
              + "       usr.name AS nama_pendaftar, usr.email,\n"
              + "       mhs.NIM, mhs.fakultas, mhs.angkatan, p.kontak, p.motivasi\n"
              + "  FROM pendaftaran p\n"
              + "       JOIN ukm u ON u.ukm_id = p.ukm_id\n"
              + "       JOIN users usr ON usr.user_id = p.user_id\n"
              + "       LEFT JOIN mahasiswa mhs ON mhs.user_id = p.user_id\n"
              + " WHERE p.pendaftaran_id = :id AND p.ukm_id = :ukm",
                p("id", pendaftaranId, "ukm", ukmId));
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
            + "       usr.name AS nama_pendaftar, usr.email,\n"
            + "       mhs.NIM, mhs.fakultas, mhs.angkatan, p.kontak, p.motivasi\n"
            + "  FROM pendaftaran p\n"
            + "       JOIN ukm u     ON u.ukm_id = p.ukm_id\n"
            + "       JOIN users usr ON usr.user_id = p.user_id\n"
            + "       LEFT JOIN mahasiswa mhs ON mhs.user_id = p.user_id\n"
            + " WHERE p.ukm_id = :ukm_id");
        java.util.Map<String, Object> params = p("ukm_id", ukmId);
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
            + "       p.verified_by, ver.name AS nama_verifikator\n"
            + "  FROM pendaftaran p\n"
            + "       JOIN ukm u ON u.ukm_id = p.ukm_id\n"
            + "       LEFT JOIN users ver ON ver.user_id = p.verified_by\n"
            + " WHERE p.user_id = :id\n"
            + " ORDER BY p.pendaftaran_id DESC",
            p("id", userId), new Database.Pemeta<Pendaftaran>() {
                @Override public Pendaftaran dari(ResultSet rs) throws SQLException {
                    int vb = rs.getInt("verified_by");
                    return new Pendaftaran(rs.getInt("pendaftaran_id"), rs.getInt("ukm_id"),
                            rs.getString("nama_UKM"), rs.getString("tanggal_daftar"),
                            rs.getString("status"), rs.wasNull() ? null : Integer.valueOf(vb),
                            rs.getString("nama_verifikator"));
                }
            });
    }

    /** Status pendaftaran user pada satu UKM (P003/P004). */
    public static Pendaftaran punyaPendaftaran(int userId, int ukmId) throws SQLException {
        return Database.satu(
              "SELECT pendaftaran_id, status FROM pendaftaran\n"
            + " WHERE user_id = :u AND ukm_id = :k LIMIT 1",
            p("u", userId, "k", ukmId), new Database.Pemeta<Pendaftaran>() {
                @Override public Pendaftaran dari(ResultSet rs) throws SQLException {
                    return new Pendaftaran(rs.getInt("pendaftaran_id"), ukmId, null, null,
                            rs.getString("status"), null, null);
                }
            });
    }
}
