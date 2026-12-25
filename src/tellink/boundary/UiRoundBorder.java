package tellink.boundary;

import static tellink.boundary.UiKit.*;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.*;
import javax.swing.table.*;

public class UiRoundBorder extends AbstractBorder {
    private final Color warna;
    private final int radius;
    private final int tebal;

    public UiRoundBorder(Color warna, int radius, int tebal) {
        this.warna = warna;
        this.radius = radius;
        this.tebal = tebal;
    }

    @Override public void paintBorder(Component c, Graphics g, int x, int y,
            int w, int h) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(warna);
        g2.setStroke(new BasicStroke(tebal));
        g2.drawRoundRect(x, y, w - 1, h - 1, radius, radius);
        g2.dispose();
    }

    @Override public Insets getBorderInsets(Component c) {
        Insets i = new Insets(tebal + 6, tebal + 8, tebal + 6, tebal + 8);
        return i;
    }
}
