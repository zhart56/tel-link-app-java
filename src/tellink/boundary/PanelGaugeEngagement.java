package tellink.boundary;

import java.awt.BasicStroke;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;

import javax.swing.JPanel;

/**
 * Panel kustom P015: gauge busur 270° untuk engagement (snapshot analytics).
 *
 * <p>Menerima nilai (boleh null) dan teks tengah yang sudah diformat lewat
 * konstruktor. Nilai di-clamp 0–100. Bila nilai null, tidak ada busur yang
 * digambar (hanya "—" di tengah) agar tidak terlihat seperti data palsu.</p>
 */
public class PanelGaugeEngagement extends JPanel {

    private static final long serialVersionUID = 1L;

    private final Double nilai;
    private final String teksTengah;

    public PanelGaugeEngagement(Double nilai, String teksTengah) {
        setOpaque(false);
        this.nilai = nilai;
        this.teksTengah = teksTengah == null ? "\u2014" : teksTengah;
    }

    /** Nilai engagement yang digambar (boleh null). */
    public Double nilai() {
        return nilai;
    }

    @Override public Dimension getPreferredSize() {
        return new Dimension(200, 150);
    }

    @Override public Dimension getMinimumSize() {
        return new Dimension(150, 130);
    }

    @Override protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        int cx = w / 2;
        int cy = h / 2;

        if (nilai != null) {
            double persen = Math.max(0, Math.min(100, nilai.doubleValue()));
            float tebal = 14f;
            int sisi = Math.max(1, Math.min(w, h) - 16);
            double r = sisi / 2.0 - tebal / 2.0;
            int kotak = (int) Math.round(r * 2);
            g2.setStroke(new BasicStroke(tebal, BasicStroke.CAP_ROUND,
                    BasicStroke.JOIN_ROUND));
            // busur latar 270°: mulai kiri-bawah (225° Arc2D) searah
            // jarum jam hingga kanan-bawah, celah 90° di dasar.
            g2.setColor(Ui.GRAFIK_TRACK);
            g2.draw(new Arc2D.Double(cx - r, cy - r, kotak, kotak,
                    225, -270, Arc2D.OPEN));
            if (persen > 0) {
                g2.setColor(Ui.MERAH_TELKOM);
                g2.draw(new Arc2D.Double(cx - r, cy - r, kotak, kotak,
                        225, -270.0 * persen / 100.0, Arc2D.OPEN));
            }
        }

        boolean kosong = nilai == null;
        g2.setFont(Ui.font(kosong ? 28f : 26f, Font.BOLD));
        g2.setColor(kosong ? Ui.ABU_TEKS : Ui.TEKS);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(teksTengah, cx - fm.stringWidth(teksTengah) / 2,
                cy + (fm.getAscent() - fm.getDescent()) / 2);
        g2.dispose();
    }
}
