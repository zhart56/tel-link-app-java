package tellink;

import java.awt.Component;
import java.awt.Container;
import java.lang.reflect.Field;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;

import tellink.boundary.HalamanLogin;
import tellink.sesi.Sesi;

/** Cetak ukuran komponen kunci HalamanLogin setelah layout. */
public final class ProbeUkuran {

    public static void main(String[] args) throws Exception {
        final Sesi sesi = new Sesi();
        final HalamanLogin[] holder = new HalamanLogin[1];
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override public void run() {
                HalamanLogin l = new HalamanLogin(sesi, new Runnable() {
                    @Override public void run() { }
                });
                l.setVisible(true);
                holder[0] = l;
            }
        });
        Thread.sleep(800);
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override public void run() {
                HalamanLogin l = holder[0];
                System.out.println("frame=" + l.getWidth() + "x" + l.getHeight()
                        + " content=" + l.getContentPane().getWidth() + "x"
                        + l.getContentPane().getHeight());
                dump((Container) l.getContentPane(), 0);
                // ukuran label subjudul & pil
                cek(l, "labelSubjudul");
                cek(l, "labelJudul");
                cek(l, "pilTahap");
                cek(l, "panelOtp");
                cek(l, "panelKredensial");
                cek(l, "kolomKode");
                cek(l, "labelOtp");
            }
        });
        System.exit(0);
    }

    private static void cek(JFrame f, String nama) {
        try {
            Class<?> k = f.getClass();
            while (k != null) {
                try {
                    Field fl = k.getDeclaredField(nama);
                    fl.setAccessible(true);
                    Object v = fl.get(f);
                    if (v instanceof Component) {
                        Component c = (Component) v;
                        System.out.println(nama
                                + ": bounds=" + c.getBounds()
                                + " pref=" + c.getPreferredSize()
                                + " min=" + c.getMinimumSize()
                                + " max=" + c.getMaximumSize());
                    }
                    return;
                } catch (NoSuchFieldException e) {
                    k = k.getSuperclass();
                }
            }
            System.out.println(nama + ": TIDAK DITEMUKAN");
        } catch (Exception e) {
            System.out.println(nama + ": galat " + e);
        }
    }

    private static void dump(Container c, int kedalaman) {
        if (kedalaman > 6) return;
        for (Component anak : c.getComponents()) {
            if (anak instanceof JLabel || anak instanceof javax.swing.JTextField) {
                String t = "";
                if (anak instanceof javax.swing.JLabel) {
                    t = " [" + ((javax.swing.JLabel) anak).getText() + "]";
                }
                System.out.println(spasi(kedalaman) + anak.getClass().getSimpleName()
                        + t + " bounds=" + anak.getBounds()
                        + " prefW=" + anak.getPreferredSize().width);
            } else if (anak instanceof Container) {
                System.out.println(spasi(kedalaman) + anak.getClass().getSimpleName()
                        + " bounds=" + anak.getBounds());
                dump((Container) anak, kedalaman + 1);
            }
        }
    }

    private static String spasi(int n) {
        StringBuilder s = new StringBuilder();
        for (int i = 0; i < n; i++) s.append("  ");
        return s.toString();
    }
}
