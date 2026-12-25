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

        // ---- P001: kartu keamanan menempel pada form (gap <= 20) ----
        final int[] secGap = new int[1];
        final int[] textLinkOk = new int[1];
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override public void run() {
                // cari kartu keamanan: JPanel yang memuat JLabel "AKUN KAMPUS"
                JPanel secCard = null;
                for (JPanel p : kumpulkan(login, JPanel.class)) {
                    for (Component c : kumpulkan(p, javax.swing.JLabel.class)) {
                        if (c instanceof javax.swing.JLabel
                                && "AKUN KAMPUS".equals(((javax.swing.JLabel) c).getText())) {
                            secCard = p;
                        }
                    }
                }
                if (secCard == null || secCard.getParent() == null) { secGap[0] = 999; }
                else {
                    Container parent = secCard.getParent();
                    int maxYbottom = 0;
                    for (Component c : parent.getComponents()) {
                        if (c == secCard) continue;
                        int bottom = c.getY() + c.getHeight();
                        if (bottom > maxYbottom) maxYbottom = bottom;
                    }
                    secGap[0] = secCard.getY() - maxYbottom;
                }
                // teks-link: tombolBukaDaftar bukan TombolModern
                try {
                    java.lang.reflect.Field f = HalamanLogin.class.getDeclaredField("tombolBukaDaftar");
                    f.setAccessible(true);
                    Object b = f.get(login);
                    textLinkOk[0] = (b != null && !b.getClass().getName().contains("TombolModern")) ? 1 : 0;
                } catch (Exception e) { textLinkOk[0] = 0; }
            }
        });
        cek("P001 jarak kartu keamanan ke elemen form <= 20px (terukur " + secGap[0] + ")",
                secGap[0] <= 20);
        cek("P001 tautan daftar bukan TombolModern (teks-link)",
                textLinkOk[0] == 1);

        // ---- F4: ketentuan login terbungkus dalam kolom form, dua baris ----
        final int[] f4 = new int[4];
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override public void run() {
                javax.swing.JLabel ketentuan = null;
                for (javax.swing.JLabel l : kumpulkan(login, javax.swing.JLabel.class)) {
                    String t = l.getText();
                    if (t != null && t.contains("Dengan masuk")) {
                        ketentuan = l;
                        break;
                    }
                }
                if (ketentuan == null || ketentuan.getParent() == null) {
                    f4[0] = 0; return;
                }
                java.awt.Container induk = ketentuan.getParent();
                f4[0] = ketentuan.getX();
                f4[1] = ketentuan.getWidth();
                f4[2] = induk.getWidth();
                f4[3] = ketentuan.getHeight();
            }
        });
        final int[] f4Ok = new int[2];
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override public void run() {
                javax.swing.JLabel ketentuan = null;
                for (javax.swing.JLabel l : kumpulkan(login, javax.swing.JLabel.class)) {
                    String t = l.getText();
                    if (t != null && t.contains("Dengan masuk")) {
                        ketentuan = l;
                        break;
                    }
                }
                if (ketentuan == null) return;
                int tinggiFont = ketentuan.getFontMetrics(ketentuan.getFont()).getHeight();
                boolean dalamKolom = f4[0] >= 0 && f4[1] <= 440
                        && f4[0] + f4[1] <= f4[2] + 1;
                f4Ok[0] = dalamKolom ? 1 : 0;
                // dua baris: tinggi label jelas melampaui satu baris font
                f4Ok[1] = f4[3] >= (int) (tinggiFont * 1.5) ? 1 : 0;
            }
        });
        cek("P001 ketentuan terbungkus di kolom form (x=" + f4[0] + ", lebar="
                + f4[1] + " <= 440, induk=" + f4[2] + ")",
                f4Ok[0] == 1);
        cek("P001 ketentuan tampil dua baris (tinggi label " + f4[3] + ")",
                f4Ok[1] == 1);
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

        // ---- P002: chip kategori terbaca (teks bukan putih) ----
        final int[] chipJumlah = new int[1];
        final int[] chipPutih = new int[1];
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override public void run() {
                int n = 0, putih = 0;
                for (Component c : kumpulkan(p002, Component.class)) {
                    if (c.getClass().getName().contains("TombolChip")) {
                        n++;
                        if (c instanceof JButton) {
                            Color fg = ((JButton) c).getForeground();
                            if (fg != null && fg.getRed() == 255 && fg.getGreen() == 255
                                    && fg.getBlue() == 255) putih++;
                        }
                    }
                }
                chipJumlah[0] = n;
                chipPutih[0] = putih;
            }
        });
        cek("P002 chip kategori >= 8 (terukur " + chipJumlah[0] + ")",
                chipJumlah[0] >= 8);
        cek("P002 chip tak-terpilih teks bukan putih (putih=" + chipPutih[0] + ")",
                chipPutih[0] == 0);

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

        // ---- P003: handle/URL media sosial ada & di dalam kartu Kontak ----
        final int[] handleAda = new int[1];
        final int[] handleDalam = new int[1];
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override public void run() {
                // cari kartu Kontak: KartuPanel yang memuat judul "Kontak"
                JPanel kartuKontak = null;
                for (JPanel p : kumpulkan(p003, JPanel.class)) {
                    if (p.getClass().getName().contains("KartuPanel")) {
                        for (Component c : kumpulkan(p, javax.swing.JLabel.class)) {
                            if (c instanceof javax.swing.JLabel
                                    && ((javax.swing.JLabel) c).getText() != null
                                    && ((javax.swing.JLabel) c).getText().contains("Kontak")) {
                                kartuKontak = p;
                            }
                        }
                    }
                }
                if (kartuKontak == null) { handleAda[0] = 0; handleDalam[0] = 0; return; }
                int n = 0, dalam = 0;
                for (javax.swing.JLabel l : kumpulkan(kartuKontak, javax.swing.JLabel.class)) {
                    String t = l.getText();
                    if (t == null) continue;
                    if (t.contains("—") || t.contains("http") || t.startsWith("@")
                            || t.contains("@")) {
                        if (t.contains("Kontak & Media")) continue;
                        n++;
                        java.awt.Point pl = SwingUtilities.convertPoint(l, 0, 0, kartuKontak);
                        if (pl.x >= -2 && pl.y >= -2
                                && pl.x + l.getWidth() <= kartuKontak.getWidth() + 2
                                && pl.y + l.getHeight() <= kartuKontak.getHeight() + 2) {
                            dalam++;
                        }
                    }
                }
                handleAda[0] = n;
                handleDalam[0] = dalam;
            }
        });
        cek("P003 handle/URL media sosial ada (" + handleAda[0] + ")",
                handleAda[0] >= 1);
        cek("P003 handle/URL berada di dalam kartu Kontak (" + handleDalam[0] + "/"
                + handleAda[0] + ")",
                handleDalam[0] >= 1 && handleDalam[0] == handleAda[0]);

        // ---- P004: gap kartu->bar aksi via reflection ke field asli ----
        final int[] gap = new int[1];
        final int[] lebarKolom = new int[1];
        final int[] lebarBar = new int[1];
        final int[] navTinggi = new int[1];
        final int[] btnTinggi = new int[1];
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override public void run() {
                try {
                    java.lang.reflect.Field fLangkah =
                            tellink.boundary.FormulirPendaftaran.class.getDeclaredField("panelLangkah");
                    fLangkah.setAccessible(true);
                    JPanel panelLangkah = (JPanel) fLangkah.get(p004);
                    java.lang.reflect.Field fNav =
                            tellink.boundary.FormulirPendaftaran.class.getDeclaredField("navigasi");
                    fNav.setAccessible(true);
                    JPanel navigasi = (JPanel) fNav.get(p004);
                    java.awt.Point pL = SwingUtilities.convertPoint(panelLangkah, 0, 0, p004);
                    java.awt.Point pN = SwingUtilities.convertPoint(navigasi, 0, 0, p004);
                    gap[0] = pN.y - (pL.y + panelLangkah.getHeight());
                    lebarKolom[0] = panelLangkah.getWidth();
                    lebarBar[0] = navigasi.getWidth();
                    navTinggi[0] = navigasi.getHeight();
                    for (JButton b : kumpulkan(navigasi, JButton.class)) {
                        if ("Lanjut >".equals(b.getText())) btnTinggi[0] = b.getHeight();
                    }
                    if (btnTinggi[0] == 0) {
                        for (JButton b : kumpulkan(navigasi, JButton.class)) {
                            if (btnTinggi[0] == 0 || b.getHeight() > btnTinggi[0])
                                btnTinggi[0] = b.getHeight();
                        }
                    }
                } catch (Exception e) {
                    galat.add("P004 reflect: " + e);
                    gap[0] = 999;
                }
            }
        });
        cek("P004 jarak kartu->bar aksi >= 0 (terukur " + gap[0] + ")",
                gap[0] >= 0);
        cek("P004 jarak kartu->bar aksi <= 16px (terukur " + gap[0] + ")",
                gap[0] <= 16);
        cek("P004 lebar bar aksi = lebar kolom +-2px (kolom " + lebarKolom[0]
                + ", bar " + lebarBar[0] + ")",
                Math.abs(lebarKolom[0] - lebarBar[0]) <= 2);
        cek("P004 tinggi bar navigasi >= tinggi tombol (bar " + navTinggi[0]
                + ", tombol " + btnTinggi[0] + ")",
                navTinggi[0] >= btnTinggi[0] && btnTinggi[0] > 0);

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

        // ================================================================
        // Shell pengurus (andi, Ketua UKM Basket) — P011, P015, P008
        // ================================================================
        Sesi sesiP = new Sesi();
        String kodeP = AuthController.tahapKredensial(sesiP,
                "andi@student.ac.id", "rahasia_andi");
        AuthController.tahapVerifikasi(sesiP, "andi@student.ac.id", kodeP);
        final Sesi sesiPFinal = sesiP;
        final Object[] bingkaiP = new Object[1];
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override public void run() {
                try {
                    bingkaiP[0] = new tellink.bingkai.BingkaiUtama(sesiPFinal);
                } catch (Throwable t) {
                    galat.add("BingkaiUtama pengurus: " + t);
                }
            }
        });
        cek("BingkaiUtama pengurus (andi) dibangun", bingkaiP[0] != null);
        if (bingkaiP[0] != null) {
            final JFrame frameP = (JFrame) bingkaiP[0];
            SwingUtilities.invokeAndWait(new Runnable() {
                @Override public void run() {
                    frameP.setVisible(true);
                    frameP.setSize(1240, 780);
                    frameP.validate();
                }
            });
            Thread.sleep(300);
            tellink.bingkai.BingkaiUtama bp = (tellink.bingkai.BingkaiUtama) frameP;
            List<Layar> layarP = kumpulkanLayar(frameP);
            final Layar p011 = cari(layarP, "P011");
            final Layar p015 = cari(layarP, "P015");
            final Layar p008 = cari(layarP, "P008");

            // ---- F2: P011 tombol Simpan Perubahan ----
            bp.tampilkan("P011", null);
            Thread.sleep(700);
            final int[] p011a = new int[4];
            SwingUtilities.invokeAndWait(new Runnable() {
                @Override public void run() {
                    frameP.validate();
                    JButton simpan = cariTombol(p011, "Simpan Perubahan");
                    if (simpan == null) { p011a[0] = -1; return; }
                    java.awt.Point pt = SwingUtilities.convertPoint(
                            simpan, 0, 0, frameP.getContentPane());
                    boolean utuh = pt.x >= 0 && pt.y >= 0
                            && pt.x + simpan.getWidth() <= frameP.getContentPane().getWidth()
                            && pt.y + simpan.getHeight() <= frameP.getContentPane().getHeight();
                    // viewport gulir P011
                    java.awt.Container induk = simpan.getParent();
                    javax.swing.JScrollPane sp = null;
                    while (induk != null) {
                        if (induk instanceof javax.swing.JScrollPane) {
                            sp = (javax.swing.JScrollPane) induk; break;
                        }
                        induk = induk.getParent();
                    }
                    int gulir = sp == null ? -1
                            : sp.getVerticalScrollBar().getValue();
                    p011a[0] = utuh && sp != null && gulir == 0 ? 1 : 0;
                    p011a[1] = pt.y + (simpan == null ? 0 : simpan.getHeight());
                    p011a[2] = frameP.getContentPane().getHeight();
                    p011a[3] = gulir;
                }
            });
            cek("P011 (1240x780) tombol Simpan Perubahan utuh tanpa menggulir "
                    + "(bawah " + p011a[1] + " <= " + p011a[2] + ", gulir " + p011a[3] + ")",
                    p011a[0] == 1);

            // P011 pada 1024x640: wajib dapat dicapai lewat gulir vertikal.
            SwingUtilities.invokeAndWait(new Runnable() {
                @Override public void run() {
                    frameP.setSize(1024, 640);
                    frameP.validate();
                }
            });
            bp.tampilkan("P011", null);
            Thread.sleep(700);
            final int[] p011b = new int[4];
            SwingUtilities.invokeAndWait(new Runnable() {
                @Override public void run() {
                    frameP.validate();
                    JButton simpan = cariTombol(p011, "Simpan Perubahan");
                    if (simpan == null) { p011b[0] = -1; return; }
                    java.awt.Container induk = simpan.getParent();
                    javax.swing.JScrollPane sp = null;
                    while (induk != null) {
                        if (induk instanceof javax.swing.JScrollPane) {
                            sp = (javax.swing.JScrollPane) induk; break;
                        }
                        induk = induk.getParent();
                    }
                    if (sp == null) { p011b[0] = -2; return; }
                    javax.swing.JViewport vp = sp.getViewport();
                    simpan.scrollRectToVisible(new java.awt.Rectangle(
                            0, 0, simpan.getWidth(), simpan.getHeight()));
                    java.awt.Point pt = SwingUtilities.convertPoint(simpan, 0, 0, vp);
                    boolean terlihat = pt.y >= 0
                            && pt.y + simpan.getHeight() <= vp.getHeight();
                    p011b[0] = terlihat ? 1 : 0;
                    p011b[1] = sp.getVerticalScrollBar().getValue();
                    p011b[2] = sp.getVerticalScrollBar().getMaximum();
                    p011b[3] = pt.y;
                }
            });
            cek("P011 (1024x640) tombol Simpan Perubahan tercapai lewat gulir "
                    + "(scroll " + p011b[1] + "/" + p011b[2] + ", y " + p011b[3] + ")",
                    p011b[0] == 1);

            // kembali ke 1240x780 untuk P015/P008
            SwingUtilities.invokeAndWait(new Runnable() {
                @Override public void run() {
                    frameP.setSize(1240, 780);
                    frameP.validate();
                }
            });

            // ---- F3: P015 celah combo -> grid statistik (0..16px) ----
            bp.tampilkan("P015", null);
            Thread.sleep(800);
            final int[] p015a = new int[2];
            SwingUtilities.invokeAndWait(new Runnable() {
                @Override public void run() {
                    frameP.validate();
                    try {
                        java.lang.reflect.Field fC = tellink.boundary.HalamanStatistik.class
                                .getDeclaredField("comboUkm");
                        fC.setAccessible(true);
                        javax.swing.JComboBox<?> combo = (javax.swing.JComboBox<?>) fC.get(p015);
                        java.lang.reflect.Field fP = tellink.boundary.HalamanStatistik.class
                                .getDeclaredField("panelAngka");
                        fP.setAccessible(true);
                        JPanel panelAngka = (JPanel) fP.get(p015);
                        java.awt.Point pc = SwingUtilities.convertPoint(combo, 0, 0, p015);
                        int bawahCombo = pc.y + combo.getHeight();
                        if (panelAngka.getComponentCount() == 0) { p015a[0] = 999; return; }
                        Component pertama = panelAngka.getComponent(0);
                        java.awt.Point pf = SwingUtilities.convertPoint(pertama, 0, 0, p015);
                        p015a[0] = pf.y - bawahCombo;
                        p015a[1] = panelAngka.getComponentCount();
                    } catch (Exception e) {
                        galat.add("P015 reflect: " + e);
                        p015a[0] = 999;
                    }
                }
            });
            cek("P015 celah combo UKM -> grid statistik >= 0 (terukur " + p015a[0] + ")",
                    p015a[0] >= 0 && p015a[0] != 999);
            cek("P015 celah combo UKM -> grid statistik <= 16px (terukur " + p015a[0] + ")",
                    p015a[0] >= 0 && p015a[0] <= 16);

            // ---- F5(b): keadaan memuat P015 terpasang sebelum fetch ----
            final int[] p015Memuat = new int[1];
            SwingUtilities.invokeAndWait(new Runnable() {
                @Override public void run() {
                    try {
                        p015.refresh(null);
                    } catch (Exception e) {
                        galat.add("P015 refresh: " + e);
                    }
                    p015Memuat[0] = adaLabelMulai(p015, "Memuat statistik") ? 1 : 0;
                }
            });
            cek("P015 keadaan memuat terpasang sebelum data selesai dimuat",
                    p015Memuat[0] == 1);
            Thread.sleep(800);

            // ---- P015 grafik: donut + bar chart, legenda, viewport 1240 & 1024 ----
            bp.tampilkan("P015", null);
            Thread.sleep(800);
            final int[] graf = new int[4];
            final String[] grafInfo = new String[] { "", "" };
            SwingUtilities.invokeAndWait(new Runnable() {
                @Override public void run() {
                    frameP.validate();
                    graf[0] = (hitungTipe(p015, tellink.boundary.PanelDonutStatus.class) >= 1
                            && hitungTipe(p015,
                                    tellink.boundary.PanelBatangAktivitas.class) >= 1) ? 1 : 0;
                    boolean d = false, m = false, t = false;
                    for (javax.swing.JLabel l : kumpulkan(p015, javax.swing.JLabel.class)) {
                        String teks = l.getText();
                        if (teks == null) continue;
                        if (teks.startsWith("Diterima \u00B7")) d = true;
                        if (teks.startsWith("Menunggu Verifikasi \u00B7")) m = true;
                        if (teks.startsWith("Ditolak \u00B7")) t = true;
                    }
                    graf[1] = (d && m && t) ? 1 : 0;
                    gulungAtas(p015);
                    frameP.validate();
                    StringBuilder info = new StringBuilder();
                    graf[2] = grafikDalamViewport(p015, true, info) ? 1 : 0;
                    grafInfo[0] = info.toString();
                }
            });
            cek("P015 komponen grafik donut dan bar chart ada di pohon layar",
                    graf[0] == 1);
            cek("P015 legenda status memuat Diterima, Menunggu Verifikasi, Ditolak",
                    graf[1] == 1);
            cek("P015 (1240x780) panel grafik utuh di dalam viewport ["
                    + grafInfo[0] + "]", graf[2] == 1);

            SwingUtilities.invokeAndWait(new Runnable() {
                @Override public void run() {
                    frameP.setSize(1024, 640);
                    frameP.validate();
                }
            });
            bp.tampilkan("P015", null);
            Thread.sleep(800);
            final int[] grafKecil = new int[1];
            SwingUtilities.invokeAndWait(new Runnable() {
                @Override public void run() {
                    frameP.validate();
                    gulungAtas(p015);
                    frameP.validate();
                    StringBuilder info = new StringBuilder();
                    grafKecil[0] = grafikDalamViewport(p015, false, info) ? 1 : 0;
                    grafInfo[1] = info.toString();
                }
            });
            cek("P015 (1024x640) panel grafik masuk viewport, tidak terpotong "
                    + "[" + grafInfo[1] + "]", grafKecil[0] == 1);

            // kembali ke 1240x780 untuk P008
            SwingUtilities.invokeAndWait(new Runnable() {
                @Override public void run() {
                    frameP.setSize(1240, 780);
                    frameP.validate();
                }
            });

            // ---- F5(b): P008 memuat + pemicu nonaktif selama fetch ----
            bp.tampilkan("P008", null);
            Thread.sleep(700);
            final int[] p008a = new int[2];
            SwingUtilities.invokeAndWait(new Runnable() {
                @Override public void run() {
                    frameP.validate();
                    JButton muat = cariTombol(p008, "Muat Ulang");
                    if (muat == null) { p008a[0] = -1; return; }
                    muat.doClick();
                    p008a[0] = !muat.isEnabled() ? 1 : 0;
                    p008a[1] = adaLabelMulai(p008, "Memuat notifikasi") ? 1 : 0;
                }
            });
            cek("P008 panel memuat terpasang saat Muat Ulang memicu fetch",
                    p008a[1] == 1);
            cek("P008 pemicu Muat Ulang nonaktif selama fetch",
                    p008a[0] == 1);
            Thread.sleep(900);
            final int[] p008b = new int[2];
            SwingUtilities.invokeAndWait(new Runnable() {
                @Override public void run() {
                    JButton muat = cariTombol(p008, "Muat Ulang");
                    p008b[0] = (muat != null && muat.isEnabled()) ? 1 : 0;
                    p008b[1] = adaLabelMulai(p008, "Memuat notifikasi") ? 0 : 1;
                }
            });
            cek("P008 pemicu Muat Ulang aktif lagi setelah fetch selesai",
                    p008b[0] == 1);
            cek("P008 keadaan memuat hilang setelah data tampil",
                    p008b[1] == 1);

            SwingUtilities.invokeAndWait(new Runnable() {
                @Override public void run() { frameP.dispose(); }
            });
        }
    }

    private static JButton cariTombol(Component akar, String teks) {
        for (JButton b : kumpulkan(akar, JButton.class)) {
            if (teks.equals(b.getText())) return b;
        }
        return null;
    }

    /** Reset posisi gulir semua JScrollPane di dalam layar ke (0,0). */
    private static void gulungAtas(Component akar) {
        for (javax.swing.JScrollPane sp : kumpulkan(akar, javax.swing.JScrollPane.class)) {
            if (sp.getViewport() != null) {
                sp.getViewport().setViewPosition(new java.awt.Point(0, 0));
            }
            if (sp.getVerticalScrollBar() != null) {
                sp.getVerticalScrollBar().setValue(sp.getVerticalScrollBar().getMinimum());
            }
        }
    }

    /** Cari JViewport induk pertama dari komponen. */
    private static javax.swing.JViewport cariViewport(Component c) {
        Component p = c.getParent();
        while (p != null) {
            if (p instanceof javax.swing.JViewport) return (javax.swing.JViewport) p;
            p = p.getParent();
        }
        return null;
    }

    /**
     * Panel donut dan bar chart berada di viewport yang sama: lebarnya muat
     * (tidak terpotong horizontal) dan bagian atasnya terlihat. Bila
     * wajibUtuh, bagian bawahnya juga harus di dalam viewport.
     */
    private static boolean grafikDalamViewport(Component akar, boolean wajibUtuh,
            StringBuilder info) {
        List<tellink.boundary.PanelDonutStatus> donut =
                kumpulkan(akar, tellink.boundary.PanelDonutStatus.class);
        List<tellink.boundary.PanelBatangAktivitas> batang =
                kumpulkan(akar, tellink.boundary.PanelBatangAktivitas.class);
        if (donut.isEmpty() || batang.isEmpty()) return false;
        tellink.boundary.PanelDonutStatus d = donut.get(0);
        tellink.boundary.PanelBatangAktivitas b = batang.get(0);
        javax.swing.JViewport vp = cariViewport(d);
        if (vp == null || vp != cariViewport(b)) return false;
        java.awt.Rectangle rd = SwingUtilities.convertRectangle(
                d.getParent(), d.getBounds(), vp);
        java.awt.Rectangle rb = SwingUtilities.convertRectangle(
                b.getParent(), b.getBounds(), vp);
        info.append("donut ").append(rd.x).append(",").append(rd.y)
                .append(" ").append(rd.width).append("x").append(rd.height)
                .append("; batang ").append(rb.x).append(",").append(rb.y)
                .append(" ").append(rb.width).append("x").append(rb.height)
                .append("; viewport ").append(vp.getWidth()).append("x")
                .append(vp.getHeight());
        boolean ok = rd.width > 0 && rb.width > 0
                && rd.x >= -1 && rd.x + rd.width <= vp.getWidth() + 2
                && rb.x >= -1 && rb.x + rb.width <= vp.getWidth() + 2
                && rd.y >= -1 && rd.y <= vp.getHeight() - 1
                && rb.y >= -1 && rb.y <= vp.getHeight() - 1;
        if (wajibUtuh) {
            ok = ok && rd.y + rd.height <= vp.getHeight() + 2
                    && rb.y + rb.height <= vp.getHeight() + 2;
        }
        return ok;
    }

    private static boolean adaLabelMulai(Component akar, String awalan) {
        for (javax.swing.JLabel l : kumpulkan(akar, javax.swing.JLabel.class)) {
            String t = l.getText();
            if (t != null && t.startsWith(awalan)) return true;
        }
        return false;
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