package tellink.boundary;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import tellink.control.VerifikasiController;
import tellink.model.Pendaftar;
import tellink.util.Format;

/**
 * Boundary: HalamanDaftarPendaftar (P016) — antrean pendaftar UKM +
 * verifikasi Terima/Tolak (UC #13; FR-13, Query #9).
 *
 * <p>Tata letak dua kolom: kiri daftar pendaftar, kanan panel detail
 * pendaftar terpilih beserta aksi verifikasi.</p>
 */
public class HalamanDaftarPendaftar extends Layar {

    private static final long serialVersionUID = 1L;

    private final JComboBox<String> comboStatus = Ui.<String>combo();
    private final JTextField kolomCari = Ui.kolom(14);
    private final JPanel daftarPanel = new JPanel();

    /** Isi panel detail (dapat digulung) — terpisah dari tombol aksi. */
    private final JPanel detailIsi = new JPanel();
    private final JPanel panelAksi = new JPanel();

    private final JLabel labelInfo = Ui.teks(" ");
    {
        // Lebar penuh agar teks tidak terpotong (metrik font HiDPI).
        labelInfo.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE,
                labelInfo.getPreferredSize().height));
        labelInfo.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
    }
    private final JButton tombolTerima = Ui.tombol("Terima");
    private final JButton tombolTolak = Ui.tombolSekunder("Tolak");

    private final java.util.List<Pendaftar> barisData = new java.util.ArrayList<Pendaftar>();

    public HalamanDaftarPendaftar(Aplikasi app) {
        super(app, "P016", "Daftar Pendaftar & Verifikasi");

        comboStatus.setPreferredSize(new Dimension(190, 36));
        kolomCari.setPreferredSize(new Dimension(200, 36));

        JButton cari = Ui.tombol("Cari");
        JButton tombolMuatUlang = Ui.tombolSekunder("Muat Ulang");
        tombolMuatUlang.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                muat();
            }
        });

        // Dua baris agar tombol Cari dan Muat Ulang tidak terpotong saat
        // panel detail di kanan memakan lebar.
        JPanel barisFilter = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        barisFilter.setOpaque(false);
        barisFilter.add(Ui.labelKecil("Status"));
        barisFilter.add(comboStatus);
        barisFilter.add(Ui.labelKecil("Cari nama/NIM"));
        barisFilter.add(kolomCari);
        JPanel barisTombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        barisTombol.setOpaque(false);
        barisTombol.add(cari);
        barisTombol.add(tombolMuatUlang);
        JPanel bar = new JPanel();
        bar.setOpaque(false);
        bar.setLayout(new BoxLayout(bar, BoxLayout.Y_AXIS));
        barisFilter.setAlignmentX(Component.LEFT_ALIGNMENT);
        barisTombol.setAlignmentX(Component.LEFT_ALIGNMENT);
        bar.add(barisFilter);
        bar.add(barisTombol);

        // ---- daftar pendaftar ----
        daftarPanel.setOpaque(false);
        daftarPanel.setLayout(new BoxLayout(daftarPanel, BoxLayout.Y_AXIS));

        JPanel kiri = new JPanel(new BorderLayout(0, 10));
        kiri.setOpaque(false);
        kiri.add(bar, BorderLayout.NORTH);
        kiri.add(Ui.gulungBebas(daftarPanel), BorderLayout.CENTER);

        // ---- panel detail (kanan) ----
        detailIsi.setOpaque(false);
        detailIsi.setLayout(new BoxLayout(detailIsi, BoxLayout.Y_AXIS));
        detailIsi.setAlignmentX(Component.LEFT_ALIGNMENT);

        panelAksi.setOpaque(false);
        panelAksi.setLayout(new BoxLayout(panelAksi, BoxLayout.Y_AXIS));
        panelAksi.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel kartuDetail = Ui.kartu();
        kartuDetail.setLayout(new BorderLayout(0, 12));
        kartuDetail.add(Ui.gulungBebas(detailIsi), BorderLayout.CENTER);
        kartuDetail.add(panelAksi, BorderLayout.SOUTH);
        kartuDetail.setPreferredSize(new Dimension(360, 10));

        JPanel tengah = new JPanel(new BorderLayout(14, 0));
        tengah.setBackground(Ui.ABU_LATAR);
        tengah.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        tengah.add(kiri, BorderLayout.CENTER);
        tengah.add(kartuDetail, BorderLayout.EAST);

        add(tengah, BorderLayout.CENTER);

        // ---- aksi ----
        comboStatus.addItem("Semua");
        comboStatus.addItem("Menunggu Verifikasi");
        comboStatus.addItem("Diterima");
        comboStatus.addItem("Ditolak");
        // Prioritaskan antrean yang perlu tindakan.
        comboStatus.setSelectedIndex(1);

        tombolTerima.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                verifikasi(true);
            }
        });
        tombolTolak.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                verifikasi(false);
            }
        });
        cari.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                muat();
            }
        });
        kolomCari.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                muat();
            }
        });
        comboStatus.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                muat();
            }
        });
    }

    /** Pendaftar yang dipilih terakhir. */
    private Pendaftar terpilih;

    @Override
    public void refresh(Object arg) throws java.sql.SQLException {
        muat();
    }

    private void muat() {
        if (!app.sesi().bolehPengurus()) {
            labelInfo.setText("Halaman ini hanya untuk Pengurus UKM.");
            return;
        }
        final String statusFilter = (String) comboStatus.getSelectedItem();
        final String kataCari = kolomCari.getText();
        daftarPanel.removeAll();
        daftarPanel.add(Ui.keadaanMemuat("Memuat daftar pendaftar…"));
        daftarPanel.revalidate();
        daftarPanel.repaint();
        TugasLatar.jalankan(null, "memuat daftar pendaftar",
                new java.util.concurrent.Callable<VerifikasiController.HasilPendaftar>() {
                    @Override public VerifikasiController.HasilPendaftar call() throws Exception {
                        return VerifikasiController.daftarPendaftar(app.sesi(), statusFilter, kataCari);
                    }
                },
                new TugasLatar.Hasil<VerifikasiController.HasilPendaftar>() {
                    @Override public void sukses(VerifikasiController.HasilPendaftar hasil) {
                        barisData.clear();
                        barisData.addAll(hasil.daftar);
                        daftarPanel.removeAll();
                        terpilih = null;
                        if (hasil.daftar.isEmpty()) {
                            daftarPanel.add(Ui.keadaanKosong("Belum ada pendaftar",
                                    "Tidak ada pendaftar yang sesuai filter.",
                                    null, null));
                        } else {
                            for (Pendaftar p : hasil.daftar) {
                                daftarPanel.add(kartuPendaftar(p));
                                daftarPanel.add(Box.createVerticalStrut(8));
                            }
                        }
                        labelInfo.setText(hasil.daftar.size() + " pendaftar — Anda: "
                                + hasil.jabatanSaya);
                        // Detail pendaftar pertama otomatis terisi (controller
                        // sudah memprioritaskan status "Menunggu Verifikasi").
                        terpilih = hasil.daftar.isEmpty() ? null : hasil.daftar.get(0);
                        tampilkanDetail(terpilih);
                        daftarPanel.revalidate();
                        daftarPanel.repaint();
                    }
                    @Override public void galat(Exception e) {
                        tangani("memuat daftar pendaftar", e);
                    }
                });
    }

    /** Baris daftar pendaftar. */
    private JPanel kartuPendaftar(final Pendaftar p) {
        JPanel kartu = Ui.kartu();
        kartu.setLayout(new BoxLayout(kartu, BoxLayout.X_AXIS));
        kartu.setAlignmentX(Component.LEFT_ALIGNMENT);
        kartu.setCursor(java.awt.Cursor.getPredefinedCursor(
                java.awt.Cursor.HAND_CURSOR));
        kartu.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        JPanel isi = new JPanel();
        isi.setOpaque(false);
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));
        JLabel nama = Ui.teks(p.namaPendaftar);
        nama.setFont(Ui.font(13f, Font.BOLD));
        nama.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 4));
        isi.add(nama);
        isi.add(Box.createVerticalStrut(2));
        JLabel meta = Ui.teks("NIM " + (p.nim == null ? "-" : p.nim) + "  ·  "
                + (p.fakultas == null ? "-" : p.fakultas));
        meta.setFont(Ui.font(11.5f));
        meta.setForeground(Ui.ABU_TEKS);
        meta.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 4));
        isi.add(meta);
        JLabel tgl = Ui.teks("Mendaftar " + Format.tanggal(p.tanggalDaftar));
        tgl.setFont(Ui.font(11f));
        tgl.setForeground(Ui.ABU_LEMBUT);
        tgl.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 4));
        isi.add(tgl);

        kartu.add(isi);
        kartu.add(Ui.glueHorizontal());
        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        kanan.setOpaque(false);
        JLabel status = Ui.chip(p.status, Ui.warnaStatus(p.status));
        status.setFont(Ui.font(11.5f, Font.BOLD));
        kanan.add(status);
        kartu.add(kanan);

        kartu.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                terpilih = p;
                tampilkanDetail(p);
            }
        });

        // Baris tetap ringkas: tanpa batas tinggi, BoxLayout akan
        // meregangkan kartu setinggi viewport.
        kartu.setMaximumSize(new Dimension(Integer.MAX_VALUE, 140));
        return kartu;
    }

    /** Panel detail pendaftar terpilih. */
    private void tampilkanDetail(Pendaftar p) {
        detailIsi.removeAll();
        panelAksi.removeAll();
        if (p == null) {
            JLabel kosong = Ui.teks("Pilih pendaftar untuk melihat detail.");
            kosong.setForeground(Ui.ABU_TEKS);
            kosong.setFont(Ui.font(12.5f));
            kosong.setMaximumSize(new Dimension(Integer.MAX_VALUE,
                    kosong.getPreferredSize().height));
            kosong.setAlignmentX(Component.LEFT_ALIGNMENT);
            detailIsi.add(kosong);
            tombolTerima.setEnabled(false);
            tombolTolak.setEnabled(false);
        } else {
            boolean bolehVerifikasi = app.sesi().bolehVerifikasiPendaftaran()
                    && "Menunggu Verifikasi".equals(p.status);
            tombolTerima.setEnabled(bolehVerifikasi);
            tombolTolak.setEnabled(bolehVerifikasi);

            detailIsi.add(Ui.judul("Detail Pendaftar", 14f));
            detailIsi.add(Box.createVerticalStrut(10));
            detailIsi.add(baris("ID", "#" + p.pendaftaranId));
            detailIsi.add(baris("Nama", p.namaPendaftar));
            detailIsi.add(baris("Email", p.email == null ? "-" : p.email));
            detailIsi.add(baris("Kontak", p.kontak == null || p.kontak.isEmpty()
                    ? "-" : p.kontak));
            detailIsi.add(baris("NIM", p.nim == null ? "-" : p.nim));
            detailIsi.add(baris("Fakultas", p.fakultas == null ? "-" : p.fakultas));
            detailIsi.add(baris("Angkatan",
                    p.angkatan == null ? "-" : String.valueOf(p.angkatan)));
            detailIsi.add(baris("UKM", p.namaUKM == null ? "-" : p.namaUKM));
            detailIsi.add(baris("Tanggal Daftar", Format.tanggal(p.tanggalDaftar)));
            detailIsi.add(baris("Status", p.status));
            if ("Ditolak".equals(p.status)) {
                detailIsi.add(barisBungkus("Alasan Penolakan",
                        p.alasanPenolakan == null || p.alasanPenolakan.isEmpty()
                                ? "-" : p.alasanPenolakan, 200));
            }
            detailIsi.add(barisBungkus("Motivasi",
                    p.motivasi == null || p.motivasi.isEmpty() ? "-" : p.motivasi, 200));
            detailIsi.add(baris("Verifikator",
                    p.verifiedBy == null ? "-" : ("user #" + p.verifiedBy)));

            // tombol aksi pada panel bawah (tidak ikut tergulung)
            panelAksi.add(Ui.labelKecil("Keputusan verifikasi"));
            panelAksi.add(Box.createVerticalStrut(6));
            JPanel barisAksi = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            barisAksi.setOpaque(false);
            tombolTerima.setPreferredSize(new Dimension(110, 38));
            tombolTolak.setPreferredSize(new Dimension(110, 38));
            barisAksi.add(tombolTerima);
            barisAksi.add(tombolTolak);
            panelAksi.add(barisAksi);
        }
        detailIsi.revalidate();
        detailIsi.repaint();
        panelAksi.revalidate();
        panelAksi.repaint();
    }

    /** Lebar kolom label panel detail (cukup untuk "Tanggal Daftar"). */
    private static final int LEBAR_LABEL_DETAIL = 104;

    /** Baris label:nilai pada panel detail. */
    private JPanel baris(String judul, String nilai) {
        JPanel p = new JPanel(new BorderLayout(10, 0));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(2, 0, 2, 0));
        JLabel l = Ui.teks(judul);
        l.setFont(Ui.font(11f, Font.BOLD));
        l.setForeground(Ui.ABU_TEKS);
        l.setPreferredSize(new Dimension(LEBAR_LABEL_DETAIL, 0));
        p.add(l, BorderLayout.WEST);
        JLabel v = Ui.teks(nilai);
        v.setFont(Ui.font(12f));
        p.add(v, BorderLayout.CENTER);
        return p;
    }

    /** Baris label:nilai dengan nilai panjang yang dapat dibungkus. */
    private JPanel barisBungkus(String judul, String nilai, int lebar) {
        JPanel p = new JPanel(new BorderLayout(10, 0));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(2, 0, 2, 0));
        JLabel l = Ui.teks(judul);
        l.setFont(Ui.font(11f, Font.BOLD));
        l.setForeground(Ui.ABU_TEKS);
        l.setPreferredSize(new Dimension(LEBAR_LABEL_DETAIL, 0));
        p.add(l, BorderLayout.WEST);
        JLabel v = new JLabel("<html><div style='width:" + lebar + "px'>"
                + escapeHtml(nilai) + "</div></html>");
        v.setFont(Ui.font(12f));
        v.setForeground(Ui.TEKS);
        p.add(v, BorderLayout.CENTER);
        return p;
    }

    private static String escapeHtml(String teks) {
        return teks.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private void verifikasi(final boolean terima) {
        final Pendaftar p = terpilih;
        if (p == null) {
            DialogBertema.pesanPeringatan(this, "Pilih pendaftar terlebih dahulu.");
            return;
        }

        final String alasan = terima ? null : mintaAlasanPenolakan(p);
        if (!terima && alasan == null) return;

        final String keputusan = terima ? "Diterima" : "Ditolak";
        boolean yakin = DialogBertema.konfirmasi(this,
                "Konfirmasi Verifikasi",
                "Tandai pendaftaran #" + p.pendaftaranId + " (" + p.namaPendaftar
                + ") sebagai " + keputusan + "?",
                "Ya", false);
        if (!yakin) return;
        jalankan("memverifikasi pendaftaran", new Tugas() {
            @Override public void jalankan() throws Exception {
                VerifikasiController.verifikasi(app.sesi(), p.pendaftaranId, terima, alasan);
                app.setFlash("sukses", "Pendaftaran #" + p.pendaftaranId + " ("
                        + p.namaPendaftar + ") ditandai " + keputusan
                        + ". Notifikasi terkirim ke Mahasiswa.");
                terpilih = null;
                muat();
            }
        });
    }

    /** Minta alasan penolakan yang valid sebelum tindakan dikirim ke controller. */
    private String mintaAlasanPenolakan(Pendaftar p) {
        return DialogBertema.inputArea(this, "Alasan Penolakan",
                "Alasan penolakan untuk " + p.namaPendaftar
                + " (minimal 10 karakter):", 10, 255);
    }
}
