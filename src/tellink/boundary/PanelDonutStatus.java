package tellink.boundary;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;

import javax.swing.JPanel;

/**
 * Panel kustom P015: donut chart sebaran status pendaftaran.
 *
 * <p>Menerima data lewat konstruktor (total, nilai per segmen, warna per
 * segmen, label tengah) dan hanya menggambar dari data itu. Tidak memanggil
 * controller/DB. Urutan segmen digambar searah jarum jam mulai dari atas
 * (-90°). Total 0 menggambar cincin abu kosong tanpa pembagian nol.</p>
 */
public class PanelDonutStatus extends JPanel {

    private static final long serialVersionUID = 1L;

    private final int total;
    private final int[] nilai;
    private final Color[] warna;
    private final String labelTengah;

    public PanelDonutStatus(int total, int[] nilai, Color[] warna, String labelTengah) {
        setOpaque(false);
        this.total = Math.max(0, total);
        this.nilai = nilai == null ? new int[0] : nilai.clone();
        this.warna = warna == null ? new Color[0] : warna.clone();
        this.labelTengah = labelTengah == null ? "" : labelTengah;
    }

    /** Jumlah segmen data (dipakai asersi tes). */
    public int jumlahSegmen() {
        return nilai.length;
    }

    /** Total pendaftar yang ditulis di tengah donut. */
    public int total() {
        return total;
    }

    @Override public Dimension getPreferredSize() {
        return new Dimension(180, 180);
    }

    @Override public Dimension getMinimumSize() {
        return new Dimension(140, 140);
    }

    @Override protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        int sisi = Math.max(1, Math.min(w, h) - 10);
        int cx = w / 2;
        int cy = h / 2;
        float tebal = Math.max(14f, sisi * 0.17f);
        double r = sisi / 2.0 - tebal / 2.0;
        int kotak = (int) Math.round(r * 2);

        g2.setStroke(new BasicStroke(tebal, BasicStroke.CAP_BUTT,
                BasicStroke.JOIN_MITER));
        // cincin dasar abu (juga dipakai saat total = 0)
        g2.setColor(Ui.GRAFIK_TRACK);
        g2.draw(new Arc2D.Double(cx - r, cy - r, kotak, kotak, 0, 360,
                Arc2D.OPEN));

        if (total > 0) {
            // Arc2D: 90° = atas; extent negatif = searah jarum jam.
            double mulai = 90.0;
            for (int i = 0; i < nilai.length && i < warna.length; i++) {
                if (nilai[i] <= 0) continue;
                double luasan = -360.0 * nilai[i] / total;
                g2.setColor(warna[i]);
                g2.draw(new Arc2D.Double(cx - r, cy - r, kotak, kotak,
                        mulai, luasan, Arc2D.OPEN));
                mulai += luasan;
            }
        }

        // angka total di tengah
        String angka = String.valueOf(total);
        g2.setFont(Ui.font(26f, Font.BOLD));
        g2.setColor(total == 0 ? Ui.ABU_TEKS : Ui.TEKS);
        FontMetrics fa = g2.getFontMetrics();
        g2.drawString(angka, cx - fa.stringWidth(angka) / 2,
                (cy - 14) + (fa.getAscent() - fa.getDescent()) / 2);

        // label di bawah angka
        g2.setFont(Ui.font(10.5f, Font.BOLD));
        g2.setColor(Ui.ABU_TEKS);
        FontMetrics fl = g2.getFontMetrics();
        g2.drawString(labelTengah, cx - fl.stringWidth(labelTengah) / 2,
                (cy + 14) + (fl.getAscent() - fl.getDescent()) / 2);
        g2.dispose();
    }
}
