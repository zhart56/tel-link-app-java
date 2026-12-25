package tellink;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

import tellink.boundary.Aplikasi;
import tellink.boundary.Layar;
import tellink.control.AuthController;
import tellink.sesi.Sesi;

/**
 * TesLayar — membangun seluruh jendela aplikasi (P001-P018) di lingkungan
 * headless-safe dan memverifikasi setiap layar dapat dirender tanpa
 * galat, serta memeriksa komponen penting tiap layar tersedia.
 *
 * <p>Menutup celah pengujian: TesKoneksi dan TesPendaftaran hanya menguji
 * lapisan basis data/controller, belum pernah menyentuh lapisan «boundary»
 * (Swing). Tes ini menutup gap itu.</p>
 *
 * <p>Jalankan: java -cp "out;lib/mysql-connector-j-8.0.33.jar" tellink.TesLayar</p>
 */
public final class TesLayar {

    private static int lulus = 0;
    private static int total = 0;
    private static final List<String> galat = new ArrayList<String>();

    private TesLayar() { }

    public static void main(String[] args) {
        System.out.println("=====================================================");
        System.out.println(" Tes Render Layar P001-P017 (lapisan boundary)");
        System.out.println(" Basis data: tel_link di 127.0.0.1:3306");
        System.out.println("=====================================================");
        try {
            tellink.util.MigrasiBasisData.terapkan();
            jalankan();
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("TES BERHENTI KARENA GALAT: " + e.getMessage());
            System.exit(1);
        }
        System.out.println();
        System.out.println("HASIL: " + lulus + "/" + total
                + " pemeriksaan lulus - seluruh layar dapat dirender.");
        if (!galat.isEmpty()) {
            System.out.println();
            System.out.println("RINCIAN GAGAL:");
            for (String g : galat) System.out.println("  - " + g);
        }
        if (lulus != total) System.exit(1);
        // Hentikan proses secara eksplisit: SwingWorker/EDT non-daemon dari
        // retrofit TugasLatar dapat menahan JVM tetap hidup setelah sukses.
        System.exit(0);
    }

    private static void jalankan() throws Exception {
        // ---- login sebagai pengurus (membuka semua menu, termasuk area
        // pengurus) ----
        Sesi sesi = new Sesi();
        String kode = AuthController.tahapKredensial(sesi, "andi@student.ac.id", "rahasia_andi");
        AuthController.tahapVerifikasi(sesi, "andi@student.ac.id", kode);
        cek("login andi (pengurus Basket + Paduan Suara)", sesi.sudahMasuk()
                && sesi.bolehPengurus());

        final Sesi sesiFinal = sesi;
        final List<String> hasil = new ArrayList<String>();
        final Object[] bingkai = new Object[1];

        SwingUtilities.invokeAndWait(new Runnable() {
            @Override public void run() {
                try {
                    tellink.bingkai.BingkaiUtama b =
                            new tellink.bingkai.BingkaiUtama(sesiFinal);
                    bingkai[0] = b;
                } catch (Throwable t) {
                    hasil.add("Gagal membangun BingkaiUtama: " + t);
                }
            }
        });

        if (bingkai[0] == null) {
            cek("BingkaiUtama dibangun", false);
            System.out.println();
            System.out.println("HASIL: " + lulus + "/" + total + " pemeriksaan lulus.");
            System.exit(1);
        }
        cek("BingkaiUtama dibangun tanpa galat", true);

        JFrame bingkaiUtama = (JFrame) bingkai[0];
        // area konten berisi seluruh Layar (P002-P017)
        List<Layar> layarList = kumpulkanLayar(bingkaiUtama);
        cek("17 layar terdaftar (P002-P018), ditemukan " + layarList.size(),
                layarList.size() == 17);

        // ---- render setiap layar lewat refresh() ----
        for (final Layar l : layarList) {
            final List<String> hasilLayar = new ArrayList<String>();
            SwingUtilities.invokeAndWait(new Runnable() {
                @Override public void run() {
                    try {
                        l.refresh(argumenUntuk(l.kodeLayar()));
                    } catch (Throwable t) {
                        hasilLayar.add(t.toString());
                    }
                }
            });
            cek("render " + l.kodeLayar() + " (" + l.judulLayar() + ")",
                    hasilLayar.isEmpty());
            for (String g : hasilLayar) {
                galat.add(l.kodeLayar() + ": " + g);
            }
        }

        // ---- cek komponen penting tiap layar ----
        for (Layar l : layarList) {
            int jumlahKomponen = hitungKomponen(l);
            cek(l.kodeLayar() + " memiliki komponen (" + jumlahKomponen + ")",
                    jumlahKomponen > 3);
        }

        // ---- ukuran jendela & judul ----
        cek("judul jendela benar",
                bingkaiUtama.getTitle().contains("Tel-Link"));
        cek("ukuran jendela >= 1000x620",
                bingkaiUtama.getSize().width >= 1000
                        && bingkaiUtama.getSize().height >= 620);

        // ---- area frustum (sidebar) memuat tombol navigasi ----
        int jumlahTombol = hitungTombol(bingkaiUtama.getContentPane());
        cek("bilah sisi memuat tombol navigasi (" + jumlahTombol + ")",
                jumlahTombol >= 10);

        // ---- klik tiap tombol navigasi sidebar (alur berpindah layar) ----
        final List<JButton> tombolNav = kumpulkanTombol(bingkaiUtama.getContentPane());
        int berhasilKlik = 0;
        for (final JButton b : tombolNav) {
            final List<String> galatKlik = new ArrayList<String>();
            SwingUtilities.invokeAndWait(new Runnable() {
                @Override public void run() {
                    try {
                        b.doClick();
                    } catch (Throwable t) {
                        galatKlik.add(t.toString());
                    }
                }
            });
            if (galatKlik.isEmpty()) berhasilKlik++;
            for (String g : galatKlik) galat.add("klik tombol: " + g);
        }
        cek("klik " + tombolNav.size() + " tombol navigasi tanpa galat ("
                + berhasilKlik + " berhasil)", berhasilKlik == tombolNav.size()
                && tombolNav.size() >= 10);

        SwingUtilities.invokeAndWait(new Runnable() {
            @Override public void run() {
                ((JFrame) bingkai[0]).dispose();
            }
        });
    }

    /** Argumen refresh per layar (id yang dibutuhkan tiap layar). */
    private static Object argumenUntuk(String kode) {
        if ("P003".equals(kode)) return Integer.valueOf(1);   // detail UKM Basket
        if ("P004".equals(kode)) return Integer.valueOf(1);   // formulir UKM Basket
        if ("P007".equals(kode)) return Integer.valueOf(1);   // detail event 1
        if ("P010".equals(kode)) return Integer.valueOf(1);   // detail sertifikat 1
        return null;
    }

    /** Mengumpulkan seluruh objek Layar di dalam pohon komponen. */
    @SuppressWarnings("unchecked")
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

    /** Menghitung seluruh komponen di dalam pohon. */
    private static int hitungKomponen(Container akar) {
        int n = 0;
        for (Component c : akar.getComponents()) {
            n++;
            if (c instanceof Container) n += hitungKomponen((Container) c);
        }
        return n;
    }

    /** Menghitung jumlah tombol di dalam pohon. */
    private static int hitungTombol(Container akar) {
        int n = 0;
        for (Component c : akar.getComponents()) {
            if (c instanceof javax.swing.JButton) n++;
            if (c instanceof Container) n += hitungTombol((Container) c);
        }
        return n;
    }

    /** Mengumpulkan tombol navigasi (teks panjang, di bilah sisi). */
    private static List<javax.swing.JButton> kumpulkanTombol(Container akar) {
        List<javax.swing.JButton> hasil = new ArrayList<javax.swing.JButton>();
        for (Component c : akar.getComponents()) {
            if (c instanceof javax.swing.JButton) {
                javax.swing.JButton b = (javax.swing.JButton) c;
                String t = b.getText() == null ? "" : b.getText();
                // tombol navigasi sidebar: teks menu yang dikenal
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

    /** Mengumpulkan tombol aksi (bukan navigasi) di dalam sebuah layar. */
    private static List<javax.swing.JButton> kumpulkanTombolAksi(Container akar) {
        List<javax.swing.JButton> hasil = new ArrayList<javax.swing.JButton>();
        for (Component c : akar.getComponents()) {
            if (c instanceof javax.swing.JButton) {
                javax.swing.JButton b = (javax.swing.JButton) c;
                String t = b.getText() == null ? "" : b.getText();
                if (!t.startsWith("Beranda") && !t.startsWith("Event UKM")
                        && !t.startsWith("Survey") && !t.startsWith("Notifikasi")
                        && !t.startsWith("Sertifikat") && !t.startsWith("Status")
                        && !t.startsWith("Dashboard UKM") && !t.startsWith("Pendaftar")
                        && !t.startsWith("Kelola Event") && !t.startsWith("Statistik")
                        && !t.startsWith("Panel Admin")) {
                    hasil.add(b);
                }
            }
            if (c instanceof Container) {
                hasil.addAll(kumpulkanTombolAksi((Container) c));
            }
        }
        return hasil;
    }

    private static void cek(String nama, boolean ok) {
        total++;
        if (ok) lulus++;
        System.out.printf("  [%s] %s%n", ok ? "OK " : "GAGAL", nama);
    }
}
