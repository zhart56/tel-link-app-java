package tellink;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayDeque;

import javax.imageio.ImageIO;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import tellink.control.AuthController;
import tellink.sesi.Sesi;

/**
 * AmbangKeadaan2 — tangkapan keadaan khusus yang belum ada pandannya:
 * P002 kata kunci tanpa hasil, P013 langkah 2 & 3 (setelah animasi),
 * tab Media Sosial P011, P007/P010 tidak ditemukan (404).
 * Jeda tunggu selalu di luar EDT agar animasi transisi selesai.
 *
 * Jalankan: java -cp "out;lib/mysql-connector-j-8.0.33.jar;lib/zxing-core.jar" tellink.AmbangKeadaan2 [folder]
 */
public final class AmbangKeadaan2 {

    private AmbangKeadaan2() { }

    public static void main(String[] args) throws Exception {
        tellink.util.MigrasiBasisData.terapkan();
        final File folder = new File(args.length > 0 ? args[0] : "screenshots-ui");
        folder.mkdirs();

        // --- Budi: P002 kosong, P013 langkah 2/3, P007 404 ---
        tellink.bingkai.BingkaiUtama budi = bingkaiBaru(
                "budi@student.ac.id", "rahasia_budi");
        if (budi != null) {
            try {
                tampilkan(budi, "P002", null);
                SwingUtilities.invokeAndWait(new Runnable() {
                    @Override public void run() {
                        Container panel = panelTerlihat(budi.getContentPane(), "P002");
                        if (panel == null) { System.out.println("panel P002 tidak terlihat"); return; }
                        JTextField cari = cariPertama(panel, JTextField.class);
                        JButton cariBtn = cariTombol(panel, JButton.class, "Cari");
                        if (cari != null) cari.setText("zzzz-tidak-ada");
                        if (cariBtn != null) cariBtn.doClick();
                    }
                });
                Thread.sleep(2200);
                simpanDiEdt(budi, new File(folder, "P002-kosong-mahasiswa.png"));

                tampilkan(budi, "P013", null);
                SwingUtilities.invokeAndWait(new Runnable() {
                    @Override public void run() {
                        Container panel = panelTerlihat(budi.getContentPane(), "P013");
                        if (panel == null) { System.out.println("panel P013 tidak terlihat"); return; }
                        JComboBox<?> combo = cariPertama(panel, JComboBox.class);
                        if (combo != null && combo.getItemCount() > 3) {
                            combo.setSelectedIndex(3);
                        }
                        JRadioButton radio = cariTombol(panel,
                                JRadioButton.class, "Mengembangkan skill");
                        if (radio != null) radio.doClick();
                    }
                });
                Thread.sleep(700);
                klikTombolDiPanel(budi, "P013", "Lanjut");
                Thread.sleep(2500);
                simpanDiEdt(budi, new File(folder, "P013-langkah2-mahasiswa.png"));

                SwingUtilities.invokeAndWait(new Runnable() {
                    @Override public void run() {
                        Container panel = panelTerlihat(budi.getContentPane(), "P013");
                        if (panel == null) return;
                        JCheckBox cek = cariPertama(panel, JCheckBox.class);
                        if (cek != null) cek.doClick();
                    }
                });
                klikTombolDiPanel(budi, "P013", "Lanjut");
                Thread.sleep(2500);
                simpanDiEdt(budi, new File(folder, "P013-langkah3-mahasiswa.png"));

                tampilkan(budi, "P007", Integer.valueOf(9999));
                Thread.sleep(2200);
                simpanDiEdt(budi, new File(folder, "P007-404-mahasiswa.png"));
            } finally {
                SwingUtilities.invokeAndWait(new Runnable() {
                    @Override public void run() { budi.dispose(); }
                });
            }
        }

        // --- Andi: tab Media Sosial P011, P010 404 ---
        tellink.bingkai.BingkaiUtama andi = bingkaiBaru(
                "andi@student.ac.id", "rahasia_andi");
        if (andi != null) {
            try {
                tampilkan(andi, "P011", null);
                klikTombol(andi, "Media Sosial");
                Thread.sleep(2200);
                simpanDiEdt(andi, new File(folder, "P011-medsos-pengurus.png"));

                tampilkan(andi, "P010", Integer.valueOf(9999));
                Thread.sleep(2200);
                simpanDiEdt(andi, new File(folder, "P010-404-pengurus.png"));
            } finally {
                SwingUtilities.invokeAndWait(new Runnable() {
                    @Override public void run() { andi.dispose(); }
                });
            }
        }
        System.out.println("Selesai tangkapan keadaan khusus 2.");
    }

    private static tellink.bingkai.BingkaiUtama bingkaiBaru(
            final String email, final String sandi) throws Exception {
        Sesi sesi = new Sesi();
        String kode = AuthController.tahapKredensial(sesi, email, sandi);
        AuthController.tahapVerifikasi(sesi, email, kode);
        final tellink.bingkai.BingkaiUtama[] wadah =
                new tellink.bingkai.BingkaiUtama[1];
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override public void run() {
                try {
                    tellink.bingkai.BingkaiUtama b =
                            new tellink.bingkai.BingkaiUtama(sesi);
                    b.setVisible(true);
                    wadah[0] = b;
                } catch (Throwable t) {
                    t.printStackTrace();
                }
            }
        });
        Thread.sleep(800);
        return wadah[0];
    }

    private static void tampilkan(final tellink.bingkai.BingkaiUtama frame,
            final String kode, final Object arg) throws Exception {
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override public void run() {
                frame.tampilkan(kode, arg);
            }
        });
        Thread.sleep(600);
    }

    private static void klikTombol(final tellink.bingkai.BingkaiUtama frame,
            final String potongan) throws Exception {
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override public void run() {
                JButton b = cariTombol(frame.getContentPane(), JButton.class,
                        potongan);
                if (b != null) b.doClick();
                else System.out.println("tombol tidak ditemukan: " + potongan);
            }
        });
        Thread.sleep(400);
    }

    /** Klik tombol di dalam panel layar yang sedang terlihat saja. */
    private static void klikTombolDiPanel(final tellink.bingkai.BingkaiUtama frame,
            final String kode, final String potongan) throws Exception {
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override public void run() {
                Container panel = panelTerlihat(frame.getContentPane(), kode);
                JButton b = panel == null ? null
                        : cariTombol(panel, JButton.class, potongan);
                if (b != null) b.doClick();
                else System.out.println("tombol tidak ditemukan di " + kode
                        + ": " + potongan);
            }
        });
        Thread.sleep(400);
    }

    /** PanelTransisi yang terlihat untuk kode layar tertentu. */
    private static Container panelTerlihat(Container akar, String kode) {
        ArrayDeque<Component> antre = new ArrayDeque<Component>();
        antre.add(akar);
        while (!antre.isEmpty()) {
            Component c = antre.poll();
            if (c instanceof javax.swing.JPanel && c.isVisible()
                    && c instanceof Container
                    && c.getClass().getSimpleName().equals("PanelTransisi")) {
                for (Component anak : ((Container) c).getComponents()) {
                    if (anak instanceof tellink.boundary.Layar
                            && kode.equals(((tellink.boundary.Layar) anak).kodeLayar())) {
                        return (Container) c;
                    }
                }
            }
            if (c instanceof Container) {
                for (Component anak : ((Container) c).getComponents()) {
                    antre.add(anak);
                }
            }
        }
        return null;
    }

    private static void simpanDiEdt(final JFrame frame, final File berkas)
            throws Exception {
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override public void run() {
                simpan(frame, berkas);
            }
        });
    }

    private static <T extends Component> T cariPertama(Container akar, Class<T> tipe) {
        ArrayDeque<Component> antre = new ArrayDeque<Component>();
        antre.add(akar);
        while (!antre.isEmpty()) {
            Component c = antre.poll();
            if (tipe.isInstance(c) && c.isVisible()) return tipe.cast(c);
            if (c instanceof Container) {
                for (Component anak : ((Container) c).getComponents()) {
                    antre.add(anak);
                }
            }
        }
        return null;
    }

    private static <T extends Component> T cariTombol(Container akar,
            Class<T> tipe, String potongan) {
        ArrayDeque<Component> antre = new ArrayDeque<Component>();
        antre.add(akar);
        while (!antre.isEmpty()) {
            Component c = antre.poll();
            if (tipe.isInstance(c)) {
                String t = "";
                if (c instanceof JButton) t = ((JButton) c).getText();
                if (c instanceof JRadioButton) t = ((JRadioButton) c).getText();
                if (t != null && t.contains(potongan)) return tipe.cast(c);
            }
            if (c instanceof Container) {
                for (Component anak : ((Container) c).getComponents()) {
                    antre.add(anak);
                }
            }
        }
        return null;
    }

    private static void simpan(JFrame frame, File berkas) {
        try {
            frame.validate();
            int w = frame.getContentPane().getWidth();
            int h = frame.getContentPane().getHeight();
            if (w <= 0 || h <= 0) {
                w = frame.getWidth();
                h = frame.getHeight();
            }
            BufferedImage img = new BufferedImage(w, h,
                    BufferedImage.TYPE_INT_RGB);
            Graphics2D g = img.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(new Color(0xF4, 0xF5, 0xF7));
            g.fillRect(0, 0, w, h);
            frame.getContentPane().paint(g);
            g.dispose();
            ImageIO.write(img, "png", berkas);
            System.out.println("tersimpan: " + berkas.getName());
        } catch (Throwable t) {
            System.out.println("gagal menyimpan " + berkas.getName() + ": " + t);
        }
    }
}
