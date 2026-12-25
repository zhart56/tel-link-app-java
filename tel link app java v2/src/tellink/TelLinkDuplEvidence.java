package tellink;

import java.util.List;

import tellink.control.AuthController;
import tellink.control.DashboardController;
import tellink.control.NotifikasiController;
import tellink.control.SertifikatController;
import tellink.entity.DataUKM;
import tellink.model.MediaSosial;
import tellink.model.Sertifikat;
import tellink.model.UKM;
import tellink.model.User;
import tellink.sesi.Sesi;
import tellink.util.GalatBisnis;

/**
 * Bukti tambahan untuk DUPL Tel-Link.
 * Class ini berada di folder output bukti DUPL; ikut dikompilasi bersama repo aplikasi.
 */
public final class TelLinkDuplEvidence {

    private static int lulus;
    private static int total;

    private TelLinkDuplEvidence() { }

    public static void main(String[] args) throws Exception {
        System.out.println("=====================================================");
        System.out.println(" Bukti Tambahan DUPL Tel-Link");
        System.out.println("=====================================================");
        try {
            katalogDanPencarian();
            profilDanMediaSosial();
            otorisasiStatistik();
            sertifikatDanNotifikasi();
            logoutAman();
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("TES BERHENTI: " + e.getMessage());
            System.exit(1);
        }
        System.out.println();
        System.out.println("HASIL: " + lulus + "/" + total + " pemeriksaan lulus.");
        if (lulus != total) System.exit(1);
    }

    private static void katalogDanPencarian() throws Exception {
        List<UKM> semua = DataUKM.semuaUKM();
        cek("katalog menampilkan seluruh UKM", !semua.isEmpty());
        cek("detail UKM #1 tersedia", DataUKM.detailUKM(1) != null);
        cek("pencarian Robot menemukan hasil",
                !DataUKM.cariUKM("Robot", "Semua").isEmpty());
        cek("pencarian tanpa hasil mengembalikan daftar kosong",
                DataUKM.cariUKM("TIDAKADAUKM-123", "Semua").isEmpty());
    }

    private static void profilDanMediaSosial() throws Exception {
        Sesi andi = login("andi@student.ac.id", "rahasia_andi");
        UKM ukm = DataUKM.detailUKM(andi.ukmAktif());
        String status = "Aktif".equals(ukm.status) ? "Buka" : "Tutup";
        DashboardController.simpanProfil(andi, ukm.bidangKegiatan,
                ukm.deskripsi, ukm.kontakPengurus, status);
        cek("profil UKM valid dapat disimpan", true);

        List<MediaSosial> media = DataUKM.mediaSosial(andi.ukmAktif());
        cek("data media sosial tersedia untuk uji idempoten", !media.isEmpty());
        if (!media.isEmpty()) {
            MediaSosial m = media.get(0);
            DashboardController.simpanMedsos(andi, m.platform, m.username, m.url);
            cek("media sosial valid dapat disimpan", true);
        }
    }

    private static void otorisasiStatistik() throws Exception {
        Sesi tanpaPengurusan = new Sesi();
        tanpaPengurusan.masuk(new User(999, "tanpa-pengurusan@example.test",
                "", "Pengguna Tanpa Kepengurusan", "mahasiswa"));
        try {
            DashboardController.statistikUKM(tanpaPengurusan);
            cek("pengguna tanpa kepengurusan ditolak dari statistik", false);
        } catch (GalatBisnis e) {
            cek("pengguna tanpa kepengurusan ditolak dari statistik",
                    e.getMessage().contains("Pengurus"));
        }
    }

    private static void sertifikatDanNotifikasi() throws Exception {
        Sesi budi = login("budi@student.ac.id", "rahasia_budi");
        List<Sertifikat> sertifikat = SertifikatController.daftarSertifikat(budi).daftar;
        cek("daftar sertifikat pengguna dapat dimuat", !sertifikat.isEmpty());
        if (!sertifikat.isEmpty()) {
            cek("detail sertifikat milik pengguna dapat dimuat",
                    SertifikatController.getDetailSertifikat(budi,
                            sertifikat.get(0).sertifikatId) != null);
        }
        cek("sertifikat di luar kepemilikan tidak dikembalikan",
                SertifikatController.getDetailSertifikat(budi, 999999) == null);
        cek("pusat notifikasi dapat dimuat",
                NotifikasiController.daftarNotifikasi(budi) != null);
    }

    private static void logoutAman() throws Exception {
        Sesi budi = login("budi@student.ac.id", "rahasia_budi");
        budi.kosongkan();
        cek("logout mengosongkan sesi", !budi.sudahMasuk() && budi.user() == null);
        budi.kosongkan();
        cek("logout kedua tetap aman", !budi.sudahMasuk());
    }

    private static Sesi login(String identitas, String sandi) throws Exception {
        Sesi sesi = new Sesi();
        String kode = AuthController.tahapKredensial(sesi, identitas, sandi);
        AuthController.tahapVerifikasi(sesi, identitas, kode);
        return sesi;
    }

    private static void cek(String nama, boolean benar) {
        total++;
        if (benar) {
            lulus++;
            System.out.println("[OK ] " + nama);
        } else {
            System.out.println("[GAGAL] " + nama);
        }
    }
}

