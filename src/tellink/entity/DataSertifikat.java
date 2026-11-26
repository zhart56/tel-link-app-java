package tellink.entity;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import tellink.model.Sertifikat;
import tellink.model.SertifikatDetail;
import tellink.util.Database;

import static tellink.util.Database.p;

/**
 * Entity: DataSertifikat — sertifikat digital (UC #9; FR-10).
 * Badge keaktifan dihitung dari kehadiran terverifikasi per semester
 * (lihat DataKehadiran), bukan dari seluruh baris sertifikat.
 */
public final class DataSertifikat {

    private DataSertifikat() { }

    private static final Database.Pemeta<Sertifikat> PEMETA = new Database.Pemeta<Sertifikat>() {
        @Override public Sertifikat dari(ResultSet rs) throws SQLException {
            return new Sertifikat(rs.getInt("sertifikat_id"), rs.getString("nama_sertifikat"),
                    rs.getString("tanggal_terbit"), rs.getString("nama_event"),
                    rs.getString("tanggal"), rs.getString("lokasi"), rs.getString("nama_UKM"));
        }
    };

    public static List<Sertifikat> daftar(int userId) throws SQLException {
        return Database.daftar(
              "SELECT s.sertifikat_id, s.nama_sertifikat, s.tanggal_terbit,\n"
            + "       e.nama_event, e.tanggal, e.lokasi, u.nama_UKM\n"
            + "  FROM sertifikat s\n"
            + "       LEFT JOIN `event` e ON e.event_id = s.event_id\n"
            + "       LEFT JOIN ukm u ON u.ukm_id = e.ukm_id\n"
            + " WHERE s.user_id = :id\n"
            + " ORDER BY s.tanggal_terbit DESC, s.sertifikat_id DESC",
            p("id", userId), PEMETA);
    }

    public static SertifikatDetail detail(int userId, int sertifikatId) throws SQLException {
        return Database.satu(
              "SELECT s.sertifikat_id, s.nama_sertifikat, s.tanggal_terbit,\n"
            + "       e.nama_event, e.tanggal, e.lokasi, u.nama_UKM, usr.name AS nama_penerima\n"
            + "  FROM sertifikat s\n"
            + "       LEFT JOIN `event` e ON e.event_id = s.event_id\n"
            + "       LEFT JOIN ukm u ON u.ukm_id = e.ukm_id\n"
            + "       JOIN users usr ON usr.user_id = s.user_id\n"
            + " WHERE s.user_id = :u AND s.sertifikat_id = :id",
            p("u", userId, "id", sertifikatId), new Database.Pemeta<SertifikatDetail>() {
                @Override public SertifikatDetail dari(ResultSet rs) throws SQLException {
                    return new SertifikatDetail(rs.getInt("sertifikat_id"),
                            rs.getString("nama_sertifikat"), rs.getString("tanggal_terbit"),
                            rs.getString("nama_event"), rs.getString("tanggal"),
                            rs.getString("lokasi"), rs.getString("nama_UKM"),
                            rs.getString("nama_penerima"));
                }
            });
    }

    /**
     * Badge keaktifan tidak lagi dihitung dari tabel sertifikat. Gunakan
     * {@link DataKehadiran#badgePengguna(int)} dan
     * {@link DataKehadiran#penerimaBadge(java.sql.Connection, int, String, String)}
     * agar dasar hitungnya adalah kehadiran terverifikasi per semester.
     */
}
