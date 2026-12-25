package tellink;

import java.sql.SQLException;
import java.util.List;

import tellink.control.AuthController;
import tellink.control.DashboardController;
import tellink.control.EventController;
import tellink.control.EventKelolaController;
import tellink.control.PendaftaranController;
import tellink.control.SurveyController;
import tellink.control.VerifikasiController;
import tellink.entity.DataEvent;
import tellink.entity.DataKehadiran;
import tellink.entity.DataPendaftaran;
import tellink.model.EventDetail;
import tellink.model.Pendaftar;
import tellink.sesi.Sesi;
import tellink.util.Database;
import tellink.util.GalatBisnis;

import static tellink.util.Database.p;

/**
 * TesPerbaikan — regresi perbaikan hasil audit DPPL/SRS.
 * Seluruh data tes dibersihkan otomatis agar aman dijalankan berulang.
 */
public final class TesPerbaikan {

    private static int lulus;
    private static int total;

    private TesPerbaikan() { }

    public static void main(String[] args) {
        System.out.println("=====================================================");
        System.out.println(" Tes Regresi Perbaikan (survey, event, OTP, verifikasi)");
        System.out.println("=====================================================");
        try {
            tellink.util.MigrasiBasisData.terapkan();
            bersihkanSisa();
            loginDanOtp();
            filterEvent();
            otorisasiEvent();
            surveyMinat();
            profilDanMedsos();
            pendaftaranDanVerifikasi();
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("TES BERHENTI: " + e.getMessage());
            System.exit(1);
        }
        System.out.println();
        System.out.println("HASIL: " + lulus + "/" + total + " pemeriksaan lulus.");
        if (lulus != total) System.exit(1);
        System.exit(0);
    }

    private static void loginDanOtp() throws Exception {
        Sesi sesi = new Sesi();
        String kode = AuthController.tahapKredensial(sesi,
                "2310512001", "rahasia_budi");
        AuthController.tahapVerifikasi(sesi, "2310512001", kode);
        cek("login menggunakan NIM + OTP", sesi.sudahMasuk()
                && "Budi Santoso".equals(sesi.user().nama));

        Sesi kedaluwarsa = new Sesi();
        kedaluwarsa.setTantanganOtp(new Sesi.Tantangan(
                "budi@student.ac.id", "budi@student.ac.id", "123456",
                System.currentTimeMillis() - 1000));
        cekGalat("OTP kedaluwarsa ditolak", "kedaluwarsa", new Runnable() {
            @Override public void run() {
                try { AuthController.tahapVerifikasi(kedaluwarsa, "123456"); }
                catch (Exception e) { lempar(e); }
            }
        });

        Sesi percobaan = new Sesi();
        percobaan.setTantanganOtp(new Sesi.Tantangan(
                "budi@student.ac.id", "budi@student.ac.id", "654321",
                System.currentTimeMillis() + 60000));
        for (int i = 0; i < 4; i++) {
            try { AuthController.tahapVerifikasi(percobaan, "000000"); }
            catch (GalatBisnis diabaikan) { }
        }
        cekGalat("percobaan OTP ke-5 dikunci", "Terlalu banyak", new Runnable() {
            @Override public void run() {
                try { AuthController.tahapVerifikasi(percobaan, "000000"); }
                catch (Exception e) { lempar(e); }
            }
        });
        cek("challenge OTP dibuang setelah percobaan habis",
                percobaan.tantanganOtp() == null);

        Sesi ulang = new Sesi();
        String kodeUlang = AuthController.tahapKredensial(ulang,
                "budi@student.ac.id", "rahasia_budi");
        AuthController.tahapVerifikasi(ulang, kodeUlang);
        cekGalat("OTP yang sudah dipakai ditolak", "tidak ditemukan", new Runnable() {
            @Override public void run() {
                try { AuthController.tahapVerifikasi(ulang, kodeUlang); }
                catch (Exception e) { lempar(e); }
            }
        });
    }

    private static void filterEvent() throws Exception {
        EventController.HasilDaftarEvent semua =
                EventController.requestDaftarEvent(null);
        cek("filter Semua mengembalikan seluruh event",
                semua.daftarEvent.size() >= 4);

        EventController.HasilDaftarEvent basket =
                EventController.requestDaftarEvent(Integer.valueOf(1));
        boolean hanyaBasket = !basket.daftarEvent.isEmpty();
        for (EventDetail e : basket.daftarEvent) {
            if (e.ukmId != 1) hanyaBasket = false;
        }
        cek("filter penyelenggara memakai ID UKM (Basket)", hanyaBasket);
    }

    private static void otorisasiEvent() throws Exception {
        Sesi andi = login("andi@student.ac.id", "rahasia_andi");
        String namaLama = DataEvent.detail(2).namaEvent;
        cekGalat("pengurus UKM lain tidak dapat mengedit event", "tidak ditemukan",
                new Runnable() {
            @Override public void run() {
                try {
                    EventKelolaController.simpanEvent(andi, Integer.valueOf(2),
                            "Event Palsu", "2027-01-01", "Lokasi Palsu", 10);
                } catch (Exception e) { lempar(e); }
            }
        });
        cek("event UKM lain tidak berubah",
                namaLama.equals(DataEvent.detail(2).namaEvent));

        cekGalat("kehadiran lintas UKM ditolak", "tidak ditemukan", new Runnable() {
            @Override public void run() {
                try {
                    EventKelolaController.konfirmasiKehadiran(andi,
                            2, new int[] {1});
                } catch (Exception e) { lempar(e); }
            }
        });
        cekGalat("peserta arbitrer ditolak", "bukan anggota", new Runnable() {
            @Override public void run() {
                try {
                    EventKelolaController.konfirmasiKehadiran(andi,
                            1, new int[] {2});
                } catch (Exception e) { lempar(e); }
            }
        });

        // Skenario "belum selesai" hanya berlaku bila tanggal event masih
        // di masa depan. Event 1 (UKM Basket) dipakai:	andi adalah pengurus
        // Basket dan user 1 sudah berstatus Diterima pada UKM tersebut.
        // Tanggal event digeser sementara lalu dikembalikan seperti semula.
        String tanggalAsliEvent1 = DataEvent.detail(1).tanggal;
        String tanggalDepan = java.time.LocalDate.now().plusDays(30).toString();
        Database.eksekusi("UPDATE `event` SET tanggal = :tanggal WHERE event_id = 1",
                Database.p("tanggal", tanggalDepan));
        try {
            cekGalat("event belum selesai tidak dapat dikonfirmasi", "belum selesai",
                    new Runnable() {
                @Override public void run() {
                    try {
                        EventKelolaController.konfirmasiKehadiran(andi,
                                1, new int[] {1});
                    } catch (Exception e) { lempar(e); }
                }
            });
        } finally {
            Database.eksekusi("UPDATE `event` SET tanggal = :tanggal WHERE event_id = 1",
                    Database.p("tanggal", tanggalAsliEvent1));
        }

        // Kehadiran valid pada event lampau milik UKM aktif.
        String pesan = EventKelolaController.konfirmasiKehadiran(andi,
                1, new int[] {1});
        cek("kehadiran valid pada event selesai tercatat", pesan.contains("dikonfirmasi"));
        Database.eksekusi("DELETE FROM kehadiran WHERE user_id = 1 AND event_id = 1", p());
    }

    private static void surveyMinat() throws Exception {
        Sesi budi = login("budi@student.ac.id", "rahasia_budi");
        int[] lama = {1, 3};
        SurveyController.simpanJawaban(budi, new int[] {1, 3, 4});
        List<tellink.model.Minat> pilihan =
                tellink.entity.DataMinat.minatUser(budi.user().userId);
        boolean tersimpan = pilihan.size() == 3;
        for (tellink.model.Minat m : pilihan) {
            if (m.minatId != 1 && m.minatId != 3 && m.minatId != 4) tersimpan = false;
        }
        cek("survey menyimpan beberapa ID minat", tersimpan);
        SurveyController.simpanJawaban(budi, lama);

        Sesi dewi = login("dewi@student.ac.id", "rahasia_dewi");
        cekGalat("survey untuk akun tanpa profil mahasiswa ditolak", "mahasiswa",
                new Runnable() {
            @Override public void run() {
                try { SurveyController.simpanJawaban(dewi, new int[] {1}); }
                catch (Exception e) { lempar(e); }
            }
        });
    }

    private static void profilDanMedsos() throws Exception {
        Sesi andi = login("andi@student.ac.id", "rahasia_andi");
        cekGalat("status rekrutmen tidak valid ditolak", "tidak valid", new Runnable() {
            @Override public void run() {
                try {
                    DashboardController.simpanProfil(andi, "Olahraga",
                            "Deskripsi", "0812", "typo");
                } catch (Exception e) { lempar(e); }
            }
        });
        cekGalat("platform media sosial tak dikenal ditolak", "tidak didukung",
                new Runnable() {
            @Override public void run() {
                try {
                    DashboardController.simpanMedsos(andi, "MySpace",
                            "ukm", "https://myspace.com/ukm");
                } catch (Exception e) { lempar(e); }
            }
        });
    }

    private static void pendaftaranDanVerifikasi() throws Exception {
        final int id = DataPendaftaran.simpan(2, 2,
                "0812-0000-0002", "Motivasi uji regresi.");
        try {
            Pendaftar p = null;
            for (Pendaftar baris : DataPendaftaran.antrean(2, "Semua", "")) {
                if (baris.pendaftaranId == id) p = baris;
            }
            cek("kontak dan motivasi tersimpan", p != null
                    && "0812-0000-0002".equals(p.kontak)
                    && p.motivasi != null && p.motivasi.contains("regresi"));

            Sesi dewi = login("dewi@student.ac.id", "rahasia_dewi");
            VerifikasiController.verifikasi(dewi, id, true);
            cek("verifikasi pertama berhasil", true);
            cekGalat("verifikasi kedua ditolak", "sudah diproses", new Runnable() {
                @Override public void run() {
                    try { VerifikasiController.verifikasi(dewi, id, true); }
                    catch (Exception e) { lempar(e); }
                }
            });
        } finally {
            bersihkanPendaftaran(id);
        }
    }

    private static Sesi login(String email, String sandi) throws SQLException {
        Sesi s = new Sesi();
        String kode = AuthController.tahapKredensial(s, email, sandi);
        AuthController.tahapVerifikasi(s, email, kode);
        return s;
    }

    private static void bersihkanSisa() throws Exception {
        Database.eksekusi("DELETE FROM kehadiran WHERE user_id = 1 AND event_id = 1", p());
        Database.eksekusi("DELETE FROM pendaftaran WHERE user_id = 2 AND ukm_id = 2", p());
        Database.eksekusi("DELETE FROM notification_outbox WHERE dedupe_key LIKE "
                + "'pendaftaran:%:Diterima:mahasiswa:2'", p());
        Database.eksekusi("DELETE FROM notifikasi WHERE user_id = 2 AND judul = "
                + "'Pendaftaran Diterima' AND pesan LIKE '%UKM Fotografi%'", p());
    }

    private static void bersihkanPendaftaran(int id) throws Exception {
        Database.eksekusi("DELETE FROM notification_outbox WHERE dedupe_key LIKE "
                + "CONCAT('pendaftaran:', :id, ':%')", p("id", id));
        Database.eksekusi("DELETE FROM notifikasi WHERE user_id = 2 AND judul IN "
                + "('Pendaftaran Diterima','Pendaftaran Ditolak') "
                + "AND pesan LIKE '%UKM Fotografi%'", p());
        Database.eksekusi("DELETE FROM pendaftaran WHERE pendaftaran_id = :id",
                p("id", id));
    }

    private static void cek(String nama, boolean ok) {
        total++;
        if (ok) lulus++;
        System.out.printf("  [%s] %s%n", ok ? "OK " : "GAGAL", nama);
    }

    private static void cekGalat(String nama, String potongan, Runnable aksi) {
        total++;
        try {
            aksi.run();
            System.out.printf("  [GAGAL] %s (tidak ada galat)%n", nama);
        } catch (GalatBisnis g) {
            boolean cocok = g.getMessage() != null
                    && g.getMessage().toLowerCase().contains(potongan.toLowerCase());
            if (cocok) lulus++;
            System.out.printf("  [%s] %s -> \"%s\"%n",
                    cocok ? "OK " : "GAGAL", nama, g.getMessage());
        } catch (RuntimeException e) {
            System.out.printf("  [GAGAL] %s -> %s%n", nama, e);
        }
    }

    private static void lempar(Exception e) {
        if (e instanceof RuntimeException) throw (RuntimeException) e;
        throw new RuntimeException(e);
    }
}