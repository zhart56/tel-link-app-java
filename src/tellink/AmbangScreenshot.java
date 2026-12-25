package tellink;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.lang.reflect.Field;

import javax.imageio.ImageIO;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

import tellink.boundary.Layar;
import tellink.control.AuthController;
import tellink.sesi.Sesi;

/**
 * AmbangScreenshot — menyimpan tangkapan layar tiap layar P002-P017
 * ke berkas PNG untuk pemeriksaan visual tampilan (NFR-04).
 *
 * <p>Jalankan: java -cp "out;lib/mysql-connector-j-8.0.33.jar" tellink.AmbangScreenshot</p>
 */
public final class AmbangScreenshot {

    private AmbangScreenshot() { }

    public static void main(String[] args) throws Exception {
        tellink.util.MigrasiBasisData.terapkan();
        final String folder = args.length > 0 ? args[0] : "screenshots";
        new File(folder).mkdirs();
        final int wFrame = args.length >= 3 ? Integer.parseInt(args[1]) : 0;
        final int hFrame = args.length >= 3 ? Integer.parseInt(args[2]) : 0;

        // Empat mode: andi = Ketua UKM Basket ("-pengurus"),
        // budi = Mahasiswa, rizky = Pengurus UKM Basket ("-pengurus2"),
        // admin = Admin Aplikasi ("-admin", termasuk P018).
        String[] akun = { "andi@student.ac.id", "budi@student.ac.id",
                "rizky@student.ac.id", "admin@telkom.ac.id" };
        String[] sandi = { "rahasia_andi", "rahasia_budi", "rahasia_rizky",
                "rahasia_admin" };
        String[] peran = { "pengurus", "mahasiswa", "pengurus2", "admin" };

        int aMulai = 0, aAkhir = akun.length;
        if (args.length >= 4) { aMulai = Integer.parseInt(args[3]); aAkhir = aMulai + 1; }
        for (int a = aMulai; a < aAkhir; a++) {
            Sesi sesi = new Sesi();
            String kode = AuthController.tahapKredensial(sesi, akun[a], sandi[a]);
            AuthController.tahapVerifikasi(sesi, akun[a], kode);
            final Sesi sesiFinal = sesi;
            final File folderFinal = new File(folder);
            final String peranFinal = peran[a];
            // Buat bingkai + daftar layar di EDT, lalu tampilkan/tangkap satu
            // per satu dengan jeda DI LUAR EDT agar animasi transisi selesai
            // (sleep di EDT membekukan animasi di tengah fade).
            final tellink.bingkai.BingkaiUtama[] wadah =
                    new tellink.bingkai.BingkaiUtama[1];
            SwingUtilities.invokeAndWait(new Runnable() {
                @Override public void run() {
                    try {
                        tellink.bingkai.BingkaiUtama b =
                                new tellink.bingkai.BingkaiUtama(sesiFinal);
                        b.setVisible(true);
                        if (wFrame > 0 && hFrame > 0) {
                            b.setSize(wFrame, hFrame);
                            b.validate();
                        }
                        wadah[0] = b;
                    } catch (Throwable t) {
                        t.printStackTrace();
                    }
                }
            });
            if (wadah[0] == null) continue;
            final tellink.bingkai.BingkaiUtama b = wadah[0];
            String[] kodeLayar = {"P002","P003","P004","P005","P006","P007","P008","P009","P010","P011","P012","P013","P014","P015","P016","P017","P018"};
            for (final String kodeL : kodeLayar) {
                // lewati layar yang tidak relevan untuk peran ini
                if ("mahasiswa".equals(peranFinal) && ("P011".equals(kodeL) || "P015".equals(kodeL) || "P016".equals(kodeL) || "P017".equals(kodeL) || "P018".equals(kodeL))) continue;
                if (peranFinal.startsWith("pengurus") && "P018".equals(kodeL)) continue;
                SwingUtilities.invokeAndWait(new Runnable() {
                    @Override public void run() {
                        try {
                            b.tampilkan(kodeL, argumenUntuk(kodeL));
                        } catch (Throwable diabaikan) {
                            // layar tetap ditangkap walau refresh bermasalah
                        }
                        if ("P016".equals(kodeL)) {
                            klikKartuPertama(b.getContentPane());
                        }
                    }
                });
                                Thread.sleep(1200);
                SwingUtilities.invokeAndWait(new Runnable() {
                    @Override
                    public void run() {
                        resetGulung(b.getContentPane());
                        simpan(b, kodeL + "-" + peranFinal, folderFinal);
                    }
                });
            }
            SwingUtilities.invokeAndWait(new Runnable() {
                @Override public void run() {
                    b.dispose();
                }
            });
        }
        System.out.println("Selesai menyimpan tangkapan layar.");
    }

    /** Klik kartu pendaftar pertama pada P016 agar detail terisi. */
    private static void klikKartuPertama(java.awt.Container akar) {
        java.util.ArrayDeque<java.awt.Component> antre = new java.util.ArrayDeque<java.awt.Component>();
        antre.add(akar);
        while (!antre.isEmpty()) {
            java.awt.Component c = antre.poll();
            if (c instanceof javax.swing.JPanel
                    && c.getMouseListeners().length > 0
                    && c.getParent() instanceof javax.swing.JViewport) {
                c.dispatchEvent(new java.awt.event.MouseEvent(
                        c, java.awt.event.MouseEvent.MOUSE_CLICKED,
                        System.currentTimeMillis(), 0, 20, 20, 1, false));
                return;
            }
            if (c instanceof java.awt.Container) {
                for (java.awt.Component anak : ((java.awt.Container) c).getComponents()) {
                    antre.add(anak);
                }
            }
        }
    }

    /**
     * Argumen refresh per layar.
     *
     * <p>Untuk P004 dipilih UKM Fotografi (id 2) karena belum ada
     * pendaftar pada UKM tersebut di data contoh. UKM Basket (id 1)
     * sudah diikuti Budi sehingga membuka formulirnya memunculkan
     * dialog "sudah terdaftar" (perilaku bisnis yang benar) namun
     * memblokir pengambilan tangkapan layar.</p>
     */
    private static Object argumenUntuk(String kode) {
        if ("P003".equals(kode)) return Integer.valueOf(1);   // detail UKM Basket
        if ("P004".equals(kode)) return Integer.valueOf(2);   // formulir UKM Fotografi
        if ("P007".equals(kode)) return Integer.valueOf(1);   // detail event 1
        if ("P010".equals(kode)) return Integer.valueOf(1);   // detail sertifikat 1
        return null;
    }

    @SuppressWarnings("unchecked")
    private static java.util.List<Layar> kumpulkan(java.awt.Container akar) {
        java.util.List<Layar> hasil = new java.util.ArrayList<Layar>();
        for (java.awt.Component c : akar.getComponents()) {
            if (c instanceof Layar) {
                hasil.add((Layar) c);
            } else if (c instanceof java.awt.Container) {
                hasil.addAll(kumpulkan((java.awt.Container) c));
            }
        }
        return hasil;
    }

    /** Reset posisi gulir seluruh JScrollPane ke (0,0). */
    private static void resetGulung(java.awt.Container akar) {
        if (akar == null) return;
        for (java.awt.Component c : akar.getComponents()) {
            if (c instanceof javax.swing.JScrollPane) {
                javax.swing.JViewport v = ((javax.swing.JScrollPane) c).getViewport();
                if (v != null) v.setViewPosition(new java.awt.Point(0, 0));
                javax.swing.JScrollBar sb = ((javax.swing.JScrollPane) c).getVerticalScrollBar();
                if (sb != null) sb.setValue(sb.getMinimum());
            }
            if (c instanceof java.awt.Container) {
                resetGulung((java.awt.Container) c);
            }
        }
    }

    /** Menggambar komponen ke BufferedImage tanpa perlu gtk headless penuh. */
    private static void simpan(JFrame frame, String kode, File folder) {
        try {
            frame.validate();
            int w = frame.getContentPane().getWidth();
            int h = frame.getContentPane().getHeight();
            if (w <= 0 || h <= 0) {
                w = frame.getWidth();
                h = frame.getHeight();
            }
            BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = img.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(new Color(0xF4, 0xF5, 0xF7));
            g.fillRect(0, 0, w, h);
            frame.getContentPane().paint(g);
            g.dispose();
            ImageIO.write(img, "png", new File(folder, kode + ".png"));
        } catch (Throwable t) {
            System.out.println("gagal menyimpan " + kode + ": " + t);
        }
    }
}
