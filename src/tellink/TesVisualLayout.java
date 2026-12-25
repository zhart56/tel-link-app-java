package tellink;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import tellink.boundary.Aplikasi;
import tellink.boundary.HalamanLogin;
import tellink.boundary.Layar;
import tellink.boundary.Ui;
import tellink.control.AuthController;
import tellink.sesi.Sesi;

public final class TesVisualLayout {

    private static int lulus = 0;
    private static int total = 0;
    private static final List<String> galat = new ArrayList<String>();

    private TesVisualLayout() { }

    public static void main(String[] args) {
        System.out.println("=====================================================");
        System.out.println(" Tes Visual Layout (V3 golden #2)");
        System.out.println("=====================================================");
        try {
            tellink.util.MigrasiBasisData.terapkan();
            jalankan();
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("TES BERHENTI KARENA GALAT: " + e.getMessage());
            System.exit(1);
        }
        System.out.println();
        System.out.println("HASIL: " + lulus + "/" + total + " pemeriksaan lulus.");
        if (!galat.isEmpty()) {
            System.out.println();
            System.out.println("RINCIAN GAGAL:");
            for (String g : galat) System.out.println("  - " + g);
        }
        if (lulus != total) System.exit(1);
        System.exit(0);
    }

    private static void jalankan() throws Exception {
        // ---- P001 login mandiri (tanpa basis data) ----
        final HalamanLogin login = new HalamanLogin(new Sesi(), new Runnable() {
            @Override public void run() { }
        });
        final int[] hasilP001 = new int[4];
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override public void run() {
                login.setSize(1240, 780);
                login.setVisible(true);
            }
        });
        Thread.sleep(700);
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override public void run() {
                login.validate();
                try {
                    java.lang.reflect.Field fEmail = HalamanLogin.class.getDeclaredField("kolomEmail");
                    fEmail.setAccessible(true);
                    JTextField kolomEmail = (JTextField) fEmail.get(login);
                    java.lang.reflect.Field fSandi = HalamanLogin.class.getDeclaredField("kolomSandi");
                    fSandi.setAccessible(true);
                    JPasswordField kolomSandi = (JPasswordField) fSandi.get(login);
                    hasilP001[0] = kolomEmail.getWidth();
                    hasilP001[1] = kolomSandi.getWidth();
                    hasilP001[2] = (Math.abs(kolomEmail.getWidth() - kolomSandi.getWidth()) == 0) ? 1 : 0;
                    hasilP001[3] = (kolomEmail.getWidth() <= 448) ? 1 : 0;
                } catch (Exception e) {
                    galat.add("P001 reflect: " + e);
                }
            }
        });
        cek("P001 lebar field NIM = password (selisih 0)",
                hasilP001[2] == 1);
        cek("P001 lebar kolom form <= 448px (terukur " + hasilP001[0] + ")",
                hasilP001[3] == 1);
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override public void run() { login.dispose(); }
        });

        // ---- shell mahasiswa (budi) ----
        Sesi sesi = new Sesi();
        String kode = AuthController.tahapKredensial(sesi, "budi@student.ac.id", "rahasia_budi");
        AuthController.tahapVerifikasi(sesi, "budi@student.ac.id", kode);

        final Sesi sesiFinal = sesi;
        final Object[] bingkai = new Object[1];
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override public void run() {
                try {
                    bingkai[0] = new tellink.bingkai.BingkaiUtama(sesiFinal);
                } catch (Throwable t) {
                    galat.add("BingkaiUtama: " + t);
                }
            }
        });
        if (bingkai[0] == null) {
            cek("BingkaiUtama dibangun", false);
            System.exit(1);
        }
        final JFrame frame = (JFrame) bingkai[0];
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override public void run() {
                frame.setVisible(true);
                frame.setSize(1240, 780);
                frame.validate();
            }
        });
        Thread.sleep(300);

        // render layar yang dibutuhkan
        List<Layar> layarList = kumpulkanLayar(frame);
        Layar p002 = cari(layarList, "P002");
        Layar p003 = cari(layarList, "P003");
        Layar p004 = cari(layarList, "P004");

        ((tellink.bingkai.BingkaiUtama) frame).tampilkan("P002", null);
        Thread.sleep(400);
        ((tellink.bingkai.BingkaiUtama) frame).tampilkan("P003", Integer.valueOf(1));
        Thread.sleep(400);
        ((tellink.bingkai.BingkaiUtama) frame).tampilkan("P004", Integer.valueOf(2));
        Thread.sleep(400);

        // beri waktu layout
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override public void run() {
                frame.revalidate();
                frame.repaint();
            }
        });
        Thread.sleep(300);

        // ---- P002: tidak ada PanelHero ----
        final int[] heroCount = new int[1];
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override public void run() {
                heroCount[0] = hitungTipe(p002, tellink.boundary.Ui.PanelHero.class);
            }
        });
        cek("P002 tidak ada komponen hero gradasi (PanelHero = " + heroCount[0] + ")",
                heroCount[0] == 0);

        // ---- P003: kartu Aksi bukan yatim dasar ----
        final int[] p003ok = new int[1];
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override public void run() {
                List<JButton> btns = kumpulkan(p003, JButton.class);
                int h = p003.getHeight();
                boolean ok = false;
                for (JButton b : btns) {
                    if (b.getY() + b.getHeight() < h - 40) { ok = true; break; }
                }
                p003ok[0] = ok ? 1 : 0;
            }
        });
        cek("P003 kartu Aksi berada di dalam kolom (bukan yatim dasar)",
                p003ok[0] == 1);

        // ---- P004: gap kartu->bar aksi <=16 dan lebar bar = kolom +-2 ----
        final int[] gap = new int[1];
        final int[] lebarKolom = new int[1];
        final int[] lebarBar = new int[1];
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override public void run() {
                List<JPanel> panels = kumpulkan(p004, JPanel.class);
                List<JPanel> lebar = new ArrayList<JPanel>();
                for (JPanel p : panels) {
                    if (p.getWidth() >= 670 && p.getWidth() <= 690) lebar.add(p);
                }
                if (lebar.size() >= 2) {
                    // sort by y
                    java.util.Collections.sort(lebar, new java.util.Comparator<JPanel>() {
                        public int compare(JPanel a, JPanel b) { return a.getY() - b.getY(); }
                    });
                    JPanel atas = lebar.get(0);
                    JPanel bawah = lebar.get(lebar.size() - 1);
                    gap[0] = bawah.getY() - (atas.getY() + atas.getHeight());
                    lebarKolom[0] = atas.getWidth();
                    lebarBar[0] = bawah.getWidth();
                } else {
                    gap[0] = 999;
                }
            }
        });
        cek("P004 jarak kartu->bar aksi <= 16px (terukur " + gap[0] + ")",
                gap[0] <= 16);
        cek("P004 lebar bar aksi = lebar kolom +-2px (kolom " + lebarKolom[0]
                + ", bar " + lebarBar[0] + ")",
                Math.abs(lebarKolom[0] - lebarBar[0]) <= 2);

        // ---- P004: visibilitas viewport (tombol Lanjut + tepi kanan stepper) ----
        // diuji pada dua ukuran frame: 1240x780 dan 1024x640.
        for (int[] uk : new int[][] { { 1240, 780 }, { 1024, 640 } }) {
            final int fw = uk[0];
            final int fh = uk[1];
            SwingUtilities.invokeAndWait(new Runnable() {
                @Override public void run() {
                    frame.setSize(fw, fh);
                    frame.validate();
                }
            });
            ((tellink.bingkai.BingkaiUtama) frame).tampilkan("P004", Integer.valueOf(2));
            Thread.sleep(400);
            SwingUtilities.invokeAndWait(new Runnable() {
                @Override public void run() {
                    frame.validate();
                    frame.repaint();
                }
            });
            Thread.sleep(200);
            final int[] btnOk = new int[1];
            final int[] stepRight = new int[1];
            SwingUtilities.invokeAndWait(new Runnable() {
                @Override public void run() {
                    btnOk[0] = 0;
                    stepRight[0] = 0;
                    for (JButton b : kumpulkan(p004, JButton.class)) {
                        if ("Lanjut >".equals(b.getText()) && b.isVisible()) {
                            java.awt.Point pt =
                                    SwingUtilities.convertPoint(b, 0, 0, frame);
                            if (pt.x >= 0 && pt.y >= 0
                                    && pt.x + b.getWidth() <= frame.getWidth()
                                    && pt.y + b.getHeight() <= frame.getHeight()) {
                                btnOk[0] = 1;
                            }
                        }
                    }
                    for (Component c : kumpulkan(p004, Component.class)) {
                        if (c.getClass().getName().contains("PanelStepper")) {
                            java.awt.Point pt =
                                    SwingUtilities.convertPoint(c, 0, 0, frame);
                            stepRight[0] = pt.x + c.getWidth();
                        }
                    }
                }
            });
            cek("P004 (" + fw + "x" + fh + ") tombol Lanjut terlihat dalam viewport",
                    btnOk[0] == 1);
            cek("P004 (" + fw + "x" + fh + ") tepi kanan stepper <= lebar frame "
                    + "(terukur " + stepRight[0] + " <= " + fw + ")",
                    stepRight[0] > 0 && stepRight[0] <= fw);
        }

        // ---- sidebar sample pixel gelap ----
        final int[] avg = new int[1];
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override public void run() {
                BufferedImage img = new BufferedImage(frame.getWidth(), frame.getHeight(),
                        BufferedImage.TYPE_INT_RGB);
                Graphics g = img.getGraphics();
                frame.paintAll(g);
                g.dispose();
                long sum = 0; int n = 0;
                for (int x = 5; x < 60; x++) {
                    for (int y = 40; y < 120; y++) {
                        if (x >= img.getWidth() || y >= img.getHeight()) continue;
                        Color c = new Color(img.getRGB(x, y));
                        sum += c.getRed() + c.getGreen() + c.getBlue();
                        n++;
                    }
                }
                avg[0] = n > 0 ? (int) (sum / (n * 3)) : 255;
            }
        });
        cek("sampel piksel sidebar gelap (rata-rata RGB " + avg[0] + " < 240)",
                avg[0] < 240);

        SwingUtilities.invokeAndWait(new Runnable() {
            @Override public void run() { frame.dispose(); }
        });
    }

    private static Layar cari(List<Layar> list, String kode) {
        for (Layar l : list) if (kode.equals(l.kodeLayar())) return l;
        return null;
    }

    private static void render(Layar l, Object arg) {
        if (l == null) return;
        try {
            final Layar lf = l;
            final Object af = arg;
            SwingUtilities.invokeAndWait(new Runnable() {
                @Override public void run() {
                    try { lf.refresh(af); } catch (Throwable t) { galat.add(lf.kodeLayar() + ": " + t); }
                }
            });
        } catch (Exception e) {
            galat.add(l.kodeLayar() + ": " + e);
        }
    }

    @SuppressWarnings("unchecked")
    private static <T> List<T> kumpulkan(Component akar, Class<T> tipe) {
        List<T> hasil = new ArrayList<T>();
        if (tipe.isInstance(akar)) hasil.add((T) akar);
        if (akar instanceof Container) {
            for (Component c : ((Container) akar).getComponents()) {
                hasil.addAll(kumpulkan(c, tipe));
            }
        }
        return hasil;
    }

    @SuppressWarnings("unchecked")
    private static List<Layar> kumpulkanLayar(Container akar) {
        List<Layar> hasil = new ArrayList<Layar>();
        for (Component c : akar.getComponents()) {
            if (c instanceof Layar) hasil.add((Layar) c);
            else if (c instanceof Container) hasil.addAll(kumpulkanLayar((Container) c));
        }
        return hasil;
    }

    private static int hitungTipe(Component akar, Class<?> tipe) {
        int n = 0;
        if (tipe.isInstance(akar)) n++;
        if (akar instanceof Container) {
            for (Component c : ((Container) akar).getComponents()) {
                n += hitungTipe(c, tipe);
            }
        }
        return n;
    }

    private static void cek(String nama, boolean ok) {
        total++;
        if (ok) lulus++;
        System.out.printf("  [%s] %s%n", ok ? "OK " : "GAGAL", nama);
        if (!ok) galat.add(nama);
    }
}