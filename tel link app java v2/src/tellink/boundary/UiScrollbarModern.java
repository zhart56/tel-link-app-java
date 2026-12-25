package tellink.boundary;

import static tellink.boundary.UiKit.*;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.*;
import javax.swing.table.*;

public class UiScrollbarModern extends BasicScrollBarUI {
    @Override protected void configureScrollBarColors() {
        trackColor = ABU_SOFT;
        thumbColor = new Color(0xC5, 0xC9, 0xCF);
    }

    @Override protected javax.swing.JButton createDecreaseButton(int orientation) {
        return nol();
    }

    @Override protected javax.swing.JButton createIncreaseButton(int orientation) {
        return nol();
    }

    private javax.swing.JButton nol() {
        javax.swing.JButton b = new javax.swing.JButton();
        b.setPreferredSize(new Dimension(0, 0));
        b.setMinimumSize(new Dimension(0, 0));
        b.setMaximumSize(new Dimension(0, 0));
        return b;
    }

    @Override protected void paintTrack(Graphics g, javax.swing.JComponent c,
            java.awt.Rectangle r) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setColor(trackColor);
        g2.fillRect(r.x, r.y, r.width, r.height);
        g2.dispose();
    }

    @Override protected void paintThumb(Graphics g, javax.swing.JComponent c,
            java.awt.Rectangle r) {
        if (r.isEmpty() || !scrollbar.isEnabled()) return;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(thumbColor);
        g2.fillRoundRect(r.x + 2, r.y + 2,
                Math.max(1, r.width - 4), Math.max(1, r.height - 4), 8, 8);
        g2.dispose();
    }
}
