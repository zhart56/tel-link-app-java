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
 * Skenario (memakai kelas controller/entity aplikasi, bukan SQL lewat belakang):
 *   1. Login mahasiswa (siti) — SSO dua tahap seperti P001.
 *   2. Buka formulir UKM Fotografi (P004) — UC #2 langkah 1 (belum terdaftar
 *      di data contoh, sehingga tes bisa berulang).
 *   3. Kirim pendaftaran (Query #3) — baris baru + trigger notifikasi.
 *   4. Cek status mahasiswa (P005) — "Menunggu Verifikasi".
 *   5. Coba daftar ulang — ditolak (alternative flow UC #2).
 *   6. Coba daftar ke UKM Nonaktif — ditolak (alternative flow UC #2).
 *   7. Cek notifikasi mahasiswa (trigger) + pengurus UKM (FR-03).
 *   8. Login pengurus (dewi) lalu verifikasi TERIMA (Query #9).
 *   9. Cek status menjadi "Diterima" (P005/P016).
 *  10. Bereskan data tes agar bisa dijalankan berulang.
 *
 * Jalankan: java -cp "out:lib/mysql-connector-j-8.0.33.jar" tellink.TesPendaftaran
 * (Windows: out;lib\...) — sama seperti tes.bat, MySQL/XAMPP harus menyala.
 */
public final class TesPendaftaran {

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
    }

    /**
     * Menghapus sisa data tes pada eksekusi sebelumnya (mis. tes yang
     * terhenti di tengah jalan) sehingga tes selalu mulai dari kondisi
     * data contoh yang bersih.
     */
    private static void bersihkanSisa() throws Exception {
        Database.eksekusi("DELETE FROM notifikasi WHERE judul = 'Pendaftar Baru'"
                + " AND pesan LIKE 'Siti Rahma mendaftar ke UKM Fotografi%'", p());
        Database.eksekusi("DELETE FROM notifikasi WHERE judul = 'Pendaftaran Dicatat'"
                + " AND user_id = 2 AND pesan LIKE '%UKM #2 berhasil dicatat%'", p());
        Database.eksekusi("DELETE FROM notifikasi WHERE judul = 'Pendaftaran Diterima'"
                + " AND user_id = 2 AND pesan LIKE '%UKM Fotografi diterima%'", p());
        Database.eksekusi("DELETE FROM notifikasi WHERE judul = 'Pendaftaran Ditolak'"
                + " AND user_id = 2 AND pesan LIKE '%UKM Fotografi%'", p());
        Database.eksekusi("DELETE FROM pendaftaran WHERE user_id = 2 AND ukm_id = 2", p());
    }

    /** @return pendaftaran_id yang dibuat tes (untuk pembersihan). */
    private static int jalankan() throws Exception {
        // --- 1. Login mahasiswa siti (SSO dua tahap, P001) ---
        Sesi sesiSiti = new Sesi();
        String kode = AuthController.tahapKredensial(sesiSiti,
                "siti@student.ac.id", "rahasia_siti");
        AuthController.tahapVerifikasi(sesiSiti, "siti@student.ac.id", kode);
        cek("login siti + peran dimuat", sesiSiti.sudahMasuk()
                && "mahasiswa".equals(sesiSiti.user().role));

        // --- 2. Buka formulir UKM Fotografi (ukm_id=2, Aktif, belum terdaftar) ---
        final int ukmFoto = 2;
        final int ukmNonaktif = 5; // UKM Tari Saman
        PendaftaranController.bukaFormulir(sesiSiti, ukmFoto); // tidak melempar galat
        cek("buka formulir P004 UKM Fotografi (Aktif)", true);

        // --- 3. Kirim pendaftaran (Query #3) ---
        int pendaftaranId = PendaftaranController.simpanPendaftaran(
                sesiSiti, ukmFoto, "0812-0000-0002", "Ingin belajar fotografi dan mengikuti pameran kampus.");
        cek("simpan pendaftaran -> pendaftaran_id=" + pendaftaranId,
                pendaftaranId > 0);

        // --- 4. Status mahasiswa kini "Menunggu Verifikasi" (P005) ---
        Pendaftaran baru = DataPendaftaran.punyaPendaftaran(
                sesiSiti.user().userId, ukmFoto);
        cek("status = Menunggu Verifikasi (P005)",
                baru != null && "Menunggu Verifikasi".equals(baru.status));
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

        // --- 7. Notifikasi: trigger utk mahasiswa + controller utk pengurus (FR-03) ---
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
        Sesi sesiDewi = new Sesi();
        String kodeDewi = AuthController.tahapKredensial(sesiDewi,
                "dewi@student.ac.id", "rahasia_dewi");
        AuthController.tahapVerifikasi(sesiDewi, "dewi@student.ac.id", kodeDewi);
        cek("login dewi (pengurus UKM Fotografi)", sesiDewi.sudahMasuk()
                && sesiDewi.bolehPengurus());
        VerifikasiController.verifikasi(sesiDewi, pendaftaranId, true);
        cek("verifikasi TERIMA pendaftaran #" + pendaftaranId
                + " (Query #9)", true);

        // --- 9. Status kini "Diterima" (dibaca seperti layar P005) ---
        Pendaftaran selesai = null;
        for (Pendaftaran p : PendaftaranController.statusSaya(sesiSiti)) {
            if (p.pendaftaranId == pendaftaranId) { selesai = p; break; }
        }
        cek("status menjadi Diterima + tercatat verifikator ("
                + (selesai == null ? "-" : selesai.namaVerifikator) + ")",
                selesai != null && "Diterima".equals(selesai.status)
                && selesai.verifiedBy != null
                && "Dewi Lestari".equals(selesai.namaVerifikator));

        return pendaftaranId;
    }

    /** Hapus baris buatan tes (pendaftaran + notifikasi) agar tes berulang. */
    private static void bersihkan(int pendaftaranId) throws Exception {
        Database.eksekusi("DELETE FROM notifikasi WHERE (judul = 'Pendaftar Baru'"
                + " AND pesan LIKE 'Siti Rahma mendaftar ke UKM Fotografi%')"
                + " OR (judul = 'Pendaftaran Dicatat' AND user_id = 2"
                + " AND pesan LIKE '%UKM #2 berhasil dicatat%')"
                + " OR (judul = 'Pendaftaran Diterima' AND user_id = 2"
                + " AND pesan LIKE '%UKM Fotografi diterima%')", p());
        Database.eksekusi("DELETE FROM pendaftaran WHERE pendaftaran_id = :id",
                p("id", pendaftaranId));
        Database.eksekusi("DELETE FROM notification_outbox WHERE dedupe_key LIKE "
                + "CONCAT('pendaftaran:', :id, ':%')", p("id", pendaftaranId));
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
