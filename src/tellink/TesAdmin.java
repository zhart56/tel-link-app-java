package tellink;

import java.sql.SQLException;
import java.util.List;

import tellink.control.AdminController;
import tellink.control.DashboardController;
import tellink.control.EventKelolaController;
import tellink.control.VerifikasiController;
import tellink.entity.DataPendaftaran;
import tellink.entity.DataUKM;
import tellink.model.MediaSosial;
import tellink.model.Pendaftar;
import tellink.model.UKM;
import tellink.sesi.Sesi;
import tellink.util.Database;
import tellink.util.GalatBisnis;

/**
 * TesAdmin — akun Admin Aplikasi (pemeliharaan): login, hak akses
 * lintas UKM, penolakan non-admin, migrasi, dan reset demo (terakhir).
 *
 * Jalankan: java -cp "out;lib/mysql-connector-j-8.0.33.jar;lib/zxing-core.jar" tellink.TesAdmin
 */
public final class TesAdmin {

    private static int lulus = 0;
    private static int total = 0;

    private TesAdmin() { }

    private static void cek(String nama, boolean ok) {
        total++;
        if (ok) {
            lulus++;
            System.out.println("  [OK] " + nama);
        } else {
            System.out.println("  [GAGAL] " + nama);
        }
    }

    private interface Aksi {
        void jalankan() throws Exception;
    }

    private static void cekDitolak(String nama, Aksi aksi) {
        try {
            aksi.jalankan();
            cek(nama, false);
        } catch (GalatBisnis e) {
            cek(nama + " -> \"" + e.getMessage() + "\"", true);
        } catch (Exception e) {
            cek(nama + " (exception lain: " + e + ")", false);
        }
    }

    private static Sesi login(String email, String sandi) throws SQLException {
        Sesi sesi = new Sesi();
        String kode = tellink.control.AuthController.tahapKredensial(
                sesi, email, sandi);
        tellink.control.AuthController.tahapVerifikasi(sesi, email, kode);
        return sesi;
    }

    public static void main(String[] args) throws Exception {
        tellink.util.MigrasiBasisData.terapkan();

        // ---- 1-2: login admin & identitas sesi ----
        Sesi admin = login("admin@telkom.ac.id", "rahasia_admin");
        cek("Admin: login berhasil", admin.sudahMasuk());
        cek("Admin: isAdmin true", admin.isAdmin());
        cek("Admin: bukan profil mahasiswa", admin.mahasiswa() == null);

        // ---- 3-6: hak akses lintas UKM ----
        cek("Admin: bolehPengurus", admin.bolehPengurus());
        cek("Admin: bolehUbahProfil (tanpa baris pengurus)", admin.bolehUbahProfil());
        cek("Admin: bolehVerifikasiPendaftaran", admin.bolehVerifikasiPendaftaran());
        cek("Admin: bolehKelolaEvent + bolehUbahMedsos",
                admin.bolehKelolaEvent() && admin.bolehUbahMedsos());
        cek("Admin: pengurus sintetis = semua UKM",
                admin.pengurus().size() == DataUKM.semuaUKM().size()
                        && admin.pengurus().size() >= 10);

        // ---- 7: ringkasan status ----
        AdminController.HasilAdmin ringkas = AdminController.ringkasan(admin);
        cek("Admin: ringkasan pengguna>=15 & ukm=10",
                ringkas.pengguna >= 15 && ringkas.ukm == 10);
        cek("Admin: ringkasan versi server ada", ringkas.versiServer != null
                && !ringkas.versiServer.isEmpty());

        // ---- 8: non-admin ditolak di semua aksi panel ----
        final Sesi budi = login("budi@student.ac.id", "rahasia_budi");
        cekDitolak("Non-admin: ringkasan ditolak",
                () -> AdminController.ringkasan(budi));
        cekDitolak("Non-admin: jalankanMigrasi ditolak",
                () -> AdminController.jalankanMigrasi(budi));
        cekDitolak("Non-admin: resetDemo ditolak",
                () -> AdminController.resetDemo(budi));

        // ---- 9: admin ubah profil lintas UKM (nilai sama, tanpa jejak) ----
        boolean profilOk = false;
        try {
            UKM sebelum = DataUKM.detailUKM(1);
            DashboardController.simpanProfil(admin, sebelum.bidangKegiatan,
                    sebelum.deskripsi, sebelum.kontakPengurus,
                    sebelum.statusRekrutmen());
            UKM sesudah = DataUKM.detailUKM(1);
            profilOk = sebelum.bidangKegiatan.equals(sesudah.bidangKegiatan)
                    && sebelum.deskripsi.equals(sesudah.deskripsi)
                    && sebelum.kontakPengurus.equals(sesudah.kontakPengurus);
        } catch (Exception e) {
            System.out.println("    galat profil: " + e);
        }
        cek("Admin: simpanProfil UKM 1 (lintas UKM) sukses", profilOk);

        // ---- 10: medsos lintas UKM + hapus (bersih) ----
        boolean medsosOk = false;
        Integer medsosId = null;
        try {
            admin.setUkmAktif(1);
            DashboardController.simpanMedsos(admin, "TikTok", "@ujiadmin",
                    "https://www.tiktok.com/@ujiadmin");
            for (MediaSosial m : DashboardController.daftarMedsos(admin)) {
                if ("TikTok".equals(m.platform)) medsosId = Integer.valueOf(m.mediaSosialId);
            }
            medsosOk = medsosId != null;
            if (medsosId != null) {
                DashboardController.hapusMedsos(admin, medsosId.intValue());
                medsosOk = DashboardController.daftarMedsos(admin).stream()
                        .noneMatch(m -> "TikTok".equals(m.platform));
            }
        } catch (Exception e) {
            System.out.println("    galat medsos: " + e);
        }
        cek("Admin: tambah+hapos medsos UKM 1 bersih", medsosOk);

        // ---- 11: verifikasi pendaftaran lintas UKM ----
        boolean verifOk = false;
        int idVerif = DataPendaftaran.simpan(7, 2, "0812-0000-7777",
                "Uji verifikasi Admin Aplikasi.");
        try {
            admin.setUkmAktif(2);
            VerifikasiController.verifikasi(admin, idVerif, true);
            verifOk = DataPendaftaran.antrean(2, "Diterima", "").stream()
                    .anyMatch(p -> p.userId == 7);
        } catch (Exception e) {
            System.out.println("    galat verifikasi: " + e);
        } finally {
            bersihkanPendaftaran(idVerif, 7);
        }
        cek("Admin: verifikasi pendaftaran UKM 2 (lintas UKM) sukses", verifOk);

        // ---- 12: kelola event lintas UKM + hapus (bersih) ----
        boolean eventOk = false;
        try {
            admin.setUkmAktif(2);
            EventKelolaController.simpanEvent(admin, null,
                    "Event Uji Admin Aplikasi", "2027-01-15", "Lab Uji", 10);
            Integer idEvent = null;
            for (tellink.model.Event ev : EventKelolaController.bukaKelola(admin).daftar) {
                if ("Event Uji Admin Aplikasi".equals(ev.namaEvent)) {
                    idEvent = Integer.valueOf(ev.eventId);
                }
            }
            eventOk = idEvent != null;
            if (idEvent != null) {
                EventKelolaController.hapusEvent(admin, idEvent.intValue());
                final int cari = idEvent.intValue();
                eventOk = EventKelolaController.bukaKelola(admin).daftar.stream()
                        .noneMatch(ev -> ev.eventId == cari);
            }
            Database.eksekusi("DELETE FROM notifikasi WHERE judul = 'Event Baru' "
                    + "AND pesan LIKE '%Event Uji Admin Aplikasi%'", Database.p());
        } catch (Exception e) {
            System.out.println("    galat event: " + e);
        }
        cek("Admin: simpan+hapus event UKM 2 bersih", eventOk);

        // ---- 13: migrasi admin ----
        boolean migrasiOk = false;
        try {
            AdminController.jalankanMigrasi(admin);
            migrasiOk = true;
        } catch (Exception e) {
            System.out.println("    galat migrasi: " + e);
        }
        cek("Admin: jalankanMigrasi sukses", migrasiOk);

        // ---- 14 (terakhir): reset demo -> DB segar persis seed ----
        boolean resetOk = false;
        try {
            AdminController.resetDemo(admin);
            AdminController.HasilAdmin segar = AdminController.ringkasan(admin);
            resetOk = segar.pengguna == 15 && segar.ukm == 10;
        } catch (Exception e) {
            System.out.println("    galat reset: " + e);
        }
        cek("Admin: resetDemo mengembalikan DB segar (15 pengguna, 10 UKM)", resetOk);

        System.out.println("HASIL: " + lulus + "/" + total
                + " pemeriksaan admin lulus.");
        System.exit(lulus == total ? 0 : 1);
    }

    /** Hapus pendaftaran uji + notifikasi/outbox darinya. */
    private static void bersihkanPendaftaran(int id, int userId) throws Exception {
        Database.eksekusi(
                "DELETE FROM notification_outbox WHERE dedupe_key LIKE "
                        + "CONCAT('pendaftaran:', :id, ':%')",
                Database.p("id", Integer.valueOf(id)));
        Database.eksekusi(
                "DELETE FROM notifikasi WHERE user_id = :u "
                        + "AND pesan LIKE '%UKM Fotografi%'",
                Database.p("u", Integer.valueOf(userId)));
        Database.eksekusi(
                "DELETE FROM pendaftaran WHERE pendaftaran_id = :id",
                Database.p("id", Integer.valueOf(id)));
    }
}
