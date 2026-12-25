package tellink;

import java.util.List;

import tellink.control.AuthController;
import tellink.control.PendaftaranController;
import tellink.control.VerifikasiController;
import tellink.entity.DataNotifikasi;
import tellink.entity.DataPendaftaran;
import tellink.model.Pendaftaran;
import tellink.model.PengurusUKM;
import tellink.sesi.Sesi;
import tellink.util.Database;
import tellink.util.GalatBisnis;

import static tellink.util.Database.p;

/**
 * TesPendaftaran — bukti end-to-end bahwa alur pendaftaran UKM (UC #2,
 * FR-03) beserta verifikasinya (UC #13, FR-13) benar-benar berjalan dan
 * tersambung ke basis data tel_link, TANPA membuka GUI.
 *
 * <p>Skenario utama:</p>
 * <ol>
 *   <li>Mahasiswa membuka formulir, mendaftar, dan melihat status pending.</li>
 *   <li>Pengurus dapat menerima pendaftaran.</li>
 *   <li>Penolakan wajib memiliki alasan minimal 10 karakter.</li>
 *   <li>Anggota dan pengurus UKM lain tidak dapat memverifikasi.</li>
 *   <li>Mahasiswa dapat mendaftar ulang setelah ditolak tanpa menghapus histori.</li>
 * </ol>
 *
 * Jalankan: java -cp "out;lib/mysql-connector-j-8.0.33.jar" tellink.TesPendaftaran
 */
public final class TesPendaftaran {

    private static final String EMAIL_ANGGOTA_UJI =
            "anggota.pendaftaran.tes@student.ac.id";
    private static final String ALASAN_TOLAK =
            "Profil dan pengalaman belum sesuai syarat UKM.";

    private static int lulus = 0;
    private static int total = 0;

    private TesPendaftaran() { }

    public static void main(String[] args) {
        System.out.println("=====================================================");
        System.out.println(" Tes Pendaftaran UKM (UC #2 + verifikasi FR-13)");
        System.out.println(" Basis data: tel_link di 127.0.0.1:3306");
        System.out.println("=====================================================");
        try {
            tellink.util.MigrasiBasisData.terapkan();
            // Bersihkan sisa tes sebelumnya lebih dulu agar tes tetap
            // dapat dijalankan berulang (idempoten).
            bersihkanSisa();
            int idTes = jalankan();
            System.out.println();
            bersihkan(idTes);
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("TES BERHENTI KARENA GALAT: " + e.getMessage());
            System.exit(1);
        }
        System.out.println();
        System.out.println("HASIL: " + lulus + "/" + total
                + " pemeriksaan lulus - pendaftaran UKM terhubung basis data.");
        if (lulus != total) System.exit(1);
        System.exit(0);
    }

    /**
     * Menghapus sisa data tes pada eksekusi sebelumnya (mis. tes yang
     * terhenti di tengah jalan) sehingga tes selalu mulai dari kondisi
     * data contoh yang bersih.
     */
    private static void bersihkanSisa() throws Exception {
        Database.eksekusi("DELETE FROM notifikasi WHERE judul = 'Pendaftar Baru'"
                + " AND pesan LIKE 'Siti Rahma %' AND ("
                + "pesan LIKE '%UKM Fotografi%' OR pesan LIKE '%UKM Basket%')", p());
        Database.eksekusi("DELETE FROM notifikasi WHERE judul = 'Pendaftaran Dicatat'"
                + " AND user_id = 2 AND ("
                + "pesan LIKE '%UKM Basket berhasil dicatat%'"
                + " OR pesan LIKE '%UKM Fotografi berhasil dicatat%')", p());
        Database.eksekusi("DELETE FROM notifikasi WHERE judul = 'Pendaftaran Diterima'"
                + " AND user_id = 2 AND pesan LIKE '%UKM Fotografi diterima%'", p());
        Database.eksekusi("DELETE FROM notifikasi WHERE judul = 'Pendaftaran Ditolak'"
                + " AND user_id = 2 AND pesan LIKE '%UKM Basket%'", p());
        bersihkanOutboxPendaftaranTes();
        Database.eksekusi("DELETE FROM pendaftaran WHERE user_id = 2"
                + " AND ukm_id IN (1, 2)", p());
        Database.eksekusi("DELETE FROM users WHERE email = :email",
                p("email", EMAIL_ANGGOTA_UJI));
    }

    /** @return pendaftaran_id yang dibuat tes (untuk informasi). */
    private static int jalankan() throws Exception {
        // --- 1. Login mahasiswa siti (SSO dua tahap, P001) ---
        Sesi sesiSiti = login("siti@student.ac.id", "rahasia_siti");
        cek("login siti + peran dimuat", sesiSiti.sudahMasuk()
                && "mahasiswa".equals(sesiSiti.user().role));

        // --- 2. Buka formulir UKM Fotografi (ukm_id=2, Aktif, belum terdaftar) ---
        final int ukmFoto = 2;
        final int ukmBasket = 1;
        final int ukmNonaktif = 5; // UKM Tari Saman
        PendaftaranController.bukaFormulir(sesiSiti, ukmFoto);
        cek("buka formulir P004 UKM Fotografi (Aktif)", true);

        // --- 3. Kirim pendaftaran (Query #3) ---
        int pendaftaranId = PendaftaranController.simpanPendaftaran(
                sesiSiti, ukmFoto, "0812-0000-0002",
                "Ingin belajar fotografi dan mengikuti pameran kampus.");
        cek("simpan pendaftaran -> pendaftaran_id=" + pendaftaranId,
                pendaftaranId > 0);

        // --- 4. Status mahasiswa kini "Menunggu Verifikasi" (P005) ---
        Pendaftaran baru = DataPendaftaran.punyaPendaftaran(
                sesiSiti.user().userId, ukmFoto);
        cek("status = Menunggu Verifikasi (P005)",
                baru != null && "Menunggu Verifikasi".equals(baru.status));
        cek("verified_by pending bernilai null",
                baru != null && baru.verifiedBy == null);
        List<Pendaftaran> riwayat = PendaftaranController.statusSaya(sesiSiti);
        cek("riwayat statusSaya memuat pendaftaran baru (total "
                + riwayat.size() + " baris)", riwayat.size() >= 1);

        // --- 5. Daftar ulang -> ditolak (alternative flow UC #2) ---
        cekGalat("daftar ulang ditolak",
                "sudah terdaftar",
                new Runnable() { public void run() {
                    try { PendaftaranController.bukaFormulir(sesiSiti, ukmFoto); }
                    catch (Exception e) { lempar(e); }
                }});

        // --- 6. Daftar ke UKM Nonaktif -> ditolak (alternative flow UC #2) ---
        cekGalat("daftar ke UKM Nonaktif ditolak",
                "ditutup",
                new Runnable() { public void run() {
                    try { PendaftaranController.bukaFormulir(sesiSiti, ukmNonaktif); }
                    catch (Exception e) { lempar(e); }
                }});

        // --- 7. Notifikasi: trigger utk mahasiswa + controller utk pengurus ---
        int belumSiti = DataNotifikasi.belumBaca(sesiSiti.user().userId);
        cek("mahasiswa menerima notifikasi trigger 'Pendaftaran Dicatat'",
                belumSiti > 0);
        List<PengurusUKM> daftarPengurus =
                tellink.entity.DataUser.pengurusByUKM(ukmFoto);
        Integer pengurusFoto = daftarPengurus.isEmpty()
                ? null : Integer.valueOf(daftarPengurus.get(0).userId);
        cek("pengurus UKM Fotografi ditemukan (user_id=" + pengurusFoto + ")",
                pengurusFoto != null);
        int belumPengurus = DataNotifikasi.belumBaca(pengurusFoto);
        cek("pengurus menerima notifikasi pendaftar baru (belum baca = "
                + belumPengurus + ")", belumPengurus > 0);

        // --- 8. Login pengurus dewi lalu TERIMA pendaftaran (Query #9) ---
        Sesi sesiDewi = login("dewi@student.ac.id", "rahasia_dewi");
        cek("login dewi (pengurus UKM Fotografi)", sesiDewi.sudahMasuk()
                && sesiDewi.bolehPengurus());
        cek("helper sesi memberi hak verifikasi ke Ketua",
                sesiDewi.bolehVerifikasiPendaftaran());
        VerifikasiController.verifikasi(sesiDewi, pendaftaranId, true);
        cek("verifikasi TERIMA pendaftaran #" + pendaftaranId
                + " (Query #9)", true);

        // --- 9. Status kini "Diterima" (dibaca seperti layar P005) ---
        Pendaftaran selesai = cariPendaftaran(
                PendaftaranController.statusSaya(sesiSiti), pendaftaranId);
        cek("status menjadi Diterima + tercatat verifikator ("
                + (selesai == null ? "-" : selesai.namaVerifikator) + ")",
                selesai != null && "Diterima".equals(selesai.status)
                && selesai.verifiedBy != null
                && "Dewi Lestari".equals(selesai.namaVerifikator));
        cek("penerimaan menyimpan alasan_penolakan NULL",
                selesai != null && selesai.alasanPenolakan == null);

        // --- 10. Pendaftaran baru untuk uji penolakan pada UKM Basket ---
        int idTolak = PendaftaranController.simpanPendaftaran(
                sesiSiti, ukmBasket, "0812-0000-0001",
                "Ingin bergabung dan rutin mengikuti latihan Basket.");
        cek("simpan pendaftaran uji penolakan -> id=" + idTolak, idTolak > 0);

        Sesi sesiAndi = login("andi@student.ac.id", "rahasia_andi");
        cek("Andi adalah Ketua UKM Basket aktif",
                sesiAndi.bolehVerifikasiPendaftaran()
                && sesiAndi.ukmAktif() == ukmBasket);

        // --- 11. API lama tidak boleh menolak tanpa alasan ---
        cekGalat("tolak tanpa alasan ditolak",
                "minimal 10 karakter",
                new Runnable() { public void run() {
                    try {
                        VerifikasiController.verifikasi(sesiAndi, idTolak, false);
                    } catch (Exception e) { lempar(e); }
                }});
        Pendaftaran tetapPending = DataPendaftaran.punyaPendaftaran(
                sesiSiti.user().userId, ukmBasket);
        cek("status tetap Menunggu Verifikasi setelah tolak tanpa alasan",
                tetapPending != null
                && "Menunggu Verifikasi".equals(tetapPending.status));

        // --- 12. Anggota tidak boleh memverifikasi ---
        Sesi anggotaUji = buatDanLoginAnggotaUji();
        final Sesi sesiAnggota = anggotaUji;
        final int pendaftaranTolakFinal = idTolak;
        final String alasanUji = ALASAN_TOLAK;
        cekGalat("verifikasi oleh Anggota ditolak",
                "Ketua atau Pengurus",
                new Runnable() { public void run() {
                    try {
                        VerifikasiController.verifikasi(sesiAnggota,
                                pendaftaranTolakFinal, false, alasanUji);
                    } catch (Exception e) { lempar(e); }
                }});

        // --- 13. Pengurus UKM lain tidak boleh memverifikasi ---
        Sesi sesiFarah = login("farah@student.ac.id", "rahasia_farah");
        final Sesi sesiUKMLain = sesiFarah;
        cekGalat("verifikasi oleh pengurus UKM lain ditolak",
                "UKM aktif",
                new Runnable() { public void run() {
                    try {
                        VerifikasiController.verifikasi(sesiUKMLain,
                                pendaftaranTolakFinal, false, alasanUji);
                    } catch (Exception e) { lempar(e); }
                }});
        tetapPending = DataPendaftaran.punyaPendaftaran(
                sesiSiti.user().userId, ukmBasket);
        cek("status tetap pending setelah percobaan tidak sah",
                tetapPending != null
                && "Menunggu Verifikasi".equals(tetapPending.status));

        // --- 14. Penolakan dengan alasan valid ---
        VerifikasiController.verifikasi(sesiAndi, idTolak, false, ALASAN_TOLAK);
        Pendaftaran ditolak = cariPendaftaran(
                PendaftaranController.statusSaya(sesiSiti), idTolak);
        cek("status menjadi Ditolak dan alasan terbaca via statusSaya",
                ditolak != null && "Ditolak".equals(ditolak.status)
                && ALASAN_TOLAK.equals(ditolak.alasanPenolakan));
        int jumlahNotifTolak = Database.angka(
                "SELECT COUNT(*) FROM notifikasi\n"
              + " WHERE user_id = :user_id AND judul = 'Pendaftaran Ditolak'\n"
              + "   AND pesan LIKE :pesan AND kategori = 'Pendaftaran'",
                p("user_id", Integer.valueOf(sesiSiti.user().userId),
                  "pesan", "%" + ALASAN_TOLAK + "%"));
        cek("notifikasi mahasiswa memuat alasan penolakan", jumlahNotifTolak == 1);

        // --- 15. Verifikasi ulang tidak menghasilkan notifikasi ganda ---
        cekGalat("verifikasi ulang ditolak sebagai sudah diproses",
                "sudah diproses",
                new Runnable() { public void run() {
                    try {
                        VerifikasiController.verifikasi(sesiAndi,
                                pendaftaranTolakFinal, false, alasanUji);
                    } catch (Exception e) { lempar(e); }
                }});
        int jumlahNotifSetelahUlang = Database.angka(
                "SELECT COUNT(*) FROM notifikasi\n"
              + " WHERE user_id = :user_id AND judul = 'Pendaftaran Ditolak'\n"
              + "   AND pesan LIKE :pesan AND kategori = 'Pendaftaran'",
                p("user_id", Integer.valueOf(sesiSiti.user().userId),
                  "pesan", "%" + ALASAN_TOLAK + "%"));
        cek("notifikasi verifikasi ulang tetap satu", jumlahNotifSetelahUlang == 1);

        // --- 16. Daftar ulang mempertahankan histori keputusan lama ---
        PendaftaranController.bukaFormulir(sesiSiti, ukmBasket);
        cek("formulir mengizinkan daftar ulang setelah Ditolak", true);
        int idDaftarUlang = PendaftaranController.simpanPendaftaran(
                sesiSiti, ukmBasket, "0812-0000-9999",
                "Daftar ulang setelah pembukaan rekrutmen berikutnya.");
        Pendaftaran ulang = cariPendaftaran(
                PendaftaranController.statusSaya(sesiSiti), idTolak);
        cek("daftar ulang memakai baris lama dan kembali pending",
                idDaftarUlang == idTolak && ulang != null
                && "Menunggu Verifikasi".equals(ulang.status));
        cek("daftar ulang mengosongkan alasan dan verifikator lama",
                ulang != null && ulang.alasanPenolakan == null
                && ulang.verifiedBy == null);
        cek("riwayat_status menyimpan keputusan tolak lama",
                ulang != null && ulang.riwayatStatus != null
                && ulang.riwayatStatus.contains("Ditolak")
                && ulang.riwayatStatus.contains(ALASAN_TOLAK));

        return pendaftaranId;
    }

    /** Buat anggota uji sementara agar skenario tidak bergantung pada seed lama. */
    private static Sesi buatDanLoginAnggotaUji() throws Exception {
        int userId = Database.eksekusiKunci(
                "INSERT INTO users (email, password, name, role)\n"
              + "VALUES (:email, :password, :name, 'pengurus_ukm')",
                p("email", EMAIL_ANGGOTA_UJI, "password", "rahasia_anggota_tes",
                  "name", "Anggota Uji Pendaftaran"));
        Database.eksekusi(
                "INSERT INTO pengurus_ukm (user_id, ukm_id, admin_level, jabatan)\n"
              + "VALUES (:user_id, 1, 'Anggota', 'Anggota Uji')",
                p("user_id", Integer.valueOf(userId)));
        return login(EMAIL_ANGGOTA_UJI, "rahasia_anggota_tes");
    }

    /** Login dua tahap seperti P001. */
    private static Sesi login(String email, String sandi) throws Exception {
        Sesi sesi = new Sesi();
        String kode = AuthController.tahapKredensial(sesi, email, sandi);
        AuthController.tahapVerifikasi(sesi, email, kode);
        return sesi;
    }

    /** Cari satu baris riwayat pendaftaran berdasarkan id. */
    private static Pendaftaran cariPendaftaran(List<Pendaftaran> daftar, int id) {
        for (Pendaftaran p : daftar) {
            if (p.pendaftaranId == id) return p;
        }
        return null;
    }

    /** Hapus outbox melalui JOIN agar hanya baris tes yang terhapus. */
    private static void bersihkanOutboxPendaftaranTes() throws Exception {
        Database.eksekusi(
                "DELETE o FROM notification_outbox o\n"
              + "  JOIN pendaftaran p\n"
              + "    ON o.dedupe_key LIKE CONCAT('pendaftaran:', p.pendaftaran_id, ':%')\n"
              + " WHERE p.user_id = 2 AND p.ukm_id IN (1, 2)", p());
    }

    /** Hapus baris buatan tes (pendaftaran + notifikasi) agar tes berulang. */
    private static void bersihkan(int pendaftaranId) throws Exception {
        Database.eksekusi("DELETE FROM notifikasi WHERE (judul = 'Pendaftar Baru'"
                + " AND pesan LIKE 'Siti Rahma %' AND ("
                + "pesan LIKE '%UKM Fotografi%' OR pesan LIKE '%UKM Basket%'))"
                + " OR (judul = 'Pendaftaran Dicatat' AND user_id = 2"
                + " AND (pesan LIKE '%UKM Basket berhasil dicatat%'"
                + " OR pesan LIKE '%UKM Fotografi berhasil dicatat%'))"
                + " OR (judul = 'Pendaftaran Diterima' AND user_id = 2"
                + " AND pesan LIKE '%UKM Fotografi diterima%')"
                + " OR (judul = 'Pendaftaran Ditolak' AND user_id = 2"
                + " AND pesan LIKE '%UKM Basket%')", p());
        bersihkanOutboxPendaftaranTes();
        Database.eksekusi("DELETE FROM pendaftaran WHERE user_id = 2"
                + " AND ukm_id IN (1, 2)", p());
        Database.eksekusi("DELETE FROM users WHERE email = :email",
                p("email", EMAIL_ANGGOTA_UJI));
        System.out.println("(data tes dibersihkan - basis data kembali seperti semula)");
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
        } catch (RuntimeException re) {
            System.out.printf("  [GAGAL] %s -> galat salah jenis: %s%n",
                    nama, re.getMessage());
        }
    }

    private static void lempar(Exception e) {
        if (e instanceof RuntimeException) throw (RuntimeException) e;
        throw new RuntimeException(e);
    }
}
