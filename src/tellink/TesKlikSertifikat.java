package tellink;

import java.awt.Component;
import java.awt.Container;
import java.awt.event.MouseEvent;
import java.util.ArrayDeque;

import javax.swing.JLabel;
import javax.swing.SwingUtilities;

import tellink.boundary.Layar;
import tellink.control.AuthController;
import tellink.sesi.Sesi;

/**
 * TesKlikSertifikat — klik kartu sertifikat P009 (pada TEKS di dalamnya)
 * harus membuka P010, untuk Mahasiswa, Ketua, dan Pengurus.
 *
 * Fokus regresi: di Swing, MouseListener pada panel induk TIDAK menerima
 * klik yang terjadi di atas komponen anak; KartuPanel meneruskannya.
 *
 * Jalankan: java -cp "out;lib/mysql-connector-j-8.0.33.jar;lib/zxing-core.jar" tellink.TesKlikSertifikat
 */
public final class TesKlikSertifikat {

    private static int lulus = 0;
    private static int total = 0;

    private TesKlikSertifikat() { }

    private static void cek(String nama, boolean ok) {
        total++;
        if (ok) {
            lulus++;
            System.out.println("  [OK] " + nama);
        } else {
            System.out.println("  [GAGAL] " + nama);
        }
    }

    public static void main(String[] args) throws Exception {
        tellink.util.MigrasiBasisData.terapkan();
        String[][] akun = {
            { "budi@student.ac.id", "rahasia_budi", "Mahasiswa" },
            { "andi@student.ac.id", "rahasia_andi", "Ketua" },
            { "rizky@student.ac.id", "rahasia_rizky", "Pengurus" },
            { "nina@student.ac.id", "rahasia_nina", "Mahasiswa2" },
        };
        for (String[] a : akun) {
            try {
                // Keempat akun kini memiliki sertifikat demo di seed
                // (termasuk Rizky/Pengurus), jadi klik kartu diuji nyata.
                ujiMode(a[0], a[1], a[2], true);
            } catch (Throwable t) {
                cek(a[2] + " (" + a[0] + ") selesai tanpa exception", false);
                t.printStackTrace();
            }
        }
        System.out.println("HASIL: " + lulus + "/" + total
                + " pemeriksaan klik sertifikat lulus.");
        System.exit(lulus == total ? 0 : 1);
    }

    private static void ujiMode(final String email, final String sandi,
            final String label, final boolean punyaSertifikat) throws Exception {
        final Sesi sesi = new Sesi();
        String kode = AuthController.tahapKredensial(sesi, email, sandi);
        AuthController.tahapVerifikasi(sesi, email, kode);
        final tellink.bingkai.BingkaiUtama[] wadah = new tellink.bingkai.BingkaiUtama[1];
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override public void run() {
                try {
                    tellink.bingkai.BingkaiUtama b =
                            new tellink.bingkai.BingkaiUtama(sesi);
                    b.setSize(1266, 845);
                    b.setVisible(true);
                    wadah[0] = b;
                } catch (Throwable t) {
                    t.printStackTrace();
                }
            }
        });
        final tellink.bingkai.BingkaiUtama b = wadah[0];
        if (b == null) {
            cek(label + ": bingkai utama terbentuk", false);
            return;
        }
        try {
            // Tunggu bingkai stabil.
            Thread.sleep(400);

            // 1) tampilkan P009 (refresh berjalan async via TugasLatar/SwingWorker).
            SwingUtilities.invokeAndWait(new Runnable() {
                @Override public void run() {
                    b.tampilkan("P009", null);
                    b.validate();
                }
            });
            // Tunggu di LUAR EDT agar SwingWorker.done() bisa berjalan di EDT.
            tungguSertifikat(b, punyaSertifikat, 2000);

            final boolean[] hasil = new boolean[4];
            SwingUtilities.invokeAndWait(new Runnable() {
                @Override public void run() {
                    b.validate();
                    hasil[0] = layarTerlihat(b.getContentPane()).equals("P009");
                    JLabel labelNama = cariLabelNamaSertifikat(b.getContentPane());
                    hasil[1] = punyaSertifikat ? labelNama != null
                            : cariTeks(b.getContentPane(), "Belum ada badge");
                    if (punyaSertifikat && labelNama != null) {
                        // Klik TEPAT pada teks (komponen anak kartu) untuk regresi
                        // penerusan klik KartuPanel.
                        long kini = System.currentTimeMillis();
                        labelNama.dispatchEvent(new MouseEvent(labelNama,
                                MouseEvent.MOUSE_CLICKED, kini, 0,
                                Math.max(1, labelNama.getWidth() / 2),
                                Math.max(1, labelNama.getHeight() / 2),
                                1, false));
                        b.validate();
                    }
                }
            });

            // Beri waktu P010 memuat detail (juga async).
            if (punyaSertifikat) {
                tungguDetailP010(b, 2000);
            }

            SwingUtilities.invokeAndWait(new Runnable() {
                @Override public void run() {
                    b.validate();
                    hasil[2] = punyaSertifikat
                            ? layarTerlihat(b.getContentPane()).equals("P010")
                            : layarTerlihat(b.getContentPane()).equals("P009");
                    hasil[3] = !punyaSertifikat
                            || cariTeks(b.getContentPane(), "Basket 3v3")
                            || cariTeks(b.getContentPane(), "SERTIFIKAT");
                }
            });
            cek(label + ": P009 tampil", hasil[0]);
            cek(label + ": label nama sertifikat ditemukan", hasil[1]);
            cek(label + ": klik pada TEKS kartu membuka P010", hasil[2]);
            cek(label + ": P010 memuat keterangan sertifikat", hasil[3]);
        } finally {
            SwingUtilities.invokeAndWait(new Runnable() {
                @Override public void run() { b.dispose(); }
            });
        }
    }

    /** Tunggu sampai P009 selesai memuat (di luar EDT agar callback EDT bisa jalan). */
    private static void tungguSertifikat(final tellink.bingkai.BingkaiUtama b,
            final boolean punyaSertifikat, int batasMs) throws Exception {
        long batas = System.currentTimeMillis() + batasMs;
        while (System.currentTimeMillis() < batas) {
            final boolean[] siap = new boolean[] { false };
            SwingUtilities.invokeAndWait(new Runnable() {
                @Override public void run() {
                    b.validate();
                    if (punyaSertifikat) {
                        siap[0] = cariLabelNamaSertifikat(b.getContentPane()) != null;
                    } else {
                        siap[0] = cariTeks(b.getContentPane(), "Belum ada badge");
                    }
                }
            });
            if (siap[0]) return;
            Thread.sleep(100);
        }
    }

    /** Tunggu sampai P010 tampil dan detailnya termuat (di luar EDT). */
    private static void tungguDetailP010(final tellink.bingkai.BingkaiUtama b, int batasMs)
            throws Exception {
        long batas = System.currentTimeMillis() + batasMs;
        while (System.currentTimeMillis() < batas) {
            final boolean[] siap = new boolean[] { false };
            SwingUtilities.invokeAndWait(new Runnable() {
                @Override public void run() {
                    b.validate();
                    siap[0] = layarTerlihat(b.getContentPane()).equals("P010")
                            && (cariTeks(b.getContentPane(), "Basket 3v3")
                                || cariTeks(b.getContentPane(), "SERTIFIKAT"));
                }
            });
            if (siap[0]) return;
            Thread.sleep(100);
        }
    }

    /**
     * Kode layar yang sedang terlihat. Layar asli dibungkus PanelTransisi
     * pada CardLayout; karena itu dicari PanelTransisi yang visible lalu
     * layar di dalamnya. Cadangan: teks header bingkai.
     */
    private static String layarTerlihat(Container akar) {
        ArrayDeque<Component> antre = new ArrayDeque<Component>();
        antre.add(akar);
        while (!antre.isEmpty()) {
            Component c = antre.poll();
            if (c instanceof javax.swing.JPanel && c.isVisible()
                    && c instanceof Container
                    && c.getClass().getSimpleName().equals("PanelTransisi")) {
                for (Component anak : ((Container) c).getComponents()) {
                    if (anak instanceof Layar) {
                        return ((Layar) anak).kodeLayar();
                    }
                }
            }
            if (c instanceof Container) {
                for (Component anak : ((Container) c).getComponents()) {
                    antre.add(anak);
                }
            }
        }
        if (cariTeks(akar, "Sertifikat & Badge")) return "P009";
        if (cariTeks(akar, "Detail Sertifikat")) return "P010";
        return "";
    }

    /** Label pertama yang teksnya memuat nama sertifikat. */
    private static JLabel cariLabelNamaSertifikat(Container akar) {
        ArrayDeque<Component> antre = new ArrayDeque<Component>();
        antre.add(akar);
        while (!antre.isEmpty()) {
            Component c = antre.poll();
            if (c instanceof JLabel) {
                String t = ((JLabel) c).getText();
                if (t != null && t.contains("Basket 3v3")) return (JLabel) c;
            }
            if (c instanceof Container) {
                for (Component anak : ((Container) c).getComponents()) {
                    antre.add(anak);
                }
            }
        }
        return null;
    }

    /** Apakah ada label yang teksnya memuat potongan tertentu. */
    private static boolean cariTeks(Container akar, String potongan) {
        ArrayDeque<Component> antre = new ArrayDeque<Component>();
        antre.add(akar);
        while (!antre.isEmpty()) {
            Component c = antre.poll();
            if (c instanceof JLabel) {
                String t = ((JLabel) c).getText();
                if (t != null && t.contains(potongan)) return true;
            }
            if (c instanceof Container) {
                for (Component anak : ((Container) c).getComponents()) {
                    antre.add(anak);
                }
            }
        }
        return false;
    }
}
