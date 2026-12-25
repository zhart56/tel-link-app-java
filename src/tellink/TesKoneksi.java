package tellink;

import java.util.List;

import tellink.entity.DataEvent;
import tellink.entity.DataMinat;
import tellink.entity.DataNotifikasi;
import tellink.entity.DataPendaftaran;
import tellink.entity.DataSertifikat;
import tellink.entity.DataStatistik;
import tellink.entity.DataUKM;
import tellink.entity.DataUser;
import tellink.model.Mahasiswa;
import tellink.model.PengurusUKM;
import tellink.model.Sertifikat;
import tellink.model.Statistik;
import tellink.model.UKM;
import tellink.model.User;

/**
 * TesKoneksi — alat bantu konsol (tanpa GUI): memeriksa koneksi ke basis
 * data tel_link dan seluruh kueri baca pada lapisan entity (Query #1, #2,
 * #5, #8, dsb. dari DPPL Bab 3). Jalankan setelah XAMPP menyala:
 *
 *   java -cp "out:lib/mysql-connector-j-8.0.33.jar" tellink.TesKoneksi
 *   (Windows: gunakan pemisah ";" -> "out;lib\mysql-connector-j-8.0.33.jar")
 */
public final class TesKoneksi {

    private TesKoneksi() { }

    public static void main(String[] args) {
        try {
            tellink.util.MigrasiBasisData.terapkan();
            uji("jumlah tabel basis data (minimal 12)", new Pemeriksa() {
                @Override public boolean periksa() throws Exception {
                    int n = tellink.util.Database.angka(
                        "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema='tel_link'",
                        null);
                    return n >= 12;
                }
            });

            uji("login budi@student.ac.id (tabel users)", new Pemeriksa() {
                @Override public boolean periksa() throws Exception {
                    User u = DataUser.login("budi@student.ac.id");
                    return u != null && "Budi Santoso".equals(u.nama);
                }
            });

            uji("profil mahasiswa budi (tabel mahasiswa)", new Pemeriksa() {
                @Override public boolean periksa() throws Exception {
                    Mahasiswa m = DataUser.profilMahasiswa(1);
                    return m != null && "2310512001".equals(m.nim);
                }
            });

            uji("kepengurusan budi (pengurus_ukm JOIN ukm)", new Pemeriksa() {
                @Override public boolean periksa() throws Exception {
                    List<PengurusUKM> p = DataUser.pengurusDikelola(1);
                    return p.size() == 1 && p.get(0).ukmId == 4;
                }
            });

            uji("Query #1 - daftar seluruh UKM", new Pemeriksa() {
                @Override public boolean periksa() throws Exception {
                    List<UKM> daftar = DataUKM.semuaUKM();
                    return daftar.size() >= 5;
                }
            });

            uji("Query #2 - detail UKM #1", new Pemeriksa() {
                @Override public boolean periksa() throws Exception {
                    UKM u = DataUKM.detailUKM(1);
                    return u != null && "UKM Basket".equals(u.namaUKM);
                }
            });

            uji("Query #8 - pencarian UKM 'Robot'", new Pemeriksa() {
                @Override public boolean periksa() throws Exception {
                    List<UKM> hasil = DataUKM.cariUKM("Robot", "Semua");
                    return hasil.size() >= 1 && hasil.get(0).namaUKM.contains("Robotik");
                }
            });

            uji("media sosial UKM #1 (tabel media_sosial)", new Pemeriksa() {
                @Override public boolean periksa() throws Exception {
                    return DataUKM.mediaSosial(1).size() >= 1;
                }
            });

            uji("Query #5 - event UKM #1", new Pemeriksa() {
                @Override public boolean periksa() throws Exception {
                    return DataEvent.eventUKM(1).size() >= 1;
                }
            });

            uji("daftar semua event + penyelenggara", new Pemeriksa() {
                @Override public boolean periksa() throws Exception {
                    return DataEvent.semuaEvent(null).size() >= 4;
                }
            });

            uji("antrean pendaftar UKM #1 (P016)", new Pemeriksa() {
                @Override public boolean periksa() throws Exception {
                    return DataPendaftaran.antrean(1, "Semua", "").size() >= 1;
                }
            });

            uji("status pendaftaran budi (P005)", new Pemeriksa() {
                @Override public boolean periksa() throws Exception {
                    return DataPendaftaran.statusSaya(1).size() >= 1;
                }
            });

            uji("sertifikat budi (P009)", new Pemeriksa() {
                @Override public boolean periksa() throws Exception {
                    List<Sertifikat> s = DataSertifikat.daftar(1);
                    return s.size() >= 1;
                }
            });

            uji("statistik UKM #1 (view + analytics, P015)", new Pemeriksa() {
                @Override public boolean periksa() throws Exception {
                    Statistik s = DataStatistik.statistikUKM(1);
                    return s != null && s.totalPendaftar >= 1 && s.jumlahEvent >= 1;
                }
            });

            uji("daftar minat (P013)", new Pemeriksa() {
                @Override public boolean periksa() throws Exception {
                    return DataMinat.daftarMinat().size() >= 5;
                }
            });

            uji("rekomendasi UKM untuk budi (P014, FR-06)", new Pemeriksa() {
                @Override public boolean periksa() throws Exception {
                    DataMinat.HasilRekomendasi r = DataMinat.rekomendasi(1);
                    return r != null && r.minat.size() >= 1;
                }
            });

            uji("notifikasi budi (P008, Query #7 dibaca)", new Pemeriksa() {
                @Override public boolean periksa() throws Exception {
                    return DataNotifikasi.untukUser(1).size() >= 1
                        && DataNotifikasi.belumBaca(1) >= 0;
                }
            });

            System.out.println();
            System.out.println("SEMUA TES LOLOS - basis data dan seluruh kueri entity siap.");
            System.exit(0);
        } catch (Exception e) {
            System.out.println();
            System.out.println("TES BERHENTI: " + e.getMessage());
            System.out.println("Periksa: (1) MySQL XAMPP menyala, (2) sql/00-schema.sql + sql/01-seed.sql sudah diimpor,"
                + " (3) berkas db.properties sesuai.");
            System.exit(1);
        }
    }

    private interface Pemeriksa {
        boolean periksa() throws Exception;
    }

    private static void uji(String nama, Pemeriksa p) throws Exception {
        boolean lolos = false;
        try {
            lolos = p.periksa();
        } catch (Exception e) {
            System.out.println("[GALAT] " + nama + " -> " + e.getMessage());
            throw e;
        }
        if (!lolos) throw new RuntimeException("pemeriksaan gagal: " + nama);
        System.out.println("[OK] " + nama);
    }
}
