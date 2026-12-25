package tellink.boundary;

import static tellink.boundary.UiKit.*;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.*;
import javax.swing.table.*;

public class UiPanelHero extends JPanel {
    private static final long serialVersionUID = 1L;
    private double fase = 0d;
    private final javax.swing.Timer animationTimer;

    UiPanelHero(Border border) {
        setOpaque(false);
        setLayout(new javax.swing.BoxLayout(this, javax.swing.BoxLayout.Y_AXIS));
        setBorder(border);

        // Animasi hanya berjalan ketika panel terlihat agar tidak
        // membuang CPU pada layar yang sedang tidak aktif.
        animationTimer = new javax.swing.Timer(45, new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                fase += 0.08d;
                repaint();
            }
        });
        addHierarchyListener(new java.awt.event.HierarchyListener() {
            @Override public void hierarchyChanged(java.awt.event.HierarchyEvent e) {
                if (isShowing()) animationTimer.start();
                else animationTimer.stop();
            }
        });
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight();
        g2.setPaint(new GradientPaint(0, 0, MERAH_PEKAT, w, h, MERAH_TERANG));
        g2.fillRect(0, 0, w, h);
        // pola titik (pattern-dots)
        g2.setColor(new Color(0xFF, 0xFF, 0xFF, 40));
        for (int y = 10; y < h; y += 18) {
            for (int x = 10; x < w; x += 18) {
                g2.fillOval(x, y, 2, 2);
            }
        }
        // cincin dekoratif bergerak sangat halus (tanpa mengganggu teks)
        int mengambang = (int) Math.round(Math.sin(fase) * 6d);
        g2.setColor(new Color(0xFF, 0xFF, 0xFF, 26));
        g2.fillOval(w - 190, -80 + mengambang, 240, 240);
        g2.setColor(new Color(0xFF, 0xFF, 0xFF, 18));
        g2.fillOval(-90, h - 160 - mengambang, 210, 210);
        g2.dispose();
        super.paintComponent(g);
    }
}
