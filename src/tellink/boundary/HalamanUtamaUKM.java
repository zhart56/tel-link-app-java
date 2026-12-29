package tellink.boundary;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.GeneralPath;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.JSeparator;
import javax.swing.JTextArea;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;

import tellink.control.UKMController;
import tellink.model.UKM;
import tellink.util.Format;

/**
 * Boundary: HalamanUtamaUKM (P002) — katalog + pencarian UKM
 * (UC #1; FR-02, FR-11). Lifeline «boundary» pada Sequence Diagram #1.
 *
 * <p>Tata letak mengikuti halaman "Jelajahi UKM" pada referensi:
 * hero gradien membulat berisi judul, pencarian, dan pil kategori;
 * di bawahnya grid tiga kolom kartu UKM yang seragam (header gradien
 * berpola titik, monogram, kategori, status rekrutmen, deskripsi,
 * kontak, lalu tombol Detail / Daftar).</p>
 */
public class HalamanUtamaUKM extends Layar {

    private static final long serialVersionUID = 1L;

    private static final String PETUNJUK = "Cari UKM atau bidang kegiatan...";

    private final JTextField kolomCari = Ui.kolom(16);
    private final JPanel chipPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
    private final JPanel wadahKartu = new JPanel(new BorderLayout());
    private JScrollPane gulung;
    private List<String> bidangTerakhir = new java.util.ArrayList<String>();
    private final LabelPil labelInfo = new LabelPil("0 UKM ditemukan",
            Ui.MERAH_LATAR, Ui.MERAH_GELAP, 11f, 5, 11, 12);

    private List<UKM> daftarUkm = new java.util.ArrayList<UKM>();
    private String bidangAktif = "Semua";

    public HalamanUtamaUKM(Aplikasi app) {
        super(app, "P002", "Beranda — Daftar dan Pencarian UKM");

        pasangPetunjuk(kolomCari);
        kolomCari.setToolTipText("Cari nama UKM atau bidang kegiatan (FR-11)");
        kolomCari.setPreferredSize(new Dimension(0, 40));
        kolomCari.setMinimumSize(new Dimension(0, 40));
        kolomCari.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        chipPanel.setOpaque(false);
        chipPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        // tanpa penjepit tinggi 38px — bila pil kategori membungkus dua
        // baris, tinggi panel menyesuaikan sehingga tidak terpotong
        chipPanel.add(chip("Semua"));

        wadahKartu.setOpaque(false);
        wadahKartu.setAlignmentX(Component.LEFT_ALIGNMENT);
        wadahKartu.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        JPanel halaman = new PanelHalaman();
        halaman.add(toolbar());
        halaman.add(Box.createVerticalStrut(14));
        halaman.add(wadahKartu);
        halaman.add(Box.createVerticalStrut(6));

        gulung = Ui.gulungBebas(halaman);
        gulung.setBackground(Ui.ABU_LATAR);
        gulung.getViewport().setBackground(Ui.ABU_LATAR);
        gulung.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        add(gulung, BorderLayout.CENTER);

        kolomCari.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                muat();
            }
        });
    }

    @Override
    public void refresh(Object arg) throws java.sql.SQLException {
        muat();
    }

    /* ============================================================
     * TOOLBAR MODERN
     * ============================================================ */

    private JPanel toolbar() {
        JPanel kartu = Ui.kartu();
        kartu.setLayout(new BoxLayout(kartu, BoxLayout.Y_AXIS));
        kartu.setAlignmentX(Component.LEFT_ALIGNMENT);
        kartu.setBorder(BorderFactory.createEmptyBorder(Ui.RUANG_20, Ui.RUANG_20,
                Ui.RUANG_20, Ui.RUANG_20));

        JPanel baris1 = new JPanel(new BorderLayout(12, 0));
        baris1.setOpaque(false);
        baris1.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel judul = new JLabel("Jelajahi UKM");
        judul.setFont(Ui.font(20f, Font.BOLD));
        judul.setForeground(Ui.TEKS);
        baris1.add(judul, BorderLayout.WEST);
        labelInfo.setAlignmentX(Component.RIGHT_ALIGNMENT);
        baris1.add(labelInfo, BorderLayout.EAST);
        kartu.add(baris1);

        JLabel sub = new JLabel("Temukan komunitasmu. Gabung, latihan, dan naik level bareng!");
        sub.setFont(Ui.font(12.5f));
        sub.setForeground(Ui.MUTED);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        kartu.add(sub);
        kartu.add(Box.createVerticalStrut(Ui.RUANG_12));

        JPanel barisCari = new JPanel();
        barisCari.setOpaque(false);
        barisCari.setLayout(new BoxLayout(barisCari, BoxLayout.X_AXIS));
        barisCari.setAlignmentX(Component.LEFT_ALIGNMENT);
        barisCari.setMaximumSize(new Dimension(Integer.MAX_VALUE, Ui.TINGGI_INPUT));
        kolomCari.setPreferredSize(new Dimension(0, Ui.TINGGI_INPUT));
        kolomCari.setMinimumSize(new Dimension(0, Ui.TINGGI_INPUT));
        kolomCari.setMaximumSize(new Dimension(Integer.MAX_VALUE, Ui.TINGGI_INPUT));
        barisCari.add(kolomCari);
        barisCari.add(Box.createHorizontalStrut(Ui.RUANG_8));

        // Tombol X untuk menghapus kata kunci tanpa mereset filter kategori.
        JButton hapusCari = Ui.tombolSekunder("X");
        if (hapusCari instanceof Ui.TombolModern) {
            ((Ui.TombolModern) hapusCari).setPil(true);
        }
        hapusCari.setToolTipText("Hapus kata kunci pencarian");
        hapusCari.setPreferredSize(new Dimension(44, Ui.TINGGI_INPUT));
        hapusCari.setMinimumSize(new Dimension(44, Ui.TINGGI_INPUT));
        hapusCari.setMaximumSize(new Dimension(44, Ui.TINGGI_INPUT));
        hapusCari.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                kolomCari.setText(PETUNJUK);
                kolomCari.setForeground(Ui.ABU_LEMBUT);
                muat();
            }
        });
        barisCari.add(hapusCari);
        barisCari.add(Box.createHorizontalStrut(Ui.RUANG_8));

        JButton cari = Ui.tombol("Cari");
        if (cari instanceof Ui.TombolModern) {
            ((Ui.TombolModern) cari).setPil(true);
        }
        cari.setPreferredSize(new Dimension(96, Ui.TINGGI_INPUT));
        cari.setMinimumSize(new Dimension(96, Ui.TINGGI_INPUT));
        cari.setMaximumSize(new Dimension(96, Ui.TINGGI_INPUT));
        cari.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                muat();
            }
        });
        barisCari.add(cari);
        kartu.add(barisCari);
        kartu.add(Box.createVerticalStrut(Ui.RUANG_8));

        chipPanel.setOpaque(false);
        chipPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        kartu.add(chipPanel);
        return kartu;
    }

    /* ============================================================
     * JUDUL BAGIAN + DAFTAR KARTU
     * ============================================================ */

    private JPanel kepalaDaftar() {
        JPanel baris = new JPanel(new BorderLayout(10, 0));
        baris.setOpaque(false);
        baris.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel kiri = new JPanel();
        kiri.setOpaque(false);
        kiri.setLayout(new BoxLayout(kiri, BoxLayout.Y_AXIS));
        JLabel judul = new JLabel("Katalog UKM");
        judul.setFont(Ui.font(17f, Font.BOLD));
        judul.setForeground(Ui.TEKS);
        JLabel sub = new JLabel("Klik kartu untuk melihat detail dan mendaftar.");
        sub.setFont(Ui.font(11.5f));
        sub.setForeground(Ui.ABU_TEKS);
        kiri.add(judul);
        kiri.add(sub);

        baris.add(kiri, BorderLayout.WEST);

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 4));
        kanan.setOpaque(false);
        kanan.add(labelInfo);
        baris.add(kanan, BorderLayout.EAST);
        return baris;
    }

    private void muat() {
        wadahKartu.removeAll();
        wadahKartu.add(Ui.keadaanMemuat("Memuat daftar UKM…"), BorderLayout.CENTER);
        if (gulung != null && gulung.getViewport() != null) {
            gulung.getViewport().setViewPosition(new java.awt.Point(0, 0));
        }
        wadahKartu.revalidate();
        wadahKartu.repaint();
        final String kata = kataKunci();
        final String bidang = bidangAktif;
        TugasLatar.jalankan(null, "memuat daftar UKM",
                new java.util.concurrent.Callable<UKMController.HasilDaftarUKM>() {
                    @Override public UKMController.HasilDaftarUKM call() throws Exception {
                        return UKMController.requestDaftarUKM(kata, bidang);
                    }
                },
                new TugasLatar.Hasil<UKMController.HasilDaftarUKM>() {
                    @Override public void sukses(UKMController.HasilDaftarUKM hasil) {
                        daftarUkm = hasil.daftarUkm;
                        if (hasil.bidangList != null && !hasil.bidangList.isEmpty()) {
                            bidangTerakhir = hasil.bidangList;
                        }
                        perbaruiChips(hasil.bidangList);
                        perbaruiDaftar();
                        resetGulungAtas();
                    }
                    @Override public void galat(Exception e) {
                        tangani("memuat daftar UKM", e);
                    }
                });
    }

    private void perbaruiChips(List<String> bidangList) {
        if (bidangList == null || bidangList.isEmpty()) {
            bidangList = bidangTerakhir;
        }
        chipPanel.removeAll();
        chipPanel.add(chip("Semua"));
        if (bidangList != null) {
            for (String b : bidangList) {
                if (b == null || b.trim().isEmpty()) continue;
                chipPanel.add(chip(b));
            }
        }
        chipPanel.revalidate();
        chipPanel.repaint();
    }

    /** Satu pil kategori; klik memfilter katalog sesuai bidang (FR-02/FR-11). */
    private TombolChip chip(final String teks) {
        TombolChip tombol = new TombolChip(teks, teks.equals(bidangAktif));
        tombol.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                bidangAktif = teks;
                muat();
            }
        });
        return tombol;
    }

    private void perbaruiDaftar() {
        wadahKartu.removeAll();
        if (daftarUkm.isEmpty()) {
            wadahKartu.add(Ui.keadaanKosong("Belum ada UKM yang cocok",
                    "Coba kata kunci lain atau pilih kategori berbeda.",
                    "Tampilkan Semua", new java.awt.event.ActionListener() {
                        @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                            kolomCari.setText(PETUNJUK);
                            kolomCari.setForeground(Ui.ABU_LEMBUT);
                            bidangAktif = "Semua";
                            muat();
                        }
                    }), BorderLayout.CENTER);
            labelInfo.setText("0 UKM ditemukan");
        } else {
            JPanel grid = new JPanel(new GridLayout(0, 3, Ui.RUANG_20, Ui.RUANG_20));
            grid.setOpaque(false);
            for (UKM u : daftarUkm) {
                grid.add(kartuUkm(u));
            }
            wadahKartu.add(grid, BorderLayout.CENTER);
            labelInfo.setText(daftarUkm.size() + " UKM ditemukan");
        }
        wadahKartu.revalidate();
        wadahKartu.repaint();
        if (labelInfo.getParent() != null) {
            labelInfo.getParent().revalidate();
        }
        resetGulungAtas();
    }

    private void resetGulungAtas() {
        if (gulung == null || gulung.getViewport() == null) return;
        javax.swing.SwingUtilities.invokeLater(new Runnable() {
            @Override public void run() {
                if (gulung.getViewport() != null) {
                    gulung.getViewport().setViewPosition(new java.awt.Point(0, 0));
                }
                javax.swing.JScrollBar b = gulung.getVerticalScrollBar();
                if (b != null) b.setValue(b.getMinimum());
            }
        });
    }

    private String kataKunci() {
        String t = kolomCari.getText();
        if (t == null || t.trim().isEmpty() || PETUNJUK.equals(t)) return "";
        return t.trim();
    }

    /* ============================================================
     * KARTU UKM
     * ============================================================ */

    private JPanel kartuUkm(final UKM u) {
        JPanel kartu = Ui.kartu();
        kartu.setLayout(new BoxLayout(kartu, BoxLayout.Y_AXIS));
        kartu.setAlignmentX(Component.LEFT_ALIGNMENT);
        kartu.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        kartu.setBorder(BorderFactory.createEmptyBorder(Ui.RUANG_20, Ui.RUANG_20,
                Ui.RUANG_20, Ui.RUANG_20));

        Color pastel = Ui.warnaKategoriLatar(u.bidangKegiatan);
        Color teksKat = Ui.warnaKategoriTeks(u.bidangKegiatan);

        JPanel barisAtas = new JPanel(new BorderLayout(12, 0));
        barisAtas.setOpaque(false);
        barisAtas.setAlignmentX(Component.LEFT_ALIGNMENT);
        barisAtas.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));

        JPanel tile = new JPanel(new BorderLayout());
        tile.setOpaque(true);
        tile.setBackground(pastel);
        tile.setPreferredSize(new Dimension(48, 48));
        tile.setMinimumSize(new Dimension(48, 48));
        tile.setMaximumSize(new Dimension(48, 48));
        tile.setBorder(new Ui.RoundBorder(pastel, 12, 0));
        JLabel inisial = new JLabel(Format.monogram(u.namaUKM), SwingConstants.CENTER);
        inisial.setFont(Ui.font(16f, Font.BOLD));
        inisial.setForeground(teksKat);
        tile.add(inisial, BorderLayout.CENTER);
        barisAtas.add(tile, BorderLayout.WEST);

        boolean buka = "Aktif".equals(u.status);
        JLabel status = new JLabel("Rekrutmen " + u.statusRekrutmen());
        status.setFont(Ui.font(11f, Font.BOLD));
        status.setOpaque(true);
        status.setBackground(buka ? Ui.SUCCESS_SOFT : Ui.ABU_SOFT);
        status.setForeground(buka ? Ui.SUCCESS : Ui.MUTED);
        status.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        barisAtas.add(status, BorderLayout.EAST);
        kartu.add(barisAtas);

        kartu.add(Box.createVerticalStrut(Ui.RUANG_8));
        JLabel nama = new JLabel(u.namaUKM);
        nama.setFont(Ui.font(16f, Font.BOLD));
        nama.setForeground(Ui.TEKS);
        nama.setAlignmentX(Component.LEFT_ALIGNMENT);
        kartu.add(nama);

        JLabel kategori = new JLabel(u.bidangKegiatan == null ? "UKM" : u.bidangKegiatan);
        kategori.setFont(Ui.font(12f));
        kategori.setForeground(teksKat);
        kategori.setAlignmentX(Component.LEFT_ALIGNMENT);
        kartu.add(kategori);

        kartu.add(Box.createVerticalStrut(Ui.RUANG_8));
        JTextArea deskripsi = new JTextArea(ringkas(u.deskripsi, 110));
        deskripsi.setFont(Ui.font(12.5f));
        deskripsi.setForeground(Ui.MUTED);
        deskripsi.setOpaque(false);
        deskripsi.setEditable(false);
        deskripsi.setFocusable(false);
        deskripsi.setLineWrap(true);
        deskripsi.setWrapStyleWord(true);
        deskripsi.setBorder(BorderFactory.createEmptyBorder());
        deskripsi.setAlignmentX(Component.LEFT_ALIGNMENT);
        int tinggiDesk = Math.max(34,
                deskripsi.getFontMetrics(deskripsi.getFont()).getHeight() * 2 + 4);
        deskripsi.setPreferredSize(new Dimension(0, tinggiDesk));
        deskripsi.setMinimumSize(new Dimension(0, tinggiDesk));
        deskripsi.setMaximumSize(new Dimension(Integer.MAX_VALUE, tinggiDesk));
        kartu.add(deskripsi);

        kartu.add(Box.createVerticalStrut(Ui.RUANG_8));
        JSeparator divider = new JSeparator();
        divider.setForeground(Ui.BORDER);
        divider.setAlignmentX(Component.LEFT_ALIGNMENT);
        divider.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        kartu.add(divider);
        kartu.add(Box.createVerticalStrut(Ui.RUANG_8));

        JLabel kontak = new JLabel("Kontak: "
                + (u.kontakPengurus == null ? "-" : u.kontakPengurus));
        kontak.setFont(Ui.font(11.5f));
        kontak.setForeground(Ui.MUTED);
        kontak.setAlignmentX(Component.LEFT_ALIGNMENT);
        kartu.add(kontak);

        kartu.add(Box.createVerticalStrut(Ui.RUANG_12));
        JPanel aksi = new JPanel(new GridLayout(1, 2, Ui.RUANG_8, 0));
        aksi.setOpaque(false);
        aksi.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton detail = Ui.tombolSekunder("Detail");
        detail.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                pilih(u);
            }
        });
        JButton daftar = Ui.tombol(buka ? "Daftar" : "Tutup");
        if (!buka) daftar.setEnabled(false);
        daftar.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                pilih(u);
            }
        });
        aksi.add(detail);
        aksi.add(daftar);
        kartu.add(aksi);

        kartu.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                pilih(u);
            }
        });
        return kartu;
    }

    private JPanel isiKartu(final UKM u, Color dasar) {
        JPanel isi = new JPanel(new BorderLayout());
        isi.setOpaque(false);
        isi.setBorder(BorderFactory.createEmptyBorder(13, 15, 14, 15));

        JPanel teks = new JPanel();
        teks.setOpaque(false);
        teks.setLayout(new BoxLayout(teks, BoxLayout.Y_AXIS));
        teks.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel nama = new JLabel(u.namaUKM);
        nama.setFont(Ui.font(15f, Font.BOLD));
        nama.setForeground(Ui.TEKS);
        nama.setAlignmentX(Component.LEFT_ALIGNMENT);
        teks.add(nama);

        teks.add(Box.createVerticalStrut(4));

        JTextArea deskripsi = new JTextArea(ringkas(u.deskripsi, 110));
        deskripsi.setFont(Ui.font(12f));
        deskripsi.setForeground(Ui.ABU_TEKS);
        deskripsi.setOpaque(false);
        deskripsi.setEditable(false);
        deskripsi.setFocusable(false);
        deskripsi.setLineWrap(true);
        deskripsi.setWrapStyleWord(true);
        deskripsi.setBorder(BorderFactory.createEmptyBorder());
        deskripsi.setMargin(new java.awt.Insets(0, 0, 0, 0));
        deskripsi.setAlignmentX(Component.LEFT_ALIGNMENT);
        // tinggi dua baris mengikuti font agar tidak terpotong di DPI tinggi
        int tinggiDesk = Math.max(36,
                deskripsi.getFontMetrics(deskripsi.getFont()).getHeight() * 2 + 4);
        deskripsi.setPreferredSize(new Dimension(0, tinggiDesk));
        deskripsi.setMinimumSize(new Dimension(0, tinggiDesk));
        deskripsi.setMaximumSize(new Dimension(Integer.MAX_VALUE, tinggiDesk));
        teks.add(deskripsi);

        teks.add(Box.createVerticalStrut(7));

        JLabel kontak = new JLabel("Kontak: "
                + (u.kontakPengurus == null ? "-" : u.kontakPengurus));
        kontak.setFont(Ui.font(11.5f));
        kontak.setForeground(Ui.ABU_TEKS);
        kontak.setAlignmentX(Component.LEFT_ALIGNMENT);
        teks.add(kontak);

        isi.add(teks, BorderLayout.CENTER);

        JPanel aksi = new JPanel(new GridLayout(1, 2, 8, 0));
        aksi.setOpaque(false);
        aksi.setBorder(BorderFactory.createEmptyBorder(13, 0, 0, 0));

        // tinggi tombol mengikuti font (minimum 36) agar teks tetap utuh
        JButton detail = Ui.tombolSekunder("Detail");
        int tinggiTombol = Math.max(36, detail.getPreferredSize().height + 2);
        detail.setPreferredSize(new Dimension(0, tinggiTombol));
        detail.setMinimumSize(new Dimension(0, tinggiTombol));
        detail.setMaximumSize(new Dimension(Integer.MAX_VALUE, tinggiTombol));
        detail.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                pilih(u);
            }
        });

        JButton daftar = Ui.tombol("Daftar");
        daftar.setPreferredSize(new Dimension(0, tinggiTombol));
        daftar.setMinimumSize(new Dimension(0, tinggiTombol));
        daftar.setMaximumSize(new Dimension(Integer.MAX_VALUE, tinggiTombol));
        daftar.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                pilih(u);
            }
        });

        aksi.add(detail);
        aksi.add(daftar);
        isi.add(aksi, BorderLayout.SOUTH);
        return isi;
    }

    /** Header kartu: gradien kategori + pola titik + monogram. */
    private static class PanelHeader extends JPanel {
        private static final long serialVersionUID = 1L;
        private final Color dasar;

        PanelHeader(Color dasar, UKM u) {
            this.dasar = dasar;
            setOpaque(false);
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            // Margin kiri header sama dengan isi kartu (15) agar pil sejajar.
            setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));

            // BorderLayout: kategori pasti menempel tepi kiri isi header,
            // status menempel tepi kanan (tidak bergantung hitungan glue).
            JPanel barisAtas = new JPanel(new BorderLayout(8, 0));
            barisAtas.setOpaque(false);
            barisAtas.setAlignmentX(Component.LEFT_ALIGNMENT);
            barisAtas.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));

            LabelPil kategori = new LabelPil(u.bidangKegiatan == null
                    ? "UKM" : u.bidangKegiatan, Ui.PUTIH, gelap(dasar),
                    10.5f, 5, 4, 11);
            kategori.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
            barisAtas.add(kategori, BorderLayout.WEST);

            // Status memakai pil solid seperti kategori agar terbaca jelas:
            // Buka = putih tegas, Tutup = gelap tegas.
            boolean buka = "Aktif".equals(u.status);
            LabelPil status = new LabelPil("Rekrutmen " + u.statusRekrutmen(),
                    buka ? Ui.PUTIH : new Color(0x00, 0x00, 0x00, 150),
                    buka ? Ui.MERAH_GELAP : Ui.PUTIH, 10.5f, 5, 10, 11);
            status.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
            barisAtas.add(status, BorderLayout.EAST);
            add(barisAtas);

            add(Box.createVerticalGlue());

            PanelKaca mono = new PanelKaca(new Color(0xFF, 0xFF, 0xFF, 40),
                    new Color(0xFF, 0xFF, 0xFF, 90), 16);
            mono.setLayout(new BorderLayout());
            mono.setAlignmentX(Component.CENTER_ALIGNMENT);
            mono.setPreferredSize(new Dimension(54, 54));
            mono.setMinimumSize(new Dimension(54, 54));
            mono.setMaximumSize(new Dimension(54, 54));
            JLabel inisial = new JLabel(Format.monogram(u.namaUKM), SwingConstants.CENTER);
            inisial.setFont(Ui.font(18f, Font.BOLD));
            inisial.setForeground(Ui.PUTIH);
            mono.add(inisial, BorderLayout.CENTER);
            add(mono);

            add(Box.createVerticalGlue());
        }

        /**
         * Tinggi header 118px namun tidak pernah lebih kecil dari kebutuhan
         * isi (font/DPI besar) sehingga pil dan monogram tidak terpotong.
         */
        @Override public Dimension getPreferredSize() {
            Dimension d = super.getPreferredSize();
            return new Dimension(d.width, Math.max(118, d.height));
        }

        @Override public Dimension getMinimumSize() {
            Dimension d = super.getMinimumSize();
            return new Dimension(d.width, Math.max(104, d.height));
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            int r = 24;
            GeneralPath bentuk = new GeneralPath();
            bentuk.moveTo(0, h);
            bentuk.lineTo(0, r);
            bentuk.quadTo(0, 0, r, 0);
            bentuk.lineTo(w - r, 0);
            bentuk.quadTo(w, 0, w, r);
            bentuk.lineTo(w, h);
            bentuk.closePath();
            g2.clip(bentuk);

            g2.setPaint(new GradientPaint(0, 0, gelap(dasar), w, h, dasar));
            g2.fillRect(0, 0, w, h);

            g2.setColor(new Color(0xFF, 0xFF, 0xFF, 40));
            for (int y = 8; y < h; y += 15) {
                for (int x = 8; x < w; x += 15) {
                    g2.fillOval(x, y, 2, 2);
                }
            }
            g2.setColor(new Color(0xFF, 0xFF, 0xFF, 22));
            g2.fillOval(w - 90, -55, 140, 140);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /* ============================================================
     * KOMPONEN KECIL
     * ============================================================ */

    /** Panel kaca transparan (monogram pada header kartu). */
    private static class PanelKaca extends JPanel {
        private static final long serialVersionUID = 1L;
        private final Color isi;
        private final Color garis;
        private final int radius;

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
            if (garis != null) {
                g2.setColor(garis);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1,
                        radius * 2, radius * 2);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Label dengan latar pil membulat. */
    private static class LabelPil extends JLabel {
        private static final long serialVersionUID = 1L;
        private final Color isi;
        private final int radius;

        LabelPil(String teks, Color isi, Color teksWarna, float ukuran,
                int padV, int padH, int radius) {
            super(teks);
            this.isi = isi;
            this.radius = radius;
            setFont(Ui.font(ukuran, Font.BOLD));
            setForeground(teksWarna);
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(padV, padH, padV, padH));
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(isi);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1,
                    radius * 2, radius * 2);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Tombol pil kategori pada hero. */
    private static class TombolChip extends JButton {
        private static final long serialVersionUID = 1L;
        private final boolean aktif;
        private boolean hover;

        TombolChip(final String teks, boolean aktif) {
            super(teks);
            this.aktif = aktif;
            setFont(Ui.font(11.5f, Font.BOLD));
            setForeground(aktif ? Ui.MERAH_GELAP : Ui.MUTED);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(7, 14, 7, 14));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            // biarkan layout manager (FlowLayout) yang menghitung ukuran alami
            addMouseListener(new java.awt.event.MouseAdapter() {
                @Override public void mouseEntered(java.awt.event.MouseEvent e) {
                    hover = true;
                    repaint();
                }
                @Override public void mouseExited(java.awt.event.MouseEvent e) {
                    hover = false;
                    repaint();
                }
            });
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            Color latar;
            if (aktif) {
                latar = Ui.DANGER_SOFT;
            } else if (hover) {
                latar = new Color(0xF2, 0xF4, 0xF7);
            } else {
                latar = Ui.PUTIH;
            }
            g2.setColor(latar);
            g2.fillRoundRect(0, 0, w - 1, h - 1, h, h);
            if (!aktif) {
                g2.setColor(Ui.BORDER);
                g2.drawRoundRect(0, 0, w - 1, h - 1, h, h);
            }
            g2.setFont(getFont());
            java.awt.FontMetrics fm = g2.getFontMetrics();
            g2.setColor(getForeground());
            int tx = (w - fm.stringWidth(getText())) / 2;
            int ty = (h - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(getText(), tx, ty);
            g2.dispose();
        }
    }

    /* ============================================================
     * LATAR & PEMBANTU
     * ============================================================ */

    /** Panel halaman yang mengikuti lebar viewport scroll. */
    private static class PanelHalaman extends JPanel implements Scrollable {
        private static final long serialVersionUID = 1L;

        PanelHalaman() {
            setOpaque(false);
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setBorder(BorderFactory.createEmptyBorder(18, 22, 22, 22));
        }

        @Override public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override public int getScrollableUnitIncrement(Rectangle r, int o, int d) {
            return 18;
        }

        @Override public int getScrollableBlockIncrement(Rectangle r, int o, int d) {
            return 160;
        }

        @Override public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }

    /** Kartu kosong saat tidak ada hasil. */
    private JPanel kosong() {
        JPanel p = Ui.kartu();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createEmptyBorder(42, 22, 42, 22));

        JLabel judul = Ui.judul("Belum ada UKM yang cocok", 16f);
        judul.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        judul.setMaximumSize(new Dimension(Integer.MAX_VALUE,
                judul.getPreferredSize().height));
        judul.setAlignmentX(Component.CENTER_ALIGNMENT);
        p.add(judul);
        p.add(Box.createVerticalStrut(6));

        JLabel ket = new JLabel(
                "Coba kata kunci lain atau pilih kategori berbeda.");
        ket.setFont(Ui.font(12.5f));
        ket.setForeground(Ui.ABU_TEKS);
        ket.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        ket.setMaximumSize(new Dimension(Integer.MAX_VALUE,
                ket.getPreferredSize().height));
        ket.setAlignmentX(Component.CENTER_ALIGNMENT);
        p.add(ket);
        p.add(Box.createVerticalStrut(16));

        JButton semua = Ui.tombol("Tampilkan Semua");
        semua.setAlignmentX(Component.CENTER_ALIGNMENT);
        semua.setMaximumSize(new Dimension(180, 40));
        semua.setPreferredSize(new Dimension(180, 40));
        semua.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                kolomCari.setText(PETUNJUK);
                kolomCari.setForeground(Ui.ABU_LEMBUT);
                bidangAktif = "Semua";
                muat();
            }
        });
        p.add(semua);
        return p;
    }

    /** Pasang teks petunjuk pada kolom pencarian. */
    private static void pasangPetunjuk(final JTextField kolom) {
        kolom.setText(PETUNJUK);
        kolom.setForeground(Ui.ABU_LEMBUT);
        kolom.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                if (PETUNJUK.equals(kolom.getText())) {
                    kolom.setText("");
                    kolom.setForeground(Ui.TEKS);
                }
            }
            @Override public void focusLost(FocusEvent e) {
                if (kolom.getText().trim().isEmpty()) {
                    kolom.setText(PETUNJUK);
                    kolom.setForeground(Ui.ABU_LEMBUT);
                }
            }
        });
    }

    /** Warna header berdasarkan bidang kegiatan (tetap dalam keluarga merah). */
    private static Color warnaBidang(String bidang) {
        String b = bidang == null ? "" : bidang.toLowerCase();
        if (b.contains("olahraga")) return new Color(0xB9, 0x1C, 0x1C);
        if (b.contains("seni")) return new Color(0xBE, 0x12, 0x3C);
        if (b.contains("musik")) return new Color(0x9F, 0x12, 0x39);
        if (b.contains("teknologi")) return new Color(0x7F, 0x1D, 0x1D);
        if (b.contains("sosial")) return new Color(0xE1, 0x1D, 0x48);
        return Ui.MERAH_TELKOM;
    }

    /** Versi lebih gelap dari sebuah warna (untuk gradien). */
    private static Color gelap(Color c) {
        return new Color(
                Math.max(0, (int) (c.getRed() * 0.72)),
                Math.max(0, (int) (c.getGreen() * 0.72)),
                Math.max(0, (int) (c.getBlue() * 0.72)));
    }

    /** Ringkas deskripsi agar kartu tetap seragam. */
    private static String ringkas(String teks, int maks) {
        if (teks == null) return "";
        String t = teks.trim();
        if (t.length() <= maks) return t;
        return t.substring(0, maks - 1).trim() + "…";
    }

    /** Menandai UKM terpilih lalu membuka detailnya. */
    private void pilih(UKM u) {
        app.tampilkan("P003", Integer.valueOf(u.ukmId));
    }
}
