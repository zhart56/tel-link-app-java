package tellink;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import tellink.control.AuthController;
import tellink.control.DashboardController;
import tellink.control.EventKelolaController;
import tellink.control.SurveyController;
import tellink.control.VerifikasiController;
import tellink.entity.DataMinat;
import tellink.entity.DataNotifikasi;
import tellink.entity.DataPendaftaran;
import tellink.entity.DataUKM;
import tellink.model.JawabanSurvey;
import tellink.model.Pendaftaran;
import tellink.model.Rekomendasi;
import tellink.model.UKM;
import tellink.sesi.Sesi;
import tellink.util.Database;
import tellink.util.GalatBisnis;

import static tellink.util.Database.p;

/**
 * TesOtorisasi — eksekusi otomatis kasus UAT revisi 1.1 (No. 24-33, 67-71,
 * 79) yang berfokus pada model 3 aktor:
 *
 * <ul>
 *   <li>Mahasiswa (termasuk anggota UKM / admin_level Anggota);</li>
 *   <li>Pengurus UKM (verifikasi + kelola event, tanpa edit profil);</li>
 *   <li>Ketua UKM (admin utama, seluruh hak).</li>
 * </ul>
 *
 * <p>Kasus otorisasi menguji sesi dan controller langsung terhadap basis data
 * {@code tel_link}; kasus notifikasi/wizard/rekomendasi menguji aturan bisnis
 * yang dipakai layar P005/P008/P013/P014/P016/P017. Seluruh data uji
 * dibersihkan agar aman dijalankan berulang. Membutuhkan seed lengkap
 * (02-seed-lengkap.sql) karena memakai akun 7-14.</p>
 *
 * <p>Jalankan: java -cp "out;lib/mysql-connector-j-8.0.33.jar" tellink.TesOtorisasi</p>
 */
public final class TesOtorisasi {

    private static int lulus;
    private static int total;

    private TesOtorisasi() { }

    public static void main(String[] args) {
        System.out.println("=====================================================");
        System.out.println(" Tes Otorisasi & Kasus UAT Revisi 1.1 (No. 24-33, 67-71, 79)");
        System.out.println("=====================================================");
        try {
            tellink.util.MigrasiBasisData.terapkan();
            matriksOtorisasi();
            notifikasiDanBadge();
            wizardSurvey();
            rekomendasiKeDetail();
            registrasiAkun();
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

    // ---------------------------------------------------------- matriks hak
    private static void matriksOtorisasi() throws Exception {
        // ---- Ketua UKM (No. 71): seluruh hak, termasuk edit profil ----
        Sesi ketua = login("andi@student.ac.id", "rahasia_andi");
        sesiKeUkm(ketua, 1);
        cek("No.71 Ketua: boleh membuka area pengurus", ketua.bolehPengurus());
        cek("No.71 Ketua: boleh mengubah profil", ketua.bolehUbahProfil());
        cek("No.71 Ketua: boleh verifikasi pendaftaran",
                ketua.bolehVerifikasiPendaftaran());
        cek("No.71 Ketua: boleh kelola event", ketua.bolehKelolaEvent());

        UKM basket = DataUKM.detailUKM(1);
        // Simpan ulang profil dengan nilai yang sama; status rekrutmen
        // dipetakan dari kolom DB (Aktif=Buka) agar tidak berubah.
        DashboardController.simpanProfil(ketua, basket.bidangKegiatan,
                basket.deskripsi, basket.kontakPengurus,
                "Aktif".equals(basket.status) ? "Buka" : "Tutup");
        cek("No.71 Ketua: menyimpan profil UKM berhasil", true);
        cek("No.71 Ketua: status rekrutmen UKM tidak berubah",
                "Aktif".equals(DataUKM.detailUKM(1).status));

        // ---- Pengurus UKM (No. 70): verifikasi & event, tanpa edit profil ----
        Sesi pengurus = login("rizky@student.ac.id", "rahasia_rizky");
        sesiKeUkm(pengurus, 1);
        cek("No.70 Pengurus: boleh membuka area pengurus", pengurus.bolehPengurus());
        cek("No.70 Pengurus: boleh verifikasi pendaftaran",
                pengurus.bolehVerifikasiPendaftaran());
        cek("No.70 Pengurus: boleh kelola event", pengurus.bolehKelolaEvent());
        cek("No.70 Pengurus: tidak boleh mengubah profil",
                !pengurus.bolehUbahProfil());
        cekGalat("No.70 Pengurus: simpan profil ditolak controller", "Hanya Ketua",
                new Runnable() {
                    @Override public void run() {
                        try {
                            UKM u = DataUKM.detailUKM(1);
                            DashboardController.simpanProfil(pengurus,
                                    u.bidangKegiatan, u.deskripsi,
                                    u.kontakPengurus, "Buka");
                        } catch (Exception e) { lempar(e); }
                    }
                });
        // Media sosial dikelola Ketua DAN Pengurus (FR-07, 11-12-2026).
        // Pakai platform TikTok yang belum dimiliki UKM 1 agar baris seed
        // Instagram tidak tersentuh (simpanMediaSosial bersifat upsert).
        DashboardController.simpanMedsos(pengurus, "TikTok",
                "ukmbasket_tes", "https://www.tiktok.com/@ukmbasket");
        boolean medsosTersimpan = Database.angka(
                "SELECT COUNT(*) FROM media_sosial WHERE ukm_id = 1 "
                        + "AND username = 'ukmbasket_tes'", p()) == 1;
        cek("No.70 Pengurus: menyimpan media sosial UKM berhasil",
                medsosTersimpan);
        Database.eksekusi(
                "DELETE FROM media_sosial WHERE ukm_id = 1 "
                        + "AND platform = 'TikTok' "
                        + "AND username = 'ukmbasket_tes'", p());

        // ---- Anggota / mahasiswa anggota UKM (No. 68-69) ----
        Sesi anggota = anggotaMusikJazz();
        cek("No.68 Anggota: dapat membuka area pengurus", anggota.bolehPengurus());
        cek("No.68 Anggota: tidak dapat verifikasi pendaftaran",
                !anggota.bolehVerifikasiPendaftaran());
        cek("No.69 Anggota: tidak dapat kelola event",
                !anggota.bolehKelolaEvent());
        cek("No.68 Anggota: tidak dapat mengubah profil",
                !anggota.bolehUbahProfil());
        cekGalat("No.68 Anggota: verifikasi ditolak controller",
                "Hanya Ketua atau Pengurus", new Runnable() {
                    @Override public void run() {
                        try {
                            VerifikasiController.verifikasi(anggota, 1, true);
                        } catch (Exception e) { lempar(e); }
                    }
                });
        cekGalat("No.69 Anggota: membuat event ditolak controller",
                "Hanya Ketua atau Pengurus", new Runnable() {
                    @Override public void run() {
                        try {
                            EventKelolaController.simpanEvent(anggota, null,
                                    "Event Anggota", "2027-06-01", "Lab", 10);
                        } catch (Exception e) { lempar(e); }
                    }
                });
        cekGalat("No.69 Anggota: menghapus event ditolak controller",
                "Hanya Ketua atau Pengurus", new Runnable() {
                    @Override public void run() {
                        try {
                            EventKelolaController.hapusEvent(anggota, 1);
                        } catch (Exception e) { lempar(e); }
                    }
                });
        cekGalat("No.69 Anggota: mengubah media sosial ditolak controller",
                "Hanya Ketua atau Pengurus", new Runnable() {
                    @Override public void run() {
                        try {
                            DashboardController.simpanMedsos(anggota,
                                    "Instagram", "musikjazz",
                                    "https://instagram.com/musikjazz");
                        } catch (Exception e) { lempar(e); }
                    }
                });

        // ---- alasan penolakan wajib (No. 67, REQ-27) ----
        java.util.Set<Integer> notifBudiAwal = idNotifikasi(1);
        final int id = DataPendaftaran.simpan(1, 2,
                "0812-7777-0001", "Motivasi uji otorisasi.");
        try {
            Sesi ketuaFoto = login("dewi@student.ac.id", "rahasia_dewi");
            cekGalat("No.67 penolakan tanpa alasan ditolak", "minimal 10",
                    new Runnable() {
                        @Override public void run() {
                            try { VerifikasiController.verifikasi(ketuaFoto,
                                    id, false, "  "); }
                            catch (Exception e) { lempar(e); }
                        }
                    });
            cekGalat("No.67 penolakan alasan < 10 karakter ditolak", "minimal 10",
                    new Runnable() {
                        @Override public void run() {
                            try { VerifikasiController.verifikasi(ketuaFoto,
                                    id, false, "kurang"); }
                            catch (Exception e) { lempar(e); }
                        }
                    });
            VerifikasiController.verifikasi(ketuaFoto, id, false,
                    "Kurang sesuai bidang kegiatan UKM Fotografi.");
            boolean statusDitolak = false;
            for (Pendaftaran b : DataPendaftaran.statusSaya(1)) {
                if (b.ukmId == 2 && "Ditolak".equals(b.status)) statusDitolak = true;
            }
            cek("No.67 penolakan beralasan tersimpan berstatus Ditolak",
                    statusDitolak);
        } finally {
            bersihkanPendaftaran(id, 1);
            hapusNotifikasiBaru(1, notifBudiAwal);
        }
    }

    // ------------------------------------------------- notifikasi & badge
    private static void notifikasiDanBadge() throws Exception {
        // No. 24/25 (REQ-18/19): inbox P008 + tandai dibaca + badge lonceng.
        Sesi mahasiswa = login("budi@student.ac.id", "rahasia_budi");
        int user = mahasiswa.user().userId;
        Set<Integer> awal = idNotifikasi(user);
        Database.eksekusi(
                "INSERT INTO notifikasi (user_id, judul, pesan, kategori, isRead) "
                        + "VALUES (:u, 'Uji Otorisasi', 'Pesan uji kasus No. 24', "
                        + "'Pendaftaran', 0)", p("u", user));
        int idNotif = Database.angka(
                "SELECT notifikasi_id FROM notifikasi WHERE user_id = :u "
                        + "AND judul = 'Uji Otorisasi' ORDER BY notifikasi_id "
                        + "DESC LIMIT 1", p("u", user));
        int sebelum = DataNotifikasi.belumBaca(user);
        DataNotifikasi.tandaiBaca(user, idNotif);
        cek("No.24 Tandai Dibaca mengubah satu item menjadi terbaca",
                DataNotifikasi.belumBaca(user) == sebelum - 1);
        DataNotifikasi.tandaiSemuaBaca(user);
        cek("No.25 badge lonceng menjadi 0 setelah semua ditandai terbaca",
                DataNotifikasi.belumBaca(user) == 0);

        // No. 26/27 (REQ-20/21): tepat satu notifikasi diterima/ditolak + alasan.
        final int id = DataPendaftaran.simpan(2, 1,
                "0812-7777-0002", "Motivasi uji notifikasi otorisasi.");
        try {
            Sesi ketua = login("andi@student.ac.id", "rahasia_andi");
            sesiKeUkm(ketua, 1);
            VerifikasiController.verifikasi(ketua, id, true);
            int jumlahDiterima = Database.angka(
                    "SELECT COUNT(*) FROM notifikasi WHERE user_id = 2 "
                            + "AND judul = 'Pendaftaran Diterima'", p());
            cek("No.26 pendaftaran diterima menghasilkan tepat satu notifikasi",
                    jumlahDiterima == 1);
            Database.eksekusi(
                    "DELETE FROM notification_outbox WHERE dedupe_key LIKE "
                            + "CONCAT('pendaftaran:', :id, ':%')", p("id", id));
            Database.eksekusi(
                    "UPDATE pendaftaran SET status = 'Menunggu Verifikasi', "
                            + "alasan_penolakan = NULL, riwayat_status = NULL "
                            + "WHERE pendaftaran_id = :id", p("id", id));
            VerifikasiController.verifikasi(ketua, id, false,
                    "Kapasitas UKM Basket penuh untuk periode ini.");
            int jumlahDitolak = Database.angka(
                    "SELECT COUNT(*) FROM notifikasi WHERE user_id = 2 "
                            + "AND judul = 'Pendaftaran Ditolak' AND pesan LIKE "
                            + "'%Kapasitas UKM Basket penuh%'", p());
            Pendaftaran p2 = cariStatus(2, 1);
            cek("No.27 notifikasi penolakan memuat alasan yang sama",
                    jumlahDitolak == 1 && p2 != null
                            && "Ditolak".equals(p2.status)
                            && p2.alasanPenolakan != null
                            && p2.alasanPenolakan.contains("Kapasitas"));
            // No. 28/29 (REQ-22/23): P005 memakai sumber data yang sama
            // dengan P016 — status dan alasan dibaca dari pendaftaran yang sama.
            cek("No.29 P005 menampilkan status Ditolak sesuai keputusan",
                    p2 != null && "Ditolak".equals(p2.status));
            cek("No.28 alasan di P005 sama dengan alasan di P016",
                    p2 != null && p2.alasanPenolakan != null
                            && p2.alasanPenolakan.contains("Kapasitas"));
        } finally {
            bersihkanPendaftaran(id, 2);
            hapusNotifikasiBaru(user, awal);
        }
    }

    // ------------------------------------------------------- wizard survey
    private static void wizardSurvey() throws Exception {
        // No. 30-33 (REQ-24..27): wizard 3 bagian P013 + prefill + validasi.
        Sesi mahasiswa = login("budi@student.ac.id", "rahasia_budi");
        SurveyController.HasilIsian isian = SurveyController.isian(mahasiswa);
        cek("No.30 Bagian 1-2: daftar minat tersedia untuk wizard P013",
                !isian.daftarMinat.isEmpty());
        cekGalat("No.31 Bagian 2: tanpa pilihan minat tidak dapat lanjut",
                "minimal satu minat", new Runnable() {
                    @Override public void run() {
                        try { SurveyController.simpanJawaban(mahasiswa, new int[0]); }
                        catch (Exception e) { lempar(e); }
                    }
                });
        JawabanSurvey lanjutan = new JawabanSurvey(
                Integer.valueOf(3), "Menambah wawasan", "Kompetisi",
                "3-5 jam", "Setiap malam", "Ya");
        SurveyController.simpanJawaban(mahasiswa, new int[] {1, 2}, lanjutan);
        JawabanSurvey kembali = SurveyController.jawabanLanjutan(mahasiswa);
        cek("No.32 Bagian 3: jenis kegiatan, komitmen, waktu latihan, dan "
                        + "kesediaan lomba tersimpan",
                kembali != null && "Kompetisi".equals(kembali.jenisKegiatan)
                        && "3-5 jam".equals(kembali.komitmenWaktu)
                        && "Setiap malam".equals(kembali.waktuLatihan)
                        && "Ya".equals(kembali.kesediaanLomba));
        cek("No.33 progress: jawaban lanjutan prefill tersedia untuk langkah "
                        + "berikutnya",
                SurveyController.jawabanLanjutan(mahasiswa) != null);
        SurveyController.simpanJawaban(mahasiswa, new int[] {1, 3});
    }

    // -------------------------------------------- rekomendasi -> detail UKM
    private static void rekomendasiKeDetail() throws Exception {
        // No. 79 (REQ-8): kartu rekomendasi P014 membuka detail UKM P003.
        Sesi mahasiswa = login("budi@student.ac.id", "rahasia_budi");
        DataMinat.HasilRekomendasi hasil = SurveyController.hasilRekomendasi(mahasiswa);
        cek("No.79 P014 menghasilkan rekomendasi UKM", !hasil.cocok.isEmpty());
        boolean detailTersedia = !hasil.cocok.isEmpty();
        for (Rekomendasi r : hasil.cocok) {
            if (DataUKM.detailUKM(r.ukm.ukmId) == null) detailTersedia = false;
        }
        cek("No.79 setiap kartu rekomendasi memiliki data detail UKM (P003)",
                detailTersedia);
    }

    // ------------------------------------------------- daftar akun (P001)
    private static void registrasiAkun() throws Exception {
        // No. 86 (REQ-32): daftar akun baru pada P001 lalu dapat login.
        final String nim = "9900000001";
        final String email = "calon.mahasiswa@student.ac.id";
        final String rahasia = AuthController.buatRahasiaTotp();
        final String kodeRahasia = AuthController.kodeTotp(rahasia);
        AuthController.daftarAkun("Calon Mahasiswa Uji", nim, email,
                "ujicoba123", "ujicoba123", "Fakultas Informatika", 2024,
                rahasia, kodeRahasia);
        cek("No.86 daftar akun baru tersimpan",
                Database.angka("SELECT COUNT(*) FROM users "
                        + "WHERE email = :e", p("e", email)) == 1);
        Sesi baru = login(email, "ujicoba123");
        cek("No.86 akun baru dapat login sebagai mahasiswa",
                baru.sudahMasuk() && "mahasiswa".equals(baru.user().role)
                        && baru.mahasiswa() != null
                        && nim.equals(baru.mahasiswa().nim));

        // No. 87 (REQ-33): e-mail/NIM duplikat dan sandi pendek ditolak.
        cekGalat("No.87 e-mail duplikat ditolak", "sudah terdaftar",
                new Runnable() {
                    @Override public void run() {
                        try {
                            String r = AuthController.buatRahasiaTotp();
                            AuthController.daftarAkun("Orang Lain", "9900000009",
                                    email, "ujicoba123", "ujicoba123",
                                    "Fakultas Informatika", 2024,
                                    r, AuthController.kodeTotp(r));
                        } catch (Exception e) { lempar(e); }
                    }
                });
        cekGalat("No.87 NIM duplikat ditolak", "NIM sudah terdaftar",
                new Runnable() {
                    @Override public void run() {
                        try {
                            String r = AuthController.buatRahasiaTotp();
                            AuthController.daftarAkun("Orang Lain", nim,
                                    "lain.mahasiswa@student.ac.id",
                                    "ujicoba123", "ujicoba123",
                                    "Fakultas Informatika", 2024,
                                    r, AuthController.kodeTotp(r));
                        } catch (Exception e) { lempar(e); }
                    }
                });
        cekGalat("No.87 kata sandi kurang dari 6 karakter ditolak",
                "minimal 6", new Runnable() {
                    @Override public void run() {
                        try {
                            String r = AuthController.buatRahasiaTotp();
                            AuthController.daftarAkun("Orang Lain", "9900000008",
                                    "pendek.mahasiswa@student.ac.id",
                                    "abc", "abc", "Fakultas Informatika", 2024,
                                    r, AuthController.kodeTotp(r));
                        } catch (Exception e) { lempar(e); }
                    }
                });
        cekGalat("No.87 konfirmasi kata sandi tidak cocok ditolak",
                "tidak cocok", new Runnable() {
                    @Override public void run() {
                        try {
                            String r = AuthController.buatRahasiaTotp();
                            AuthController.daftarAkun("Orang Lain", "9900000007",
                                    "beda.mahasiswa@student.ac.id",
                                    "ujicoba123", "ujicoba456",
                                    "Fakultas Informatika", 2024,
                                    r, AuthController.kodeTotp(r));
                        } catch (Exception e) { lempar(e); }
                    }
                });
        cekGalat("No.87 kode authenticator salah ditolak",
                "Kode authenticator tidak cocok", new Runnable() {
                    @Override public void run() {
                        try {
                            AuthController.daftarAkun("Orang Lain", "9900000006",
                                    "salahkode.mahasiswa@student.ac.id",
                                    "ujicoba123", "ujicoba123",
                                    "Fakultas Informatika", 2024,
                                    AuthController.buatRahasiaTotp(), "000000");
                        } catch (Exception e) { lempar(e); }
                    }
                });

        Database.eksekusi("DELETE FROM mahasiswa WHERE NIM = :nim",
                p("nim", nim));
        Database.eksekusi("DELETE FROM users WHERE email = :e",
                p("e", email));
    }

    // ----------------------------------------------------------- utilitas
    private static Sesi login(String email, String sandi) throws SQLException {
        Sesi s = new Sesi();
        String kode = AuthController.tahapKredensial(s, email, sandi);
        AuthController.tahapVerifikasi(s, email, kode);
        return s;
    }

    /** Pastikan UKM aktif sesuai membership yang diuji. */
    private static void sesiKeUkm(Sesi sesi, int ukmId) {
        sesi.setUkmAktif(ukmId);
        sesi.pastikanUkmAktif();
    }

    /** Sesi akun 13 (tari) pada UKM Musik Jazz dengan admin_level Anggota. */
    private static Sesi anggotaMusikJazz() throws SQLException {
        Sesi s = login("tari@student.ac.id", "rahasia_tari");
        Integer ukmAnggota = Database.angka(
                "SELECT ukm_id FROM pengurus_ukm WHERE user_id = 13 "
                        + "AND admin_level = 'Anggota' LIMIT 1", p());
        if (ukmAnggota == 0) {
            throw new IllegalStateException(
                    "Seed tidak memiliki membership admin_level Anggota; "
                            + "jalankan sql/02-seed-lengkap.sql.");
        }
        sesiKeUkm(s, ukmAnggota);
        return s;
    }

    private static Pendaftaran cariStatus(int userId, int ukmId) throws SQLException {
        for (Pendaftaran b : DataPendaftaran.statusSaya(userId)) {
            if (b.ukmId == ukmId) return b;
        }
        return null;
    }

    private static Set<Integer> idNotifikasi(int userId) throws SQLException {
        List<Integer> ids = Database.daftar(
                "SELECT notifikasi_id FROM notifikasi WHERE user_id = :u",
                p("u", userId), new Database.Pemeta<Integer>() {
                    @Override public Integer dari(java.sql.ResultSet rs)
                            throws SQLException {
                        return rs.getInt(1);
                    }
                });
        return new HashSet<Integer>(ids);
    }

    /** Hapus hanya notifikasi yang baru dibuat selama pengujian. */
    private static void hapusNotifikasiBaru(int userId, Set<Integer> awal)
            throws SQLException {
        for (Integer idn : idNotifikasi(userId)) {
            if (!awal.contains(idn)) {
                Database.eksekusi(
                        "DELETE FROM notifikasi WHERE notifikasi_id = :id",
                        p("id", idn));
            }
        }
    }

    private static void bersihkanPendaftaran(int id, int userId) throws Exception {
        Database.eksekusi(
                "DELETE FROM notification_outbox WHERE dedupe_key LIKE "
                        + "CONCAT('pendaftaran:', :id, ':%')", p("id", id));
        java.util.Map<String, Object> params = p("u", userId);
        params.put("id", id);
        Database.eksekusi(
                "DELETE FROM notifikasi WHERE user_id = :u AND judul IN "
                        + "('Pendaftaran Diterima','Pendaftaran Ditolak') "
                        + "AND pesan LIKE CONCAT('%', :id, '%')", params);
        Database.eksekusi(
                "DELETE FROM pendaftaran WHERE pendaftaran_id = :id", p("id", id));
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
