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
import javax.swing.JPasswordField;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import tellink.boundary.HalamanLogin;
import tellink.control.AuthController;
import tellink.sesi.Sesi;

/**
 * AmbangKeadaan — tangkapan layar keadaan khusus untuk mockup DPPL:
 * P001 error kredensial, pencarian P002 tanpa hasil, langkah 2-3 survey
 * P013, tab Media Sosial P011, serta keadaan 404 P007/P010.
 *
 * Jalankan: java -cp "out;lib/mysql-connector-j-8.0.33.jar;lib/zxing-core.jar" tellink.AmbangKeadaan [folder]
 */
public final class AmbangKeadaan {

    private AmbangKeadaan() { }

    public static void main(String[] args) throws Exception {
        tellink.util.MigrasiBasisData.terapkan();
        final File folder = new File(args.length > 0 ? args[0] : "screenshots-ui");
        folder.mkdirs();

        tangkapLoginError(folder);
        tangkapBudi(folder);
        tangkapAndi(folder);
        System.out.println("Selesai tangkapan keadaan khusus.");
    }

    /** P001 dengan kredensial salah (inline error). */
    private static void tangkapLoginError(final File folder) throws Exception {
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override public void run() {
                try {
                    HalamanLogin login = new HalamanLogin(new Sesi(),
                            new Runnable() {
                                @Override public void run() { }
                            });
                    login.setVisible(true);
                    JTextField email = (JTextField) ambilField(login, "kolomEmail");
                    JPasswordField sandi = (JPasswordField) ambilField(login, "kolomSandi");
                    JButton masuk = (JButton) ambilField(login, "tombolMasuk");
                    email.setText("budi@student.ac.id");
                    sandi.setText("sandi-salah");
                    masuk.doClick();
                    Thread.sleep(800);
                    simpan(login, new File(folder, "P001-error.png"));
                    login.dispose();
                } catch (Throwable t) {
                    t.printStackTrace();
                }
            }
        });
    }

    /** Keadaan khusus akun Budi: P002 kosong, P013 langkah 2-3, P007 404. */
    private static void tangkapBudi(final File folder) throws Exception {
        tellink.bingkai.BingkaiUtama frame = bingkaiBaru("budi@student.ac.id",
                "rahasia_budi");
        if (frame == null) return;
        try {
            // P002 pencarian tanpa hasil
            tampilkan(frame, "P002", null);
            SwingUtilities.invokeAndWait(new Runnable() {
                @Override public void run() {
                    JTextField cari = cariPertama(frame.getContentPane(),
                            JTextField.class);
                    if (cari != null) {
                        cari.setText("zzzz-tidak-ada");
                        cari.postActionEvent();
                    }
                }
            });
            Thread.sleep(1500);
            SwingUtilities.invokeAndWait(new Runnable() {
                @Override public void run() {
                    simpan(frame, new File(folder, "P002-kosong-mahasiswa.png"));
                }
            });

            // P013 langkah 2 lalu 3
            tampilkan(frame, "P013", null);
            SwingUtilities.invokeAndWait(new Runnable() {
                @Override public void run() {
                    JComboBox<?> combo = cariPertama(frame.getContentPane(),
                            JComboBox.class);
                    if (combo != null && combo.getItemCount() > 1) {
                        combo.setSelectedIndex(3);
                    }
                    JRadioButton radio = cariTombol(frame.getContentPane(),
                            JRadioButton.class, "Mengembangkan skill");
                    if (radio != null) radio.doClick();
                    JButton lanjut = cariTombol(frame.getContentPane(),
                            JButton.class, "Lanjut");
                    if (lanjut != null) lanjut.doClick();
                }
            });
            Thread.sleep(1800);
            SwingUtilities.invokeAndWait(new Runnable() {
                @Override public void run() {
                    simpan(frame, new File(folder, "P013-langkah2-mahasiswa.png"));
                    JCheckBox cek = cariPertama(frame.getContentPane(),
                            JCheckBox.class);
                    if (cek != null) cek.doClick();
                    JButton lanjut = cariTombol(frame.getContentPane(),
                            JButton.class, "Lanjut");
                    if (lanjut != null) lanjut.doClick();
                }
            });
            Thread.sleep(1800);
            SwingUtilities.invokeAndWait(new Runnable() {
                @Override public void run() {
                    simpan(frame, new File(folder, "P013-langkah3-mahasiswa.png"));
                }
            });

            // P007 tidak ditemukan
            tampilkan(frame, "P007", Integer.valueOf(9999));
            Thread.sleep(1500);
            SwingUtilities.invokeAndWait(new Runnable() {
                @Override public void run() {
                    simpan(frame, new File(folder, "P007-404-mahasiswa.png"));
                }
            });
        } finally {
            SwingUtilities.invokeAndWait(new Runnable() {
                @Override public void run() { frame.dispose(); }
            });
        }
    }

    /** Keadaan khusus akun Andi: tab Media Sosial P011, P010 404. */
    private static void tangkapAndi(final File folder) throws Exception {
        tellink.bingkai.BingkaiUtama frame = bingkaiBaru("andi@student.ac.id",
                "rahasia_andi");
        if (frame == null) return;
        try {
            tampilkan(frame, "P011", null);
            SwingUtilities.invokeAndWait(new Runnable() {
                @Override public void run() {
                    JButton tab = cariTombol(frame.getContentPane(),
                            JButton.class, "Media Sosial");
                    if (tab != null) tab.doClick();
                }
            });
            Thread.sleep(1500);
            SwingUtilities.invokeAndWait(new Runnable() {
                @Override public void run() {
                    simpan(frame, new File(folder, "P011-medsos-pengurus.png"));
                }
            });

            tampilkan(frame, "P010", Integer.valueOf(9999));
            Thread.sleep(1500);
            SwingUtilities.invokeAndWait(new Runnable() {
                @Override public void run() {
                    simpan(frame, new File(folder, "P010-404-pengurus.png"));
                }
            });
        } finally {
            SwingUtilities.invokeAndWait(new Runnable() {
                @Override public void run() { frame.dispose(); }
            });
        }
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
        Thread.sleep(600);
        return wadah[0];
    }

    private static void tampilkan(final tellink.bingkai.BingkaiUtama frame,
            final String kode, final Object arg) throws Exception {
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override public void run() {
                frame.tampilkan(kode, arg);
            }
        });
        Thread.sleep(700);
    }

    private static Object ambilField(Object pemilik, String nama) {
        try {
            java.lang.reflect.Field f = pemilik.getClass().getDeclaredField(nama);
            f.setAccessible(true);
            return f.get(pemilik);
        } catch (Exception e) {
            System.out.println("field tidak ditemukan: " + nama + " (" + e + ")");
            return null;
        }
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
            System.out.println("tersimpan: " + berkas.getName()
                    + " (" + w + "x" + h + ")");
        } catch (Throwable t) {
            System.out.println("gagal menyimpan " + berkas.getName() + ": " + t);
        }
    }
}
