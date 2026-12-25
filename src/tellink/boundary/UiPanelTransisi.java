package tellink.boundary;

import static tellink.boundary.UiKit.*;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.*;
import javax.swing.table.*;

public class UiPanelTransisi extends JPanel {
    private static final long serialVersionUID = 1L;
    private float alpha = 1f;
    private int geser = 0;
    private final javax.swing.Timer animationTimer;

    public UiPanelTransisi(JComponent isi) {
        setOpaque(false);
        setLayout(new BorderLayout());
        if (isi != null) add(isi, BorderLayout.CENTER);
        animationTimer = new javax.swing.Timer(16, new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                alpha += (1f - alpha) * 0.24f;
                geser = Math.max(0, geser - 1);
                if (alpha > 0.985f && geser == 0) {
                    alpha = 1f;
                    animationTimer.stop();
                }
                repaint();
            }
        });
        animationTimer.setInitialDelay(0);
    }

    /** Mulai animasi masuk; aman dipanggil sebelum frame terlihat. */
    public void mulaiAnimasi() {
        if (!isShowing()) {
            alpha = 1f;
            geser = 0;
            repaint();
            return;
        }
        if (animationTimer.isRunning()) animationTimer.stop();
        alpha = 0.18f;
        geser = 8;
        animationTimer.start();
        repaint();
    }

    @Override public void paint(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        if (alpha < 0.999f) {
            g2.setComposite(java.awt.AlphaComposite.getInstance(
                    java.awt.AlphaComposite.SRC_OVER, alpha));
        }
        if (geser > 0) g2.translate(0, geser);
        super.paint(g2);
        g2.dispose();
    }
}
