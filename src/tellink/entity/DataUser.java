package tellink.entity;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import tellink.model.Mahasiswa;
import tellink.model.PengurusUKM;
import tellink.model.User;
import tellink.util.Database;

import static tellink.util.Database.p;

/**
 * Entity: DataUser — tabel users / mahasiswa / pengurus_ukm (UC #10, #12).
 */
public final class DataUser {

    private DataUser() { }

    private static final Database.Pemeta<User> PEMETA_USER = new Database.Pemeta<User>() {
        @Override public User dari(ResultSet rs) throws SQLException {
            return new User(rs.getInt("user_id"), rs.getString("email"),
                    rs.getString("password"), rs.getString("name"), rs.getString("role"),
                    rs.getString("totp_secret"));
        }
    };

    /** Cari user berdasarkan email untuk login (sandi dibandingkan di controller). */
    public static User login(String email) throws SQLException {
        return Database.satu(
            "SELECT user_id, email, password, name, role, totp_secret "
                    + "FROM users WHERE email = :email",
            p("email", email == null ? "" : email.trim().toLowerCase()), PEMETA_USER);
    }

    /**
     * Cari user berdasarkan email resmi atau NIM (P001). Query memakai
     * {@code LEFT JOIN} agar akun pengurus tanpa baris {@code mahasiswa}
     * tetap dapat login.
     */
    public static User loginByIdentitas(String identitas) throws SQLException {
        String id = identitas == null ? "" : identitas.trim().toLowerCase();
        return Database.satu(
            "SELECT DISTINCT u.user_id, u.email, u.password, u.name, u.role, "
                    + "u.totp_secret\n"
          + "  FROM users u LEFT JOIN mahasiswa m ON m.user_id = u.user_id\n"
          + " WHERE LOWER(u.email) = :email OR m.NIM = :nim\n"
          + " LIMIT 1",
            p("email", id, "nim", id), PEMETA_USER);
    }

    /** Profil terbaru berdasarkan user_id (dipakai muat ulang sesi). */
    public static User profil(int userId) throws SQLException {
        return Database.satu(
            "SELECT user_id, email, password, name, role, totp_secret "
                    + "FROM users WHERE user_id = :id",
            p("id", userId), PEMETA_USER);
    }

    /** Simpan rahasia TOTP setelah enrolmen authenticator berhasil. */
    public static void simpanTotpSecret(int userId, String rahasia)
            throws SQLException {
        Database.eksekusi(
                "UPDATE users SET totp_secret = :rahasia WHERE user_id = :id",
                p("rahasia", rahasia, "id", userId));
    }

    public static Mahasiswa profilMahasiswa(int userId) throws SQLException {
        return Database.satu(
            "SELECT NIM, fakultas, angkatan FROM mahasiswa WHERE user_id = :id",
            p("id", userId), new Database.Pemeta<Mahasiswa>() {
                @Override public Mahasiswa dari(ResultSet rs) throws SQLException {
                    return new Mahasiswa(userId, rs.getString("NIM"), rs.getString("fakultas"),
                            rs.getInt("angkatan"));
                }
            });
    }

    /** Daftar UKM yang diurus seorang user (dipakai sesi + P016). */
    public static List<PengurusUKM> pengurusDikelola(int userId) throws SQLException {
        return Database.daftar(
            "SELECT p.user_id, p.ukm_id, u.nama_UKM, p.jabatan, p.admin_level"
          + "  FROM pengurus_ukm p JOIN ukm u ON u.ukm_id = p.ukm_id"
          + " WHERE p.user_id = :id ORDER BY p.ukm_id",
            p("id", userId), PEMETA_PENGURUS);
    }

    /** Daftar pengurus satu UKM (dipakai kirim notifikasi pendaftar baru). */
    public static List<PengurusUKM> pengurusByUKM(int ukmId) throws SQLException {
        return Database.daftar(
            "SELECT p.user_id, p.ukm_id, u.nama_UKM, p.jabatan, p.admin_level"
          + "  FROM pengurus_ukm p JOIN ukm u ON u.ukm_id = p.ukm_id"
          + " WHERE p.ukm_id = :id",
            p("id", ukmId), PEMETA_PENGURUS);
    }

    private static final Database.Pemeta<PengurusUKM> PEMETA_PENGURUS =
            new Database.Pemeta<PengurusUKM>() {
        @Override public PengurusUKM dari(ResultSet rs) throws SQLException {
            return new PengurusUKM(rs.getInt("user_id"), rs.getInt("ukm_id"),
                    rs.getString("nama_UKM"), rs.getString("jabatan"), rs.getString("admin_level"));
        }
    };
}
