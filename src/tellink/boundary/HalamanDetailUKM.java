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

    private final JPanel isi = new JPanel();

    public HalamanDetailUKM(Aplikasi app) {
        super(app, "P003", "Detail UKM");

        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));
        isi.setOpaque(false);
        isi.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        add(Ui.gulungBebas(isi), BorderLayout.CENTER);
    }

    @Override
    public void refresh(Object arg) throws java.sql.SQLException {
        final int ukmId = arg instanceof Integer ? ((Integer) arg).intValue() : 0;
        isi.removeAll();
        isi.add(Ui.keadaanMemuat("Memuat detail UKM…"));
        isi.revalidate();
        isi.repaint();
        jalankan("memuat detail UKM", new Tugas() {
            @Override public void jalankan() throws Exception {
                Integer userId = app.sesi().sudahMasuk()
                        ? Integer.valueOf(app.sesi().user().userId) : null;
                UKMController.DetailUKM d = UKMController.getDetailUKM(ukmId, userId);
                isi.removeAll();
                if (d == null) {
                    // 404 rapi, bukan halaman kosong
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
                kunciTinggiKartu(isi);
                isi.revalidate();
                isi.repaint();
            }
        });
    }

    private void gambar(UKMController.DetailUKM d) {
        // ----- kepala: monogram + nama + chip -----
        JPanel kepala = Ui.kartu();
        kepala.setLayout(new BoxLayout(kepala, BoxLayout.X_AXIS));
        kepala.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel mono = new JLabel(Format.monogram(d.ukm.namaUKM),
                javax.swing.SwingConstants.CENTER);
        mono.setFont(Ui.font(22f, Font.BOLD));
        mono.setForeground(Color.WHITE);
        mono.setOpaque(true);
        mono.setBackground(Ui.MERAH_TELKOM);
        mono.setPreferredSize(new Dimension(64, 64));
        mono.setMaximumSize(new Dimension(64, 64));
        mono.setAlignmentY(Component.TOP_ALIGNMENT);

        JPanel identitas = new JPanel();
        identitas.setOpaque(false);
        identitas.setLayout(new BoxLayout(identitas, BoxLayout.Y_AXIS));
        identitas.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 0));
        identitas.setAlignmentY(Component.TOP_ALIGNMENT);
        JLabel nama = Ui.judul(d.ukm.namaUKM, 20f);
        identitas.add(nama);
        JPanel chipBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
        chipBar.setOpaque(false);
        chipBar.add(Ui.chip(d.ukm.bidangKegiatan, new Color(0x55, 0x5F, 0x6B)));
        chipBar.add(Ui.chip("Rekrutmen: " + d.ukm.statusRekrutmen(),
                Ui.warnaStatus(d.ukm.status)));
        identitas.add(chipBar);

        kepala.add(mono);
        kepala.add(identitas);
        isi.add(kepala);
        isi.add(Box.createVerticalStrut(12));

        // ----- deskripsi + kontak -----
        JPanel teks = Ui.kartu();
        teks.setLayout(new BoxLayout(teks, BoxLayout.Y_AXIS));
        teks.setAlignmentX(Component.LEFT_ALIGNMENT);
        teks.add(Ui.judul("Tentang UKM", 14f));
        teks.add(Box.createVerticalStrut(8));
        JLabel isiDeskripsi = Ui.teksBungkus(
                d.ukm.deskripsi == null || d.ukm.deskripsi.isEmpty()
                        ? "-" : d.ukm.deskripsi, 620);
        isiDeskripsi.setForeground(Ui.ABU_TEKS);
        teks.add(isiDeskripsi);
        teks.add(Box.createVerticalStrut(12));
        teks.add(Ui.judul("Kontak Pengurus", 14f));
        teks.add(Box.createVerticalStrut(6));
        JLabel kontak = Ui.teks(d.ukm.kontakPengurus == null ? "-" : d.ukm.kontakPengurus);
        teks.add(kontak);
        isi.add(teks);
        isi.add(Box.createVerticalStrut(12));

        // ----- media sosial -----
        JPanel medsosPanel = Ui.kartu();
        medsosPanel.setLayout(new BoxLayout(medsosPanel, BoxLayout.Y_AXIS));
        medsosPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        medsosPanel.add(Ui.judul("Media Sosial", 14f));
        medsosPanel.add(Box.createVerticalStrut(8));
        if (d.medsos.isEmpty()) {
            medsosPanel.add(Ui.teks("Belum ada tautan media sosial."));
        } else {
            for (MediaSosial m : d.medsos) {
                JPanel baris = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
                baris.setOpaque(false);
                baris.add(Ui.chip(m.platform, new Color(0x55, 0x5F, 0x6B)));
                String urlTampil = m.url == null ? "" : m.url;
                JLabel t = Ui.teksBungkus((m.username == null ? "" : m.username)
                        + (urlTampil.isEmpty() ? "" : "  —  " + urlTampil), 560);
                t.setForeground(Ui.ABU_TEKS);
                t.setFont(Ui.font(12f));
                baris.add(t);
                medsosPanel.add(baris);
            }
        }
        isi.add(medsosPanel);
        isi.add(Box.createVerticalStrut(12));

        // ----- agenda kegiatan -----
        JPanel agenda = Ui.kartu();
        agenda.setLayout(new BoxLayout(agenda, BoxLayout.Y_AXIS));
        agenda.setAlignmentX(Component.LEFT_ALIGNMENT);
        agenda.add(Ui.judul("Agenda Kegiatan", 14f));
        agenda.add(Box.createVerticalStrut(8));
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
                t.setForeground(Ui.ABU_TEKS);
                kiri.add(t);
                baris.add(kiri, BorderLayout.CENTER);
                JLabel kapasitas = Ui.teks(e.kapasitas + " peserta");
                kapasitas.setFont(Ui.font(11.5f));
                kapasitas.setForeground(Ui.ABU_LEMBUT);
                baris.add(kapasitas, BorderLayout.EAST);
                agenda.add(baris);
            }
        }
        isi.add(agenda);
        isi.add(Box.createVerticalStrut(Ui.RUANG_8));
        isi.add(Box.createVerticalStrut(14));

        // ----- status pendaftaran (bila sudah terdaftar) -----
        if (d.pendaftaranSaya != null) {
            JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            statusPanel.setOpaque(false);
            statusPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
            statusPanel.add(Ui.chip("Anda sudah mendaftar: " + d.pendaftaranSaya.status,
                    Ui.warnaStatus(d.pendaftaranSaya.status)));
            isi.add(statusPanel);
            isi.add(Box.createVerticalStrut(Ui.RUANG_8));
        }

        // ----- aksi: daftar / status / kembali -----
        JPanel aksi = new JPanel();
        aksi.setOpaque(false);
        aksi.setLayout(new BoxLayout(aksi, BoxLayout.X_AXIS));
        aksi.setAlignmentX(Component.LEFT_ALIGNMENT);
        if (d.pendaftaranSaya == null) {
            if ("Aktif".equals(d.ukm.status)) {
                JButton daftar = Ui.tombol("Daftar Sekarang");
                final int id = d.ukm.ukmId;
                daftar.addActionListener(new java.awt.event.ActionListener() {
                    @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                        app.tampilkan("P004", Integer.valueOf(id));
                    }
                });
                aksi.add(daftar);
                aksi.add(Box.createHorizontalStrut(Ui.RUANG_8));
            } else {
                JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
                kiri.setOpaque(false);
                kiri.add(Ui.chip("Pendaftaran sedang ditutup", Ui.MERAH_MUDA));
                aksi.add(kiri);
                aksi.add(Box.createHorizontalStrut(Ui.RUANG_8));
            }
        }
        JButton kembali = Ui.tombolSekunder("Kembali ke Daftar UKM");
        kembali.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                app.tampilkan("P002");
            }
        });
        aksi.add(kembali);
        isi.add(aksi);
        isi.add(Box.createVerticalStrut(Ui.RUANG_8));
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
            final String tujuan, final Integer argumen) {        JPanel p = Ui.kartu();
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
}
