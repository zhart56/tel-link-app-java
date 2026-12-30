package tellink.boundary;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

import tellink.control.UKMController;
import tellink.model.Event;
import tellink.model.MediaSosial;
import tellink.util.Format;

/**
 * Boundary: HalamanDetailUKM (P003) — detail UKM: deskripsi, kontak,
 * media sosial, agenda kegiatan, dan tombol pendaftaran (UC #1; FR-02).
 */
public class HalamanDetailUKM extends Layar {

    private static final long serialVersionUID = 1L;

    private final JPanel isi = new PanelHalamanDetail();

    public HalamanDetailUKM(Aplikasi app) {
        super(app, "P003", "Detail UKM");

        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));
        isi.setOpaque(false);
        isi.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        javax.swing.JScrollPane sp = Ui.gulungBebas(isi);
        sp.setHorizontalScrollBarPolicy(
                javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        add(sp, BorderLayout.CENTER);
    }

    @Override
    public void refresh(Object arg) throws java.sql.SQLException {
        final int ukmId = arg instanceof Integer ? ((Integer) arg).intValue() : 0;
        isi.removeAll();
        isi.add(Ui.keadaanMemuat("Memuat detail UKM…"));
        isi.revalidate();
        isi.repaint();
        final Integer userId = app.sesi().sudahMasuk()
                ? Integer.valueOf(app.sesi().user().userId) : null;
        TugasLatar.jalankan(null, "memuat detail UKM",
                new java.util.concurrent.Callable<UKMController.DetailUKM>() {
                    @Override public UKMController.DetailUKM call() throws Exception {
                        return UKMController.getDetailUKM(ukmId, userId);
                    }
                },
                new TugasLatar.Hasil<UKMController.DetailUKM>() {
                    @Override public void sukses(UKMController.DetailUKM d) {
                        isi.removeAll();
                        if (d == null) {
                            isi.add(Ui.keadaanKosong("Halaman tidak ditemukan",
                                    "UKM yang Anda cari tidak tersedia.",
                                    "Kembali ke Daftar UKM", new java.awt.event.ActionListener() {
                                        @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                                            app.tampilkan("P002");
                                        }
                                    }));
                        } else {
                            gambar(d);
                        }
                        rataKiri(isi);
                        isi.revalidate();
                        isi.repaint();
                    }
                    @Override public void galat(Exception e) {
                        tangani("memuat detail UKM", e);
                    }
                });
    }

    private void gambar(UKMController.DetailUKM d) {
        Color pastel = Ui.warnaKategoriLatar(d.ukm.bidangKegiatan);
        Color teksKat = Ui.warnaKategoriTeks(d.ukm.bidangKegiatan);

        int lebar = 0;
        java.awt.Container top = isi.getTopLevelAncestor();
        if (top != null) lebar = top.getWidth();
        if (lebar <= 0) lebar = isi.getWidth();
        if (lebar <= 0) lebar = 1240;
        boolean duaKolom = lebar >= 1240;

        JPanel profilKartu = Ui.kartu();
        profilKartu.setLayout(new BoxLayout(profilKartu, BoxLayout.Y_AXIS));
        profilKartu.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel tile = new JPanel(new BorderLayout());
        tile.setOpaque(true);
        tile.setBackground(pastel);
        tile.setPreferredSize(new Dimension(72, 72));
        tile.setMinimumSize(new Dimension(72, 72));
        tile.setMaximumSize(new Dimension(72, 72));
        tile.setBorder(new Ui.RoundBorder(pastel, 16, 0));
        JLabel inisial = new JLabel(Format.monogram(d.ukm.namaUKM), javax.swing.SwingConstants.CENTER);
        inisial.setFont(Ui.font(24f, Font.BOLD));
        inisial.setForeground(teksKat);
        tile.add(inisial, BorderLayout.CENTER);
        tile.setAlignmentX(Component.LEFT_ALIGNMENT);
        profilKartu.add(tile);
        profilKartu.add(Box.createVerticalStrut(Ui.RUANG_8));
        JLabel nama = Ui.judul(d.ukm.namaUKM, 18f);
        nama.setAlignmentX(Component.LEFT_ALIGNMENT);
        profilKartu.add(nama);
        JPanel chipBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        chipBar.setOpaque(false);
        chipBar.setAlignmentX(Component.LEFT_ALIGNMENT);
        chipBar.add(Ui.chip(d.ukm.bidangKegiatan, teksKat));
        chipBar.add(Ui.chip("Rekrutmen: " + d.ukm.statusRekrutmen(),
                Ui.warnaStatus(d.ukm.status)));
        profilKartu.add(chipBar);

        JPanel tentang = Ui.kartu();
        tentang.setLayout(new BoxLayout(tentang, BoxLayout.Y_AXIS));
        tentang.setAlignmentX(Component.LEFT_ALIGNMENT);
        tentang.add(Ui.judul("Tentang UKM", 16f));
        tentang.add(Box.createVerticalStrut(Ui.RUANG_8));
        JLabel isiDeskripsi = Ui.teksBungkus(
                d.ukm.deskripsi == null || d.ukm.deskripsi.isEmpty()
                        ? "-" : d.ukm.deskripsi, duaKolom ? 520 : 760);
        isiDeskripsi.setForeground(Ui.MUTED);
        tentang.add(isiDeskripsi);

        JPanel agenda = Ui.kartu();
        agenda.setLayout(new BoxLayout(agenda, BoxLayout.Y_AXIS));
        agenda.setAlignmentX(Component.LEFT_ALIGNMENT);
        agenda.add(Ui.judul("Agenda Kegiatan", 16f));
        agenda.add(Box.createVerticalStrut(Ui.RUANG_8));
        if (d.agenda.isEmpty()) {
            agenda.add(Ui.teks("Belum ada event terjadwal untuk UKM ini."));
        } else {
            for (Event e : d.agenda) {
                JPanel baris = new JPanel(new BorderLayout(12, 0));
                baris.setOpaque(false);
                baris.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
                JPanel kiri = new JPanel();
                kiri.setOpaque(false);
                kiri.setLayout(new BoxLayout(kiri, BoxLayout.Y_AXIS));
                JLabel n = Ui.teks(e.namaEvent);
                n.setFont(Ui.font(12.5f, Font.BOLD));
                kiri.add(n);
                JLabel t = Ui.teks(Format.tanggal(e.tanggal) + "  ·  "
                        + (e.lokasi == null ? "-" : e.lokasi));
                t.setFont(Ui.font(11.5f));
                t.setForeground(Ui.MUTED);
                kiri.add(t);
                baris.add(kiri, BorderLayout.CENTER);
                JLabel kapasitas = Ui.teks(e.kapasitas + " peserta");
                kapasitas.setFont(Ui.font(11.5f));
                kapasitas.setForeground(Ui.ABU_LEMBUT);
                baris.add(kapasitas, BorderLayout.EAST);
                agenda.add(baris);
            }
        }

        JPanel kontakKartu = Ui.kartu();
        kontakKartu.setLayout(new BoxLayout(kontakKartu, BoxLayout.Y_AXIS));
        kontakKartu.setAlignmentX(Component.LEFT_ALIGNMENT);
        kontakKartu.add(Ui.judul("Kontak & Media Sosial", 16f));
        kontakKartu.add(Box.createVerticalStrut(Ui.RUANG_8));
        JLabel kontak = Ui.teks(d.ukm.kontakPengurus == null ? "-" : d.ukm.kontakPengurus);
        kontakKartu.add(kontak);
        kontakKartu.add(Box.createVerticalStrut(Ui.RUANG_8));
        if (d.medsos.isEmpty()) {
            kontakKartu.add(Ui.teks("Belum ada tautan media sosial."));
        } else {
            // Susunan vertikal: chip platform, lalu handle, lalu URL.
            // Label membungkus mengikuti lebar kartu (dihitung dari lebar
            // viewport saat render), bukan angka tebakan.
            int lebarKartu = duaKolom
                    ? Math.max(200, (int) (lebar * 0.35) - 40)
                    : Math.max(200, lebar - 80);
            for (final MediaSosial m : d.medsos) {
                JPanel baris = new JPanel();
                baris.setOpaque(false);
                baris.setLayout(new BoxLayout(baris, BoxLayout.Y_AXIS));
                baris.setAlignmentX(Component.LEFT_ALIGNMENT);
                JLabel chip = Ui.chip(m.platform, new Color(0x55, 0x5F, 0x6B));
                chip.setAlignmentX(Component.LEFT_ALIGNMENT);
                baris.add(chip);
                baris.add(Box.createVerticalStrut(Ui.RUANG_4));
                if (m.username != null && !m.username.trim().isEmpty()) {
                    JLabel handle = Ui.teksBungkus(m.username.trim(), lebarKartu);
                    handle.setFont(Ui.font(12f));
                    handle.setForeground(Ui.MUTED);
                    handle.setAlignmentX(Component.LEFT_ALIGNMENT);
                    baris.add(handle);
                    baris.add(Box.createVerticalStrut(2));
                }
                if (m.url != null && !m.url.trim().isEmpty()) {
                    final String url = m.url.trim();
                    JLabel urlLbl = new JLabel("<html><div style='width:" + lebarKartu
                            + "px'><u>" + escapeHtml(url) + "</u></div></html>");
                    urlLbl.setFont(Ui.font(11.5f));
                    urlLbl.setForeground(Ui.BIRU);
                    urlLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
                    urlLbl.setCursor(java.awt.Cursor.getPredefinedCursor(
                            java.awt.Cursor.HAND_CURSOR));
                    urlLbl.setToolTipText("Buka " + url);
                    urlLbl.addMouseListener(new java.awt.event.MouseAdapter() {
                        @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                            bukaLink(url);
                        }
                    });
                    baris.add(urlLbl);
                }
                kontakKartu.add(baris);
                kontakKartu.add(Box.createVerticalStrut(Ui.RUANG_8));
            }
        }

        JPanel aksiKartu = Ui.kartu();
        aksiKartu.setLayout(new BoxLayout(aksiKartu, BoxLayout.Y_AXIS));
        aksiKartu.setAlignmentX(Component.LEFT_ALIGNMENT);
        aksiKartu.add(Ui.judul("Aksi", 16f));
        aksiKartu.add(Box.createVerticalStrut(Ui.RUANG_8));
        boolean bolehDaftar = app.sesi().sudahMasuk()
                && app.sesi().user() != null
                && "mahasiswa".equals(app.sesi().user().role);
        if (d.pendaftaranSaya != null) {
            JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            statusPanel.setOpaque(false);
            statusPanel.add(Ui.chip("Anda sudah mendaftar: " + d.pendaftaranSaya.status,
                    Ui.warnaStatus(d.pendaftaranSaya.status)));
            aksiKartu.add(statusPanel);
        } else if (!bolehDaftar) {
            JLabel infoPeran = Ui.teksBungkus(
                    "Pendaftaran UKM hanya tersedia untuk akun mahasiswa. "
                    + "Akun pengurus/admin tidak dapat bergabung ke UKM lain.",
                    420);
            infoPeran.setForeground(Ui.ABU_TEKS);
            infoPeran.setAlignmentX(Component.LEFT_ALIGNMENT);
            aksiKartu.add(infoPeran);
        } else if ("Aktif".equals(d.ukm.status)) {
            JButton daftar = Ui.tombol("Daftar Sekarang");
            final int id = d.ukm.ukmId;
            daftar.setAlignmentX(Component.LEFT_ALIGNMENT);
            daftar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            daftar.addActionListener(new java.awt.event.ActionListener() {
                @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                    app.tampilkan("P004", Integer.valueOf(id));
                }
            });
            aksiKartu.add(daftar);
        } else {
            aksiKartu.add(Ui.chip("Pendaftaran sedang ditutup", Ui.MERAH_MUDA));
        }
        aksiKartu.add(Box.createVerticalStrut(Ui.RUANG_8));
        JButton kembali = Ui.tombolSekunder("Kembali ke Daftar UKM");
        kembali.setAlignmentX(Component.LEFT_ALIGNMENT);
        kembali.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        kembali.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                app.tampilkan("P002");
            }
        });
        aksiKartu.add(kembali);

        if (duaKolom) {
            JPanel baris = new JPanel(new java.awt.GridBagLayout());
            baris.setOpaque(false);
            baris.setAlignmentX(Component.LEFT_ALIGNMENT);
            java.awt.GridBagConstraints gc = new java.awt.GridBagConstraints();
            gc.gridy = 0;
            gc.fill = java.awt.GridBagConstraints.BOTH;
            gc.weighty = 1;
            gc.gridx = 0;
            gc.weightx = 0.65;
            gc.insets = new java.awt.Insets(0, 0, 0, Ui.RUANG_16);
            JPanel kiri = new JPanel();
            kiri.setOpaque(false);
            kiri.setLayout(new BoxLayout(kiri, BoxLayout.Y_AXIS));
            kiri.add(tentang);
            kiri.add(Box.createVerticalStrut(Ui.RUANG_12));
            kiri.add(agenda);
            baris.add(kiri, gc);
            gc.gridx = 1;
            gc.weightx = 0.35;
            gc.insets = new java.awt.Insets(0, 0, 0, 0);
            JPanel kanan = new JPanel();
            kanan.setOpaque(false);
            kanan.setLayout(new BoxLayout(kanan, BoxLayout.Y_AXIS));
            kanan.add(profilKartu);
            kanan.add(Box.createVerticalStrut(Ui.RUANG_12));
            kanan.add(kontakKartu);
            kanan.add(Box.createVerticalStrut(Ui.RUANG_12));
            kanan.add(aksiKartu);
            baris.add(kanan, gc);
            isi.add(baris);
        } else {
            isi.add(profilKartu);
            isi.add(Box.createVerticalStrut(Ui.RUANG_12));
            isi.add(tentang);
            isi.add(Box.createVerticalStrut(Ui.RUANG_12));
            isi.add(agenda);
            isi.add(Box.createVerticalStrut(Ui.RUANG_12));
            isi.add(kontakKartu);
            isi.add(Box.createVerticalStrut(Ui.RUANG_12));
            isi.add(aksiKartu);
        }
        isi.add(Box.createVerticalStrut(Ui.RUANG_8));
    }

    /** Panel isi yang mengikuti lebar viewport (mencegah scrollbar horizontal). */
    private static class PanelHalamanDetail extends JPanel implements javax.swing.Scrollable {
        private static final long serialVersionUID = 1L;

        PanelHalamanDetail() {
            setOpaque(false);
            setLayout(new javax.swing.BoxLayout(this, javax.swing.BoxLayout.Y_AXIS));
            setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 20, 16, 20));
        }

        @Override public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }
        @Override public int getScrollableUnitIncrement(java.awt.Rectangle r, int o, int d) {
            return 16;
        }
        @Override public int getScrollableBlockIncrement(java.awt.Rectangle r, int o, int d) {
            return 100;
        }
        @Override public boolean getScrollableTracksViewportWidth() {
            return true;
        }
        @Override public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }

    /**
     * Samakan alignment seluruh isi agar BoxLayout tidak menggeser
     * kartu ke kanan saat ada strut/panel dengan alignment berbeda.
     */
    private static void rataKiri(Container induk) {
        for (Component c : induk.getComponents()) {
            if (c instanceof javax.swing.JComponent) {
                ((javax.swing.JComponent) c)
                        .setAlignmentX(Component.LEFT_ALIGNMENT);
            }
            if (c instanceof Container) {
                rataKiri((Container) c);
            }
        }
    }

    /**
     * Kunci tinggi kartu pada ukuran alaminya agar BoxLayout tidak
     * meregangkan satu kartu menyerap sisa ruang vertikal.
     */
    private static void kunciTinggiKartu(Container induk) {
        for (Component c : induk.getComponents()) {
            if (c instanceof Ui.KartuPanel) {
                Dimension p = c.getPreferredSize();
                ((javax.swing.JComponent) c).setMaximumSize(
                        new Dimension(Integer.MAX_VALUE, p.height));
            }
        }
    }

    /** Panel kosong 404 yang rapi. */
    private JPanel kosong(String judul, String keterangan, String teksTombol,
            final String tujuan, final Integer argumen) {
        JPanel p = Ui.kartu();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel j = Ui.judul(judul, 16f);
        j.setAlignmentX(Component.CENTER_ALIGNMENT);
        p.add(j);
        p.add(Box.createVerticalStrut(8));
        JLabel k = Ui.teksBungkus(keterangan, 320);
        k.setForeground(Ui.ABU_TEKS);
        k.setAlignmentX(Component.CENTER_ALIGNMENT);
        p.add(k);
        p.add(Box.createVerticalStrut(14));
        JButton kembali = Ui.tombol("Kembali");
        kembali.setAlignmentX(Component.CENTER_ALIGNMENT);
        kembali.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                app.tampilkan(tujuan, argumen);
            }
        });
        p.add(kembali);
        return p;
    }

    /** Buka URL media sosial di browser default. */
    private void bukaLink(String url) {
        if (url == null || url.trim().isEmpty()) return;
        String target = url.trim();
        try {
            if (!target.matches("(?i)^https?://.*")) {
                target = "https://" + target;
            }
            java.net.URI uri = new java.net.URI(target);
            if (java.awt.Desktop.isDesktopSupported()
                    && java.awt.Desktop.getDesktop().isSupported(java.awt.Desktop.Action.BROWSE)) {
                java.awt.Desktop.getDesktop().browse(uri);
            } else {
                DialogBertema.pesanPeringatan(this,
                        "Browser tidak tersedia. Salin tautan ini:\n" + target);
            }
        } catch (Exception e) {
            DialogBertema.pesanPeringatan(this,
                    "Tautan tidak dapat dibuka:\n" + target);
        }
    }

    /** Escape teks untuk ditampilkan aman di HTML label Swing. */
    private static String escapeHtml(String teks) {
        if (teks == null) return "";
        String amp = String.valueOf((char) 38);
        return teks.replace("&", amp + "amp;")
                .replace("<", amp + "lt;")
                .replace(">", amp + "gt;")
                .replace("\"", amp + "quot;");
    }
}
