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

    private final JButton tombolTandaiSatu = Ui.tombolSekunder("Tandai Dibaca");
    private final JButton tombolHapusTerpilih = Ui.tombolSekunder("Hapus Terpilih");

    public HalamanNotifikasi(Aplikasi app) {
        super(app, "P008", "Pusat Notifikasi");

        JButton tandai = tombolTandaiSatu;
        JButton semua = Ui.tombolSekunder("Tandai Semua Dibaca");
        JButton muatUlang = Ui.tombolSekunder("Muat Ulang");
        JButton hapus = tombolHapusTerpilih;
        JButton hapusSemua = Ui.tombolSekunder("Hapus Semua");
        // gaya bahaya untuk kelompok hapus
        hapus.setForeground(Ui.MERAH_GELAP);
        hapusSemua.setForeground(Ui.MERAH_GELAP);
        tandai.setEnabled(false);
        hapus.setEnabled(false);
        tandai.setToolTipText("Pilih satu notifikasi dulu, lalu tandai dibaca");
        hapus.setToolTipText("Pilih satu notifikasi dulu, lalu hapus");

        // Aksi dipisah ke baris kedua agar label dan tombol tidak
        // saling menekan pada layar sempit.
        JPanel bar = new JPanel(new BorderLayout(0, 2));
        bar.setOpaque(false);
        JPanel barisInfo = Ui.barisAlat(labelInfo);
        barisInfo.setOpaque(false);
        JPanel kiriAksi = Ui.barisAlat(tandai, semua, muatUlang);
        kiriAksi.setOpaque(false);
        JPanel kananAksi = Ui.barisAlat(hapus, hapusSemua);
        kananAksi.setOpaque(false);
        // pemisah visual
        JPanel pemisah = new JPanel();
        pemisah.setOpaque(true);
        pemisah.setBackground(Ui.ABU_GARIS);
        pemisah.setPreferredSize(new Dimension(1, 24));
        pemisah.setMaximumSize(new Dimension(1, 24));
        JPanel barisAksi = new JPanel();
        barisAksi.setOpaque(false);
        barisAksi.setLayout(new BoxLayout(barisAksi, BoxLayout.X_AXIS));
        barisAksi.add(kiriAksi);
        barisAksi.add(Box.createHorizontalStrut(8));
        barisAksi.add(pemisah);
        barisAksi.add(Box.createHorizontalStrut(8));
        barisAksi.add(kananAksi);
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
                    DialogBertema.pesanPeringatan(HalamanNotifikasi.this,
                            "Pilih notifikasi yang ingin ditandai dibaca.");
                    return;
                }
                jalankan("menandai dibaca", new Tugas() {
                    @Override public void jalankan() throws Exception {
                        NotifikasiController.tandaiBaca(app.sesi(), n.notifikasiId);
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
                        terpilihId = -1;
                        muat();
                        app.perbaruiNav();
                    }
                });
            }
        });
        muatUlang.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                muat(muatUlang);
            }
        });
        hapus.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                final Notifikasi n = terpilih;
                if (n == null) {
                    DialogBertema.pesanPeringatan(HalamanNotifikasi.this,
                            "Pilih notifikasi yang ingin dihapus.");
                    return;
                }
                boolean jawaban = DialogBertema.konfirmasi(HalamanNotifikasi.this,
                        "Konfirmasi Hapus",
                        "Hapus notifikasi \"" + n.judul + "\"?",
                        "Hapus", true);
                if (!jawaban) return;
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
                boolean jawaban = DialogBertema.konfirmasi(HalamanNotifikasi.this,
                        "Konfirmasi Hapus Semua",
                        "Hapus semua notifikasi milik Anda? Tindakan ini tidak dapat dibatalkan.",
                        "Hapus semua", true);
                if (!jawaban) return;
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
        muat(null);
    }

    private void muat(java.awt.Component pemicu) {
        daftarPanel.removeAll();
        daftarPanel.add(Ui.keadaanMemuat("Memuat notifikasi..."));
        daftarPanel.revalidate();
        daftarPanel.repaint();
        TugasLatar.jalankan(pemicu, "memuat notifikasi",
                new java.util.concurrent.Callable<java.util.List<Notifikasi>>() {
                    @Override public java.util.List<Notifikasi> call() throws Exception {
                        return NotifikasiController.daftarNotifikasi(app.sesi());
                    }
                },
                new TugasLatar.Hasil<java.util.List<Notifikasi>>() {
                    @Override public void sukses(java.util.List<Notifikasi> daftar) {
                        daftarPanel.removeAll();
                        // Sinkronkan objek terpilih dengan daftar terbaru agar
                        // tombol Hapus Terpilih tetap menunjuk item yang sama.
                        if (terpilihId > 0) {
                            Notifikasi cocok = null;
                            for (Notifikasi n : daftar) {
                                if (n.notifikasiId == terpilihId) { cocok = n; break; }
                            }
                            terpilih = cocok;
                            if (cocok == null) terpilihId = -1;
                        } else {
                            terpilih = null;
                        }
                        tombolTandaiSatu.setEnabled(terpilih != null);
                        tombolHapusTerpilih.setEnabled(terpilih != null);
                        if (daftar.isEmpty()) {
                            daftarPanel.add(Ui.keadaanKosong("Belum ada notifikasi",
                                    "Notifikasi otomatis akan muncul di sini saat ada event baru, "
                                    + "rekrutmen, atau hasil verifikasi pendaftaran.",
                                    null, null));
                            labelInfo.setText("0 notifikasi");
                        } else {
                            int belum = 0;
                            for (Notifikasi n : daftar) {
                                if (!n.dibaca) belum++;
                                daftarPanel.add(kartuNotifikasi(n));
                                daftarPanel.add(Box.createVerticalStrut(10));
                            }
                            String info = daftar.size() + " notifikasi . "
                                    + belum + " belum dibaca";
                            if (terpilih != null) {
                                info += "  |  Dipilih: \"" + potong(terpilih.judul, 42) + "\"";
                            } else {
                                info += "  |  Klik notifikasi untuk memilih";
                            }
                            labelInfo.setText(info);
                        }
                        daftarPanel.revalidate();
                        daftarPanel.repaint();
                    }
                    @Override public void galat(Exception e) {
                        tangani("memuat notifikasi", e);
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
        final boolean dipilih = n.notifikasiId == terpilihId;
        kartu.setBorder(dipilih
                ? BorderFactory.createCompoundBorder(
                        new Ui.RoundBorder(Ui.PRIMARY, 12, 2),
                        BorderFactory.createEmptyBorder(12, 14, 12, 14))
                : BorderFactory.createEmptyBorder(14, 16, 14, 16));
        java.awt.Color warna = warnaNotif(n);
        if (dipilih) {
            kartu.setBackground(new java.awt.Color(0xFF, 0xF1, 0xF2));
        } else if (!n.dibaca) {
            kartu.setBackground(latarNotif(n));
        }

        // ikon lonceng dengan tint lembut sesuai makna notifikasi
        JComponent kotakIkon = Ui.kotakIkon(Ui.ikonLonceng(warna, 20), 46);
        kotakIkon.setBackground(latarNotif(n));

        // penanda belum dibaca (hanya item belum dibaca)
        JPanel titik = new JPanel();
        titik.setOpaque(false);
        titik.setLayout(new BoxLayout(titik, BoxLayout.Y_AXIS));
        if (!n.dibaca) {
            JLabel dot = new JLabel("●");
            dot.setFont(Ui.font(13f));
            dot.setForeground(warna);
            titik.add(dot);
        } else {
            titik.add(Box.createVerticalStrut(13));
        }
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
        barisKategori.add(Ui.chip(kategori, warna));
        if (dipilih) {
            barisKategori.add(Ui.chip("Dipilih", Ui.PRIMARY));
        }
        if (!n.dibaca) {
            barisKategori.add(Ui.chip("Belum dibaca", new java.awt.Color(0xB4, 0x23, 0x18)));
        }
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

        java.util.List<String> opsi = new java.util.ArrayList<String>();
        if (tujuan != null) opsi.add(labelTujuan);
        if (!n.dibaca) opsi.add("Tandai Dibaca");
        opsi.add("Tutup");

        String pesanDialog = n.judul + "\n\n"
                + (n.pesan == null ? "" : n.pesan) + "\n\n"
                + "Kategori: " + kategori + "\n"
                + Format.waktu(n.tanggal) + "  ·  "
                + (n.dibaca ? "Sudah dibaca" : "Belum dibaca");
        int pilihan = DialogBertema.pilihan(this, "Detail Notifikasi", pesanDialog,
                opsi.toArray(new String[0]), opsi.size() - 1);

        final boolean tandai = !n.dibaca;
        final boolean bukaTujuan = pilihan == 0 && tujuan != null;
        if (tandai) {
            jalankan("menandai dibaca", new Tugas() {
                @Override public void jalankan() throws Exception {
                    NotifikasiController.tandaiBaca(app.sesi(), n.notifikasiId);
                    // Pertahankan pilihan agar pengguna tahu notifikasi mana
                    // yang baru dibuka (dan bisa langsung menghapus bila perlu).
                    muat();
                    app.perbaruiNav();
                }
            });
        } else {
            // Sudah dibaca: tetap segarkan agar pilihan/hint tombol terbarui.
            muat();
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

    /** Potong teks panjang untuk label ringkas. */
    private static String potong(String teks, int maks) {
        if (teks == null) return "";
        String rapi = teks.replaceAll("\\s+", " ").trim();
        if (rapi.length() <= maks) return rapi;
        return rapi.substring(0, Math.max(0, maks - 3)) + "...";
    }

    /**
     * Warna semantik notifikasi: hijau = positif/berhasil, merah = gagal/ditolak,
     * biru = event baru/informasi, abu = sistem. Khusus Pendaftaran, makna
     * dibaca dari judul + pesan (karena Diterima dan Ditolak sama-sama kategori
     * Pendaftaran); info netral seperti "Pendaftar Baru" = biru.
     */
    private static java.awt.Color warnaNotif(Notifikasi n) {
        String kategori = n.kategori == null ? "Sistem" : n.kategori;
        if ("Badge".equals(kategori)) return Ui.HIJAU;
        if ("Event".equals(kategori)) return Ui.BIRU;
        if ("Pendaftaran".equals(kategori)) {
            String isi = ((n.judul == null ? "" : n.judul) + " "
                    + (n.pesan == null ? "" : n.pesan)).toLowerCase();
            if (isi.contains("ditolak") || isi.contains("gagal")
                    || isi.contains("tidak diterima")) return Ui.MERAH_TELKOM;
            if (isi.contains("diterima") || isi.contains("selamat")
                    || isi.contains("berhasil") || isi.contains("disetujui")) {
                return Ui.HIJAU;
            }
            return Ui.BIRU;
        }
        return Ui.ABU_TEKS;
    }

    /** Latar tint lembut yang selaras dengan warna semantik notifikasi. */
    private static java.awt.Color latarNotif(Notifikasi n) {
        java.awt.Color w = warnaNotif(n);
        if (w.equals(Ui.HIJAU)) return Ui.HIJAU_MUDA;
        if (w.equals(Ui.MERAH_TELKOM)) return Ui.MERAH_LATAR;
        if (w.equals(Ui.BIRU)) return Ui.BIRU_MUDA;
        return Ui.ABU_SOFT;
    }
}
