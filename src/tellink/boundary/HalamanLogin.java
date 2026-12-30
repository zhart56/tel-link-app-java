package tellink.boundary;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GradientPaint;
import java.awt.RenderingHints;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JComboBox;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.JTextField;

import tellink.control.AuthController;
import tellink.sesi.Sesi;
import tellink.util.GalatBisnis;

/**
 * Boundary: HalamanLogin (P001) — pintu masuk aplikasi (UC #10; FR-01).
 * Menyimulasikan SSO Telkom University dengan dua tahap:
 * kredensial → kode verifikasi → masuk sesuai peran.
 *
 * <p>Tata letak mengikuti referensi desain: kartu besar membulat
 * berisi dua panel — kiri gradien merah dengan identitas & manfaat,
 * kanan putih dengan formulir. Tahap login ditandai pil bertahap
 * "1 · Kredensial → 2 · Verifikasi".</p>
 */
public class HalamanLogin extends JFrame {

    private static final long serialVersionUID = 1L;

    private final Sesi sesi;
    private final Runnable saatBerhasil;

    /** Ukuran diperbesar agar formulir nyaman dibaca (umpan balik pengguna). */
    private static final int TINGGI_KOLOM = 52;
    private static final float FONT_KOLOM = 15f;

    private final JTextField kolomEmail = Ui.kolom(18, TINGGI_KOLOM, FONT_KOLOM);
    private final JPasswordField kolomSandi = Ui.sandi(18, TINGGI_KOLOM, FONT_KOLOM);
    private final JTextField kolomKode = Ui.kolom(18, TINGGI_KOLOM, FONT_KOLOM);
    private final TombolMata tombolLihatSandi = new TombolMata();
    private final JLabel labelGalat = new JLabel(" ");
    private final JLabel labelOtp = new JLabel(" ");
    /** Kotak info tahap 2; hanya tampil saat enrolmen QR (akun baru). */
    private final JPanel infoOtpBox = new PanelKaca(Ui.HIJAU_MUDA, Ui.HIJAU_MUDA, 14);
    private final JButton tombolMasuk = Ui.tombol("Masuk ke Tel-Link");
    private final JButton tombolVerifikasi = Ui.tombol("Verifikasi & Masuk");
    private final JButton tombolGanti = Ui.tombolSekunder("Ganti Akun");
    private final JButton tombolDemo = Ui.tombolSekunder("Gunakan akun demo");
    // Mode Daftar Akun (P001): pendaftaran mandiri mahasiswa baru.
    private final JButton tombolDaftar = Ui.tombol("Daftar Sekarang");
    private final JButton tombolKembaliLogin = Ui.tombolSekunder("Kembali ke Login");
    private final JButton tombolBukaDaftar =
            new JButton("Belum punya akun? Daftar di sini");
    private final JPanel panelDaftar = new PanelIsi();
    private final JTextField kolomDaftarNama =
            Ui.kolom(18, TINGGI_KOLOM, FONT_KOLOM);
    private final JTextField kolomDaftarNim =
            Ui.kolom(18, TINGGI_KOLOM, FONT_KOLOM);
    private final JTextField kolomDaftarEmail =
            Ui.kolom(18, TINGGI_KOLOM, FONT_KOLOM);
    private final JPasswordField kolomDaftarSandi =
            Ui.sandi(18, TINGGI_KOLOM, FONT_KOLOM);
    private final JPasswordField kolomDaftarKonfirmasi =
            Ui.sandi(18, TINGGI_KOLOM, FONT_KOLOM);
    private final JComboBox<String> comboFakultas = Ui.combo();
    private final JTextField kolomDaftarAngkatan =
            Ui.kolom(18, TINGGI_KOLOM, FONT_KOLOM);
    private final javax.swing.JLabel labelQrDaftar = new javax.swing.JLabel();
    private final JTextField kolomKodeDaftar =
            Ui.kolom(18, TINGGI_KOLOM, FONT_KOLOM);
    private final javax.swing.JLabel labelQrLogin = new javax.swing.JLabel();
    private String rahasiaDaftar;
    private boolean modeDaftar;

    /** Panel-panel yang berganti isi. */
    private final JPanel panelKredensial = new PanelIsi();
    private final JPanel panelOtp = new PanelIsi();
    private final JPanel panelAksi = new JPanel();
    private final JLabel labelJudul = new JLabel(" ");
    private final JLabel labelSubjudul = new JLabel(" ");

    /** Segmen pil tahap. */
    private final JPanel segKredensial = segmen("1 · Kredensial");
    private final JPanel segVerifikasi = segmen("2 · Verifikasi");

    /** Pil tahap (trek + indikator merah). */
    private final PanelPil pilTahap = new PanelPil();

    /** Tahap aktif: 1 = kredensial, 2 = verifikasi. */
    private int tahap = 1;

    /** Tinggi tombol aksi (mengikuti font agar tidak terpotong). */
    private int tinggiAksi = 54;

    public HalamanLogin(Sesi sesi, Runnable saatBerhasil) {
        this.sesi = sesi;
        this.saatBerhasil = saatBerhasil;

        setTitle("Tel-Link — Halaman Login (P001)");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1280, 940);
        setMinimumSize(new Dimension(1060, 760));
        setLocationRelativeTo(null);
        getContentPane().setBackground(Ui.ABU_LATAR);
        setLayout(new BorderLayout());

        JPanel kartu = new JPanel(new BorderLayout());
        kartu.setOpaque(false);
        kartu.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        kartu.add(panelKiri(), BorderLayout.WEST);
        kartu.add(panelKanan(), BorderLayout.CENTER);

        // Kartu dibungkus gulir agar tidak ada bagian yang terpotong saat
        // jendela dipakai pada layar pendek (mis. 1366x768) — pada ukuran
        // bawaan gulir tidak muncul.
        // BungkusGulung (Scrollable) harus jadi viewport view agar lebar
        // mengikuti viewport dan scroll vertikal aktif saat konten lebih tinggi.
        JScrollPane gulungKartu = Ui.gulungBebas(new BungkusGulung(kartu));
        gulungKartu.getViewport().setBackground(Ui.ABU_LATAR);
        gulungKartu.setHorizontalScrollBarPolicy(
                javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        gulungKartu.setVerticalScrollBarPolicy(
                javax.swing.ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        add(gulungKartu, BorderLayout.CENTER);

        // ---- aksi ----
        tombolLihatSandi.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                boolean tampil = !tombolLihatSandi.isTampil();
                kolomSandi.setEchoChar(tampil ? (char) 0 : '•');
                tombolLihatSandi.setTampil(tampil);
                tombolLihatSandi.setToolTipText(tampil
                        ? "Sembunyikan password" : "Tampilkan password");
            }
        });
        tombolDemo.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                kolomEmail.setText("budi@student.ac.id");
                kolomSandi.setText("rahasia_budi");
                tampilkanGalat(null);
                kolomSandi.requestFocusInWindow();
            }
        });
        tombolMasuk.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                cekKredensial();
            }
        });
        tombolVerifikasi.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                verifikasiKode();
            }
        });
        tombolGanti.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                kembaliKredensial();
            }
        });
        tombolBukaDaftar.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                tampilkanDaftar();
            }
        });
        tombolDaftar.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                daftarAkun();
            }
        });
        tombolKembaliLogin.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                kembaliKredensial();
            }
        });
        kolomEmail.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                cekKredensial();
            }
        });
        kolomSandi.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                cekKredensial();
            }
        });
        kolomKode.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                verifikasiKode();
            }
        });

        // tombol aksi melebar penuh seperti referensi; tinggi mengikuti
        // font agar teks tidak terpotong pada tampilan ber-DPI tinggi
        tinggiAksi = Math.max(54, tombolMasuk.getPreferredSize().height);
        JButton[] aksi = { tombolMasuk, tombolVerifikasi, tombolGanti,
                tombolDaftar, tombolKembaliLogin };
        for (JButton b : aksi) {
            b.setAlignmentX(Component.LEFT_ALIGNMENT);
            b.setFont(Ui.font(15f, Font.BOLD));
            b.setPreferredSize(new Dimension(0, tinggiAksi));
            b.setMinimumSize(new Dimension(0, tinggiAksi));
            b.setMaximumSize(new Dimension(Integer.MAX_VALUE, tinggiAksi));
        }
        tombolDemo.setAlignmentX(Component.LEFT_ALIGNMENT);
        tombolDemo.setFont(Ui.font(13f, Font.BOLD));

        // "Belum punya akun? Daftar di sini" sebagai teks-link tenang (bukan kotak outline)
        tombolBukaDaftar.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        tombolBukaDaftar.setContentAreaFilled(false);
        tombolBukaDaftar.setBorderPainted(false);
        tombolBukaDaftar.setFocusPainted(false);
        tombolBukaDaftar.setOpaque(false);
        tombolBukaDaftar.setForeground(Ui.LABEL);
        tombolBukaDaftar.setFont(Ui.font(13f));
        tombolBukaDaftar.setCursor(java.awt.Cursor.getPredefinedCursor(
                java.awt.Cursor.HAND_CURSOR));
        tombolBukaDaftar.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
        tombolBukaDaftar.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseEntered(java.awt.event.MouseEvent e) {
                tombolBukaDaftar.setForeground(Ui.MERAH_TELKOM);
            }
            @Override public void mouseExited(java.awt.event.MouseEvent e) {
                tombolBukaDaftar.setForeground(Ui.LABEL);
            }
        });
        int tinggiDemo = Math.max(46, tombolDemo.getPreferredSize().height);
        tombolDemo.setPreferredSize(new Dimension(0, tinggiDemo));
        tombolDemo.setMinimumSize(new Dimension(0, tinggiDemo));
        tombolDemo.setMaximumSize(new Dimension(Integer.MAX_VALUE, tinggiDemo));
        labelGalat.setFont(Ui.font(13.5f, Font.BOLD));
        labelGalat.setForeground(Ui.MERAH_GELAP);
        // JDK modern: maksimum JLabel = preferred sehingga teks panjang
        // terpotong di BoxLayout — beri ruang melebar penuh.
        labelGalat.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        labelGalat.setVisible(false);

        terapkanTahap();
        getRootPane().setDefaultButton(tombolMasuk);
    }

    /* ============================================================
     * PANEL KIRI — identitas & manfaat (gradien merah)
     * ============================================================ */

    private JPanel panelKiri() {
        PanelKiri panel = new PanelKiri();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setPreferredSize(new Dimension(530, 0));
        panel.setBorder(BorderFactory.createEmptyBorder(40, 44, 34, 44));

        // konten kiri ditengahkan vertikal dengan glue antar-kelompok
        panel.add(Box.createVerticalGlue());
        panel.add(barisLogo());
        panel.add(Box.createVerticalGlue());
        panel.add(jarak(12));

        JLabel judul = new JLabel("<html>Satu Ruang untuk<br/>Semua UKM Kampusmu</html>");
        judul.setFont(Ui.font(32f, Font.BOLD));
        judul.setForeground(Ui.PUTIH);
        judul.setAlignmentX(Component.LEFT_ALIGNMENT);
        judul.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 4));
        panel.add(judul);

        panel.add(jarak(10));

        JLabel deskripsi = new JLabel(
                "<html>Semua info UKM, event, dan pendaftaran<br/>"
                + "berkumpul di satu tempat. Tidak perlu lagi<br/>"
                + "tersesat di grup yang tenggelam.</html>");
        deskripsi.setFont(Ui.font(15f));
        deskripsi.setForeground(new Color(0xFF, 0xDD, 0xE4));
        deskripsi.setAlignmentX(Component.LEFT_ALIGNMENT);
        deskripsi.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 4));
        panel.add(deskripsi);

        panel.add(Box.createVerticalGlue());
        panel.add(jarak(12));
        manfaat(panel, "Katalog UKM lengkap dalam satu genggaman");
        panel.add(jarak(11));
        manfaat(panel, "Daftar UKM & event secara online");
        panel.add(jarak(11));
        manfaat(panel, "Kumpulkan badge digital keaktifan");

        panel.add(Box.createVerticalGlue());
        panel.add(jarak(12));
        panel.add(gridMini());
        panel.add(Box.createVerticalGlue());
        panel.add(jarak(12));
        panel.add(figurTestimoni());
        panel.add(Box.createVerticalGlue());

        return panel;
    }

    private JPanel barisLogo() {
        JPanel baris = new JPanel();
        baris.setOpaque(false);
        baris.setLayout(new BoxLayout(baris, BoxLayout.X_AXIS));
        baris.setAlignmentX(Component.LEFT_ALIGNMENT);
        baris.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));

        PanelKaca logo = new PanelKaca(Ui.PUTIH, 16);
        logo.setLayout(new BorderLayout());
        logo.setPreferredSize(new Dimension(54, 54));
        logo.setMinimumSize(new Dimension(54, 54));
        logo.setMaximumSize(new Dimension(54, 54));
        JLabel tl = new JLabel("TL", SwingConstants.CENTER);
        tl.setFont(Ui.font(18f, Font.BOLD));
        tl.setForeground(Ui.MERAH_TELKOM);
        logo.add(tl, BorderLayout.CENTER);

        JLabel nama = new JLabel("Tel-Link");
        nama.setFont(Ui.font(22f, Font.BOLD));
        nama.setForeground(Ui.PUTIH);

        baris.add(logo);
        baris.add(Box.createHorizontalStrut(12));
        baris.add(nama);
        baris.add(Box.createHorizontalGlue());
        return baris;
    }

    /** Satu baris manfaat dengan ikon centang. */
    private void manfaat(JPanel induk, String teks) {
        JPanel baris = new JPanel();
        baris.setOpaque(false);
        baris.setLayout(new BoxLayout(baris, BoxLayout.X_AXIS));
        baris.setAlignmentX(Component.LEFT_ALIGNMENT);
        baris.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));

        JComponent ikon = Ui.ikonCentang(Ui.PUTIH, Ui.MERAH_TELKOM, 30);
        ikon.setPreferredSize(new Dimension(30, 30));
        ikon.setMinimumSize(new Dimension(30, 30));
        ikon.setMaximumSize(new Dimension(30, 30));

        JLabel label = new JLabel(teks);
        label.setFont(Ui.font(14.5f, Font.BOLD));
        label.setForeground(Ui.PUTIH);
        label.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 4));

        baris.add(ikon);
        baris.add(Box.createHorizontalStrut(12));
        baris.add(label);
        induk.add(baris);
    }

    /** Tiga kartu mini UKM (lebar sama rata). */
    private JPanel gridMini() {
        JPanel grid = new JPanel(new java.awt.GridLayout(1, 3, 9, 0));
        grid.setOpaque(false);
        grid.setAlignmentX(Component.LEFT_ALIGNMENT);
        // maksimum longgar: tinggi mengikuti font (aman di DPI tinggi)
        grid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 160));
        grid.add(kartuMini("B", "UKM Basket", "45 anggota"));
        grid.add(kartuMini("R", "UKM Robotik", "32 anggota"));
        grid.add(kartuMini("F", "UKM Fotografi", "27 anggota"));
        return grid;
    }

    private JPanel kartuMini(String inisial, String nama, String ket) {
        PanelKaca p = new PanelKaca(16);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createEmptyBorder(13, 13, 13, 13));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);

        PanelKaca ikon = new PanelKaca(Ui.PUTIH, 10);
        ikon.setLayout(new BorderLayout());
        ikon.setPreferredSize(new Dimension(38, 38));
        ikon.setMinimumSize(new Dimension(38, 38));
        ikon.setMaximumSize(new Dimension(38, 38));
        JLabel in = new JLabel(inisial, SwingConstants.CENTER);
        in.setFont(Ui.font(14.5f, Font.BOLD));
        in.setForeground(Ui.MERAH_GELAP);
        ikon.add(in, BorderLayout.CENTER);

        JLabel n = new JLabel(nama);
        n.setFont(Ui.font(12.5f, Font.BOLD));
        n.setForeground(Ui.PUTIH);
        n.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 4));

        JLabel k = new JLabel(ket);
        k.setFont(Ui.font(12f));
        k.setForeground(new Color(0xFF, 0xDD, 0xE4));
        k.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 4));

        p.add(ikon);
        p.add(jarak(7));
        p.add(n);
        p.add(k);
        return p;
    }

    /** Figur testimoni. */
    private JPanel figurTestimoni() {
        PanelKaca figur = new PanelKaca(16);
        figur.setLayout(new BoxLayout(figur, BoxLayout.Y_AXIS));
        figur.setAlignmentX(Component.LEFT_ALIGNMENT);
        figur.setBorder(BorderFactory.createEmptyBorder(15, 17, 15, 17));
        figur.setMaximumSize(new Dimension(Integer.MAX_VALUE, 196));

        JLabel kutipan = new JLabel(
                "<html>“Sejak pakai Tel-Link, info lomba UKM<br/>"
                + "tidak pernah ketinggalan lagi.”</html>");
        kutipan.setFont(Ui.font(14f));
        kutipan.setForeground(Ui.PUTIH);
        figur.add(kutipan);
        figur.add(jarak(11));

        JPanel baris = new JPanel();
        baris.setOpaque(false);
        baris.setLayout(new BoxLayout(baris, BoxLayout.X_AXIS));
        baris.setAlignmentX(Component.LEFT_ALIGNMENT);
        baris.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));

        PanelKaca avatar = new PanelKaca(Ui.PUTIH, 19);
        avatar.setLayout(new BorderLayout());
        avatar.setPreferredSize(new Dimension(40, 40));
        avatar.setMinimumSize(new Dimension(40, 40));
        avatar.setMaximumSize(new Dimension(40, 40));
        JLabel inisial = new JLabel("BS", SwingConstants.CENTER);
        inisial.setFont(Ui.font(12.5f, Font.BOLD));
        inisial.setForeground(Ui.MERAH_GELAP);
        avatar.add(inisial, BorderLayout.CENTER);

        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel no = new JLabel("Budi Santoso · Informatika 2023");
        no.setFont(Ui.font(13.5f, Font.BOLD));
        no.setForeground(Ui.PUTIH);
        no.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 4));
        no.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));
        info.add(no);
        JLabel ng = new JLabel("Anggota UKM Basket");
        ng.setFont(Ui.font(12.5f));
        ng.setForeground(new Color(0xFF, 0xF3, 0xC4));
        ng.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 4));
        ng.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
        info.add(ng);

        baris.add(avatar);
        baris.add(Box.createHorizontalStrut(11));
        info.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        baris.add(info);
        figur.add(baris);
        return figur;
    }

    /* ============================================================
     * PANEL KANAN — formulir
     * ============================================================ */

    private JPanel panelKanan() {
        JPanel panel = new JPanel();
        panel.setOpaque(true);
        panel.setBackground(Ui.PUTIH);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(36, 46, 26, 46));

        // formulir ditengahkan vertikal pada jendela tinggi
        panel.add(Box.createVerticalGlue());
        panel.add(pilTahap());
        panel.add(jarak(20));

        labelJudul.setFont(Ui.font(28f, Font.BOLD));
        labelJudul.setForeground(Ui.TEKS);
        labelJudul.setAlignmentX(Component.LEFT_ALIGNMENT);
        // JDK modern: tanpa maksimum lebar penuh, judul/subjudul akan
        // terpotong karena maksimum JLabel = preferred-nya. Tinggi tetap
        // mengikuti preferred agar tak menyedot ruang kosong.
        labelJudul.setMaximumSize(new Dimension(Integer.MAX_VALUE,
                labelJudul.getPreferredSize().height));
        panel.add(labelJudul);
        panel.add(jarak(5));

        labelSubjudul.setFont(Ui.font(14.5f));
        labelSubjudul.setForeground(Ui.ABU_TEKS);
        labelSubjudul.setAlignmentX(Component.LEFT_ALIGNMENT);
        labelSubjudul.setMaximumSize(new Dimension(Integer.MAX_VALUE,
                labelSubjudul.getPreferredSize().height));
        panel.add(labelSubjudul);
        panel.add(jarak(20));

        // kolom form terpusat maks 440px (V3)
        JPanel wadahForm = new JPanel();
        wadahForm.setOpaque(false);
        wadahForm.setLayout(new BoxLayout(wadahForm, BoxLayout.X_AXIS));
        wadahForm.setAlignmentX(Component.LEFT_ALIGNMENT);
        wadahForm.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        JPanel kolomForm = new JPanel() {
            @Override public Dimension getPreferredSize() {
                Dimension d = super.getPreferredSize();
                d.width = 440;
                return d;
            }

            @Override public Dimension getMinimumSize() {
                Dimension d = super.getMinimumSize();
                d.width = 440;
                return d;
            }
        };
        kolomForm.setOpaque(false);
        kolomForm.setLayout(new BoxLayout(kolomForm, BoxLayout.Y_AXIS));
        kolomForm.setMaximumSize(new Dimension(440, Integer.MAX_VALUE));
        kolomForm.add(kartuForm());
        wadahForm.add(Box.createHorizontalGlue());
        wadahForm.add(kolomForm);
        wadahForm.add(Box.createHorizontalGlue());
        panel.add(wadahForm);

        return panel;
    }

    /** Strip informasi keamanan di dasar panel formulir. */
    private JPanel panelBawah() {
        JPanel p = new JPanel(new BorderLayout(12, 0));
        p.setOpaque(true);
        p.setBackground(new Color(0xF9, 0xFA, 0xFB));
        p.setBorder(BorderFactory.createCompoundBorder(
                new Ui.RoundBorder(Ui.ABU_GARIS, 14, 1),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));

        JLabel badge = new JLabel("AKUN KAMPUS");
        badge.setFont(Ui.font(11f, Font.BOLD));
        badge.setForeground(Ui.MERAH_GELAP);
        badge.setVerticalAlignment(SwingConstants.CENTER);
        badge.setPreferredSize(new Dimension(104, 28));
        badge.setHorizontalAlignment(SwingConstants.CENTER);
        badge.setOpaque(true);
        badge.setBackground(Ui.PUTIH);
        badge.setBorder(new Ui.RoundBorder(Ui.ABU_GARIS, 12, 1));

        JLabel ket = new JLabel(
                "<html>Gunakan NIM/email resmi Telkom University.<br/>"
                + "Kode authenticator berubah setiap 30 detik.</html>");
        ket.setFont(Ui.font(12.5f));
        ket.setForeground(Ui.ABU_TEKS);

        p.add(badge, BorderLayout.WEST);
        p.add(ket, BorderLayout.CENTER);
        return p;
    }

    /** Pil dua segmen: 1 Kredensial / 2 Verifikasi. */
    private JPanel pilTahap() {
        if (pilTahap.getComponentCount() == 0) {
            pilTahap.setLayout(new java.awt.GridLayout(1, 2, 0, 0));
            pilTahap.setAlignmentX(Component.LEFT_ALIGNMENT);
            pilTahap.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));
            pilTahap.setPreferredSize(new Dimension(0, 54));

            segKredensial.setOpaque(false);
            segVerifikasi.setOpaque(false);
            segKredensial.setLayout(new BoxLayout(segKredensial, BoxLayout.X_AXIS));
            segVerifikasi.setLayout(new BoxLayout(segVerifikasi, BoxLayout.X_AXIS));

            pilTahap.add(segKredensial);
            pilTahap.add(segVerifikasi);
        }
        return pilTahap;
    }

    /** Satu segmen pil tahap. */
    private JPanel segmen(String teks) {
        JPanel seg = new JPanel();
        seg.setOpaque(true);
        seg.setLayout(new BoxLayout(seg, BoxLayout.X_AXIS));
        seg.add(Box.createHorizontalGlue());
        JLabel l = new JLabel(teks);
        l.setFont(Ui.font(15f, Font.BOLD));
        l.setForeground(Ui.PUTIH);
        seg.add(l);
        seg.add(Box.createHorizontalGlue());
        return seg;
    }

    /** Terapkan tampilan sesuai tahap aktif. */
    private void terapkanTahap() {
        if (modeDaftar) {
            pilTahap.setTahap(1);
            segmenWarna(segKredensial, false);
            segmenWarna(segVerifikasi, false);
            labelJudul.setText("Buat akun Tel-Link");
            labelSubjudul.setText(
                    "Daftar dengan NIM, email kampus, dan kata sandi.");
            panelKredensial.setVisible(false);
            panelOtp.setVisible(false);
            panelDaftar.setVisible(true);
            panelAksi.removeAll();
            panelAksi.add(tombolDaftar);
            panelAksi.add(jarak(9));
            panelAksi.add(tombolKembaliLogin);
            panelAksi.setMaximumSize(new Dimension(Integer.MAX_VALUE,
                    tinggiAksi * 2 + 9));
            panelAksi.revalidate();
            getRootPane().setDefaultButton(tombolDaftar);
            revalidate();
            repaint();
            return;
        }
        boolean tahap1 = tahap == 1;
        pilTahap.setTahap(tahap);
        segmenWarna(segKredensial, tahap1);
        segmenWarna(segVerifikasi, !tahap1);

        labelJudul.setText(tahap1
                ? "Selamat datang kembali!"
                : "Verifikasi identitas");
        labelSubjudul.setText(tahap1
                ? "Masuk dengan akun NIM atau email Telkom University."
                : "Masukkan kode 6 digit dari aplikasi authenticator (Google/Microsoft Authenticator).");

        panelKredensial.setVisible(tahap1);
        panelDaftar.setVisible(false);
        panelOtp.setVisible(!tahap1);

        panelAksi.removeAll();
        panelAksi.add(tahap1 ? tombolMasuk : tombolVerifikasi);
        if (!tahap1) {
            panelAksi.add(jarak(9));
            panelAksi.add(tombolGanti);
        }
        panelAksi.setMaximumSize(new Dimension(Integer.MAX_VALUE,
                tahap1 ? tinggiAksi : tinggiAksi * 2 + 9));
        panelAksi.revalidate();

        getRootPane().setDefaultButton(tahap1 ? tombolMasuk : null);
        revalidate();
        repaint();
    }

    /** Terapkan warna teks segmen pil tahap. */
    private void segmenWarna(JPanel seg, boolean aktif) {
        for (Component c : seg.getComponents()) {
            if (c instanceof JLabel) {
                ((JLabel) c).setForeground(aktif ? Ui.PUTIH : Ui.ABU_TEKS);
            }
        }
    }

    /** Kartu putih berisi formulir. */
    private JPanel kartuForm() {
        // PanelIsi: maksimum = preferred agar tak merenggang di panel kanan
        JPanel kartu = new PanelIsi();
        kartu.setLayout(new BoxLayout(kartu, BoxLayout.Y_AXIS));
        kartu.setAlignmentX(Component.LEFT_ALIGNMENT);

        // --- isi tahap 1 ---
        panelKredensial.setLayout(new BoxLayout(panelKredensial, BoxLayout.Y_AXIS));
        panelKredensial.setAlignmentX(Component.LEFT_ALIGNMENT);
        panelKredensial.add(labelInput("NIM / Email Kampus"));
        panelKredensial.add(kolomEmail);
        panelKredensial.add(jarak(14));
        panelKredensial.add(labelInput("Password"));
        // Kolom sandi selebar kolom email; tombol mata menumpuk di
        // dalam ujung kanan kolom (layout khusus). Urutan add penting:
        // komponen index0 dipaint terakhir (di atas) pada AWT, jadi
        // tombol mata harus add duluan agar tidak tertimpa kolom.
        JPanel barisSandi = new JPanel();
        barisSandi.setLayout(new LayoutKolomMata());
        barisSandi.setOpaque(false);
        barisSandi.setAlignmentX(Component.LEFT_ALIGNMENT);
        barisSandi.setMaximumSize(new Dimension(Integer.MAX_VALUE, TINGGI_KOLOM));
        kolomSandi.setPreferredSize(new Dimension(0, TINGGI_KOLOM));
        kolomSandi.setMargin(new java.awt.Insets(0, 0, 0, 52));
        kolomSandi.setAlignmentX(Component.LEFT_ALIGNMENT);
        kolomSandi.setAlignmentY(Component.CENTER_ALIGNMENT);
        tombolLihatSandi.setAlignmentX(Component.RIGHT_ALIGNMENT);
        tombolLihatSandi.setAlignmentY(Component.CENTER_ALIGNMENT);
        barisSandi.add(tombolLihatSandi);
        barisSandi.add(kolomSandi);
        panelKredensial.add(barisSandi);
        panelKredensial.add(jarak(10));
        panelKredensial.add(tombolDemo);

        panelKredensial.add(jarak(8));
        tombolBukaDaftar.setText(
                "<html><div style='width:360px'>Belum punya akun? Daftar di sini</div></html>");
        tombolBukaDaftar.setMaximumSize(new Dimension(400, 28));
        panelKredensial.add(tombolBukaDaftar);

        // --- isi Daftar Akun ---
        panelDaftar.setLayout(new BoxLayout(panelDaftar, BoxLayout.Y_AXIS));
        panelDaftar.setAlignmentX(Component.LEFT_ALIGNMENT);
        panelDaftar.add(labelInput("Nama Lengkap"));
        panelDaftar.add(kolomDaftarNama);
        panelDaftar.add(jarak(12));
        panelDaftar.add(labelInput("NIM"));
        panelDaftar.add(kolomDaftarNim);
        panelDaftar.add(jarak(12));
        panelDaftar.add(labelInput("Email Kampus"));
        panelDaftar.add(kolomDaftarEmail);
        panelDaftar.add(jarak(12));
        panelDaftar.add(labelInput("Fakultas"));
        comboFakultas.addItem("Fakultas Informatika");
        comboFakultas.addItem("Fakultas Rekayasa Industri");
        comboFakultas.addItem("Fakultas Teknik Elektro");
        comboFakultas.addItem("Fakultas Ekonomi dan Bisnis");
        comboFakultas.addItem("Fakultas Ilmu Komunikasi");
        comboFakultas.addItem("Fakultas Desain Kreatif dan Bisnis Digital");
        comboFakultas.addItem("Fakultas Industri Kreatif");
        comboFakultas.setAlignmentX(Component.LEFT_ALIGNMENT);
        comboFakultas.setFont(Ui.font(14.5f));
        comboFakultas.setPreferredSize(new Dimension(0, TINGGI_KOLOM));
        comboFakultas.setMinimumSize(new Dimension(0, TINGGI_KOLOM));
        comboFakultas.setMaximumSize(new Dimension(Integer.MAX_VALUE, TINGGI_KOLOM));
        panelDaftar.add(comboFakultas);
        panelDaftar.add(jarak(12));
        panelDaftar.add(labelInput("Tahun Angkatan"));
        panelDaftar.add(kolomDaftarAngkatan);
        panelDaftar.add(jarak(12));
        panelDaftar.add(labelInput("Kata Sandi (minimal 6 karakter)"));
        panelDaftar.add(kolomDaftarSandi);
        panelDaftar.add(jarak(12));
        panelDaftar.add(labelInput("Konfirmasi Kata Sandi"));
        panelDaftar.add(kolomDaftarKonfirmasi);
        panelDaftar.add(jarak(16));
        panelDaftar.add(labelInput("Pindai QR dengan aplikasi authenticator"));
        labelQrDaftar.setAlignmentX(Component.LEFT_ALIGNMENT);
        panelDaftar.add(labelQrDaftar);
        panelDaftar.add(jarak(10));
        panelDaftar.add(labelInput("Kode Authenticator (6 digit)"));
        panelDaftar.add(kolomKodeDaftar);

        // --- isi tahap 2 ---
        panelOtp.setLayout(new BoxLayout(panelOtp, BoxLayout.Y_AXIS));
        panelOtp.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel info = infoOtpBox;
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        info.setAlignmentX(Component.LEFT_ALIGNMENT);
        labelQrLogin.setAlignmentX(Component.LEFT_ALIGNMENT);
        info.add(labelQrLogin);
        info.add(Box.createVerticalStrut(8));
        labelOtp.setFont(Ui.font(14f));
        labelOtp.setForeground(Ui.HIJAU);
        labelOtp.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));
        info.add(labelOtp);
        info.setVisible(false);
        // Tombol kembali tahap 2 (selaras Figma): kembali ke tahap
        // kredensial bila pengguna tidak jadi memakai akun ini.
        javax.swing.JButton tombolKembaliTahap2 =
                new javax.swing.JButton("< Kembali");
        tombolKembaliTahap2.setFont(Ui.font(14f, Font.BOLD));
        tombolKembaliTahap2.setForeground(Ui.MERAH_TELKOM);
        tombolKembaliTahap2.setContentAreaFilled(false);
        tombolKembaliTahap2.setBorderPainted(false);
        tombolKembaliTahap2.setFocusPainted(false);
        tombolKembaliTahap2.setCursor(java.awt.Cursor.getPredefinedCursor(
                java.awt.Cursor.HAND_CURSOR));
        tombolKembaliTahap2.setAlignmentX(Component.LEFT_ALIGNMENT);
        tombolKembaliTahap2.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        tombolKembaliTahap2.setMargin(new java.awt.Insets(0, 0, 0, 0));
        tombolKembaliTahap2.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        tombolKembaliTahap2.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                kembaliKredensial();
            }
        });
        panelOtp.add(tombolKembaliTahap2);
        panelOtp.add(jarak(8));
        panelOtp.add(info);
        panelOtp.add(jarak(14));
        panelOtp.add(labelInput("Kode Verifikasi"));
        panelOtp.add(kolomKode);

        kartu.add(panelKredensial);
        kartu.add(panelDaftar);
        kartu.add(panelOtp);
        kartu.add(jarak(6));
        kartu.add(labelGalat);
        kartu.add(jarak(6));

        panelAksi.setOpaque(false);
        panelAksi.setLayout(new BoxLayout(panelAksi, BoxLayout.Y_AXIS));
        panelAksi.setAlignmentX(Component.LEFT_ALIGNMENT);
        panelAksi.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        kartu.add(panelAksi);

        kartu.setAlignmentX(Component.CENTER_ALIGNMENT);
        kartu.setMaximumSize(new Dimension(440, Integer.MAX_VALUE));
        kartu.add(jarak(16));
        JLabel catatan = new JLabel(
                "<html><div style='text-align:center'>"
                + "Dengan masuk, kamu menyetujui Ketentuan Layanan<br/>"
                + "Tel-Link · Kampus Aktif"
                + "</div></html>");
        // Bungkus di dalam lebar kolom form (440px); alignmentX kiri agar
        // tidak tergeser oleh BoxLayout yang mencampur alignment anak.
        catatan.setFont(Ui.font(12.5f));
        catatan.setForeground(Ui.ABU_LEMBUT);
        catatan.setHorizontalAlignment(SwingConstants.CENTER);
        catatan.setAlignmentX(Component.LEFT_ALIGNMENT);
        catatan.setMaximumSize(new Dimension(440, Integer.MAX_VALUE));
        kartu.add(catatan);
        kartu.add(jarak(14));
        kartu.add(panelBawah());

        return kartu;
    }

    /** Label input tebal (diperbesar mengikuti formulir). */
    private JLabel labelInput(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(Ui.font(14.5f, Font.BOLD));
        l.setForeground(Ui.TEKS);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        l.setBorder(BorderFactory.createEmptyBorder(0, 0, 6, 0));
        return l;
    }

    /** Spasi vertikal. */
    private Component jarak(int tinggi) {
        return Box.createVerticalStrut(tinggi);
    }

    /**
     * Tata letak baris kolom sandi: kolom teks selebar penuh baris,
     * tombol mata menumpuk rapi di ujung kanan (tinggi penuh baris).
     * Dipakai agar lebar kolom sandi persis sama dengan kolom email.
     */
    private static class LayoutKolomMata implements java.awt.LayoutManager2 {
        private static final int TINGGI = 52;

        @Override public void addLayoutComponent(String nama, Component c) { }
        @Override public void addLayoutComponent(Component c, Object kons) { }
        @Override public void removeLayoutComponent(Component c) { }
        @Override public void invalidateLayout(Container p) { }
        @Override public float getLayoutAlignmentX(Container p) { return 0f; }
        @Override public float getLayoutAlignmentY(Container p) { return 0.5f; }
        @Override public Dimension preferredLayoutSize(Container p) {
            return new Dimension(0, TINGGI);
        }
        @Override public Dimension minimumLayoutSize(Container p) {
            return new Dimension(0, TINGGI);
        }
        @Override public Dimension maximumLayoutSize(Container p) {
            return new Dimension(Integer.MAX_VALUE, TINGGI);
        }
        @Override public void layoutContainer(Container p) {
            int w = p.getWidth();
            int h = p.getHeight();
            for (Component c : p.getComponents()) {
                if (c instanceof TombolMata) {
                    int lebar = c.getPreferredSize().width;
                    c.setBounds(Math.max(0, w - lebar), 0, lebar, h);
                } else {
                    c.setBounds(0, 0, w, h);
                }
            }
        }
    }

    /* ============================================================
     * PANEL KIRI — gradasi + pola
     * ============================================================ */

    /**
     * Panel isi transparan dengan maksimum = preferred sehingga BoxLayout
     * tidak merenggangkannya (mencegah celah kosong maupun terpotong).
     */
    private static class PanelIsi extends JPanel {
        private static final long serialVersionUID = 1L;

        PanelIsi() {
            setOpaque(false);
        }

        @Override public Dimension getMaximumSize() {
            // Lebar boleh mengikuti panel induk (kolom simetris selebar
            // tombol); tinggi tetap sesuai isi agar tidak merenggang.
            Dimension prefers = getPreferredSize();
            return new Dimension(Integer.MAX_VALUE, prefers.height);
        }
    }

    /**
     * Pembungkus gulir kartu login: mengikuti tinggi viewport (kartu
     * mengisi jendela) ketika konten muat, dan mengaktifkan gulir saat
     * jendela lebih pendek dari isi sehingga tidak ada yang terpotong.
     */
    private static class BungkusGulung extends JPanel
            implements javax.swing.Scrollable {
        private static final long serialVersionUID = 1L;

        BungkusGulung(JComponent isi) {
            setOpaque(false);
            setLayout(new BorderLayout());
            add(isi, BorderLayout.CENTER);
        }

        @Override public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override public int getScrollableUnitIncrement(
                java.awt.Rectangle r, int orientasi, int arah) {
            return 18;
        }

        @Override public int getScrollableBlockIncrement(
                java.awt.Rectangle r, int orientasi, int arah) {
            return 120;
        }

        @Override public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override public boolean getScrollableTracksViewportHeight() {
            java.awt.Container induk = getParent();
            return induk != null
                    && getPreferredSize().height <= induk.getHeight();
        }
    }

    /** Tombol ikon mata untuk menampilkan/menyembunyikan password. */
    private static class TombolMata extends JButton {
        private static final long serialVersionUID = 1L;
        private boolean tampil;
        private boolean hover;

        TombolMata() {
            setToolTipText("Tampilkan password");
            setPreferredSize(new Dimension(52, 52));
            setMinimumSize(new Dimension(52, 52));
            setMaximumSize(new Dimension(52, 52));
            setFocusable(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setOpaque(false);
            setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
            addMouseListener(new java.awt.event.MouseAdapter() {
                @Override public void mouseEntered(java.awt.event.MouseEvent e) {
                    hover = true; repaint();
                }
                @Override public void mouseExited(java.awt.event.MouseEvent e) {
                    hover = false; repaint();
                }
            });
        }

        boolean isTampil() {
            return tampil;
        }

        void setTampil(boolean nilai) {
            tampil = nilai;
            repaint();
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            // hanya latar hover lembut (tombol menumpuk di dalam kolom)
            if (hover) {
                g2.setColor(Ui.MERAH_LATAR);
                g2.fillRoundRect(0, 0, w - 1, h - 1, 12, 12);
            }

            g2.setColor(Ui.ABU_TEKS);
            g2.setStroke(new java.awt.BasicStroke(1.8f,
                    java.awt.BasicStroke.CAP_ROUND,
                    java.awt.BasicStroke.JOIN_ROUND));
            int cx = w / 2;
            int cy = h / 2;
            g2.drawOval(cx - 11, cy - 7, 22, 14);
            g2.fillOval(cx - 3, cy - 3, 6, 6);
            if (!tampil) {
                g2.drawLine(cx - 10, cy + 8, cx + 10, cy - 8);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Panel kaca (frosted): isian putih transparan dengan sudut
     * membulat, meniru gaya <code>bg-white/15</code> pada referensi.
     */
    private static class PanelKaca extends JPanel {
        private static final long serialVersionUID = 1L;
        private final int radius;
        private final Color isi;
        private final Color garis;

        PanelKaca(int radius) {
            this(new Color(0xFF, 0xFF, 0xFF, 40),
                    new Color(0xFF, 0xFF, 0xFF, 70), radius);
        }

        PanelKaca(Color isi, int radius) {
            this(isi, isi, radius);
        }

        PanelKaca(Color isi, Color garis, int radius) {
            this.isi = isi;
            this.garis = garis;
            this.radius = radius;
            setOpaque(false);
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(isi);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1,
                    radius * 2, radius * 2);
            g2.setColor(garis);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1,
                    radius * 2, radius * 2);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Pil tahap: trek pink membulat + indikator merah yang bergeser
     * ke kanan saat tahap 2 (meniru slider pada referensi desain).
     */
    private static class PanelPil extends JPanel {
        private static final long serialVersionUID = 1L;
        private int tahap = 1;
        private float posisi = 0f;
        private float targetPosisi = 0f;
        private final javax.swing.Timer animationTimer;

        PanelPil() {
            setOpaque(false);
            animationTimer = new javax.swing.Timer(16, new java.awt.event.ActionListener() {
                @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                    posisi += (targetPosisi - posisi) * 0.28f;
                    if (Math.abs(targetPosisi - posisi) < 0.01f) {
                        posisi = targetPosisi;
                        animationTimer.stop();
                    }
                    repaint();
                }
            });
            animationTimer.setInitialDelay(0);
        }

        void setTahap(int t) {
            this.tahap = t;
            targetPosisi = t == 1 ? 0f : 1f;
            if (animationTimer.isRunning()) animationTimer.stop();
            animationTimer.start();
            repaint();
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();

            // trek
            g2.setColor(Ui.ABU_SOFT);
            g2.fillRoundRect(0, 0, w - 1, h - 1, h, h);

            // indikator merah (setengah lebar, geser halus sesuai tahap)
            int pad = 4;
            int lebarTrek = Math.max(1, w - pad * 2);
            int lebarIndikator = lebarTrek / 2;
            int x = pad + Math.round(posisi * lebarIndikator);
            g2.setColor(Ui.MERAH_TELKOM);
            g2.fillRoundRect(x, pad, lebarIndikator, h - pad * 2, h, h);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class PanelKiri extends JPanel {
        private static final long serialVersionUID = 1L;
        private double fase = 0d;
        private final javax.swing.Timer animationTimer;

        PanelKiri() {
            setOpaque(true);
            setBackground(Ui.MERAH_PEKAT);
            animationTimer = new javax.swing.Timer(55, new java.awt.event.ActionListener() {
                @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                    fase += 0.045d;
                    repaint();
                }
            });
            animationTimer.setInitialDelay(0);
            addHierarchyListener(new java.awt.event.HierarchyListener() {
                @Override public void hierarchyChanged(java.awt.event.HierarchyEvent e) {
                    if (isShowing()) animationTimer.start();
                    else animationTimer.stop();
                }
            });
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            // gradasi halus #7A1216 -> #B91C1C -> #DC2626
            g2.setPaint(new GradientPaint(0, 0, new Color(0x7A, 0x12, 0x16), w, h, Ui.PRIMARY));
            g2.fillRect(0, 0, w, h);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /* ============================================================
     * AKSI
     * ============================================================ */

    /** Tahap 1: periksa email + sandi, lalu minta kode verifikasi. */
    private void cekKredensial() {
        tampilkanGalat(null);
        try {
            String email = kolomEmail.getText();
            String sandi = new String(kolomSandi.getPassword());
            if (email == null || email.trim().isEmpty()
                    || sandi == null || sandi.isEmpty()) {
                throw new GalatBisnis("NIM/email dan password wajib diisi.");
            }
            AuthController.tahapKredensial(sesi, email, sandi);
            // Authenticator asli (Google/Microsoft): kode TIDAK ditampilkan
            // di layar. Kotak info hanya muncul saat enrolmen (pindai QR).
            Sesi.Tantangan tantangan = sesi.tantanganOtp();
            if (tantangan != null && tantangan.perluEnroll && tantangan.rahasia != null) {
                labelQrLogin.setIcon(qrDariUri(AuthController.uriOtp(
                        tantangan.email, tantangan.rahasia)));
                labelQrLogin.setVisible(true);
                infoOtpBox.setVisible(true);
                labelOtp.setText("<html><div style='width:430px'>"
                        + "<b>Pindai QR di atas dengan aplikasi authenticator,"
                        + " lalu masukkan kode 6 digitnya.</b>"
                        + "<br/><span style='color:#4B5563'>Kode berlaku 30 detik "
                        + "dan berubah setiap 30 detik.</span></div></html>");
            } else {
                labelQrLogin.setIcon(null);
                labelQrLogin.setVisible(false);
                infoOtpBox.setVisible(false);
            }
            tahap = 2;
            terapkanTahap();
            kolomKode.requestFocusInWindow();
        } catch (GalatBisnis e) {
            tampilkanGalat(e.getMessage());
        } catch (Exception e) {
            tampilkanGalat("Gagal memuat data. Mohon periksa koneksi Anda. ("
                    + e.getMessage() + ")");
        }
    }

    /** Tahap 2: verifikasi kode lalu masuk sesi. */
    private void verifikasiKode() {
        try {
            AuthController.tahapVerifikasi(sesi, kolomEmail.getText(), kolomKode.getText());
            dispose();
            saatBerhasil.run();
        } catch (GalatBisnis e) {
            tampilkanGalat(e.getMessage());
        } catch (Exception e) {
            tampilkanGalat("Gagal memuat data. Mohon periksa koneksi Anda. ("
                    + e.getMessage() + ")");
        }
    }

    /** Tampilkan pesan galat inline dengan tampilan yang konsisten. */
    private void tampilkanGalat(String pesan) {
        if (pesan == null || pesan.trim().isEmpty()) {
            labelGalat.setText(" ");
            labelGalat.setVisible(false);
        } else {
            labelGalat.setText("<html><div style='width:560px'>"
                    + escapeHtml(pesan) + "</div></html>");
            labelGalat.setVisible(true);
        }
        labelGalat.setForeground(Ui.MERAH_GELAP);
        labelGalat.revalidate();
    }

    private static String escapeHtml(String teks) {
        return teks.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    /** Kembali ke tahap kredensial. */
    private void kembaliKredensial() {
        modeDaftar = false;
        tahap = 1;
        sesi.setTantanganOtp(null);
        kolomKode.setText("");
        tampilkanGalat(null);
        terapkanTahap();
        kolomEmail.requestFocusInWindow();
    }

    /** Beralih ke mode Daftar Akun pada P001 (sekaligus membuat QR enrolmen). */
    private void tampilkanDaftar() {
        modeDaftar = true;
        rahasiaDaftar = AuthController.buatRahasiaTotp();
        String emailSementara = kolomDaftarEmail.getText().trim();
        if (emailSementara.isEmpty()) emailSementara = "pengguna";
        labelQrDaftar.setIcon(qrDariUri(
                AuthController.uriOtp(emailSementara, rahasiaDaftar)));
        tampilkanGalat(null);
        terapkanTahap();
        kolomDaftarNama.requestFocusInWindow();
    }

    /** Gambar QR enrolmen authenticator (ZXing) dari URI otpauth. */
    private static javax.swing.ImageIcon qrDariUri(String uri) {
        try {
            com.google.zxing.Writer writer =
                    new com.google.zxing.qrcode.QRCodeWriter();
            int ukuran = 168;
            com.google.zxing.common.BitMatrix matriks = writer.encode(
                    uri, com.google.zxing.BarcodeFormat.QR_CODE,
                    ukuran, ukuran);
            java.awt.image.BufferedImage gambar =
                    new java.awt.image.BufferedImage(ukuran, ukuran,
                            java.awt.image.BufferedImage.TYPE_INT_RGB);
            for (int y = 0; y < ukuran; y++) {
                for (int x = 0; x < ukuran; x++) {
                    gambar.setRGB(x, y,
                            matriks.get(x, y) ? 0xFF202124 : 0xFFFFFFFF);
                }
            }
            return new javax.swing.ImageIcon(gambar);
        } catch (Exception e) {
            return null;
        }
    }

    /** Daftar akun mahasiswa baru, lalu kembali ke mode login. */
    private void daftarAkun() {
        tampilkanGalat(null);
        try {
            int angkatan;
            try {
                angkatan = Integer.parseInt(
                        kolomDaftarAngkatan.getText().trim());
            } catch (NumberFormatException nfe) {
                throw new GalatBisnis(
                        "Tahun angkatan harus angka (mis. 2024).");
            }
            AuthController.daftarAkun(
                    kolomDaftarNama.getText(),
                    kolomDaftarNim.getText(),
                    kolomDaftarEmail.getText(),
                    new String(kolomDaftarSandi.getPassword()),
                    new String(kolomDaftarKonfirmasi.getPassword()),
                    (String) comboFakultas.getSelectedItem(),
                    angkatan,
                    rahasiaDaftar,
                    kolomKodeDaftar.getText().trim());
            DialogBertema.pesanSukses(this,
                    "Akun berhasil dibuat. Silakan masuk dengan NIM/email "
                            + "dan kata sandi yang baru dibuat.");
            modeDaftar = false;
            tahap = 1;
            sesi.setTantanganOtp(null);
            kolomKode.setText("");
            kolomEmail.setText(kolomDaftarEmail.getText().trim());
            tampilkanGalat(null);
            terapkanTahap();
            kolomSandi.requestFocusInWindow();
        } catch (GalatBisnis e) {
            tampilkanGalat(e.getMessage());
        } catch (Exception e) {
            tampilkanGalat("Gagal membuat akun. Mohon periksa koneksi Anda. ("
                    + e.getMessage() + ")");
        }
    }
}