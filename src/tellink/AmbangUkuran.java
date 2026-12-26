package tellink;

import java.lang.reflect.Field;

import javax.swing.JComponent;
import javax.swing.SwingUtilities;

import tellink.boundary.HalamanLogin;
import tellink.sesi.Sesi;

/**
 * AmbangUkuran — cetak ukuran & font komponen kunci halaman login
 * untuk verifikasi numerik perubahan ukuran. Jalankan:
 * java -cp "out;lib/mysql-connector-j-8.0.33.jar" tellink.AmbangUkuran
 */
public final class AmbangUkuran {

    private AmbangUkuran() { }

    public static void main(String[] args) throws Exception {
        final javax.swing.JFrame[] wadah = new javax.swing.JFrame[1];
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override public void run() {
                wadah[0] = new HalamanLogin(new Sesi(), new Runnable() {
                    @Override public void run() { }
                });
                wadah[0].setVisible(false);
            }
        });
        javax.swing.JFrame akar = wadah[0];
        System.out.println("Jendela login: " + akar.getWidth() + "x" + akar.getHeight()
                + " (pref " + akar.getPreferredSize().width + "x"
                + akar.getPreferredSize().height + ")");
        String[] kunci = { "kolomEmail", "kolomSandi", "kolomKode",
                "tombolMasuk", "tombolVerifikasi", "tombolGanti", "tombolDemo" };
        for (String nama : kunci) {
            try {
                Field f = HalamanLogin.class.getDeclaredField(nama);
                f.setAccessible(true);
                JComponent c = (JComponent) f.get(akar);
                System.out.printf("%-18s pref=%dx%d font=%s%n",
                        nama,
                        c.getPreferredSize().width,
                        c.getPreferredSize().height,
                        c.getFont() == null ? "-" : c.getFont().getFontName()
                                + " " + c.getFont().getSize());
            } catch (NoSuchFieldException diabaikan) {
                System.out.println(nama + " -> tidak ditemukan");
            }
        }
        akar.dispose();
    }
}
