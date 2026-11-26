package tellink.entity;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import tellink.model.MediaSosial;
import tellink.model.UKM;
import tellink.util.Database;

import static tellink.util.Database.p;

/**
 * Entity: DataUKM — katalog UKM (UC #1, #3, #6, #11; FR-02, FR-04, FR-07, FR-11).
 * Memuat Query #1, #2, #4, dan #8 dari DPPL Bab 3.
 */
public final class DataUKM {

    private DataUKM() { }

    // Query #1 — Menampilkan daftar seluruh UKM (DPPL Bab 3, P002)
    private static final String SQL_SEMUA_UKM =
          "SELECT ukm_id, nama_UKM, bidang_kegiatan, status\n"
        + "FROM ukm\n"
        + "ORDER BY nama_UKM ASC;";

    // Query #2 — Menampilkan detail UKM (DPPL Bab 3, P003)
    private static final String SQL_DETAIL_UKM =
          "SELECT *\n"
        + "FROM ukm\n"
        + "WHERE ukm_id = :ukm_id;";

    // Query #4 — Memperbarui data profil UKM (DPPL Bab 3, P011)
    private static final String SQL_UPDATE_PROFIL =
          "UPDATE ukm\n"
        + "SET bidang_kegiatan = :bidang,\n"
        + "    deskripsi       = :deskripsi,\n"
        + "    kontak_pengurus = :kontak,\n"
        + "    status          = :status\n"
        + "WHERE ukm_id = :ukm_id;";

    // Query #8 — Pencarian UKM berdasarkan kata kunci (DPPL Bab 3, FR-11, P002)
    private static final String SQL_CARI_UKM =
          "SELECT *\n"
        + "FROM ukm\n"
        + "WHERE nama_UKM LIKE CONCAT('%', :keyword, '%')\n"
        + "   OR bidang_kegiatan LIKE CONCAT('%', :keyword, '%')\n"
        + "   OR deskripsi LIKE CONCAT('%', :keyword, '%');";

    private static final Database.Pemeta<UKM> PEMETA_UKM = new Database.Pemeta<UKM>() {
        @Override public UKM dari(ResultSet rs) throws SQLException {
            // deskripsi/kontak bersifat opsional: Query #1 tidak memuatnya
            return new UKM(rs.getInt("ukm_id"), rs.getString("nama_UKM"),
                    Database.teksOpsional(rs, "deskripsi"), rs.getString("bidang_kegiatan"),
                    Database.teksOpsional(rs, "kontak_pengurus"), rs.getString("status"));
        }
    };

    /** Query #1. */
    public static List<UKM> semuaUKM() throws SQLException {
        return Database.daftar(SQL_SEMUA_UKM, null, PEMETA_UKM);
    }

    /** Query #2. */
    public static UKM detailUKM(int ukmId) throws SQLException {
        return Database.satu(SQL_DETAIL_UKM, p("ukm_id", ukmId), PEMETA_UKM);
    }

    /**
     * Pencarian FR-11 (perluasan UC #11): bila ada kata kunci dipakai
     * Query #8, bila tidak dipakai daftar penuh; tab kategori disaring
     * di memori — perilaku identik dengan versi Node.js.
     */
    public static List<UKM> cariUKM(String keyword, String bidang) throws SQLException {
        List<UKM> hasil = (keyword != null && !keyword.isEmpty())
                ? Database.daftar(SQL_CARI_UKM, p("keyword", keyword), PEMETA_UKM)
                : Database.daftar("SELECT * FROM ukm ORDER BY nama_UKM ASC;", null, PEMETA_UKM);
        if (bidang != null && !"Semua".equals(bidang)) {
            List<UKM> saring = new ArrayList<UKM>();
            for (UKM u : hasil) {
                if (bidang.equals(u.bidangKegiatan)) saring.add(u);
            }
            hasil = saring;
        }
        return hasil;
    }

    /** Daftar kategori untuk tab P002. */
    public static List<String> daftarBidang() throws SQLException {
        return Database.daftar(
            "SELECT DISTINCT bidang_kegiatan FROM ukm ORDER BY bidang_kegiatan",
            null, new Database.Pemeta<String>() {
                @Override public String dari(ResultSet rs) throws SQLException {
                    return rs.getString(1);
                }
            });
    }

    /** Query #4. */
    public static int updateProfil(int ukmId, String bidang, String deskripsi,
                                   String kontak, String status) throws SQLException {
        return Database.eksekusi(SQL_UPDATE_PROFIL,
                p("ukm_id", ukmId, "bidang", bidang, "deskripsi", deskripsi,
                  "kontak", kontak, "status", status));
    }

    public static List<MediaSosial> mediaSosial(int ukmId) throws SQLException {
        return Database.daftar(
            "SELECT * FROM media_sosial WHERE ukm_id = :id ORDER BY media_sosial_id",
            p("id", ukmId), new Database.Pemeta<MediaSosial>() {
                @Override public MediaSosial dari(ResultSet rs) throws SQLException {
                    return new MediaSosial(rs.getInt("media_sosial_id"), rs.getInt("ukm_id"),
                            rs.getString("platform"), rs.getString("username"), rs.getString("URL"));
                }
            });
    }

    public static void tambahMediaSosial(int ukmId, String platform, String username, String url)
            throws SQLException {
        Database.eksekusi(
            "INSERT INTO media_sosial (ukm_id, platform, username, URL)\n"
          + "     VALUES (:ukm_id, :platform, :username, :url)",
            p("ukm_id", ukmId, "platform", platform, "username", username, "url", url));
    }

    /**
     * Simpan satu tautan per platform (upsert): memperbarui baris yang ada
     * atau membuat baris baru, sehingga tidak menghasilkan duplikat.
     */
    public static void simpanMediaSosial(int ukmId, String platform, String username,
                                         String url) throws SQLException {
        Database.transaksi(new Database.TugasTransaksi() {
            @Override public void jalankan(java.sql.Connection c) throws SQLException {
                Integer id = null;
                try (java.sql.PreparedStatement ps = Database.siapkan(c,
                        "SELECT media_sosial_id FROM media_sosial\n"
                      + " WHERE ukm_id = :ukm AND platform = :platform LIMIT 1",
                        p("ukm", ukmId, "platform", platform));
                     java.sql.ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) id = Integer.valueOf(rs.getInt(1));
                }
                if (id != null) {
                    Database.eksekusi(c,
                            "UPDATE media_sosial SET username = :username, URL = :url\n"
                          + " WHERE media_sosial_id = :id AND ukm_id = :ukm",
                            p("id", id, "ukm", ukmId, "username", username, "url", url));
                } else {
                    Database.eksekusi(c,
                            "INSERT INTO media_sosial (ukm_id, platform, username, URL)\n"
                          + "VALUES (:ukm, :platform, :username, :url)",
                            p("ukm", ukmId, "platform", platform,
                              "username", username, "url", url));
                }
            }
        });
    }

    public static void hapusMediaSosial(int ukmId, int mediaSosialId) throws SQLException {
        Database.eksekusi(
            "DELETE FROM media_sosial WHERE media_sosial_id = :id AND ukm_id = :ukm_id",
            p("id", mediaSosialId, "ukm_id", ukmId));
    }
}
