package tellink.bingkai;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;

import tellink.boundary.Aplikasi;
import tellink.boundary.FormulirPendaftaran;
import tellink.boundary.HalamanAdmin;
import tellink.boundary.HalamanDaftarEvent;
import tellink.boundary.HalamanDaftarPendaftar;
import tellink.boundary.HalamanDaftarSertifikat;
import tellink.boundary.HalamanDetailEvent;
import tellink.boundary.HalamanDetailSertifikat;
import tellink.boundary.HalamanDetailUKM;
import tellink.boundary.HalamanHasilRekomendasi;
import tellink.boundary.HalamanKelolaEvent;
import tellink.boundary.HalamanKelolaProfil;
import tellink.boundary.HalamanMulaiSurvey;
import tellink.boundary.HalamanNotifikasi;
import tellink.boundary.HalamanPertanyaanSurvey;
import tellink.boundary.HalamanStatistik;
import tellink.boundary.HalamanStatusPendaftaran;
import tellink.boundary.HalamanUtamaUKM;
import tellink.boundary.Layar;
import tellink.boundary.Ui;
import tellink.control.NotifikasiController;
import tellink.sesi.Sesi;
import tellink.util.Format;

/**
 * BingkaiUtama — jendela utama setelah login: bilah sisi (navigasi sesuai
 * peran, NFR-01 RBAC), bilah pesan sekali-baca (flash), dan area konten
 * CardLayout yang memuat 17 layar P002-P018 (P001 adalah jendela login
 * tersendiri).
 *
 * <p>Tampilan mengikuti referensi desain: sidebar bergradasi
 * #991B1B → #DC2626 → #F43F5E dengan menu aktif berbentuk pil putih,
 * header putih bergaris pink, dan kartu radius 24px bergaris #FECACA.</p>
 */
public class BingkaiUtama extends JFrame implements Aplikasi {

    private static final long serialVersionUID = 1L;

    /** Lebar isi sidebar (272px dikurangi padding kiri/kanan 14px). */
    private static final int LEBAR_MENU = Ui.LEBAR_SIDEBAR - 28;

    private final Sesi sesi;
    private final CardLayout kartu = new CardLayout();
    private final JPanel areaKonten = new JPanel(kartu);
    private final Map<String, Layar> layarDaftar = new LinkedHashMap<String, Layar>();
    private final Map<String, Ui.PanelTransisi> transisiDaftar =
            new LinkedHashMap<String, Ui.PanelTransisi>();
    private final Map<String, JButton> tombolNav = new LinkedHashMap<String, JButton>();
    private final JLabel labelJudul = new JLabel(" ");
    private final JLabel labelSubjudul = new JLabel(" ");
    private final JLabel labelFlash = new JLabel(" ");
    private final JPanel wadahFlash = new JPanel(new BorderLayout());
    private final javax.swing.Timer timerFlash;
    private final JPanel panelPengurus = new JPanel();
    private final JLabel labelPengguna = new JLabel(" ");
    private final JLabel labelPeran = new JLabel(" ");
    private final AvatarBulat labelInisial = new AvatarBulat();
    private final TombolLonceng tombolLonceng = new TombolLonceng();

    public BingkaiUtama(Sesi sesi) {
        this.sesi = sesi;
        timerFlash = new javax.swing.Timer(6000, new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                labelFlash.setVisible(false);
                wadahFlash.setVisible(false);
            }
        });
        timerFlash.setRepeats(false);

        setTitle("Tel-Link — Sistem Informasi UKM Telkom University");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1240, 780);
        setMinimumSize(new Dimension(1024, 640));
        setLocationRelativeTo(null);
        getContentPane().setBackground(Ui.ABU_LATAR);
        setLayout(new BorderLayout());

        daftarkanLayar();
        add(buatSisi(), BorderLayout.WEST);
        add(buatTengah(), BorderLayout.CENTER);

        // layar awal sesuai peran (UC #10 langkah 8: dashboard sesuai aktor)
        Layar awal = layarDaftar.get(awalSesuaiPeran());
        kartu.show(areaKonten, awal.kodeLayar());
        tampilkan(awal.kodeLayar());
        perbaruiNav();
    }

    private void daftarkanLayar() {
        // urutan pendaftaran = urutan kemunculan P002..P017
        simpan(new HalamanUtamaUKM(this));            // P002
        simpan(new HalamanDetailUKM(this));           // P003
        simpan(new FormulirPendaftaran(this));        // P004
        simpan(new HalamanStatusPendaftaran(this));   // P005
        simpan(new HalamanDaftarEvent(this));         // P006
        simpan(new HalamanDetailEvent(this));         // P007
        simpan(new HalamanNotifikasi(this));          // P008
        simpan(new HalamanDaftarSertifikat(this));    // P009
        simpan(new HalamanDetailSertifikat(this));    // P010
        simpan(new HalamanKelolaProfil(this));        // P011
        simpan(new HalamanMulaiSurvey(this));         // P012
        simpan(new HalamanPertanyaanSurvey(this));    // P013
        simpan(new HalamanHasilRekomendasi(this));    // P014
        simpan(new HalamanStatistik(this));           // P015
        simpan(new HalamanDaftarPendaftar(this));     // P016
        simpan(new HalamanKelolaEvent(this));         // P017
        simpan(new HalamanAdmin(this));               // P018 (khusus Admin Aplikasi)
    }

    private void simpan(Layar l) {
        layarDaftar.put(l.kodeLayar(), l);
        Ui.PanelTransisi transisi = new Ui.PanelTransisi(l);
        transisiDaftar.put(l.kodeLayar(), transisi);
        areaKonten.add(transisi, l.kodeLayar());
    }

    private String awalSesuaiPeran() {
        // Panel awal mengikuti kedudukan: Admin Aplikasi -> P018,
        // Ketua/Pengurus -> dashboard P011, anggota -> Statistik P015.
        if (sesi.isAdmin()) return "P018";
        if (sesi.bolehVerifikasiPendaftaran()
                && "pengurus_ukm".equals(sesi.user().role)) return "P011";
        if (sesi.bolehPengurus() && "pengurus_ukm".equals(sesi.user().role)) return "P015";
        return "P002";
    }

    // ---------- komponen ----------

    private JPanel buatSisi() {
        PanelSidebar sisi = new PanelSidebar();
        sisi.setPreferredSize(new Dimension(Ui.LEBAR_SIDEBAR, 0));
        sisi.setLayout(new BoxLayout(sisi, BoxLayout.Y_AXIS));
        sisi.setBorder(BorderFactory.createEmptyBorder(16, 14, 12, 14));

        // ---- logo ----
        JPanel logo = new JPanel();
        logo.setOpaque(false);
        logo.setLayout(new BoxLayout(logo, BoxLayout.X_AXIS));
        logo.setAlignmentX(JLabel.CENTER_ALIGNMENT);

        JLabel monogram = new JLabel("TL", SwingConstants.CENTER);
        monogram.setFont(Ui.font(15f, Font.BOLD));
        monogram.setForeground(Ui.MERAH_TELKOM);

        PanelBulat kotakLogo = new PanelBulat(14);
        kotakLogo.setLayout(new BorderLayout());
        kotakLogo.setPreferredSize(new Dimension(44, 44));
        kotakLogo.setMinimumSize(new Dimension(44, 44));
        kotakLogo.setMaximumSize(new Dimension(44, 44));
        kotakLogo.add(monogram, BorderLayout.CENTER);

        JPanel judulLogo = new JPanel();
        judulLogo.setOpaque(false);
        judulLogo.setLayout(new BoxLayout(judulLogo, BoxLayout.Y_AXIS));
        JLabel namaLogo = new JLabel("Tel-Link");
        namaLogo.setFont(Ui.font(18f, Font.BOLD));
        namaLogo.setForeground(Ui.PUTIH);
        judulLogo.add(namaLogo);
        JLabel subLogo = new JLabel("Kampus Aktif • Semangat Baru");
        subLogo.setFont(Ui.font(10f));
        subLogo.setForeground(new Color(0xFF, 0xD5, 0xDD));
        judulLogo.add(subLogo);

        logo.add(kotakLogo);
        logo.add(Box.createHorizontalStrut(11));
        logo.add(judulLogo);
        penuhiLebar(logo);
        sisi.add(logo);
        sisi.add(Box.createVerticalStrut(14));

        sisi.add(heading("MENU UTAMA"));
        sisi.add(menuItem("P002", "Beranda", "rumah"));
        sisi.add(menuItem("P006", "Event UKM", "kalender"));
        sisi.add(menuItem("P012", "Survey Minat", "clipboard"));
        sisi.add(menuItem("P005", "Status Pendaftaran", "daftar"));
        sisi.add(menuItem("P009", "Sertifikat & Badge", "medali"));
        sisi.add(menuItem("P008", "Notifikasi", "lonceng"));

        panelPengurus.setOpaque(false);
        panelPengurus.setLayout(new BoxLayout(panelPengurus, BoxLayout.Y_AXIS));
        panelPengurus.setAlignmentX(JLabel.CENTER_ALIGNMENT);
        panelPengurus.add(headingPengurus());
        // Panel berbeda per kedudukan: Ketua/Pengurus -> menu penuh;
        // anggota UKM hanya Statistik & Kehadiran (tanpa verifikasi/profil).
        if (sesi.bolehVerifikasiPendaftaran()) {
            panelPengurus.add(menuItem("P011", "Dashboard UKM", "grid"));
            panelPengurus.add(menuItem("P016", "Pendaftar", "orang"));
            panelPengurus.add(menuItem("P017", "Kelola Event", "kelola"));
            panelPengurus.add(menuItem("P015", "Statistik", "grafik"));
        } else if (sesi.bolehPengurus()) {
            panelPengurus.add(menuItem("P017", "Kelola Event", "kelola"));
            panelPengurus.add(menuItem("P015", "Statistik", "grafik"));
        }
        if (sesi.isAdmin()) {
            panelPengurus.add(menuItem("P018", "Panel Admin", "grid"));
        }
        penuhiLebar(panelPengurus);
        if (sesi.bolehPengurus()) {
            sisi.add(panelPengurus);
        }

        sisi.add(Box.createVerticalGlue());

        // ---- kartu profil + tombol keluar di dasar sidebar ----
        sisi.add(kartuProfil());
        sisi.add(Box.createVerticalStrut(5));

        JButton keluar = Ui.tombolSekunder("Keluar");
        if (keluar instanceof Ui.TombolModern) {
            Ui.TombolModern m = (Ui.TombolModern) keluar;
            m.setWarnaLatar(Ui.PUTIH);
            m.setPil(true);
            m.setIkon("keluar");
        }
        keluar.setAlignmentX(JLabel.CENTER_ALIGNMENT);
        keluar.setPreferredSize(new Dimension(LEBAR_MENU, 36));
        keluar.setMinimumSize(new Dimension(LEBAR_MENU, 36));
        keluar.setMaximumSize(new Dimension(LEBAR_MENU, 36));
        keluar.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                keluarAplikasi();
            }
        });
        sisi.add(keluar);
        sisi.add(Box.createVerticalStrut(3));

        JLabel versi = new JLabel("Tel-Link v1.0 · Kampus Aktif",
                SwingConstants.CENTER);
        versi.setFont(Ui.font(9.5f));
        versi.setForeground(new Color(0xFF, 0xD5, 0xDD));
        versi.setAlignmentX(JLabel.CENTER_ALIGNMENT);
        versi.setPreferredSize(new Dimension(LEBAR_MENU, 14));
        versi.setMinimumSize(new Dimension(LEBAR_MENU, 14));
        versi.setMaximumSize(new Dimension(LEBAR_MENU, 16));
        sisi.add(versi);
        return sisi;
    }

    /** Kunci lebar satu baris sidebar agar tidak terpotong/bergeser. */
    private static void penuhiLebar(JPanel komponen) {
        Dimension p = komponen.getPreferredSize();
        komponen.setPreferredSize(new Dimension(LEBAR_MENU, p.height));
        komponen.setMinimumSize(new Dimension(LEBAR_MENU, p.height));
        komponen.setMaximumSize(new Dimension(LEBAR_MENU, p.height));
    }

    /** Satu butir menu sidebar lengkap dengan ikon garis. */
    private JButton menuItem(String kode, String teks, String ikon) {
        JButton b = navigasi(kode, teks);
        if (b instanceof Ui.TombolModern) {
            ((Ui.TombolModern) b).setIkon(ikon);
        }
        return b;
    }

    /** Kartu profil pengguna di dasar sidebar (gaya referensi). */
    private JPanel kartuProfil() {
        JPanel kartu = Ui.panelKaca(18);
        kartu.setLayout(new BorderLayout(10, 0));
        kartu.setAlignmentX(JLabel.CENTER_ALIGNMENT);
        kartu.setPreferredSize(new Dimension(LEBAR_MENU, 56));
        kartu.setMinimumSize(new Dimension(LEBAR_MENU, 56));
        kartu.setMaximumSize(new Dimension(LEBAR_MENU, 56));
        kartu.setBorder(BorderFactory.createEmptyBorder(9, 11, 9, 11));

        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));

        labelPengguna.setForeground(Ui.PUTIH);
        labelPengguna.setFont(Ui.font(12.5f, Font.BOLD));
        info.add(labelPengguna);
        info.add(Box.createVerticalStrut(2));
        labelPeran.setForeground(new Color(0xFF, 0xD5, 0xDD));
        labelPeran.setFont(Ui.font(10f));
        info.add(labelPeran);

        kartu.add(labelInisial, BorderLayout.WEST);
        kartu.add(info, BorderLayout.CENTER);
        return kartu;
    }

    /** Judul kelompok menu di sidebar. */
    private JLabel heading(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(Ui.font(9.5f, Font.BOLD));
        l.setForeground(new Color(0xFF, 0xC2, 0xCC));
        l.setBorder(BorderFactory.createEmptyBorder(9, 12, 5, 0));
        l.setAlignmentX(JLabel.CENTER_ALIGNMENT);
        l.setPreferredSize(new Dimension(LEBAR_MENU, 28));
        l.setMinimumSize(new Dimension(LEBAR_MENU, 28));
        l.setMaximumSize(new Dimension(LEBAR_MENU, 28));
        return l;
    }

    /** Judul kelompok "Area Pengurus" — menyebut UKM yang dikelola. */
    private JLabel headingPengurus() {
        JLabel l = new JLabel("AREA PENGURUS");
        l.setFont(Ui.font(9.5f, Font.BOLD));
        l.setForeground(new Color(0xFF, 0xC2, 0xCC));
        l.setBorder(BorderFactory.createEmptyBorder(9, 12, 5, 0));
        l.setAlignmentX(JLabel.CENTER_ALIGNMENT);
        l.setPreferredSize(new Dimension(LEBAR_MENU, 28));
        l.setMinimumSize(new Dimension(LEBAR_MENU, 28));
        l.setMaximumSize(new Dimension(LEBAR_MENU, 28));
        StringBuilder sb = new StringBuilder();
        if (sesi.sudahMasuk()) {
            for (int i = 0; i < sesi.pengurus().size(); i++) {
                if (i > 0) sb.append(", ");
                sb.append(sesi.pengurus().get(i).namaUKM);
            }
        }
        l.setToolTipText(sb.length() == 0
                ? "Menu khusus pengurus UKM"
                : "Mengelola: " + sb);
        return l;
    }

    private JButton navigasi(final String kode, String teks) {
        final JButton b = Ui.tombolNavigasi(teks);
        b.setAlignmentX(JButton.CENTER_ALIGNMENT);
        b.setPreferredSize(new Dimension(LEBAR_MENU, 34));
        b.setMinimumSize(new Dimension(LEBAR_MENU, 34));
        b.setMaximumSize(new Dimension(LEBAR_MENU, 34));
        if (b instanceof Ui.TombolModern) {
            Ui.TombolModern m = (Ui.TombolModern) b;
            m.setRataKiri(true);
        }
        b.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                tampilkan(kode);
            }
        });
        tombolNav.put(kode, b);
        return b;
    }

    /** Kode layar yang sedang aktif di sidebar. */
    private String kodeAktif = "";

    private JPanel buatTengah() {
        JPanel tengah = new JPanel(new BorderLayout());
        tengah.setBackground(Ui.ABU_LATAR);

        // ---- header putih bergaris pink (sticky look) ----
        JPanel atas = new JPanel(new BorderLayout(14, 0));
        atas.setBackground(Ui.PUTIH);
        atas.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Ui.ABU_GARIS),
                BorderFactory.createEmptyBorder(13, 24, 13, 24)));

        JPanel kiriJudul = new JPanel();
        kiriJudul.setOpaque(false);
        kiriJudul.setLayout(new BoxLayout(kiriJudul, BoxLayout.Y_AXIS));
        labelJudul.setFont(Ui.font(20f, Font.BOLD));
        labelJudul.setForeground(Ui.TEKS);
        labelJudul.setMaximumSize(new Dimension(Integer.MAX_VALUE,
                labelJudul.getPreferredSize().height));
        labelJudul.setAlignmentX(Component.LEFT_ALIGNMENT);
        kiriJudul.add(labelJudul);
        labelSubjudul.setFont(Ui.font(12f));
        labelSubjudul.setForeground(Ui.ABU_TEKS);
        labelSubjudul.setMaximumSize(new Dimension(Integer.MAX_VALUE,
                labelSubjudul.getPreferredSize().height));
        labelSubjudul.setAlignmentX(Component.LEFT_ALIGNMENT);
        kiriJudul.add(labelSubjudul);
        // CENTER agar judul tidak terpotong oleh lebar preferred.
        atas.add(kiriJudul, BorderLayout.CENTER);

        JPanel kanan = new JPanel();
        kanan.setOpaque(false);
        kanan.setLayout(new BoxLayout(kanan, BoxLayout.X_AXIS));
        tombolLonceng.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                tampilkan("P008");
            }
        });
        kanan.add(tombolLonceng);
        atas.add(kanan, BorderLayout.EAST);
        tengah.add(atas, BorderLayout.NORTH);

        areaKonten.setBackground(Ui.ABU_LATAR);

        // Pesan hasil aksi (flash) sebelumnya dibuat tetapi tidak pernah
        // ditambahkan ke hierarki, sehingga umpan balik sukses tidak terlihat.
        // Sekarang tampil di atas konten dan otomatis hilang setelah 6 detik.
        labelFlash.setFont(Ui.font(12.5f, Font.BOLD));
        labelFlash.setHorizontalAlignment(SwingConstants.LEFT);
        labelFlash.setOpaque(true);
        labelFlash.setVisible(false);
        wadahFlash.setOpaque(false);
        wadahFlash.setBorder(BorderFactory.createEmptyBorder(10, 24, 0, 24));
        wadahFlash.add(labelFlash, BorderLayout.CENTER);
        wadahFlash.setVisible(false);

        JPanel kontenDanFlash = new JPanel(new BorderLayout());
        kontenDanFlash.setBackground(Ui.ABU_LATAR);
        kontenDanFlash.add(wadahFlash, BorderLayout.NORTH);
        kontenDanFlash.add(areaKonten, BorderLayout.CENTER);
        tengah.add(kontenDanFlash, BorderLayout.CENTER);
        return tengah;
    }

    // ---------- Aplikasi ----------

    @Override
    public Sesi sesi() {
        return sesi;
    }

    /** Reset gulir seluruh JScrollPane pada layar agar selalu mulai dari atas. */
    private static void scrollKeAtas(java.awt.Container akar) {
        if (akar == null) return;
        for (java.awt.Component c : akar.getComponents()) {
            if (c instanceof JScrollPane) {
                javax.swing.JViewport view = ((JScrollPane) c).getViewport();
                if (view != null) {
                    view.setViewPosition(new java.awt.Point(0, 0));
                }
                javax.swing.JScrollBar bar = ((JScrollPane) c).getVerticalScrollBar();
                if (bar != null) bar.setValue(bar.getMinimum());
            }
            if (c instanceof java.awt.Container) {
                scrollKeAtas((java.awt.Container) c);
            }
        }
    }

    @Override
    public void tampilkan(String kodeLayar) {
        tampilkan(kodeLayar, null);
    }

    @Override
    public void tampilkan(String kodeLayar, Object arg) {
        Layar l = layarDaftar.get(kodeLayar);
        if (l == null) return;
        kartu.show(areaKonten, kodeLayar);
        labelJudul.setText(judulHeader(kodeLayar));
        labelSubjudul.setText(tanggalHariIni() + " · " + subjudulUntuk(kodeLayar));
        tandaiAktif(kodeLayar);
        try {
            l.refresh(arg);
        } catch (Exception e) {
            l.tangani("memuat " + l.kodeLayar(), e);
        }
        Ui.PanelTransisi transisi = transisiDaftar.get(kodeLayar);
        if (transisi != null) transisi.mulaiAnimasi();
        // Setiap pindah layar mulai dari atas: reset setelah layout selesai
        // (invokeLater) agar perubahan ukuran konten tidak menggesernya.
        javax.swing.SwingUtilities.invokeLater(new Runnable() {
            @Override public void run() {
                scrollKeAtas(l);
            }
        });
        // Badge notifikasi harus ikutsinkron setiap kali pengguna berpindah
        // layar, bukan hanya ketika P008opened secara manual.
        perbaruiNav();
    }

    /** Judul ringkas untuk header (gaya dashboard referensi). */
    private static String judulHeader(String kodeLayar) {
        if ("P002".equals(kodeLayar)) return "Jelajahi UKM";
        if ("P003".equals(kodeLayar)) return "Detail UKM";
        if ("P004".equals(kodeLayar)) return "Formulir Pendaftaran";
        if ("P005".equals(kodeLayar)) return "Status Pendaftaran";
        if ("P006".equals(kodeLayar)) return "Kegiatan & Event";
        if ("P007".equals(kodeLayar)) return "Detail Event";
        if ("P008".equals(kodeLayar)) return "Notifikasi";
        if ("P009".equals(kodeLayar)) return "Sertifikat & Badge";
        if ("P010".equals(kodeLayar)) return "Detail Sertifikat";
        if ("P011".equals(kodeLayar)) return "Dashboard Pengurus";
        if ("P012".equals(kodeLayar)) return "Survey Minat";
        if ("P013".equals(kodeLayar)) return "Pertanyaan Survey";
        if ("P014".equals(kodeLayar)) return "Rekomendasi UKM";
        if ("P015".equals(kodeLayar)) return "Statistik UKM";
        if ("P016".equals(kodeLayar)) return "Daftar Pendaftar";
        if ("P017".equals(kodeLayar)) return "Kelola Event";
        if ("P018".equals(kodeLayar)) return "Panel Admin Aplikasi";
        return kodeLayar;
    }

    /** Tanggal hari ini dalam format Indonesia, mis. "Kamis, 19 Nov 2026". */
    private static String tanggalHariIni() {
        String[] hari = {"Minggu", "Senin", "Selasa", "Rabu", "Kamis",
                "Jumat", "Sabtu"};
        String[] bulan = {"Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul",
                "Agu", "Sep", "Okt", "Nov", "Des"};
        java.time.LocalDate t = java.time.LocalDate.now();
        return hari[t.getDayOfWeek().getValue() % 7] + ", "
                + t.getDayOfMonth() + " " + bulan[t.getMonthValue() - 1]
                + " " + t.getYear();
    }

    /** Subjudul kecil di header — konteks per layar. */
    private String subjudulUntuk(String kodeLayar) {
        String nama = sesi.sudahMasuk() ? sesi.user().nama : "";
        if ("P018".equals(kodeLayar)) {
            return "Pemeliharaan aplikasi & data";
        }
        if (sesi.sudahMasuk() && sesi.bolehPengurus()) {
            String namaUkm = sesi.pengurusAktif() != null
                    ? sesi.pengurusAktif().namaUKM : "UKM";
            return "Selamat datang, " + nama + " · " + namaUkm;
        }
        if ("P002".equals(kodeLayar) || "P003".equals(kodeLayar)
                || "P004".equals(kodeLayar) || "P005".equals(kodeLayar)) {
            return "Pusat informasi & pendaftaran UKM Telkom University";
        }
        if ("P006".equals(kodeLayar) || "P007".equals(kodeLayar)) {
            return "Seluruh agenda kegiatan UKM kampus";
        }
        if ("P012".equals(kodeLayar) || "P013".equals(kodeLayar) || "P014".equals(kodeLayar)) {
            return "Temukan UKM yang paling cocok dengan minatmu";
        }
        if ("P008".equals(kodeLayar)) {
            return "Kabar terbaru dari UKM yang kamu ikuti";
        }
        if ("P009".equals(kodeLayar) || "P010".equals(kodeLayar)) {
            return "Kumpulan pencapaian & kegiatan terverifikasi";
        }
        return "Tel-Link · Kelompok CP Enjoyer";
    }

    /** Menandai tombol navigasi yang sedang aktif (pil putih + titik merah). */
    private void tandaiAktif(String kodeLayar) {
        kodeAktif = kodeLayar;
        for (Map.Entry<String, JButton> e : tombolNav.entrySet()) {
            boolean aktif = e.getKey().equals(kodeLayar);
            JButton b = e.getValue();
            if (b instanceof Ui.TombolModern) {
                Ui.TombolModern m = (Ui.TombolModern) b;
                m.setTitikAktif(aktif);
                if (aktif) {
                    m.setWarnaLatar(Ui.PUTIH);
                    m.setWarnaTeks(Ui.MERAH_GELAP);
                } else {
                    m.setWarnaLatar(new Color(0x00, 0x00, 0x00, 0));
                    m.setWarnaTeks(new Color(0xFF, 0xFF, 0xFF));
                }
            }
        }
    }

    @Override
    public void setFlash(String tipe, String teks) {
        boolean sukses = !"error".equals(tipe);
        labelFlash.setText(teks == null || teks.trim().isEmpty()
                ? (sukses ? "Berhasil." : "Terjadi kesalahan.") : teks);
        labelFlash.setBackground(sukses ? Ui.HIJAU_MUDA : Ui.MERAH_LATAR);
        labelFlash.setForeground(sukses ? Ui.HIJAU : Ui.MERAH_GELAP);
        labelFlash.setBorder(BorderFactory.createCompoundBorder(
                new Ui.RoundBorder(sukses ? Ui.HIJAU : Ui.MERAH_TELKOM, 14, 1),
                BorderFactory.createEmptyBorder(9, 14, 9, 14)));
        labelFlash.setVisible(true);
        wadahFlash.setVisible(true);
        if (timerFlash.isRunning()) timerFlash.restart();
        else timerFlash.start();
        wadahFlash.revalidate();
        wadahFlash.repaint();
    }

    @Override
    public void perbaruiNav() {
        // area pengurus hanya untuk yang mengurus UKM (NFR-01 RBAC)
        panelPengurus.setVisible(sesi.bolehPengurus());
        if (sesi.sudahMasuk()) {
            labelPengguna.setText(sesi.user().nama);
            String peran = sesi.isAdmin() ? "Admin Aplikasi"
                    : (sesi.bolehPengurus() ? "Pengurus UKM" : "Mahasiswa");
            if (sesi.mahasiswa() != null && sesi.mahasiswa().nim != null) {
                peran += " · " + sesi.mahasiswa().nim;
            }
            labelPeran.setText(peran);
            labelInisial.setText(Format.monogram(sesi.user().nama));
        } else {
            labelPengguna.setText(" ");
            labelPeran.setText(" ");
            labelInisial.setText(" ");
        }
        int belum = 0;
        if (sesi.sudahMasuk()) {
            try {
                belum = NotifikasiController.jumlahBelumBaca(sesi);
            } catch (java.sql.SQLException diabaikan) {
                // biarkan badge kosong bila basis data sedang tidak siap
            }
        }
        tombolLonceng.setJumlah(belum);
        tombolLonceng.setToolTipText(belum > 0
                ? "Notifikasi · " + belum + " belum dibaca" : "Notifikasi");
        panelPengurus.revalidate();
        panelPengurus.repaint();
    }

    private void keluarAplikasi() {
        // UC #12: keluar lalu kembali ke P001
        sesi.kosongkan();
        dispose();
        tellink.TelLinkApp.bukaLogin();
    }

    /** Avatar bulat putih dengan inisial merah (sidebar). */
    private static class AvatarBulat extends JLabel {
        private static final long serialVersionUID = 1L;

        AvatarBulat() {
            super(" ", SwingConstants.CENTER);
            setFont(Ui.font(13f, Font.BOLD));
            setForeground(Ui.MERAH_GELAP);
            setOpaque(false);
            setPreferredSize(new Dimension(36, 36));
            setMinimumSize(new Dimension(36, 36));
            setMaximumSize(new Dimension(36, 36));
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Ui.PUTIH);
            g2.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Kotak putih membulat untuk logo (menggantikan latar JLabel kotak). */
    private static class PanelBulat extends JPanel {
        private static final long serialVersionUID = 1L;
        private final int radius;

        PanelBulat(int radius) {
            this.radius = radius;
            setOpaque(false);
        }

        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Ui.PUTIH);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1,
                    radius * 2, radius * 2);
            g2.dispose();
        }
    }

    /** Tombol lonceng header dengan badge jumlah notifikasi belum dibaca. */
    private static class TombolLonceng extends JButton {
        private static final long serialVersionUID = 1L;
        private int jumlah;
        private boolean hover;

        TombolLonceng() {
            setPreferredSize(new Dimension(40, 40));
            setMinimumSize(new Dimension(40, 40));
            setMaximumSize(new Dimension(40, 40));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setToolTipText("Notifikasi");
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }
                @Override public void mouseExited(MouseEvent e) {
                    hover = false;
                    repaint();
                }
            });
        }

        void setJumlah(int nilai) {
            this.jumlah = nilai;
            repaint();
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(hover ? new Color(0xFE, 0xF2, 0xF2) : Ui.PUTIH);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
            g2.setColor(Ui.ABU_GARIS);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
            Ui.gambarIkon(g2, "lonceng", 10, 10, 20, Ui.MERAH_TELKOM);

            if (jumlah > 0) {
                String teks = jumlah > 9 ? "9+" : String.valueOf(jumlah);
                g2.setFont(Ui.font(9.5f, Font.BOLD));
                FontMetrics fm = g2.getFontMetrics();
                int lebar = Math.max(17, fm.stringWidth(teks) + 7);
                int x = getWidth() - lebar - 1;
                g2.setColor(Ui.MERAH_TELKOM);
                g2.fillRoundRect(x, 0, lebar, 16, 16, 16);
                g2.setColor(Ui.PUTIH);
                int tx = x + (lebar - fm.stringWidth(teks)) / 2;
                int ty = (16 - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(teks, tx, ty);
            }
            g2.dispose();
        }
    }

    /**
     * Panel sidebar: gradasi vertikal #991B1B → #DC2626 (55%) → #F43F5E,
     * sesuai referensi desain `linear-gradient(180deg,#991B1B,#DC2626_55%,#F43F5E)`.
     */
    private static class PanelSidebar extends JPanel {
        private static final long serialVersionUID = 1L;

        PanelSidebar() {
            setOpaque(false);
            setBackground(Ui.MERAH_PEKAT);
        }

        @Override protected void paintComponent(java.awt.Graphics g) {
            java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
            g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
                    java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            g2.setPaint(new java.awt.GradientPaint(
                    0, 0, Ui.MERAH_PEKAT, 0, h, Ui.MERAH_TERANG));
            g2.fillRect(0, 0, w, h);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}