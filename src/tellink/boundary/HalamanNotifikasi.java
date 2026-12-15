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
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

import tellink.control.NotifikasiController;
import tellink.model.Notifikasi;
import tellink.util.Format;

/**
 * Boundary: HalamanNotifikasi (P008) — pusat notifikasi (UC #8; FR-09),
 * termasuk tombol muat ulang (Skenario Eksepsional: gagal memuat -> coba lagi).
 */
public class HalamanNotifikasi extends Layar {

    private static final long serialVersionUID = 1L;

    private final JPanel daftarPanel = new JPanel();
    private final JLabel labelInfo = Ui.teks(" ");
    {
        // Lebar penuh agar teks tidak terpotong (metrik font HiDPI).
        labelInfo.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE,
                labelInfo.getPreferredSize().height));
        labelInfo.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
    }

    public HalamanNotifikasi(Aplikasi app) {
        super(app, "P008", "Pusat Notifikasi");

        JButton tandai = Ui.tombolSekunder("Tandai Dibaca");
        JButton semua = Ui.tombolSekunder("Tandai Semua Dibaca");
        JButton muatUlang = Ui.tombol("Muat Ulang");
        JButton hapus = Ui.tombolSekunder("Hapus Notifikasi");
        JButton hapusSemua = Ui.tombolSekunder("Hapus Semua");

        // Aksi dipisah ke baris kedua agar label dan lima tombol tidak
        // saling menekan pada layar sempit.
        JPanel bar = new JPanel(new BorderLayout(0, 2));
        bar.setOpaque(false);
        JPanel barisInfo = Ui.barisAlat(labelInfo);
        barisInfo.setOpaque(false);
        JPanel barisAksi = Ui.barisAlat(tandai, semua, muatUlang, hapus, hapusSemua);
        barisAksi.setOpaque(false);
        bar.add(barisInfo, BorderLayout.NORTH);
        bar.add(barisAksi, BorderLayout.SOUTH);

        daftarPanel.setOpaque(false);
        daftarPanel.setLayout(new BoxLayout(daftarPanel, BoxLayout.Y_AXIS));

        JPanel isi = new JPanel(new BorderLayout(0, 12));
        isi.setBackground(Ui.ABU_LATAR);
        isi.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        isi.add(bar, BorderLayout.NORTH);
        JScrollPane daftarNotifikasi = Ui.gulungBebas(daftarPanel);
        daftarNotifikasi.getViewport().setBackground(Ui.ABU_LATAR);
        isi.add(daftarNotifikasi, BorderLayout.CENTER);

        JScrollPane gulir = new JScrollPane(isi);
        gulir.setBorder(BorderFactory.createEmptyBorder());
        gulir.getViewport().setBackground(Ui.ABU_LATAR);
        gulir.setHorizontalScrollBarPolicy(
                javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        add(gulir, BorderLayout.CENTER);

        tandai.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                final Notifikasi n = terpilih;
                if (n == null) {
                    javax.swing.JOptionPane.showMessageDialog(HalamanNotifikasi.this,
                            "Pilih notifikasi yang ingin ditandai dibaca.",
                            "Tel-Link", javax.swing.JOptionPane.INFORMATION_MESSAGE);
                    return;
                }
                jalankan("menandai dibaca", new Tugas() {
                    @Override public void jalankan() throws Exception {
                        NotifikasiController.tandaiBaca(app.sesi(), n.notifikasiId);
                        terpilih = null;
                        muat();
                        app.perbaruiNav();
                    }
                });
            }
        });
        semua.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                jalankan("menandai semua dibaca", new Tugas() {
                    @Override public void jalankan() throws Exception {
                        NotifikasiController.tandaiSemuaBaca(app.sesi());
                        terpilih = null;
                        muat();
                        app.perbaruiNav();
                    }
                });
            }
        });
        muatUlang.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                muat();
            }
        });
        hapus.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                final Notifikasi n = terpilih;
                if (n == null) {
                    javax.swing.JOptionPane.showMessageDialog(HalamanNotifikasi.this,
                            "Pilih notifikasi yang ingin dihapus.",
                            "Tel-Link", javax.swing.JOptionPane.INFORMATION_MESSAGE);
                    return;
                }
                int jawaban = javax.swing.JOptionPane.showConfirmDialog(
                        HalamanNotifikasi.this,
                        "Hapus notifikasi \"" + n.judul + "\"?",
                        "Konfirmasi Hapus", javax.swing.JOptionPane.YES_NO_OPTION,
                        javax.swing.JOptionPane.WARNING_MESSAGE);
                if (jawaban != javax.swing.JOptionPane.YES_OPTION) return;
                jalankan("menghapus notifikasi", new Tugas() {
                    @Override public void jalankan() throws Exception {
                        NotifikasiController.hapusNotifikasi(app.sesi(), n.notifikasiId);
                        terpilih = null;
                        muat();
                        app.perbaruiNav();
                        app.setFlash("sukses", "Notifikasi berhasil dihapus.");
                    }
                });
            }
        });
        hapusSemua.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                int jawaban = javax.swing.JOptionPane.showConfirmDialog(
                        HalamanNotifikasi.this,
                        "Hapus semua notifikasi milik Anda? Tindakan ini tidak dapat dibatalkan.",
                        "Konfirmasi Hapus Semua", javax.swing.JOptionPane.YES_NO_OPTION,
                        javax.swing.JOptionPane.WARNING_MESSAGE);
                if (jawaban != javax.swing.JOptionPane.YES_OPTION) return;
                jalankan("menghapus semua notifikasi", new Tugas() {
                    @Override public void jalankan() throws Exception {
                        NotifikasiController.hapusSemuaNotifikasi(app.sesi());
                        terpilih = null;
                        muat();
                        app.perbaruiNav();
                        app.setFlash("sukses", "Semua notifikasi berhasil dihapus.");
                    }
                });
            }
        });
    }

    /** Notifikasi yang dipilih terakhir. */
    private Notifikasi terpilih;

    @Override
    public void refresh(Object arg) throws java.sql.SQLException {
        muat();
    }

    private void muat() {
        jalankan("memuat notifikasi", new Tugas() {
            @Override public void jalankan() throws Exception {
                java.util.List<Notifikasi> daftar =
                        NotifikasiController.daftarNotifikasi(app.sesi());
                daftarPanel.removeAll();
                if (daftar.isEmpty()) {
                    JPanel kosong = Ui.kartu();
                    kosong.setLayout(new BoxLayout(kosong, BoxLayout.Y_AXIS));
                    JLabel j = Ui.judul("Belum ada notifikasi", 15f);
                    j.setAlignmentX(Component.CENTER_ALIGNMENT);
                    kosong.add(j);
                    kosong.add(Box.createVerticalStrut(6));
                    JLabel k = Ui.teksBungkus(
                            "Notifikasi otomatis akan muncul di sini saat ada event baru, "
                            + "rekrutmen, atau hasil verifikasi pendaftaran.", 340);
                    k.setForeground(Ui.ABU_TEKS);
                    k.setAlignmentX(Component.CENTER_ALIGNMENT);
                    kosong.add(k);
                    daftarPanel.add(kosong);
                    labelInfo.setText("0 notifikasi");
                } else {
                    int belum = 0;
                    for (Notifikasi n : daftar) {
                        if (!n.dibaca) belum++;
                        daftarPanel.add(kartuNotifikasi(n));
                        daftarPanel.add(Box.createVerticalStrut(10));
                    }
                    labelInfo.setText(daftar.size() + " notifikasi \u00b7 "
                            + belum + " belum dibaca");
                }
                daftarPanel.revalidate();
                daftarPanel.repaint();
            }
        });
    }

    /** Kartu satu notifikasi. */
    private JPanel kartuNotifikasi(final Notifikasi n) {
        JPanel kartu = Ui.kartu();
        kartu.setLayout(new BoxLayout(kartu, BoxLayout.X_AXIS));
        kartu.setAlignmentX(Component.LEFT_ALIGNMENT);
        kartu.setCursor(java.awt.Cursor.getPredefinedCursor(
                java.awt.Cursor.HAND_CURSOR));
        kartu.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        if (!n.dibaca || n.notifikasiId == terpilihId) {
            kartu.setBackground(Ui.MERAH_LATAR);
        }

        // ikon lonceng dalam kotak pink (gaya referensi desain)
        JComponent kotakIkon = Ui.kotakIkon(Ui.ikonLonceng(Ui.MERAH_TELKOM, 20), 46);

        // penanda belum dibaca
        JPanel titik = new JPanel();
        titik.setOpaque(false);
        titik.setLayout(new BoxLayout(titik, BoxLayout.Y_AXIS));
        JLabel dot = new JLabel("●");
        dot.setFont(Ui.font(13f));
        dot.setForeground(n.dibaca ? Ui.ABU_GARIS : Ui.MERAH_MUDA);
        titik.add(dot);
        titik.setPreferredSize(new Dimension(14, 20));
        titik.setMaximumSize(new Dimension(14, 20));

        JPanel isi = new JPanel();
        isi.setOpaque(false);
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));
        isi.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));

        JLabel judul = Ui.teks(n.judul);
        judul.setFont(Ui.font(13.5f, Font.BOLD));
        judul.setAlignmentX(Component.LEFT_ALIGNMENT);
        isi.add(judul);
        isi.add(Box.createVerticalStrut(3));

        JPanel barisKategori = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        barisKategori.setOpaque(false);
        barisKategori.setAlignmentX(Component.LEFT_ALIGNMENT);
        String kategori = n.kategori == null ? "Sistem" : n.kategori;
        barisKategori.add(Ui.chip(kategori, warnaKategori(kategori)));
        isi.add(barisKategori);

        isi.add(Box.createVerticalStrut(6));
        JLabel pesan = Ui.teksBungkus(n.pesan == null ? "" : n.pesan, 600);
        pesan.setFont(Ui.font(12f));
        pesan.setForeground(Ui.ABU_TEKS);
        pesan.setAlignmentX(Component.LEFT_ALIGNMENT);
        isi.add(pesan);
        isi.add(Box.createVerticalStrut(6));
        JLabel waktu = Ui.teks(Format.waktu(n.tanggal)
                + (n.dibaca ? "  ·  Sudah dibaca" : "  ·  Belum dibaca"));
        waktu.setFont(Ui.font(11f));
        waktu.setForeground(Ui.ABU_LEMBUT);
        waktu.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE,
                waktu.getPreferredSize().height));
        waktu.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        isi.add(waktu);

        kotakIkon.setAlignmentY(Component.TOP_ALIGNMENT);
        isi.setAlignmentY(Component.TOP_ALIGNMENT);
        titik.setAlignmentY(Component.TOP_ALIGNMENT);
        kartu.add(kotakIkon);
        kartu.add(isi);
        kartu.add(titik);
        kartu.setToolTipText("Klik untuk melihat detail notifikasi");
        kartu.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                terpilih = n;
                terpilihId = n.notifikasiId;
                bukaDetail(n);
            }
        });
        return kartu;
    }

    /** ID notifikasi terpilih (untuk sorotan kartu setelah dimuat ulang). */
    private int terpilihId = -1;

    /**
     * Buka keterangan lengkap satu notifikasi: judul, pesan utuh, tanggal,
     * kategori, dan status baca; sediakan tombol arah ke halaman terkait
     * sesuai kategori. Notifikasi yang dibuka otomatis ditandai dibaca.
     */
    private void bukaDetail(final Notifikasi n) {
        String kategori = n.kategori == null ? "Sistem" : n.kategori;
        String tujuan = tujuanUntuk(n);
        String labelTujuan = labelTujuan(tujuan);

        java.util.List<Object> opsi = new java.util.ArrayList<Object>();
        if (tujuan != null) opsi.add(labelTujuan);
        if (!n.dibaca) opsi.add("Tandai Dibaca");
        opsi.add("Tutup");

        String pesanDialog = n.judul + "\n\n"
                + (n.pesan == null ? "" : n.pesan) + "\n\n"
                + "Kategori: " + kategori + "\n"
                + Format.waktu(n.tanggal) + "  ·  "
                + (n.dibaca ? "Sudah dibaca" : "Belum dibaca");
        int pilihan = javax.swing.JOptionPane.showOptionDialog(
                this, pesanDialog, "Detail Notifikasi",
                javax.swing.JOptionPane.DEFAULT_OPTION,
                javax.swing.JOptionPane.INFORMATION_MESSAGE,
                null, opsi.toArray(new Object[0]), opsi.get(opsi.size() - 1));

        final boolean tandai = !n.dibaca;
        final boolean bukaTujuan = pilihan == 0 && tujuan != null;
        if (tandai) {
            jalankan("menandai dibaca", new Tugas() {
                @Override public void jalankan() throws Exception {
                    NotifikasiController.tandaiBaca(app.sesi(), n.notifikasiId);
                    terpilih = null;
                    muat();
                    app.perbaruiNav();
                }
            });
        }
        if (bukaTujuan) {
            app.tampilkan(tujuan);
        }
    }

    /** Halaman tujuan dari kategori/judul notifikasi; null bila tidak ada. */
    private static String tujuanUntuk(Notifikasi n) {
        String judul = n.judul == null ? "" : n.judul.toLowerCase();
        String kategori = n.kategori == null ? "Sistem" : n.kategori;
        if ("Badge".equals(kategori) || judul.contains("badge")) return "P009";
        if ("Event".equals(kategori) || judul.contains("event")) return "P006";
        if ("Pendaftaran".equals(kategori)
                || judul.contains("pendaftaran")) return "P005";
        return null;
    }

    /** Label tombol arah sesuai halaman tujuan. */
    private static String labelTujuan(String tujuan) {
        if ("P005".equals(tujuan)) return "Lihat Status Pendaftaran";
        if ("P006".equals(tujuan)) return "Lihat Daftar Event";
        if ("P009".equals(tujuan)) return "Lihat Sertifikat & Badge";
        return "Buka Terkait";
    }

    /** Warna chip yang wajar untuk tiap kategori notifikasi. */
    private static java.awt.Color warnaKategori(String kategori) {
        if ("Pendaftaran".equals(kategori)) return Ui.MERAH_TELKOM;
        if ("Event".equals(kategori)) return Ui.HIJAU;
        if ("Badge".equals(kategori)) return Ui.KUNING_TUA;
        return Ui.ABU_TEKS;
    }
}
