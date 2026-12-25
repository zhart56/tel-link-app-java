package tellink.boundary;

import static tellink.boundary.UiKit.*;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.*;
import javax.swing.table.*;

public class UiTombolModern extends JButton {
    private static final long serialVersionUID = 1L;
    private Color warnaLatar;
    private Color warnahover;
    private final boolean terisi;
    private boolean tanpaBorder;
    private boolean hover;
    private boolean rataKiri;
    private boolean pil;
    private boolean titikAktif;
    private String ikon;

    public UiTombolModern(String teks, Color latar, Color teksWarna, boolean terisi) {
        super(teks);
        this.warnaLatar = latar;
        this.terisi = terisi;
        setFont(font(12.5f, Font.BOLD));
        setForeground(teksWarna);
        setOpaque(false);
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setUI(new BasicButtonUI());
        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
            @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
        });
    }

    /** Ubah warna latar tombol (dipakai untuk status aktif / nonaktif). */
    public void setWarnaLatar(Color c) {
        this.warnaLatar = c;
        repaint();
    }

    /** Ubah warna teks tombol. */
    public void setWarnaTeks(Color c) {
        setForeground(c);
        repaint();
    }

    /** Warna latar khusus saat kursor di atas tombol. */
    public void setWarnaHover(Color c) {
        this.warnahover = c;
        repaint();
    }

    /** Sembunyikan garis tepi tombol (untuk tombol navigasi). */
    public void setTanpaBorder(boolean nilai) {
        this.tanpaBorder = nilai;
        repaint();
    }

    /** Rata kiri (dipakai menu bilah sisi). */
    public void setRataKiri(boolean nilai) {
        this.rataKiri = nilai;
        repaint();
    }

    /** Bentuk pil penuh (lengkung = tinggi tombol). */
    public void setPil(boolean nilai) {
        this.pil = nilai;
        repaint();
    }

    /** Nama ikon garis yang digambar di kiri teks. */
    public void setIkon(String nama) {
        this.ikon = nama;
        repaint();
    }

    /** Titik merah kecil di ujung kanan (menu aktif, gaya referensi). */
    public void setTitikAktif(boolean nilai) {
        this.titikAktif = nilai;
        repaint();
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        int arc = pil ? h : 12;

        Color latar = warnaLatar;
        if (hover && isEnabled()) {
            latar = warnahover != null ? warnahover
                    : (terisi ? MERAH_TERANG
                            : (tanpaBorder ? new Color(0xFF, 0xFF, 0xFF, 34)
                                    : new Color(0xFD, 0xEC, 0xEA)));
        }
        if (!isEnabled()) {
            latar = terisi ? new Color(0xD8, 0xDA, 0xDE) : PUTIH;
        }

        if (terisi) {
            g2.setColor(latar);
            g2.fillRoundRect(0, 0, w - 1, h - 1, arc, arc);
        } else {
            g2.setColor(latar);
            g2.fillRoundRect(0, 0, w - 1, h - 1, arc, arc);
            if (!tanpaBorder) {
                g2.setColor(new Color(0xE0, 0xA0, 0xA0));
                g2.drawRoundRect(0, 0, w - 1, h - 1, arc, arc);
            }
        }

        g2.setFont(getFont());
        java.awt.FontMetrics fm = g2.getFontMetrics();
        Color warnaTeks = isEnabled() ? getForeground() : ABU_LEMBUT;
        g2.setColor(warnaTeks);
        int teksX;
        if (ikon != null && !ikon.isEmpty()) {
            int sisiIkon = 18;
            int lebarTeks = fm.stringWidth(getText());
            int total = sisiIkon + 10 + lebarTeks;
            int mulai = rataKiri ? getInsets().left : (w - total) / 2;
            gambarIkon(g2, ikon, mulai, (h - sisiIkon) / 2, sisiIkon, warnaTeks);
            teksX = mulai + sisiIkon + 10;
        } else if (rataKiri) {
            teksX = getInsets().left;
        } else {
            teksX = (w - fm.stringWidth(getText())) / 2;
        }
        int teksY = (h - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(getText(), teksX, teksY);

        if (titikAktif) {
            g2.setColor(MERAH_TELKOM);
            g2.fillOval(w - 22, (h - 6) / 2, 6, 6);
        }
        g2.dispose();
    }
}
