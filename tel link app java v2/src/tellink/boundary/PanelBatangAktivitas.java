package tellink.boundary;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import javax.swing.JPanel;

/**
 * Panel kustom P015: bar chart horizontal aktivitas UKM.
 *
 * <p>Menerima daftar batang (label, nilai, warna) lewat konstruktor, lalu
 * mengurutkan menurun dan menggambar dari data itu saja. Skala memakai nilai
 * maksimum dengan penjaga pembagian nol; setiap batang diikuti label nilai
 * angka di ujung kanannya.</p>
 */
public class PanelBatangAktivitas extends JPanel {

    private static final long serialVersionUID = 1L;

    /** Satu batang data: label teks, nilai angka, warna batang. */
    public static final class Batang {
        private final String label;
        private final int nilai;
        private final Color warna;

        public Batang(String label, int nilai, Color warna) {
            this.label = label == null ? "" : label;
            this.nilai = Math.max(0, nilai);
            this.warna = warna;
        }

        public String label() { return label; }
        public int nilai() { return nilai; }
        public Color warna() { return warna; }
    }

    private final List<Batang> baris = new ArrayList<Batang>();

    public PanelBatangAktivitas(List<Batang> data) {
        setOpaque(false);
        if (data != null) baris.addAll(data);
        Collections.sort(baris, new Comparator<Batang>() {
            @Override public int compare(Batang a, Batang b) {
                return Integer.compare(b.nilai, a.nilai);
            }
        });
    }

    /** Jumlah batang yang digambar (dipakai asersi tes). */
    public int jumlahBatang() {
        return baris.size();
    }

    @Override public Dimension getPreferredSize() {
        return new Dimension(300, Math.max(1, baris.size()) * 46 + 8);
    }

    @Override public Dimension getMinimumSize() {
        return new Dimension(200, Math.max(1, baris.size()) * 38 + 8);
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
        int n = baris.size();
        if (n == 0 || w <= 0 || h <= 0) {
            g2.dispose();
            return;
        }
        int maks = 1;
        for (Batang b : baris) maks = Math.max(maks, b.nilai);

        int rowH = Math.max(1, h / n);
        int labelW = (int) Math.round(Math.min(140, Math.max(92, w * 0.38)));
        int nilaiW = 36;
        int trackX = labelW + 8;
        int trackW = Math.max(24, w - trackX - nilaiW - 2);
        int tinggiBar = 14;
        Font fontLabel = Ui.font(12f);
        Font fontNilai = Ui.font(12f, Font.BOLD);

        for (int i = 0; i < n; i++) {
            Batang b = baris.get(i);
            int y = i * rowH;

            // label metrik di kiri (legenda teks warna batang)
            g2.setFont(fontLabel);
            g2.setColor(Ui.TEKS);
            FontMetrics fl = g2.getFontMetrics();
            g2.drawString(b.label, 0,
                    y + (rowH + fl.getAscent() - fl.getDescent()) / 2);

            // lintasan dan batang membulat
            int by = y + (rowH - tinggiBar) / 2;
            g2.setColor(Ui.ABU_SOFT);
            g2.fillRoundRect(trackX, by, trackW, tinggiBar,
                    tinggiBar, tinggiBar);
            int barW = (int) Math.round(trackW * (double) b.nilai / maks);
            if (b.nilai > 0 && barW > 0) {
                barW = Math.min(trackW, Math.max(barW, 4));
                g2.setColor(b.warna == null ? Ui.ABU_TEKS : b.warna);
                g2.fillRoundRect(trackX, by, barW, tinggiBar,
                        tinggiBar, tinggiBar);
            }

            // label nilai di ujung kanan batang
            String teksNilai = String.valueOf(b.nilai);
            g2.setFont(fontNilai);
            g2.setColor(Ui.TEKS);
            FontMetrics fn = g2.getFontMetrics();
            int nilaiX = trackX + (b.nilai > 0 && barW > 0 ? barW : 0) + 6;
            int maksX = w - fn.stringWidth(teksNilai);
            if (nilaiX > maksX) nilaiX = maksX;
            g2.drawString(teksNilai, nilaiX,
                    y + (rowH + fn.getAscent() - fn.getDescent()) / 2);
        }
        g2.dispose();
    }
}
