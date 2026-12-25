package tellink;

import java.awt.image.BufferedImage;
import java.io.File;
import java.lang.reflect.Field;

import javax.imageio.ImageIO;
import javax.swing.JButton;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import tellink.boundary.HalamanLogin;
import tellink.control.AuthController;
import tellink.sesi.Sesi;

/**
 * TangkapUi — harness kecil untuk mengambil tangkapan layar HalamanLogin
 * (tahap 1 & 2) dan HalamanUtamaUKM (P002) agar perbaikan tata letak
 * dapat diverifikasi secara visual.
 *
 * Argumen: [folder] [ukuranLogin WxH] [ukuranBingkai WxH]
 */
public final class TangkapUi {

    private TangkapUi() { }

    public static void main(String[] args) throws Exception {
        final String folder = args.length > 0 ? args[0] : "screenshots-ui";
        final String ukuranLogin = args.length > 1 ? args[1] : "1200x870";
        final String ukuranBingkai = args.length > 2 ? args[2] : "1240x780";
        new File(folder).mkdirs();

        // ---------- HalamanLogin: tahap 1 ----------
        final Sesi sesi = new Sesi();
        final javax.swing.JFrame[] loginHolder = new javax.swing.JFrame[1];
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override public void run() {
                HalamanLogin l = new HalamanLogin(sesi, new Runnable() {
                    @Override public void run() { }
                });
                ukuran(l, ukuranLogin);
                l.setVisible(true);
                loginHolder[0] = l;
            }
        });
        Thread.sleep(600);
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override public void run() {
                resetGulung(loginHolder[0].getContentPane());
                tangkap(loginHolder[0], folder + "/login-tahap1.png");
            }
        });

        // ---------- HalamanLogin: tahap 2 (isi kredensial + klik) ----------
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override public void run() {
                try {
                    JTextField email = (JTextField) ambil(loginHolder[0], "kolomEmail");
                    JPasswordField sandi = (JPasswordField) ambil(loginHolder[0], "kolomSandi");
                    JButton masuk = (JButton) ambil(loginHolder[0], "tombolMasuk");
                    email.setText("budi@student.ac.id");
                    sandi.setText("rahasia_budi");
                    masuk.doClick();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
        Thread.sleep(600);
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override public void run() {
                resetGulung(loginHolder[0].getContentPane());
                tangkap(loginHolder[0], folder + "/login-tahap2.png");
            }
        });
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override public void run() { loginHolder[0].dispose(); }
        });

        // ---------- Home P002 via BingkaiUtama ----------
        String kode = AuthController.tahapKredensial(sesi, "budi@student.ac.id", "rahasia_budi");
        AuthController.tahapVerifikasi(sesi, "budi@student.ac.id", kode);
        final tellink.bingkai.BingkaiUtama[] bingkai = new tellink.bingkai.BingkaiUtama[1];
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override public void run() {
                tellink.bingkai.BingkaiUtama b = new tellink.bingkai.BingkaiUtama(sesi);
                ukuran(b, ukuranBingkai);
                b.setVisible(true);
                bingkai[0] = b;
            }
        });
        Thread.sleep(500);
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override public void run() { bingkai[0].tampilkan("P002", null); }
        });
        Thread.sleep(900);
        // pastikan tampilan di posisi paling atas (hero terlihat)
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override public void run() {
                javax.swing.JScrollPane sp = cariGulung(bingkai[0].getContentPane());
                if (sp != null) {
                    sp.getViewport().setViewPosition(new java.awt.Point(0, 0));
                }
            }
        });
        Thread.sleep(600);
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override public void run() {
                resetGulung(bingkai[0].getContentPane());
                tangkap(bingkai[0], folder + "/home-p002.png");
            }
        });
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override public void run() { bingkai[0].dispose(); }
        });

        System.out.println("Selesai.");
        System.exit(0);
    }

    private static void ukuran(javax.swing.JFrame f, String teks) {
        try {
            String[] bagian = teks.split("x");
            f.setSize(Integer.parseInt(bagian[0]), Integer.parseInt(bagian[1]));
        } catch (Exception e) {
            // biarkan ukuran bawaan
        }
    }

    /** Cari JScrollPane pertama di dalam hierarki. */
    private static javax.swing.JScrollPane cariGulung(java.awt.Container c) {
        for (java.awt.Component anak : c.getComponents()) {
            if (anak instanceof javax.swing.JScrollPane) {
                return (javax.swing.JScrollPane) anak;
            }
            if (anak instanceof java.awt.Container) {
                javax.swing.JScrollPane hasil = cariGulung((java.awt.Container) anak);
                if (hasil != null) return hasil;
            }
        }
        return null;
    }

    private static Object ambil(Object target, String nama) throws Exception {
        Class<?> k = target.getClass();
        while (k != null) {
            try {
                Field f = k.getDeclaredField(nama);
                f.setAccessible(true);
                return f.get(target);
            } catch (NoSuchFieldException e) {
                k = k.getSuperclass();
            }
        }
        throw new NoSuchFieldException(nama);
    }

    private static void resetGulung(java.awt.Container akar) {
        if (akar == null) return;
        for (java.awt.Component c : akar.getComponents()) {
            if (c instanceof javax.swing.JScrollPane) {
                javax.swing.JViewport v = ((javax.swing.JScrollPane) c).getViewport();
                if (v != null) v.setViewPosition(new java.awt.Point(0, 0));
                javax.swing.JScrollBar sb = ((javax.swing.JScrollPane) c).getVerticalScrollBar();
                if (sb != null) sb.setValue(sb.getMinimum());
            }
            if (c instanceof java.awt.Container) resetGulung((java.awt.Container) c);
        }
    }

    private static void tangkap(javax.swing.JFrame frame, String nama) {
        try {
            frame.validate();
            java.awt.Container c = frame.getContentPane();
            int w = c.getWidth();
            int h = c.getHeight();
            if (w <= 0 || h <= 0) {
                w = frame.getWidth();
                h = frame.getHeight();
            }
            BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
            java.awt.Graphics2D g = img.createGraphics();
            g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
                    java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(new java.awt.Color(0xFF, 0xF5, 0xF5));
            g.fillRect(0, 0, w, h);
            c.paint(g);
            g.dispose();
            ImageIO.write(img, "png", new File(nama));
            System.out.println("Tersimpan: " + nama + " (" + w + "x" + h + ")");
        } catch (Throwable t) {
            System.out.println("Gagal menyimpan " + nama + ": " + t);
        }
    }
}