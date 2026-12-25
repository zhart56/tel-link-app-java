package tellink;

import java.awt.Component;
import java.awt.Container;
import java.awt.Window;
import java.util.ArrayDeque;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;

import tellink.boundary.Layar;
import tellink.control.AuthController;
import tellink.entity.DataPendaftaran;
import tellink.sesi.Sesi;
import tellink.util.Database;

import static tellink.util.Database.p;

/**
 * TesKlikNotifikasi — klik kartu notifikasi P008 (pada TEKS di dalamnya)
 * membuka dialog keterangan, dan tombol arahnya berpindah ke halaman
 * terkait; untuk Mahasiswa, Ketua, dan Pengurus.
 *
 * Dialog JOptionPane bersifat modal: thread penutup terpisah menekan
 * tombol arah (atau Tutup sebagai cadangan) agar EDT bebas kembali.
 *
 * Jalankan: java -cp "out;lib/mysql-connector-j-8.0.33.jar;lib/zxing-core.jar" tellink.TesKlikNotifikasi
 */
public final class TesKlikNotifikasi {

    private static int lulus = 0;
    private static int total = 0;

    private TesKlikNotifikasi() { }

    private static void cek(String nama, boolean ok) {
        total++;
        if (ok) {
            lulus++;
            System.out.println("  [OK] " + nama);
        } else {
            System.out.println("  [GAGAL] " + nama);
        }
    }

    /** Menutup dialog detail dari thread lain dengan menekan tombolnya. */
    private static class PenutupDialog implements Runnable {
        volatile String teksDitekan;
        volatile String isiDialog = "";

        @Override public void run() {
            String[] prioritas = {
                "Lihat Status Pendaftaran", "Lihat Daftar Event",
                "Lihat Sertifikat & Badge", "Tandai Dibaca", "Tutup"
            };
            for (int i = 0; i < 48; i++) {
                boolean tertekan = false;
                try {
                    Thread.sleep(250);
                    final int putaran = i;
                    final boolean[] lahir = { false };
                    SwingUtilities.invokeAndWait(new Runnable() {
                        @Override public void run() {
                            for (Window w : Window.getWindows()) {
                                if (!w.isShowing()
                                        || !(w instanceof javax.swing.JDialog)) {
                                    continue;
                                }
                                Container akar = (Container) w;
                                if (isiDialog.isEmpty()) {
                                    isiDialog = teksSemua(akar);
                                }
                                // Tiga putaran pertama hanya tombol arah;
                                // sesudahnya tombol Tutup menjadi cadangan.
                                int mulai = putaran >= 12 ? 3 : 0;
                                for (int k = mulai; k < prioritas.length; k++) {
                                    JButton btn = cariTombol(akar, prioritas[k]);
                                    if (btn != null) {
                                        btn.doClick();
                                        teksDitekan = prioritas[k];
                                        lahir[0] = true;
                                        break;
                                    }
                                }
                                if (lahir[0]) break;
                            }
                        }
                    });
                    tertekan = lahir[0];
                } catch (Exception e) {
                    return;
                }
                if (tertekan) break;
            }
        }
    }

    public static void main(String[] args) throws Exception {
        tellink.util.MigrasiBasisData.terapkan();
        String[][] akun = {
            { "budi@student.ac.id", "rahasia_budi", "Mahasiswa" },
            { "andi@student.ac.id", "rahasia_andi", "Ketua" },
            { "rizky@student.ac.id", "rahasia_rizky", "Pengurus" },
            { "nina@student.ac.id", "rahasia_nina", "Mahasiswa2" },
        };
        for (String[] a : akun) {
            try {
                ujiMode(a[0], a[1], a[2]);
            } catch (Throwable t) {
                cek(a[2] + " (" + a[0] + ") selesai tanpa exception", false);
                t.printStackTrace();
            }
        }
        System.out.println("HASIL: " + lulus + "/" + total
                + " pemeriksaan klik notifikasi lulus.");
        System.exit(lulus == total ? 0 : 1);
    }

    private static void ujiMode(final String email, final String sandi,
            final String label) throws Exception {
        final Sesi sesi = new Sesi();
        String kode = AuthController.tahapKredensial(sesi, email, sandi);
        AuthController.tahapVerifikasi(sesi, email, kode);
        final tellink.bingkai.BingkaiUtama[] wadah =
                new tellink.bingkai.BingkaiUtama[1];
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override public void run() {
                try {
                    tellink.bingkai.BingkaiUtama b =
                            new tellink.bingkai.BingkaiUtama(sesi);
                    b.setSize(1266, 845);
                    b.setVisible(true);
                    wadah[0] = b;
                } catch (Throwable t) {
                    t.printStackTrace();
                }
            }
        });
        final tellink.bingkai.BingkaiUtama b = wadah[0];
        if (b == null) {
            cek(label + ": bingkai terbentuk", false);
            return;
        }

        Integer idUji = null;
        try {
            Thread.sleep(400);
            if ("rizky@student.ac.id".equals(email)) {
                // Rizky belum punya notifikasi seed: buat pendaftaran uji
                // yang memicu notifikasi “Pendaftaran Dicatat” (trigger).
                idUji = Integer.valueOf(DataPendaftaran.simpan(
                        5, 2, "0812-0000-9999", "Uji klik notifikasi."));
            }

            PenutupDialog penutup = new PenutupDialog();
            Thread tPenutup = new Thread(penutup, "penutup-dialog");
            tPenutup.setDaemon(true);
            tPenutup.start();

            final boolean[] hasil = new boolean[3];
            // Klik pada teks kartu (anak) -> dialog modal dibuka di EDT;
            // invokeAndWait ini kembali setelah penutup menekan tombol.
            SwingUtilities.invokeAndWait(new Runnable() {
                @Override public void run() {
                    b.tampilkan("P008", null);
                }
            });
            Thread.sleep(500);
            SwingUtilities.invokeAndWait(new Runnable() {
                @Override public void run() {
                    b.validate();
                    Container panel = panelTerlihat(b.getContentPane(), "P008");
                    JLabel labelKartu = panel == null ? null
                            : cariLabelJudul(panel);
                    hasil[0] = labelKartu != null;
                    if (labelKartu != null) {
                        labelKartu.dispatchEvent(new java.awt.event.MouseEvent(
                                labelKartu, java.awt.event.MouseEvent.MOUSE_CLICKED,
                                System.currentTimeMillis(), 0,
                                Math.max(1, labelKartu.getWidth() / 2),
                                Math.max(1, labelKartu.getHeight() / 2),
                                1, false));
                    }
                }
            });
            tPenutup.join(15000);
            Thread.sleep(400);
            SwingUtilities.invokeAndWait(new Runnable() {
                @Override public void run() {
                    String kini = layarTerlihat(b.getContentPane());
                    boolean keTujuan = penutup.teksDitekan != null
                            && penutup.teksDitekan.startsWith("Lihat");
                    hasil[1] = penutup.isiDialog.contains("Pendaftaran")
                            || penutup.isiDialog.contains("Dicatat")
                            || penutup.isiDialog.contains("Event");
                    hasil[2] = keTujuan
                            ? ("P005".equals(kini) || "P006".equals(kini)
                               || "P009".equals(kini))
                            : ("P008".equals(kini)
                               && penutup.teksDitekan != null);
                }
            });
            cek(label + ": kartu notifikasi ditemukan di P008", hasil[0]);
            cek(label + ": dialog keterangan terbuka", hasil[1]);
            cek(label + ": tombol arah/penutup berfungsi", hasil[2]);
        } finally {
            if (idUji != null) {
                bersihkanUji(idUji.intValue());
            }
            SwingUtilities.invokeAndWait(new Runnable() {
                @Override public void run() { b.dispose(); }
            });
        }
    }

    /** PanelTransisi yang terlihat untuk kode layar tertentu. */
    private static Container panelTerlihat(Container akar, String kode) {
        ArrayDeque<Component> antre = new ArrayDeque<Component>();
        antre.add(akar);
        while (!antre.isEmpty()) {
            Component c = antre.poll();
            if (c instanceof javax.swing.JPanel && c.isVisible()
                    && c instanceof Container
                    && c.getClass().getSimpleName().equals("PanelTransisi")) {
                for (Component anak : ((Container) c).getComponents()) {
                    if (anak instanceof Layar
                            && kode.equals(((Layar) anak).kodeLayar())) {
                        return (Container) c;
                    }
                }
            }
            if (c instanceof Container) {
                for (Component anak : ((Container) c).getComponents()) {
                    antre.add(anak);
                }
            }
        }
        return null;
    }

    private static String layarTerlihat(Container akar) {
        String[] kode = { "P005", "P006", "P008", "P009" };
        for (String k : kode) {
            if (panelTerlihat(akar, k) != null) return k;
        }
        return "";
    }

    /** Label judul kartu notifikasi pertama di dalam panel P008. */
    private static JLabel cariLabelJudul(Container akar) {
        ArrayDeque<Component> antre = new ArrayDeque<Component>();
        antre.add(akar);
        while (!antre.isEmpty()) {
            Component c = antre.poll();
            if (c instanceof JLabel) {
                String t = ((JLabel) c).getText();
                if (t != null && (t.contains("Pendaftaran")
                        || t.contains("Event Baru"))) {
                    return (JLabel) c;
                }
            }
            if (c instanceof Container) {
                for (Component anak : ((Container) c).getComponents()) {
                    antre.add(anak);
                }
            }
        }
        return null;
    }

    private static JButton cariTombol(Container akar, String teks) {
        ArrayDeque<Component> antre = new ArrayDeque<Component>();
        antre.add(akar);
        while (!antre.isEmpty()) {
            Component c = antre.poll();
            if (c instanceof JButton
                    && teks.equals(((JButton) c).getText())) {
                return (JButton) c;
            }
            if (c instanceof Container) {
                for (Component anak : ((Container) c).getComponents()) {
                    antre.add(anak);
                }
            }
        }
        return null;
    }

    private static String teksSemua(Container akar) {
        StringBuilder sb = new StringBuilder();
        ArrayDeque<Component> antre = new ArrayDeque<Component>();
        antre.add(akar);
        while (!antre.isEmpty()) {
            Component c = antre.poll();
            if (c instanceof JLabel) {
                String t = ((JLabel) c).getText();
                if (t != null) sb.append(t).append(' ');
            }
            if (c instanceof Container) {
                for (Component anak : ((Container) c).getComponents()) {
                    antre.add(anak);
                }
            }
        }
        return sb.toString();
    }

    /** Hapus pendaftaran uji + notifikasi trigger miliknya. */
    private static void bersihkanUji(int pendaftaranId) throws Exception {
        Database.eksekusi(
                "DELETE FROM notifikasi WHERE user_id = 5 "
                        + "AND judul = 'Pendaftaran Dicatat'",
                p());
        Database.eksekusi(
                "DELETE FROM pendaftaran WHERE pendaftaran_id = :id",
                p("id", Integer.valueOf(pendaftaranId)));
    }
}
