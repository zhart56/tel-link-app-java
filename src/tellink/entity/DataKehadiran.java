package tellink.entity;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import tellink.util.Database;

import static tellink.util.Database.p;

/**
 * Entity: DataKehadiran — konfirmasi kehadiran peserta pada event.
 *
 * <p>Tabel {@code kehadiran} dipisahkan dari {@code sertifikat} agar
 * badge dihitung dari kehadiran terverifikasi, bukan dari seluruh jenis
 * sertifikat (misalnya sertifikat prestasi). Kehadiran tetap dicerminkan
 * pada portofolio sebagai sertifikat kehadiran.</p>
 */
public final class DataKehadiran {

    private DataKehadiran() { }

    /**
     * Catat kehadiran secara idempoten.
     * @return true bila baris baru dibuat, false bila sudah pernah ada.
     */
    public static boolean catat(Connection c, int userId, int eventId, int confirmedBy)
            throws SQLException {
        try (PreparedStatement ps = Database.siapkan(c,
                "INSERT INTO kehadiran (user_id, event_id, confirmed_by, confirmed_at)\n"
              + "VALUES (:u, :e, :by, CURRENT_TIMESTAMP)",
                p("u", Integer.valueOf(userId), "e", Integer.valueOf(eventId),
                  "by", Integer.valueOf(confirmedBy)))) {
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) return false;
            throw e;
        }
    }

    /** Apakah user sudah tercatat hadir pada event tersebut? */
    public static boolean sudah(Connection c, int userId, int eventId) throws SQLException {
        try (PreparedStatement ps = Database.siapkan(c,
                "SELECT 1 FROM kehadiran WHERE user_id = :u AND event_id = :e LIMIT 1",
                p("u", Integer.valueOf(userId), "e", Integer.valueOf(eventId)));
             ResultSet rs = ps.executeQuery()) {
            return rs.next();
        }
    }

    /** Apakah user sudah menjadi peserta event (kehadiran atau sertifikat lama)? */
    public static boolean sudahEfektif(Connection c, int userId, int eventId)
            throws SQLException {
        try (PreparedStatement ps = Database.siapkan(c,
                "SELECT 1 FROM (\n"
              + "  SELECT user_id FROM kehadiran WHERE user_id = :u1 AND event_id = :e1\n"
              + "  UNION\n"
              + "  SELECT user_id FROM sertifikat WHERE user_id = :u2 AND event_id = :e2\n"
              + ") peserta LIMIT 1",
                p("u1", Integer.valueOf(userId), "e1", Integer.valueOf(eventId),
                  "u2", Integer.valueOf(userId), "e2", Integer.valueOf(eventId)));
             ResultSet rs = ps.executeQuery()) {
            return rs.next();
        }
    }

    /** Jumlah peserta unik (kehadiran atau sertifikat lama) pada event. */
    public static int jumlahPeserta(Connection c, int eventId) throws SQLException {
        try (PreparedStatement ps = Database.siapkan(c,
                "SELECT COUNT(*) AS n FROM (\n"
              + "  SELECT user_id FROM kehadiran WHERE event_id = :e1\n"
              + "  UNION\n"
              + "  SELECT user_id FROM sertifikat WHERE event_id = :e2\n"
              + ") peserta", p("e1", Integer.valueOf(eventId), "e2", Integer.valueOf(eventId)));
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    /** Ringkasan badge per semester untuk seorang pengguna. */
    public static List<BadgePeriode> badgePengguna(int userId) throws SQLException {
        return Database.daftar(
              "SELECT CASE WHEN MONTH(e.tanggal) >= 8 THEN YEAR(e.tanggal)\n"
            + "            ELSE YEAR(e.tanggal) - 1 END AS tahun_akademik,\n"
            + "       CASE WHEN MONTH(e.tanggal) >= 8 THEN 1 ELSE 2 END AS semester,\n"
            + "       COUNT(DISTINCT k.event_id) AS jumlah\n"
            + "  FROM kehadiran k JOIN `event` e ON e.event_id = k.event_id\n"
            + " WHERE k.user_id = :u\n"
            + " GROUP BY tahun_akademik, semester\n"
            + "HAVING COUNT(DISTINCT k.event_id) >= 3\n"
            + " ORDER BY tahun_akademik DESC, semester DESC",
                p("u", userId), new Database.Pemeta<BadgePeriode>() {
                    @Override public BadgePeriode dari(ResultSet rs) throws SQLException {
                        return new BadgePeriode(rs.getInt("tahun_akademik"),
                                rs.getInt("semester"), rs.getInt("jumlah"));
                    }
                });
    }

    /** Ringkasan badge per semester untuk anggota sebuah UKM. */
    public static List<BadgePeriode> badgeUKM(int ukmId) throws SQLException {
        return Database.daftar(
              "SELECT CASE WHEN MONTH(e.tanggal) >= 8 THEN YEAR(e.tanggal)\n"
            + "            ELSE YEAR(e.tanggal) - 1 END AS tahun_akademik,\n"
            + "       CASE WHEN MONTH(e.tanggal) >= 8 THEN 1 ELSE 2 END AS semester,\n"
            + "       COUNT(DISTINCT k.event_id) AS jumlah\n"
            + "  FROM kehadiran k JOIN `event` e ON e.event_id = k.event_id\n"
            + " WHERE e.ukm_id = :ukm\n"
            + " GROUP BY tahun_akademik, semester\n"
            + "HAVING COUNT(DISTINCT k.event_id) >= 3\n"
            + " ORDER BY tahun_akademik DESC, semester DESC",
                p("ukm", ukmId), new Database.Pemeta<BadgePeriode>() {
                    @Override public BadgePeriode dari(ResultSet rs) throws SQLException {
                        return new BadgePeriode(rs.getInt("tahun_akademik"),
                                rs.getInt("semester"), rs.getInt("jumlah"));
                    }
                });
    }

    /** Data badge untuk satu semester akademik. */
    public static class BadgePeriode {
        public final int tahunAkademik;
        public final int semester;
        public final int jumlah;

        public BadgePeriode(int tahunAkademik, int semester, int jumlah) {
            this.tahunAkademik = tahunAkademik;
            this.semester = semester;
            this.jumlah = jumlah;
        }

        public String label() {
            return tahunAkademik + "/" + (tahunAkademik + 1)
                    + " — Semester " + semester;
        }
    }

    /** Penerima badge baru pada satu UKM dan periode. */
    public static class PenerimaBadge {
        public final int userId;
        public final String nama;
        public final int jumlah;

        public PenerimaBadge(int userId, String nama, int jumlah) {
            this.userId = userId;
            this.nama = nama;
            this.jumlah = jumlah;
        }
    }

    /**
     * Cari anggota UKM dengan minimal tiga kehadiran terverifikasi pada
     * satu semester akademik (FR-10).
     */
    public static List<PenerimaBadge> penerimaBadge(
            Connection c, int ukmId, String periodeMulai, String periodeSelesai)
            throws SQLException {
        List<PenerimaBadge> hasil = new ArrayList<PenerimaBadge>();
        try (PreparedStatement ps = Database.siapkan(c,
                "SELECT p.user_id, u.name, COUNT(DISTINCT k.event_id) AS jumlah\n"
              + "  FROM pendaftaran p\n"
              + "  JOIN users u ON u.user_id = p.user_id\n"
              + "  JOIN kehadiran k ON k.user_id = p.user_id\n"
              + "  JOIN `event` e ON e.event_id = k.event_id AND e.ukm_id = p.ukm_id\n"
              + " WHERE p.ukm_id = :ukm AND p.status = 'Diterima'\n"
              + "   AND e.tanggal BETWEEN :mulai AND :selesai\n"
              + " GROUP BY p.user_id, u.name\n"
              + "HAVING COUNT(DISTINCT k.event_id) >= 3",
                p("ukm", Integer.valueOf(ukmId), "mulai", periodeMulai,
                  "selesai", periodeSelesai));
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(new PenerimaBadge(rs.getInt("user_id"),
                        rs.getString("name"), rs.getInt("jumlah")));
            }
        }
        return hasil;
    }

    /**
     * Catat penerbitan badge secara idempoten.
     * @return true bila badge baru diterbitkan.
     */
    public static boolean terbitkan(Connection c, int userId, int ukmId,
                                    int tahunAkademik, int semester, int issuedBy)
            throws SQLException {
        try (PreparedStatement ps = Database.siapkan(c,
                "INSERT IGNORE INTO badge_keaktifan\n"
              + "  (user_id, ukm_id, tahun_akademik, semester, issued_by)\n"
              + "VALUES (:u, :ukm, :tahun, :semester, :by)",
                p("u", Integer.valueOf(userId), "ukm", Integer.valueOf(ukmId),
                  "tahun", Integer.valueOf(tahunAkademik),
                  "semester", Integer.valueOf(semester),
                  "by", Integer.valueOf(issuedBy)))) {
            return ps.executeUpdate() == 1;
        }
    }
}
