package tellink.boundary;

import static tellink.boundary.UiKit.*;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.*;
import javax.swing.table.*;

public class UiKartuPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private final int radius = 24;
    private float hover = 0f;
    private float targetHover = 0f;
    private final javax.swing.Timer animationTimer;

    public UiKartuPanel() {
        setOpaque(false);
        setBackground(PUTIH);
        setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        animationTimer = new javax.swing.Timer(32, new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                float delta = targetHover - hover;
                if (Math.abs(delta) < 0.015f) {
                    hover = targetHover;
                    animationTimer.stop();
                } else {
                    hover += delta * 0.28f;
                }
                repaint();
            }
        });
        animationTimer.setRepeats(false);

        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { setHover(true); }
            @Override public void mouseExited(MouseEvent e) { setHover(false); }
        });
    }

    /**
     * Tinggi maksimum kartu selalu mengikuti tinggi isinya.
     * Tanpa ini, kartu dalam daftar BoxLayout vertikal tertarik
     * mengisi seluruh viewport saat itemnya sedikit (mis. satu
     * notifikasi menjadi kartu raksasa setinggi layar).
     * Lebar maksimum dibiarkan mengikuti pengaturan pemanggil.
     */
    @Override public Dimension getMaximumSize() {
        Dimension maks = super.getMaximumSize();
        Dimension pref = getPreferredSize();
        return new Dimension(maks.width, Math.max(pref.height, 1));
    }

    /** Aktifkan kartu dan pasang pengaman hover pada keturunannya. */
    @Override public Component add(Component komponen) {
        super.add(komponen);
        pasangHover(komponen);
        return komponen;
    }

    private void setHover(boolean aktif) {
        targetHover = aktif ? 1f : 0f;
        if (!animationTimer.isRunning()) animationTimer.start();
        repaint();
    }

    /**
     * Menempelkan listener hover pada anak agar kartu tetap terangkat
     * ketika kursor berada di atas teks, tombol, atau panel di dalamnya.
     */
    private void pasangHover(Component komponen) {
        if (komponen == null) return;
        komponen.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) {
                UiKartuPanel kartu = findKartu(e.getComponent());
                if (kartu != null) kartu.setHover(true);
            }
            @Override public void mouseExited(MouseEvent e) {
                UiKartuPanel kartu = findKartu(e.getComponent());
                if (kartu != null) kartu.setHover(false);
            }
            @Override public void mouseClicked(MouseEvent e) {
                // Klik pada anak (teks/ikon) diteruskan ke listener
                // kartu induk: di Swing listener induk TIDAK menerima
                // klik yang terjadi di atas komponen anak.
                // Jangan teruskan klik dari tombol agar aksi tombol
                // (mis. "Daftar Ulang") tidak memicu aksi kartu.
                Component src = e.getComponent();
                if (src instanceof javax.swing.AbstractButton) return;
                UiKartuPanel kartu = findKartu(src);
                if (kartu == null || kartu == src) return;
                java.awt.event.MouseEvent klik = new java.awt.event.MouseEvent(
                        kartu, e.getID(),
                        e.getWhen(), e.getModifiersEx(),
                        Math.max(0, e.getX() - kartu.getX() + src.getX()),
                        Math.max(0, e.getY() - kartu.getY() + src.getY()),
                        e.getClickCount(), e.isPopupTrigger());
                for (java.awt.event.MouseListener ml
                        : kartu.getMouseListeners()) {
                    if (ml != this) ml.mouseClicked(klik);
                }
            }
        });
        if (komponen instanceof java.awt.Container) {
            for (Component anak : ((java.awt.Container) komponen).getComponents()) {
                pasangHover(anak);
            }
        }
    }

    private static UiKartuPanel findKartu(Component c) {
        Component parent = c;
        while (parent != null) {
            if (parent instanceof UiKartuPanel) return (UiKartuPanel) parent;
            parent = parent.getParent();
        }
        return null;
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();

        // Bayangan halus saat idle, lalu membesar halus saat hover
        // (setara card-hover pada referensi React).
        int alpha = 16 + Math.round(28f * hover);
        int offset = 2 + Math.round(3f * hover);
        g2.setColor(new Color(0xDC, 0x26, 0x26, alpha));
        g2.fillRoundRect(1, offset, w - 2, h - offset, radius, radius);

        // badan kartu
        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, w - 1, h - 1, radius, radius);

        // garis tepi merah muda
        g2.setColor(hover > 0.45f ? new Color(0xFC, 0xA5, 0xA5) : ABU_GARIS);
        g2.drawRoundRect(0, 0, w - 1, h - 1, radius, radius);
        g2.dispose();
        super.paintComponent(g);
    }
}
