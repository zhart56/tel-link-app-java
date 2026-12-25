package tellink;

import java.awt.image.BufferedImage;
import java.io.File;

import javax.imageio.ImageIO;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import tellink.boundary.HalamanLogin;
import tellink.sesi.Sesi;

/**
 * AmbangLogin — menyimpan tangkapan layar halaman login (P001) pada
 * kedua tahap (kredensial & verifikasi OTP) untuk pemeriksaan visual.
 *
 * <p>Jalankan: java -cp "out;lib/mysql-connector-j-8.0.33.jar" tellink.AmbangLogin [folder]</p>
 */
public final class AmbangLogin {

    private static HalamanLogin loginRef;

    private AmbangLogin() { }

    public static void main(String[] args) throws Exception {
        tellink.util.MigrasiBasisData.terapkan();
        final String folder = args.length > 0 ? args[0] : "screenshots";
        new File(folder).mkdirs();
        final int wFrame = args.length >= 3 ? Integer.parseInt(args[1]) : 0;
        final int hFrame = args.length >= 3 ? Integer.parseInt(args[2]) : 0;

        SwingUtilities.invokeAndWait(new Runnable() {
            @Override public void run() {
                try {
                    loginRef = new HalamanLogin(new Sesi(), new Runnable() {
                        @Override public void run() { }
                    });
                    if (wFrame > 0 && hFrame > 0) {
                        loginRef.setSize(wFrame, hFrame);
                    }
                    loginRef.setVisible(true);
                    Thread.sleep(500);
                    simpan(loginRef, new File(folder, "P001.png"));

                    // ---- tahap 2: isi kredensial demo lalu masuk tahap OTP ----
                    isiKredensial();
                    Thread.sleep(700);
                    simpan(loginRef, new File(folder, "P001b-otp.png"));

                    loginRef.dispose();
                } catch (Throwable t) {
                    t.printStackTrace();
                }
            }
        });
    }

    /** Mengisi field tahap 1 lalu menekan tombol Masuk. */
    private static void isiKredensial() throws Exception {
        JTextField email = (JTextField) ambil("kolomEmail");
        JPasswordField sandi = (JPasswordField) ambil("kolomSandi");
        JButton masuk = (JButton) ambil("tombolMasuk");
        if (email == null || sandi == null || masuk == null) {
            System.out.println("field tahap 1 tidak ditemukan");
            return;
        }
        email.setText("budi@student.ac.id");
        sandi.setText("rahasia_budi");
        masuk.doClick();
    }

    /** Ambil field HalamanLogin berdasarkan nama. */
    private static Object ambil(String nama) throws Exception {
        for (java.lang.reflect.Field f : HalamanLogin.class.getDeclaredFields()) {
            if (f.getName().equals(nama)) {
                f.setAccessible(true);
                return f.get(loginRef);
            }
        }
        return null;
    }

    private static void simpan(JFrame frame, File file) {
        try {
            frame.validate();
            int w = frame.getContentPane().getWidth();
            int h = frame.getContentPane().getHeight();
            if (w <= 0 || h <= 0) {
                w = frame.getWidth();
                h = frame.getHeight();
            }
            BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
            java.awt.Graphics2D g = img.createGraphics();
            g.setColor(new java.awt.Color(0xFF, 0xF5, 0xF5));
            g.fillRect(0, 0, w, h);
            frame.getContentPane().paint(g);
            g.dispose();
            ImageIO.write(img, "png", file);
            System.out.println("tersimpan: " + file.getName() + " (" + w + "x" + h + ")");
        } catch (Throwable t) {
            System.out.println("gagal menyimpan " + file.getName() + ": " + t);
        }
    }
}