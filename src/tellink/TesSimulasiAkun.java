package tellink;

import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

import tellink.boundary.Layar;
import tellink.control.AuthController;
import tellink.control.EventKelolaController;
import tellink.control.PendaftaranController;
import tellink.control.SurveyController;
import tellink.control.VerifikasiController;
import tellink.entity.DataMinat;
import tellink.entity.DataPendaftaran;
import tellink.model.JawabanSurvey;
import tellink.model.Pendaftar;
import tellink.model.Pendaftaran;
import tellink.sesi.Sesi;
import tellink.util.Database;
import tellink.util.GalatBisnis;

/**
 * TesSimulasiAkun — simulasi menyeluruh per akun demo (15 akun):
 * login TOTP sungguhan, render seluruh layar yang terlihat sesuai
 * kedudukan, klik navigasi sidebar, dan alur fitur utama per peran
 * (pendaftaran, daftar ulang, survey, verifikasi, badge, kehadiran,
 * penolakan Anggota). Semua data uji dibersihkan kembali.
 *
 * Jalankan: java -cp "out;lib/mysql-connector-j-8.0.33.jar;lib/zxing-core.jar" tellink.TesSimulasiAkun
 */
public final class TesSimulasiAkun {

    private static int lulus = 0;
    private static int total = 0;

    private TesSimulasiAkun() { }

    private static void cek(String nama, boolean ok) {
        total++;
        if (ok) {
            lulus++;
            System.out.println("  [OK] " + nama);
        } else {
            System.out.println("  [GAGAL] " + nama);
        }
    }

    private static Sesi login(String email, String sandi) throws Exception {
        Sesi sesi = new Sesi();
        String kode = AuthController.tahapKredensial(sesi, email, sandi);
        AuthController.tahapVerifikasi(sesi, email, kode);
        return sesi;
    }

    private static final String[][] AKUN = {
        { "budi@student.ac.id", "rahasia_budi", "Budi (Mahasiswa+Pengurus)" },
        { "siti@student.ac.id", "rahasia_siti", "Siti (Mahasiswa+Pengurus)" },
        { "andi@student.ac.id", "rahasia_andi", "Andi (Ketua Basket)" },
        { "dewi@student.ac.id", "rahasia_dewi", "Dewi (Ketua Fotografi)" },
        { "rizky@student.ac.id", "rahasia_rizky", "Rizky (Pengurus Basket)" },
        { "farah@student.ac.id", "rahasia_farah", "Farah (Ketua Paduan Suara)" },
        { "nina@student.ac.id", "rahasia_nina", "Nina (Mahasiswa)" },
        { "doni@student.ac.id", "rahasia_doni", "Doni (Mahasiswa)" },
        { "maya@student.ac.id", "rahasia_maya", "Maya (Mahasiswa)" },
        { "rudi@student.ac.id", "rahasia_rudi", "Rudi (Mahasiswa)" },
        { "lisa@student.ac.id", "rahasia_lisa", "Lisa (Mahasiswa)" },
        { "yoga@student.ac.id", "rahasia_yoga", "Yoga (Ketua Futsal)" },
        { "tari@student.ac.id", "rahasia_tari", "Tari (Ketua Teater+Anggota)" },
        { "hendra@student.ac.id", "rahasia_hendra", "Hendra (Ketua Debat)" },
        { "admin@telkom.ac.id", "rahasia_admin", "Admin Aplikasi" },
    };

    public static void main(String[] args) throws Exception {
        tellink.util.MigrasiBasisData.terapkan();
        Map<String, Sesi> sesiPerEmail = new HashMap<String, Sesi>();

        // Mondar-mandir gagal login harus ditolak.
        boolean gagalDitolak = false;
        try {
            login("budi@student.ac.id", "sandi-salah");
        } catch (GalatBisnis e) {
            gagalDitolak = true;
        }
        cek("Login sandi salah ditolak", gagalDitolak);

        // ---- Fase 1: login + render semua layar + klik navigasi per akun ----
        for (String[] a : AKUN) {
            String label = a[2];
            Sesi sesi;
            try {
                sesi = login(a[0], a[1]);
            } catch (Exception e) {
                cek(label + ": login TOTP", false);
                continue;
            }
            sesiPerEmail.put(a[0], sesi);
            cek(label + ": login TOTP", sesi.sudahMasuk());

            final Sesi sesiFinal = sesi;
            final Object[] bingkai = new Object[1];
            final List<String> galatFrame = new ArrayList<String>();
            SwingUtilities.invokeAndWait(new Runnable() {
                @Override public void run() {
                    try {
                        tellink.bingkai.BingkaiUtama b =
                                new tellink.bingkai.BingkaiUtama(sesiFinal);
                        bingkai[0] = b;
                    } catch (Throwable t) {
                        galatFrame.add(t.toString());
                    }
                }
            });
            if (bingkai[0] == null) {
                cek(label + ": bingkai utama terbentuk", false);
                continue;
            }
            JFrame frame = (JFrame) bingkai[0];
            List<Layar> layarList = kumpulkanLayar(frame.getContentPane());
            boolean semuaRender = true;
            for (final Layar l : layarList) {
                final List<String> galatLayar = new ArrayList<String>();
                SwingUtilities.invokeAndWait(new Runnable() {
                    @Override public void run() {
                        try {
                            l.refresh(argumenUntuk(l.kodeLayar()));
                        } catch (Throwable t) {
                            galatLayar.add(t.toString());
                        }
                    }
                });
                if (!galatLayar.isEmpty()) {
                    semuaRender = false;
                    System.out.println("    " + l.kodeLayar() + ": " + galatLayar);
                }
            }
            cek(label + ": seluruh " + layarList.size() + " layar ter-render",
                    semuaRender);

            // Klik semua tombol navigasi sidebar yang terlihat untuk akun ini.
            final List<JButton> tombolNav = kumpulkanTombol(frame.getContentPane());
            boolean klikOk = true;
            for (final JButton btn : tombolNav) {
                final List<String> galatKlik = new ArrayList<String>();
                SwingUtilities.invokeAndWait(new Runnable() {
                    @Override public void run() {
                        try {
                            btn.doClick();
                        } catch (Throwable t) {
                            galatKlik.add(t.toString());
                        }
                    }
                });
                if (!galatKlik.isEmpty()) klikOk = false;
            }
            cek(label + ": klik " + tombolNav.size() + " menu sidebar tanpa galat",
                    klikOk && !tombolNav.isEmpty());

            Thread.sleep(300);
            SwingUtilities.invokeAndWait(new Runnable() {
                @Override public void run() { frame.dispose(); }
            });
            Thread.sleep(150);
        }

        // ---- Fase 2: alur fitur per kedudukan ----
        ujiPendaftaranDoni(sesiPerEmail.get("doni@student.ac.id"));
        ujiDaftarUlangMaya(sesiPerEmail.get("maya@student.ac.id"));
        ujiSurveyNina(sesiPerEmail.get("nina@student.ac.id"));
        ujiVerifikasiRizky(sesiPerEmail.get("rizky@student.ac.id"));
        ujiKetuaAndi(sesiPerEmail.get("andi@student.ac.id"));
        ujiAnggotaTari(sesiPerEmail.get("tari@student.ac.id"));

        System.out.println("HASIL: " + lulus + "/" + total
                + " pemeriksaan simulasi akun lulus.");
        System.exit(lulus == total ? 0 : 1);
    }

    /** Doni (mahasiswa) mendaftar UKM Futsal lalu dibersihkan. */
    private static void ujiPendaftaranDoni(Sesi doni) throws Exception {
        int id = PendaftaranController.simpanPendaftaran(doni, 6,
                "0812-0000-5555", "Uji simulasi pendaftaran Futsal.");
        boolean tersimpan = PendaftaranController.statusSaya(doni).stream()
                .anyMatch(p -> p.ukmId == 6
                        && "Menunggu Verifikasi".equals(p.status));
        cek("Doni: pendaftaran baru UKM Futsal tersimpan Menunggu", tersimpan);
        Database.eksekusi("DELETE FROM notifikasi WHERE "
                + "(user_id = 8 AND judul = 'Pendaftaran Dicatat') "
                + "OR (judul = 'Pendaftar Baru' AND pesan LIKE '%Doni Saputra%')",
                Database.p());
        Database.eksekusi("DELETE FROM pendaftaran WHERE pendaftaran_id = :id",
                Database.p("id", Integer.valueOf(id)));
    }

    /** Maya (mahasiswa) daftar ulang UKM Pencinta Alam yang dulu Ditolak. */
    private static void ujiDaftarUlangMaya(Sesi maya) throws Exception {
        Pendaftaran asal = null;
        for (Pendaftaran p : PendaftaranController.statusSaya(maya)) {
            if (p.ukmId == 9) asal = p;
        }
        boolean awalDitolak = asal != null && "Ditolak".equals(asal.status);
        cek("Maya: status awal UKM Pencinta Alam Ditolak", awalDitolak);
        int id = PendaftaranController.simpanPendaftaran(maya, 9,
                "0814-4444-5555", "Uji simulasi daftar ulang Pencinta Alam.");
        Pendaftaran sesudah = null;
        for (Pendaftaran p : PendaftaranController.statusSaya(maya)) {
            if (p.ukmId == 9) sesudah = p;
        }
        cek("Maya: daftar ulang menjadi Menunggu + riwayat tersimpan",
                sesudah != null && "Menunggu Verifikasi".equals(sesudah.status)
                        && sesudah.riwayatStatus != null
                        && sesudah.riwayatStatus.contains("Ditolak"));
        // Kembalikan persis seperti seed.
        Database.eksekusi(
                "UPDATE pendaftaran SET status = 'Ditolak', verified_by = 14, "
                        + "alasan_penolakan = 'Jadwal praktikum bertabrakan "
                        + "dengan jadwal ekspedisi akhir pekan.', "
                        + "riwayat_status = NULL, kontak = '0814-4444-5555', "
                        + "motivasi = 'Suka hiking, tapi jadwal praktikum bentrok.', "
                        + "tanggal_daftar = '2026-11-05' "
                        + "WHERE pendaftaran_id = :id",
                Database.p("id", Integer.valueOf(id)));
        Database.eksekusi("DELETE FROM notifikasi WHERE "
                + "(user_id = 9 AND judul = 'Pendaftaran Dicatat') "
                + "OR (judul = 'Pendaftar Baru' AND pesan LIKE '%Maya Anggraini%')",
                Database.p());
    }

    /** Nina (mahasiswa) mengisi survey dan menerima rekomendasi. */
    private static void ujiSurveyNina(Sesi nina) throws Exception {
        List<tellink.model.Minat> minatAsal = DataMinat.minatUser(7);
        JawabanSurvey jawabanAsal = SurveyController.jawabanLanjutan(nina);
        SurveyController.simpanJawaban(nina, new int[] { 1, 3 },
                new JawabanSurvey(Integer.valueOf(3), "Uji simulasi survey",
                        "Kompetisi", "3-5 jam per minggu", "Sore", "Ya"));
        DataMinat.HasilRekomendasi hasil = SurveyController.hasilRekomendasi(nina);
        boolean cocok = hasil.cocok.stream().anyMatch(r ->
                "UKM Basket".equals(r.ukm.namaUKM)
                        || "UKM Futsal".equals(r.ukm.namaUKM));
        cek("Nina: rekomendasi Olahraga (Basket/Futsal) muncul", cocok);
        // Pulihkan jawaban semula.
        int[] idsAsal = minatAsal.stream().mapToInt(m -> m.minatId).toArray();
        DataMinat.simpanMinat(7, idsAsal);
        DataMinat.simpanJawabanLanjutan(7, jawabanAsal);
    }

    /** Rizky (Pengurus Basket) memverifikasi pendaftar baru. */
    private static void ujiVerifikasiRizky(Sesi rizky) throws Exception {
        Sesi rudi = new Sesi();
        String kodeRudi = AuthController.tahapKredensial(
                rudi, "rudi@student.ac.id", "rahasia_rudi");
        AuthController.tahapVerifikasi(rudi, "rudi@student.ac.id", kodeRudi);
        int id = PendaftaranController.simpanPendaftaran(rudi, 1,
                "0812-0000-7777", "Uji simulasi verifikasi Pengurus.");
        rizky.setUkmAktif(1);
        VerifikasiController.verifikasi(rizky, id, true);
        boolean diterima = DataPendaftaran.antrean(1, "Diterima", "").stream()
                .anyMatch(p -> p.userId == 10);
        cek("Rizky: verifikasi Terima pendaftar Basket berhasil", diterima);
        Database.eksekusi("DELETE FROM notification_outbox "
                + "WHERE dedupe_key LIKE CONCAT('pendaftaran:', :id, ':%')",
                Database.p("id", Integer.valueOf(id)));
        Database.eksekusi("DELETE FROM notifikasi WHERE "
                + "(user_id = 10 AND judul IN ('Pendaftaran Dicatat', "
                + "'Pendaftaran Diterima')) "
                + "OR (judul = 'Pendaftar Baru' AND pesan LIKE '%Rudi Hartono%')",
                Database.p());
        Database.eksekusi("DELETE FROM pendaftaran WHERE pendaftaran_id = :id",
                Database.p("id", Integer.valueOf(id)));
    }

    /** Andi (Ketua Basket): badge + konfirmasi kehadiran idempoten. */
    private static void ujiKetuaAndi(Sesi andi) throws Exception {
        String badge = EventKelolaController.terbitkanBadge(andi);
        cek("Andi (Ketua): terbitkanBadge berjalan", badge != null
                && badge.toLowerCase().contains("badge"));
        String hadir = EventKelolaController.konfirmasiKehadiran(
                andi, 1, new int[] { 1 });
        cek("Andi (Ketua): konfirmasi kehadiran Budi tercatat",
                hadir.contains("sudah tercatat") || hadir.contains("dikonfirmasi"));
    }

    /** Tari sebagai Anggota UKM 10 tidak boleh memverifikasi. */
    private static void ujiAnggotaTari(Sesi tari) throws Exception {
        tari.setUkmAktif(10);
        boolean ditolak = false;
        int id = DataPendaftaran.simpan(11, 10, "0816-0000-1111",
                "Uji penolakan Anggota.");
        try {
            VerifikasiController.verifikasi(tari, id, true);
        } catch (GalatBisnis e) {
            ditolak = true;
        } finally {
            Database.eksekusi("DELETE FROM notifikasi WHERE user_id = 11 "
                    + "AND judul = 'Pendaftaran Dicatat'", Database.p());
            Database.eksekusi("DELETE FROM pendaftaran "
                    + "WHERE pendaftaran_id = :id",
                    Database.p("id", Integer.valueOf(id)));
        }
        cek("Tari (Anggota UKM 10): verifikasi oleh Anggota ditolak", ditolak);
        tari.setUkmAktif(7);
    }

    private static Object argumenUntuk(String kode) {
        if ("P003".equals(kode)) return Integer.valueOf(1);
        if ("P004".equals(kode)) return Integer.valueOf(2);
        if ("P007".equals(kode)) return Integer.valueOf(1);
        if ("P010".equals(kode)) return Integer.valueOf(1);
        return null;
    }

    private static List<Layar> kumpulkanLayar(Container akar) {
        List<Layar> hasil = new ArrayList<Layar>();
        for (Component c : akar.getComponents()) {
            if (c instanceof Layar) {
                hasil.add((Layar) c);
            } else if (c instanceof Container) {
                hasil.addAll(kumpulkanLayar((Container) c));
            }
        }
        return hasil;
    }

    private static List<JButton> kumpulkanTombol(Container akar) {
        List<JButton> hasil = new ArrayList<JButton>();
        for (Component c : akar.getComponents()) {
            if (c instanceof JButton) {
                JButton b = (JButton) c;
                String t = b.getText() == null ? "" : b.getText();
                if (t.startsWith("Beranda") || t.startsWith("Event UKM")
                        || t.startsWith("Survey") || t.startsWith("Notifikasi")
                        || t.startsWith("Sertifikat") || t.startsWith("Status")
                        || t.startsWith("Dashboard UKM") || t.startsWith("Pendaftar")
                        || t.startsWith("Kelola Event") || t.startsWith("Statistik")
                        || t.startsWith("Panel Admin")) {
                    hasil.add(b);
                }
            }
            if (c instanceof Container) {
                hasil.addAll(kumpulkanTombol((Container) c));
            }
        }
        return hasil;
    }
}
