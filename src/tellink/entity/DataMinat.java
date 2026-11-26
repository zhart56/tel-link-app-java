package tellink.entity;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import tellink.model.Minat;
import tellink.model.Rekomendasi;
import tellink.model.UKM;
import tellink.util.Database;
import tellink.util.GalatBisnis;

import static tellink.util.Database.p;

/**
 * Entity: DataMinat — survei minat & rekomendasi (UC #5; FR-06).
 * Memuat Query #6 dari DPPL Bab 3.
 * Rekomendasi rilis pertama: rule-based matching (minat -> bidang kegiatan UKM).
 */
public final class DataMinat {

    private DataMinat() { }

    // Query #6 — Menyimpan data minat mahasiswa (DPPL Bab 3, FR-06)
    private static final String SQL_SIMPAN_MINAT =
          "INSERT INTO minat_mahasiswa (user_id, minat_id)\n"
        + "VALUES (:user_id, :minat_id);";

    private static final Database.Pemeta<Minat> PEMETA_MINAT = new Database.Pemeta<Minat>() {
        @Override public Minat dari(ResultSet rs) throws SQLException {
            return new Minat(rs.getInt("minat_id"), rs.getString("nama_minat"),
                    rs.getString("deskripsi"));
        }
    };

    public static List<Minat> daftarMinat() throws SQLException {
        return Database.daftar("SELECT * FROM minat ORDER BY minat_id", null, PEMETA_MINAT);
    }

    public static List<Minat> minatUser(int userId) throws SQLException {
        return Database.daftar(
              "SELECT m.minat_id, m.nama_minat, m.deskripsi\n"
            + "  FROM minat_mahasiswa mm JOIN minat m ON m.minat_id = mm.minat_id\n"
            + " WHERE mm.user_id = :id ORDER BY m.minat_id",
            p("id", userId), PEMETA_MINAT);
    }

    /** Simpan pilihan minat (ganti yang lama) dalam satu transaksi. */
    public static void simpanMinat(final int userId, final int[] minatIds) throws SQLException {
        // Normalisasi duplikasi lebih dulu. ID tidak valid akan diperiksa
        // ulang di dalam transaksi sebelum jawaban lama dihapus.
        final Set<Integer> ids = new LinkedHashSet<Integer>();
        if (minatIds != null) {
            for (int id : minatIds) {
                if (id <= 0) {
                    throw new GalatBisnis("Pilihan minat tidak valid. Silakan muat ulang survey.");
                }
                ids.add(Integer.valueOf(id));
            }
        }
        if (ids.isEmpty()) {
            throw new GalatBisnis("Pilih minimal satu minat untuk melihat rekomendasi.");
        }

        Database.transaksi(new Database.TugasTransaksi() {
            @Override public void jalankan(Connection c) throws SQLException {
                for (Integer id : ids) {
                    try (PreparedStatement cek = Database.siapkan(c,
                            "SELECT 1 FROM minat WHERE minat_id = :id", p("id", id))) {
                        if (!cek.executeQuery().next()) {
                            throw new GalatBisnis(
                                    "Pilihan minat tidak valid. Silakan muat ulang survey.");
                        }
                    }
                }
                try (PreparedStatement hapus = Database.siapkan(c,
                        "DELETE FROM minat_mahasiswa WHERE user_id = :u", p("u", userId))) {
                    hapus.executeUpdate();
                }
                for (Integer id : ids) {
                    try (PreparedStatement isi = Database.siapkan(c, SQL_SIMPAN_MINAT,
                            p("user_id", userId, "minat_id", id))) {
                        isi.executeUpdate();
                    }
                }
            }
        });
    }

    /**
     * Rekomendasi UKM (P014): cocokkan nama minat user terhadap
     * bidang kegiatan UKM (FR-06 rule-based).
     */
    public static HasilRekomendasi rekomendasi(int userId) throws SQLException {
        List<Minat> minat = minatUser(userId);
        List<UKM> semua = Database.daftar("SELECT * FROM ukm ORDER BY nama_UKM", null,
                new Database.Pemeta<UKM>() {
                    @Override public UKM dari(ResultSet rs) throws SQLException {
                        return new UKM(rs.getInt("ukm_id"), rs.getString("nama_UKM"),
                                rs.getString("deskripsi"), rs.getString("bidang_kegiatan"),
                                rs.getString("kontak_pengurus"), rs.getString("status"));
                    }
                });
        List<Rekomendasi> cocok = new ArrayList<Rekomendasi>();
        for (UKM u : semua) {
            List<String> alasan = new ArrayList<String>();
            for (Minat m : minat) {
                if (m.namaMinat != null && m.namaMinat.equalsIgnoreCase(
                        u.bidangKegiatan == null ? "" : u.bidangKegiatan)) {
                    alasan.add(m.namaMinat);
                }
            }
            if (!alasan.isEmpty()) {
                cocok.add(new Rekomendasi(u, gabung(alasan)));
                // Algoritma #1 pada DPPL membatasi keluaran maksimal tujuh UKM.
                if (cocok.size() >= 7) break;
            }
        }
        return new HasilRekomendasi(minat, cocok);
    }

    private static String gabung(List<String> bagian) {
        StringBuilder sb = new StringBuilder();
        for (String b : bagian) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(b);
        }
        return sb.toString();
    }

    /** Hasil rekomendasi P014: minat user + UKM yang cocok. */
    public static class HasilRekomendasi {
        public final List<Minat> minat;
        public final List<Rekomendasi> cocok;

        public HasilRekomendasi(List<Minat> minat, List<Rekomendasi> cocok) {
            this.minat = minat;
            this.cocok = cocok;
        }
    }
}
