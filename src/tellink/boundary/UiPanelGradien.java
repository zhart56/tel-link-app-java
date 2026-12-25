package tellink.boundary;

import static tellink.boundary.UiKit.*;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.*;
import javax.swing.table.*;

public class UiPanelGradien extends JPanel {
    private static final long serialVersionUID = 1L;
    private final Color atas;
    private final Color bawah;

    public UiPanelGradien(Color atas, Color bawah, Border border) {
        this.atas = atas;
        this.bawah = bawah;
        setOpaque(false);
        setLayout(new javax.swing.BoxLayout(this, javax.swing.BoxLayout.Y_AXIS));
        setBorder(border);
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setPaint(new GradientPaint(0, 0, atas, getWidth(), getHeight(), bawah));
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.dispose();
        super.paintComponent(g);
    }
}
