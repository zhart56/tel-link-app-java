package tellink;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.lang.reflect.Field;

import javax.imageio.ImageIO;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

import tellink.boundary.Layar;
import tellink.control.AuthController;
import tellink.sesi.Sesi;

/**
 * AmbangScreenshot — menyimpan tangkapan layar tiap layar P002-P018
 * ke berkas PNG untuk pemeriksaan visual tampilan (NFR-04).
 *
 * <p>Mode dialog: {@code tellink.AmbangScreenshot dialog <folder>} menyimpan
 * tangkapan dialog terbuka (P008 hapus-semua, P016 tolak beralasan,
 * P017 hapus event, P018 reset dua lapis).</p>
 *
 * <p>Jalankan: java -cp "out;lib/mysql-connector-j-8.0.33.jar;lib/zxing-core.jar" tellink.AmbangScreenshot</p>
 */
public final class AmbangScreenshot {

    private AmbangScreenshot() { }

    public static void main(String[] args) throws Exception {
        tellink.util.MigrasiBasisData.terapkan();
        if (args.length > 0 && "dialog".equals(args[0])) {
            File folderDialog = new File(args.length > 1 ? args[1]
                    : "screenshots-v3-sesudah/dialog");
            tangkapDialog(folderDialog);
            System.out.println("Selesai menyimpan tangkapan dialog.");
            System.exit(0);
            return;
        }
        if (args.length > 0 && "p011bawah".equals(args[0])) {
            tangkapP011Bawah(new File(args[1]), Integer.parseInt(args[2]),
                    Integer.parseInt(args[3]));
            System.out.println("Selesai menyimpan tangkapan P011 gulir bawah.");
            System.exit(0);
            return;
        }
        if (args.length > 0 && "login".equals(args[0])) {
            File folderLogin = new File(args[1]);
            tangkapLogin(folderLogin, Integer.parseInt(args[2]),
                    Integer.parseInt(args[3]));
            System.out.println("Selesai menyimpan tangkapan login.");
            System.exit(0);
            return;
        }
        if (args.length > 0 && "p015".equals(args[0])) {
            tangkapP015(new File(args.length > 1 ? args[1]
                    : "screenshots-v3-sesudah/grafik-p015"));
            System.out.println("Selesai menyimpan tangkapan P015 grafik.");
            System.exit(0);
            return;
        }
        final String folder = args.length > 0 ? args[0] : "screenshots";
        new File(folder).mkdirs();
        final int wFrame = args.length >= 3 ? Integer.parseInt(args[1]) : 0;
        final int hFrame = args.length >= 3 ? Integer.parseInt(args[2]) : 0;

        // Empat mode: andi = Ketua UKM Basket ("-pengurus"),
        // budi = Mahasiswa, rizky = Pengurus UKM Basket ("-pengurus2"),
        // admin = Admin Aplikasi ("-admin", termasuk P018).
        String[] akun = { "andi@student.ac.id", "budi@student.ac.id",
                "rizky@student.ac.id", "admin@telkom.ac.id" };
        String[] sandi = { "rahasia_andi", "rahasia_budi", "rahasia_rizky",
                "rahasia_admin" };
        String[] peran = { "pengurus", "mahasiswa", "pengurus2", "admin" };

        int aMulai = 0, aAkhir = akun.length;
        if (args.length >= 4) { aMulai = Integer.parseInt(args[3]); aAkhir = aMulai + 1; }
        for (int a = aMulai; a < aAkhir; a++) {
            Sesi sesi = new Sesi();
            String kode = AuthController.tahapKredensial(sesi, akun[a], sandi[a]);
            AuthController.tahapVerifikasi(sesi, akun[a], kode);
            final Sesi sesiFinal = sesi;
            final File folderFinal = new File(folder);
            final String peranFinal = peran[a];
            final tellink.bingkai.BingkaiUtama[] wadah =
                    new tellink.bingkai.BingkaiUtama[1];
            SwingUtilities.invokeAndWait(new Runnable() {
                @Override public void run() {
                    try {
                        tellink.bingkai.BingkaiUtama b =
                                new tellink.bingkai.BingkaiUtama(sesiFinal);
                        b.setVisible(true);
                        if (wFrame > 0 && hFrame > 0) {
                            b.setSize(wFrame, hFrame);
                            b.validate();
                        }
                        wadah[0] = b;
                    } catch (Throwable t) {
                        t.printStackTrace();
                    }
                }
            });
            if (wadah[0] == null) continue;
            final tellink.bingkai.BingkaiUtama b = wadah[0];
            String[] kodeLayar = {"P002","P003","P004","P005","P006","P007","P008","P009","P010","P011","P012","P013","P014","P015","P016","P017","P018"};
            for (final String kodeL : kodeLayar) {
                if ("mahasiswa".equals(peranFinal) && ("P011".equals(kodeL) || "P015".equals(kodeL) || "P016".equals(kodeL) || "P017".equals(kodeL) || "P018".equals(kodeL))) continue;
                if (peranFinal.startsWith("pengurus") && "P018".equals(kodeL)) continue;
                SwingUtilities.invokeAndWait(new Runnable() {
                    @Override public void run() {
                        try {
                            b.tampilkan(kodeL, argumenUntuk(kodeL));
                        } catch (Throwable diabaikan) {
                            // layar tetap ditangkap walau refresh bermasalah
                        }
                        if ("P016".equals(kodeL)) {
                            aturFilterP016(b.getContentPane());
                        }
                    }
                });
                // P016: filter "Semua" dipasang agar daftar terisi; detail
                // pendaftar pertama terpilih otomatis (tanpa klik kartu).
                if ("P016".equals(kodeL)) {
                    tungguSiap(b);
                    SwingUtilities.invokeAndWait(new Runnable() {
                        @Override public void run() {
                            try {
                                b.tampilkan("P016", null);
                            } catch (Throwable diabaikan) { }
                        }
                    });
                }
                tungguSiap(b);
                SwingUtilities.invokeAndWait(new Runnable() {
                    @Override
                    public void run() {
                        resetGulung(b.getContentPane());
                        simpan(b, kodeL + "-" + peranFinal, folderFinal);
                    }
                });
            }
            SwingUtilities.invokeAndWait(new Runnable() {
                @Override public void run() {
                    b.dispose();
                }
            });
        }
        System.out.println("Selesai menyimpan tangkapan layar.");
        System.exit(0);
    }

    /** Pasang filter Status P016 ke "Semua" agar daftar pendaftar terisi. */
    private static void aturFilterP016(Container akar) {
        for (Layar l : kumpulkan(akar)) {
            if (!"P016".equals(l.kodeLayar())) continue;
            try {
                Field f = l.getClass().getDeclaredField("comboStatus");
                f.setAccessible(true);
                JComboBox<?> cb = (JComboBox<?>) f.get(l);
                cb.setSelectedItem("Semua");
            } catch (Exception e) {
                System.out.println("gagal atur filter P016: " + e);
            }
        }
    }

    /**
     * Tunggu sampai transisi pudar selesai (alpha = 1, geser = 0) dan tidak
     * ada label keadaan memuat yang tersisa, agar tangkapan tajam.
     */
    private static void tungguSiap(final JFrame b) throws Exception {
        for (int i = 0; i < 60; i++) {
            Thread.sleep(120);
            final boolean[] siap = new boolean[] { true };
            SwingUtilities.invokeAndWait(new Runnable() {
                @Override public void run() {
                    if (adaMemuat(b.getContentPane())) siap[0] = false;
                    if (!transisiSelesai(b.getContentPane())) siap[0] = false;
                }
            });
            if (siap[0] && i >= 2) return;
        }
    }

    private static boolean adaMemuat(Component c) {
        if (c instanceof JLabel) {
            String t = ((JLabel) c).getText();
            if (t != null && t.startsWith("Memuat")) return true;
        }
        if (c instanceof Container) {
            for (Component anak : ((Container) c).getComponents()) {
                if (adaMemuat(anak)) return true;
            }
        }
        return false;
    }

    private static boolean transisiSelesai(Component c) {
        if (c instanceof tellink.boundary.UiPanelTransisi && c.isVisible()) {
            try {
                float alpha = bacaFloat(c, "alpha");
                int geser = (int) bacaFloat(c, "geser");
                if (alpha < 0.999f || geser != 0) return false;
            } catch (Exception diabaikan) {
                // anggap selesai bila refleksi gagal
            }
        }
        if (c instanceof Container) {
            for (Component anak : ((Container) c).getComponents()) {
                if (!transisiSelesai(anak)) return false;
            }
        }
        return true;
    }

    private static float bacaFloat(Object o, String nama) throws Exception {
        Class<?> k = o.getClass();
        while (k != null) {
            try {
                Field f = k.getDeclaredField(nama);
                f.setAccessible(true);
                Object v = f.get(o);
                return v instanceof Float ? ((Float) v).floatValue()
                        : ((Number) v).floatValue();
            } catch (NoSuchFieldException e) {
                k = k.getSuperclass();
            }
        }
        throw new NoSuchFieldException(nama);
    }

    /* ============================================================
     * MODE DIALOG TERBUKA
     * ============================================================ */

    private static void tangkapDialog(File folder) throws Exception {
        folder.mkdirs();

        // P008 — konfirmasi Hapus Semua (andi).
        tellink.bingkai.BingkaiUtama b = bukaBingkai("andi@student.ac.id", "rahasia_andi");
        tampilkanTunggu(b, "P008");
        Layar p008 = cariLayar(b.getContentPane(), "P008");
        JButton hapusSemua = cariTombol(p008, "Hapus Semua");
        dialogSatu(folder, "P008-dialog-hapus-semua.png", hapusSemua);
        tutupBingkai(b);

        // P016 — dialog alasan penolakan (farah, Ketua UKM Paduan Suara;
        // pendaftaran #2 pada UKM 3 berstatus Menunggu Verifikasi).
        tellink.bingkai.BingkaiUtama b16 = bukaBingkai("farah@student.ac.id", "rahasia_farah");
        aturFilterP016(b16.getContentPane());
        tampilkanTunggu(b16, "P016");
        Layar p016 = cariLayar(b16.getContentPane(), "P016");
        JButton tolak = cariTombol(p016, "Tolak");
        dialogSatu(folder, "P016-dialog-tolak-alasan.png", tolak);
        tutupBingkai(b16);

        // P017 — konfirmasi hapus event (andi); pilih kartu pertama dulu.
        tellink.bingkai.BingkaiUtama b17 = bukaBingkai("andi@student.ac.id", "rahasia_andi");
        tampilkanTunggu(b17, "P017");
        final Layar p017 = cariLayar(b17.getContentPane(), "P017");
        final JButton editEvent = cariTombol(p017, "Edit");
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override public void run() {
                if (editEvent != null) editEvent.doClick();
            }
        });
        Thread.sleep(250);
        JButton hapusEvent = cariTombol(p017, "Hapus Terpilih");
        dialogSatu(folder, "P017-dialog-hapus-event.png", hapusEvent);
        tutupBingkai(b17);

        // P018 — reset data demo dua lapis (admin).
        tellink.bingkai.BingkaiUtama b18 = bukaBingkai("admin@telkom.ac.id", "rahasia_admin");
        tampilkanTunggu(b18, "P018");
        Layar p018 = cariLayar(b18.getContentPane(), "P018");
        JButton reset = cariTombol(p018, "Reset Data Demo");
        dialogDuaLapis(folder, "P018-dialog-reset-1.png",
                "P018-dialog-reset-2.png", reset);
        tutupBingkai(b18);
    }

    private static tellink.bingkai.BingkaiUtama bukaBingkai(String email, String sandi)
            throws Exception {
        return bukaBingkai(email, sandi, 1240, 780);
    }

    private static tellink.bingkai.BingkaiUtama bukaBingkai(String email, String sandi,
            final int w, final int h) throws Exception {
        Sesi sesi = new Sesi();
        String kode = AuthController.tahapKredensial(sesi, email, sandi);
        AuthController.tahapVerifikasi(sesi, email, kode);
        final Sesi sesiFinal = sesi;
        final tellink.bingkai.BingkaiUtama[] wadah =
                new tellink.bingkai.BingkaiUtama[1];
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override public void run() {
                tellink.bingkai.BingkaiUtama b =
                        new tellink.bingkai.BingkaiUtama(sesiFinal);
                b.setVisible(true);
                b.setSize(w, h);
                b.validate();
                wadah[0] = b;
            }
        });
        return wadah[0];
    }

    private static void tutupBingkai(final tellink.bingkai.BingkaiUtama b) throws Exception {
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override public void run() { b.dispose(); }
        });
    }

    private static void tampilkanTunggu(final tellink.bingkai.BingkaiUtama b,
            final String kodeL) throws Exception {
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override public void run() {
                b.tampilkan(kodeL, argumenUntuk(kodeL));
            }
        });
        tungguSiap(b);
    }

    /** Jalankan aksi pemicu (mis. doClick) lalu tangkap satu dialog modal. */
    private static void dialogSatu(final File folder, final String nama,
            final JButton pemicu) throws Exception {
        if (pemicu == null) {
            System.out.println("tombol pemicu tidak ditemukan untuk " + nama);
            return;
        }
        final int[] coba = { 0 };
        final Timer[] t = new Timer[1];
        t[0] = new Timer(700, new ActionListener() {
            @Override public void actionPerformed(ActionEvent e) {
                JDialog d = dialogAktif();
                if (d == null && coba[0]++ < 30) { t[0].restart(); return; }
                if (d != null) {
                    simpanDialog(d, new File(folder, nama));
                    d.dispose();
                }
            }
        });
        t[0].setRepeats(false);
        t[0].start();
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override public void run() { pemicu.doClick(); }
        });
        Thread.sleep(200);
    }

    /** Tangkap dua lapis dialog: lapis pertama ditutup dengan tombol positif. */
    private static void dialogDuaLapis(final File folder, final String nama1,
            final String nama2, final JButton pemicu) throws Exception {
        if (pemicu == null) {
            System.out.println("tombol pemicu tidak ditemukan untuk " + nama2);
            return;
        }
        final int[] coba2 = { 0 };
        final Timer[] t2 = new Timer[1];
        t2[0] = new Timer(700, new ActionListener() {
            @Override public void actionPerformed(ActionEvent e) {
                JDialog d = dialogAktif();
                if (d == null && coba2[0]++ < 30) { t2[0].restart(); return; }
                if (d != null) {
                    simpanDialog(d, new File(folder, nama2));
                    d.dispose();
                }
            }
        });
        t2[0].setRepeats(false);
        final int[] coba1 = { 0 };
        final Timer[] t1 = new Timer[1];
        t1[0] = new Timer(700, new ActionListener() {
            @Override public void actionPerformed(ActionEvent e) {
                JDialog d = dialogAktif();
                if (d == null && coba1[0]++ < 30) { t1[0].restart(); return; }
                if (d == null) return;
                simpanDialog(d, new File(folder, nama1));
                t2[0].start();
                JButton lanjut = cariTombol(d.getContentPane(), "Lanjutkan");
                if (lanjut != null) lanjut.doClick(); else d.dispose();
            }
        });
        t1[0].setRepeats(false);
        t1[0].start();
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override public void run() { pemicu.doClick(); }
        });
        Thread.sleep(200);
    }

    /** Tangkap P011 pada ukuran pendek setelah digulir ke dasar (bukti tombol Simpan). */
    private static void tangkapP011Bawah(File folder, final int w, final int h)
            throws Exception {
        folder.mkdirs();
        final tellink.bingkai.BingkaiUtama b = bukaBingkai(
                "andi@student.ac.id", "rahasia_andi", w, h);
        tampilkanTunggu(b, "P011");
        final Layar p011 = cariLayar(b.getContentPane(), "P011");
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override public void run() {
                JButton simpan = cariTombol(p011, "Simpan Perubahan");
                if (simpan == null) return;
                Container induk = simpan.getParent();
                while (induk != null && !(induk instanceof javax.swing.JScrollPane)) {
                    induk = induk.getParent();
                }
                if (induk == null) return;
                javax.swing.JScrollBar sb =
                        ((javax.swing.JScrollPane) induk).getVerticalScrollBar();
                sb.setValue(sb.getMaximum());
                b.validate();
                simpan(b, "P011-pengurus-bawah", folder);
            }
        });
        tutupBingkai(b);
    }

    /**
     * Tangkap P015 grafik dengan UKM berdata terkaya di seed: UKM 6 Futsal
     * (anggota 1, event 2, total pendaftar 2: diterima 1, menunggu 1, ditolak 0,
     * engagement 72,50) lewat akun yoga@student.ac.id, pada 1240x780 dan
     * 1024x640. Tidak mengubah data seed.
     */
    private static void tangkapP015(File folder) throws Exception {
        folder.mkdirs();
        String[][] ukuran = { { "1240x780", "1240", "780" },
                { "1024x640", "1024", "640" } };
        for (final String[] u : ukuran) {
            final tellink.bingkai.BingkaiUtama b = bukaBingkai(
                    "yoga@student.ac.id", "rahasia_yoga",
                    Integer.parseInt(u[1]), Integer.parseInt(u[2]));
            tampilkanTunggu(b, "P015");
            final Layar p015 = cariLayar(b.getContentPane(), "P015");
            SwingUtilities.invokeAndWait(new Runnable() {
                @Override public void run() {
                    try {
                        Field f = tellink.boundary.HalamanStatistik.class
                                .getDeclaredField("comboUkm");
                        f.setAccessible(true);
                        JComboBox<?> cb = (JComboBox<?>) f.get(p015);
                        for (int i = 0; i < cb.getItemCount(); i++) {
                            Object it = cb.getItemAt(i);
                            if (it != null && String.valueOf(it).contains("Futsal")) {
                                cb.setSelectedIndex(i);
                                break;
                            }
                        }
                    } catch (Exception e) {
                        System.out.println("gagal pilih UKM P015: " + e);
                    }
                }
            });
            Thread.sleep(900);
            tungguSiap(b);
            SwingUtilities.invokeAndWait(new Runnable() {
                @Override public void run() {
                    resetGulung(b.getContentPane());
                    simpan(b, "P015-futsal-" + u[0], folder);
                }
            });
            tutupBingkai(b);
            System.out.println("P015 tersimpan: P015-futsal-" + u[0] + ".png");
        }
    }

    /** Tangkap P001 tahap 1 (kredensial) dan tahap 2 (verifikasi) di ukuran tetap. */
    private static void tangkapLogin(File folder, final int w, final int h)
            throws Exception {
        folder.mkdirs();
        final tellink.boundary.HalamanLogin[] ref =
                new tellink.boundary.HalamanLogin[1];
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override public void run() {
                ref[0] = new tellink.boundary.HalamanLogin(new Sesi(),
                        new Runnable() { @Override public void run() { } });
                ref[0].setSize(w, h);
                ref[0].setVisible(true);
                ref[0].validate();
            }
        });
        Thread.sleep(700);
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override public void run() {
                ref[0].validate();
                simpanLogin(ref[0], new File(folder, "P001-tahap1.png"));
            }
        });
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override public void run() {
                try {
                    Field fEmail = ref[0].getClass().getDeclaredField("kolomEmail");
                    fEmail.setAccessible(true);
                    ((javax.swing.JTextField) fEmail.get(ref[0]))
                            .setText("budi@student.ac.id");
                    Field fSandi = ref[0].getClass().getDeclaredField("kolomSandi");
                    fSandi.setAccessible(true);
                    ((javax.swing.JPasswordField) fSandi.get(ref[0]))
                            .setText("rahasia_budi");
                    Field fMasuk = ref[0].getClass().getDeclaredField("tombolMasuk");
                    fMasuk.setAccessible(true);
                    ((JButton) fMasuk.get(ref[0])).doClick();
                } catch (Exception e) {
                    System.out.println("gagal isi kredensial login: " + e);
                }
            }
        });
        Thread.sleep(900);
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override public void run() {
                ref[0].validate();
                simpanLogin(ref[0], new File(folder, "P001-tahap2.png"));
                ref[0].dispose();
            }
        });
    }

    private static void simpanLogin(JFrame frame, File berkas) {
        try {
            int w = frame.getContentPane().getWidth();
            int h = frame.getContentPane().getHeight();
            if (w <= 0 || h <= 0) { w = frame.getWidth(); h = frame.getHeight(); }
            BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = img.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(new Color(0xFF, 0xF5, 0xF5));
            g.fillRect(0, 0, w, h);
            frame.getContentPane().paint(g);
            g.dispose();
            ImageIO.write(img, "png", berkas);
            System.out.println("login tersimpan: " + berkas.getPath()
                    + " (" + w + "x" + h + ")");
        } catch (Throwable t) {
            System.out.println("gagal menyimpan login " + berkas + ": " + t);
        }
    }

    private static JDialog dialogAktif() {
        for (Window w : Window.getWindows()) {
            if (w instanceof JDialog && w.isShowing()) return (JDialog) w;
        }
        return null;
    }

    private static void simpanDialog(JDialog d, File berkas) {
        try {
            d.validate();
            Container isi = d.getContentPane();
            int w = Math.max(1, isi.getWidth());
            int h = Math.max(1, isi.getHeight());
            BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = img.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, w, h);
            isi.paint(g);
            g.dispose();
            ImageIO.write(img, "png", berkas);
            System.out.println("dialog tersimpan: " + berkas.getName()
                    + " (" + w + "x" + h + ")");
        } catch (Throwable t) {
            System.out.println("gagal menyimpan dialog " + berkas.getName() + ": " + t);
        }
    }

    private static Layar cariLayar(Container akar, String kode) {
        for (Layar l : kumpulkan(akar)) {
            if (kode.equals(l.kodeLayar())) return l;
        }
        return null;
    }

    private static JButton cariTombol(Container akar, String teks) {
        if (akar == null) return null;
        for (Component c : kumpulkanSemua(akar)) {
            if (c instanceof JButton) {
                String t = ((JButton) c).getText();
                if (teks.equals(t)) return (JButton) c;
            }
        }
        return null;
    }

    private static java.util.List<Component> kumpulkanSemua(Component akar) {
        java.util.List<Component> hasil = new java.util.ArrayList<Component>();
        // urutkan pre-order agar tombol pertama yang ditemukan deterministik
        if (akar instanceof Container) { /* traverse */ }
        hasil.add(akar);
        if (akar instanceof Container) {
            for (Component anak : ((Container) akar).getComponents()) {
                hasil.addAll(kumpulkanSemua(anak));
            }
        }
        return hasil;
    }

    private static Object argumenUntuk(String kode) {
        if ("P003".equals(kode)) return Integer.valueOf(1);   // detail UKM Basket
        if ("P004".equals(kode)) return Integer.valueOf(2);   // formulir UKM Fotografi
        if ("P007".equals(kode)) return Integer.valueOf(1);   // detail event 1
        if ("P010".equals(kode)) return Integer.valueOf(1);   // detail sertifikat 1
        return null;
    }

    @SuppressWarnings("unchecked")
    private static java.util.List<Layar> kumpulkan(Container akar) {
        java.util.List<Layar> hasil = new java.util.ArrayList<Layar>();
        for (Component c : akar.getComponents()) {
            if (c instanceof Layar) {
                hasil.add((Layar) c);
            } else if (c instanceof Container) {
                hasil.addAll(kumpulkan((Container) c));
            }
        }
        return hasil;
    }

    /** Reset posisi gulir seluruh JScrollPane ke (0,0). */
    private static void resetGulung(Container akar) {
        if (akar == null) return;
        for (Component c : akar.getComponents()) {
            if (c instanceof javax.swing.JScrollPane) {
                javax.swing.JViewport v = ((javax.swing.JScrollPane) c).getViewport();
                if (v != null) v.setViewPosition(new java.awt.Point(0, 0));
                javax.swing.JScrollBar sb = ((javax.swing.JScrollPane) c).getVerticalScrollBar();
                if (sb != null) sb.setValue(sb.getMinimum());
            }
            if (c instanceof Container) {
                resetGulung((Container) c);
            }
        }
    }

    /** Menggambar komponen ke BufferedImage tanpa perlu gtk headless penuh. */
    private static void simpan(JFrame frame, String kode, File folder) {
        try {
            frame.validate();
            int w = frame.getContentPane().getWidth();
            int h = frame.getContentPane().getHeight();
            if (w <= 0 || h <= 0) {
                w = frame.getWidth();
                h = frame.getHeight();
            }
            BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = img.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(new Color(0xF4, 0xF5, 0xF7));
            g.fillRect(0, 0, w, h);
            frame.getContentPane().paint(g);
            g.dispose();
            ImageIO.write(img, "png", new File(folder, kode + ".png"));
        } catch (Throwable t) {
            System.out.println("gagal menyimpan " + kode + ": " + t);
        }
    }
}
