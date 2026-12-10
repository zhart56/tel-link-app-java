package tellink;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;

import javax.imageio.ImageIO;
import javax.swing.SwingUtilities;

import tellink.boundary.Layar;
import tellink.control.AuthController;
import tellink.sesi.Sesi;

/**
 * AmbangSurvey — tangkapan layar tiga langkah wizard survey minat (P013)
 * untuk pemeriksaan visual. Jalankan:
 * java -cp "out;lib/mysql-connector-j-8.0.33.jar" tellink.AmbangSurvey [folder]
 */
public final class AmbangSurvey {

    private AmbangSurvey() { }

    public static void main(String[] args) throws Exception {
        tellink.util.MigrasiBasisData.terapkan();
        final String folder = args.length > 0 ? args[0] : "screenshots";
        new File(folder).mkdirs();

        Sesi sesi = new Sesi();
        String kode = AuthController.tahapKredensial(sesi,
                "budi@student.ac.id", "rahasia_budi");
        AuthController.tahapVerifikasi(sesi, "budi@student.ac.id", kode);
        final Sesi sesiFinal = sesi;
        final File folderFinal = new File(folder);

        SwingUtilities.invokeAndWait(new Runnable() {
            @Override public void run() {
                tellink.bingkai.BingkaiUtama b = null;
                try {
                    b = new tellink.bingkai.BingkaiUtama(sesiFinal);
                    b.setVisible(true);
                    b.tampilkan("P013", null);
                    Layar layar = cari(b.getContentPane(), "P013");
                    if (layar == null) throw new IllegalStateException("P013 tidak ditemukan");
                    layar.refresh(null);
                    Thread.sleep(400);
                    for (int l = 1; l <= 3; l++) {
                        Object langsung = layar;
                        langsung.getClass(); // sama objek
                        tellink.boundary.HalamanPertanyaanSurvey wizard =
                                (tellink.boundary.HalamanPertanyaanSurvey) layar;
                        wizard.paksaLangkah(l);
                        Thread.sleep(400);
                        simpan(b, "P013-langkah" + l, folderFinal);
                    }
                    b.dispose();
                    System.out.println("Selesai: P013-langkah1..3");
                } catch (Throwable t) {
                    t.printStackTrace();
                    if (b != null) b.dispose();
                }
            }
        });
    }

    private static Layar cari(java.awt.Container akar, String kode) {
        for (java.awt.Component c : akar.getComponents()) {
            if (c instanceof Layar && kode.equals(((Layar) c).kodeLayar())) {
                return (Layar) c;
            }
            if (c instanceof java.awt.Container) {
                Layar hasil = cari((java.awt.Container) c, kode);
                if (hasil != null) return hasil;
            }
        }
        return null;
    }

    private static void simpan(javax.swing.JFrame frame, String kode, File folder) {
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
            g.setColor(new java.awt.Color(0xF4, 0xF5, 0xF7));
            g.fillRect(0, 0, w, h);
            frame.getContentPane().paint(g);
            g.dispose();
            ImageIO.write(img, "png", new File(folder, kode + ".png"));
            System.out.println("tersimpan: " + kode + ".png (" + w + "x" + h + ")");
        } catch (Throwable t) {
            System.out.println("gagal menyimpan " + kode + ": " + t);
        }
    }
}
