package tellink.boundary;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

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

import tellink.control.DashboardController;
import tellink.model.MediaSosial;
import tellink.model.PengurusUKM;
import tellink.model.UKM;

/**
 * Boundary: HalamanKelolaProfil (P011) — dashboard Pengurus UKM:
 * tab Info Profil (UC #3, FR-04, Query #4) dan tab Media Sosial
 * (UC #6, FR-07, validasi URL per platform).
 */
public class HalamanKelolaProfil extends Layar {

    private static final long serialVersionUID = 1L;

    // ----- tab profil -----
    private final JComboBox<UkPilihan> comboUkm = Ui.<UkPilihan>combo();
    private final JTextField kolomNama = Ui.kolom(20);
    private final JComboBox<String> comboBidang = Ui.<String>combo();
    private final JTextArea kolomDeskripsi = Ui.area(5, 24);
    private final JTextField kolomKontak = Ui.kolom(20);
    private final JComboBox<String> comboStatus = Ui.<String>combo();

    // ----- tab media sosial -----
    private final JPanel daftarMedsos = new JPanel();
    private final JComboBox<String> comboPlatform = Ui.<String>combo();
    private final JTextField kolomUsername = Ui.kolom(14);
    private final JTextField kolomUrl = Ui.kolom(20);
    // FR-04: profil hanya diubah Ketua; FR-07: media sosial Ketua+Pengurus.
    private final JButton tombolSimpanProfil = Ui.tombol("Simpan Perubahan");
    private final JButton tombolTambahMedsos = Ui.tombol("Tambah Tautan");
    private final javax.swing.JLabel labelHak =
            new javax.swing.JLabel(" ");
    private final javax.swing.JLabel labelHakMedsos =
            new javax.swing.JLabel(" ");
    private final java.util.List<Integer> idMedsos = new java.util.ArrayList<Integer>();

    public HalamanKelolaProfil(Aplikasi app) {
        super(app, "P011", "Dashboard Pengurus UKM");

        for (String platform : DashboardController.daftarPlatform()) {
            comboPlatform.addItem(platform);
        }
        // Nama UKM hanya dapat dibaca (tidak diubah pengurus)
        kolomNama.setEditable(false);
        kolomNama.setBackground(Ui.ABU_SOFT);
        kolomNama.setForeground(Ui.TEKS);
        kolomNama.setDisabledTextColor(Ui.TEKS);
        comboStatus.addItem("Buka");
        comboStatus.addItem("Tutup");
        // semua input tinggi tetap, lebar mengikuti kolom form (maks 720px)
        for (javax.swing.JComboBox<?> c : new javax.swing.JComboBox<?>[] {comboUkm, comboBidang, comboStatus}) {
            c.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
            c.setMinimumSize(new Dimension(0, 36));
            c.setPreferredSize(new Dimension(0, 36));
            c.setAlignmentX(Component.LEFT_ALIGNMENT);
        }
        kolomNama.setMaximumSize(new Dimension(Integer.MAX_VALUE, Ui.TINGGI_INPUT));
        kolomKontak.setMaximumSize(new Dimension(Integer.MAX_VALUE, Ui.TINGGI_INPUT));
        kolomDeskripsi.setMaximumSize(new Dimension(Integer.MAX_VALUE, 88));
        kolomDeskripsi.setPreferredSize(new Dimension(0, 88));
        kolomDeskripsi.setAlignmentX(Component.LEFT_ALIGNMENT);

        final JPanel isiTab = new JPanel(new java.awt.CardLayout());
        isiTab.setOpaque(false);
        isiTab.add(buatTabProfil(), "profil");
        isiTab.add(buatTabMedsos(), "medsos");

        final Ui.TombolModern tabProfil =
                (Ui.TombolModern) Ui.tombol("Info Profil");
        final Ui.TombolModern tabMedsos =
                (Ui.TombolModern) Ui.tombol("Media Sosial");
        for (Ui.TombolModern t : new Ui.TombolModern[] {tabProfil, tabMedsos}) {
            t.setPil(true);
            t.setPreferredSize(new Dimension(140, 36));
            t.setMaximumSize(new Dimension(140, 36));
        }
        tabProfil.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                ((java.awt.CardLayout) isiTab.getLayout()).show(isiTab, "profil");
                pilihTab(tabProfil, tabMedsos);
            }
        });
        tabMedsos.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                ((java.awt.CardLayout) isiTab.getLayout()).show(isiTab, "medsos");
                pilihTab(tabMedsos, tabProfil);
            }
        });
        pilihTab(tabProfil, tabMedsos);

        JPanel bilahTab = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        bilahTab.setOpaque(false);
        bilahTab.add(tabProfil);
        bilahTab.add(tabMedsos);

        JPanel tengah = new JPanel(new BorderLayout(0, 8));
        tengah.setBackground(Ui.ABU_LATAR);
        tengah.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
        tengah.add(bilahTab, BorderLayout.NORTH);
        tengah.add(isiTab, BorderLayout.CENTER);
        add(tengah, BorderLayout.CENTER);

        comboUkm.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                if (comboUkm.getSelectedItem() instanceof UkPilihan) {
                    UkPilihan p = (UkPilihan) comboUkm.getSelectedItem();
                    if (app.sesi().ukmAktif() != p.ukmId) {
                        app.sesi().setUkmAktif(p.ukmId);
                        muatProfil();
                        muatMedsos();
                    }
                }
            }
        });
    }

    /** Gaya tab aktif/nonaktif pada dashboard pengurus. */
    private static void pilihTab(Ui.TombolModern aktif, Ui.TombolModern lain) {
        aktif.setWarnaLatar(Ui.MERAH_MUDA);
        aktif.setWarnaTeks(Ui.PUTIH);
        aktif.setWarnaHover(Ui.MERAH_GELAP);
        lain.setWarnaLatar(Ui.PUTIH);
        lain.setWarnaTeks(Ui.MERAH_TELKOM);
        lain.setWarnaHover(Ui.MERAH_VERY_MUDA);
    }

    /** Pilihan combo UKM yang menyimpan id. */
    public static class UkPilihan {
        final int ukmId;
        final String nama;

        UkPilihan(int ukmId, String nama) {
            this.ukmId = ukmId;
            this.nama = nama;
        }

        @Override public String toString() {
            return nama;
        }
    }

    // ---------- tab profil ----------

    private JPanel buatTabProfil() {
        JPanel luar = new JPanel(new BorderLayout());
        luar.setOpaque(false);

        // Pola form tunggal: label di atas, input di bawah, kolom terbatas 720px.
        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setMaximumSize(new Dimension(720, Integer.MAX_VALUE));
        form.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(Ui.labelKecil("UKM yang dikelola"));
        form.add(Box.createVerticalStrut(3));
        form.add(comboUkm);
        form.add(Box.createVerticalStrut(4));
        form.add(Ui.labelKecil("Nama UKM"));
        form.add(Box.createVerticalStrut(3));
        form.add(kolomNama);
        form.add(Box.createVerticalStrut(4));
        form.add(Ui.labelKecil("Bidang Kegiatan"));
        form.add(Box.createVerticalStrut(3));
        form.add(comboBidang);
        form.add(Box.createVerticalStrut(4));
        form.add(Ui.labelKecil("Deskripsi"));
        form.add(Box.createVerticalStrut(3));
        form.add(kolomDeskripsi);
        form.add(Box.createVerticalStrut(4));
        // Kontak & Status rekrutmen sejajar dua kolom (field pendek).
        JPanel barisDua = new JPanel(new java.awt.GridLayout(1, 2, 12, 0));
        barisDua.setOpaque(false);
        barisDua.setAlignmentX(Component.LEFT_ALIGNMENT);
        barisDua.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        barisDua.add(kolomForm("Kontak Pengurus", kolomKontak));
        barisDua.add(kolomForm("Status Rekrutmen", comboStatus));
        form.add(barisDua);
        form.add(Box.createVerticalStrut(8));
        JButton simpan = tombolSimpanProfil;
        simpan.setPreferredSize(new Dimension(190, 42));
        simpan.setMaximumSize(new Dimension(190, 42));
        simpan.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(simpan);
        simpan.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                jalankan("menyimpan profil", new Tugas() {
                    @Override public void jalankan() throws Exception {
                        DashboardController.simpanProfil(app.sesi(),
                                (String) comboBidang.getSelectedItem(),
                                kolomDeskripsi.getText(), kolomKontak.getText(),
                                (String) comboStatus.getSelectedItem());
                        // pop-up sukses sesuai mockup P011
                        DialogBertema.pesanSukses(HalamanKelolaProfil.this,
                                "Profil UKM Berhasil Diperbarui");
                        muatProfil();
                    }
                });
            }
        });

        JPanel bungkus = Ui.kartu();
        bungkus.setLayout(new BoxLayout(bungkus, BoxLayout.Y_AXIS));
        JLabel judul = Ui.judul("Kelola Profil Organisasi", 15f);
        bungkus.add(judul);
        bungkus.add(Box.createVerticalStrut(2));
        JLabel ket = Ui.teks("Perbarui bidang kegiatan, deskripsi, kontak, dan status rekrutmen UKM Anda.");
        ket.setFont(Ui.font(12f));
        ket.setForeground(Ui.ABU_TEKS);
        bungkus.add(ket);
        labelHak.setFont(Ui.font(11.5f));
        labelHak.setForeground(Ui.ABU_TEKS);
        bungkus.add(labelHak);
        bungkus.add(Box.createVerticalStrut(4));
        form.setAlignmentX(Component.LEFT_ALIGNMENT);
        bungkus.add(form);

        luar.add(bungkus, BorderLayout.NORTH);
        // Tab profil dapat digulung pada jendela pendek (1024x640) agar tombol
        // Simpan Perubahan tetap dapat dicapai; pada 1240x780 tampil utuh.
        JScrollPane gulir = Ui.gulungBebas(luar);
        gulir.setBorder(BorderFactory.createEmptyBorder());
        gulir.getViewport().setBackground(Ui.ABU_LATAR);
        gulir.setHorizontalScrollBarPolicy(
                javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        JPanel wadah = new JPanel(new BorderLayout());
        wadah.setOpaque(false);
        wadah.add(gulir, BorderLayout.CENTER);
        return wadah;
    }

    /** Satu kolom form label-di-atas untuk baris dua kolom. */
    private static JPanel kolomForm(String teks, javax.swing.JComponent input) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel l = Ui.labelKecil(teks);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(l);
        p.add(Box.createVerticalStrut(3));
        input.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(input);
        return p;
    }

    // ---------- tab media sosial ----------

    private JPanel buatTabMedsos() {
        JPanel luar = new JPanel(new BorderLayout(0, 12));
        luar.setOpaque(false);
        luar.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        daftarMedsos.setOpaque(false);
        daftarMedsos.setLayout(new BoxLayout(daftarMedsos, BoxLayout.Y_AXIS));

        JPanel judulPanel = new JPanel();
        judulPanel.setOpaque(false);
        judulPanel.setLayout(new BoxLayout(judulPanel, BoxLayout.Y_AXIS));
        JLabel judul = Ui.judul("Tautan Media Sosial", 15f);
        judulPanel.add(judul);
        JLabel ket = Ui.teks("Hubungkan akun resmi organisasi Anda (FR-07).");
        ket.setFont(Ui.font(12f));
        ket.setForeground(Ui.ABU_TEKS);
        judulPanel.add(ket);
        labelHakMedsos.setFont(Ui.font(11.5f));
        labelHakMedsos.setForeground(Ui.ABU_TEKS);
        judulPanel.add(labelHakMedsos);
        labelHakMedsos.setFont(Ui.font(11.5f));
        labelHakMedsos.setForeground(Ui.ABU_TEKS);
        judulPanel.add(labelHakMedsos);

        luar.add(judulPanel, BorderLayout.NORTH);
        luar.add(Ui.gulungBebas(daftarMedsos), BorderLayout.CENTER);

        // form tambah
        JPanel form = Ui.kartu();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.add(Ui.labelKecil("Platform"));
        form.add(Box.createVerticalStrut(4));
        form.add(comboPlatform);
        form.add(Box.createVerticalStrut(6));
        form.add(Ui.labelKecil("Username"));
        form.add(Box.createVerticalStrut(4));
        form.add(kolomUsername);
        form.add(Box.createVerticalStrut(6));
        form.add(Ui.labelKecil("URL"));
        form.add(Box.createVerticalStrut(4));
        form.add(kolomUrl);
        form.add(Box.createVerticalStrut(8));

        JButton tambah = tombolTambahMedsos;
        tambah.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                jalankan("menambah media sosial", new Tugas() {
                    @Override public void jalankan() throws Exception {
                        DashboardController.simpanMedsos(app.sesi(),
                                (String) comboPlatform.getSelectedItem(),
                                kolomUsername.getText(), kolomUrl.getText());
                        kolomUsername.setText("");
                        kolomUrl.setText("");
                        muatMedsos();
                    }
                });
            }
        });
        form.add(tambah);

        JPanel panelKanan = new JPanel(new BorderLayout(12, 0));
        panelKanan.setOpaque(false);
        panelKanan.add(daftarMedsos, BorderLayout.CENTER);
        JPanel samping = new JPanel(new BorderLayout());
        samping.setOpaque(false);
        samping.setPreferredSize(new Dimension(320, 10));
        samping.add(form, BorderLayout.NORTH);
        panelKanan.add(samping, BorderLayout.EAST);
        luar.add(panelKanan, BorderLayout.CENTER);
        return luar;
    }

    // ---------- muat data ----------

    @Override
    public void refresh(Object arg) throws java.sql.SQLException {
        muatProfil();
        muatMedsos();
    }

    private void muatProfil() {
        if (!app.sesi().bolehPengurus()) {
            kolomNama.setText("Halaman ini hanya untuk Pengurus UKM.");
            return;
        }
        TugasLatar.jalankan(null, "memuat profil UKM",
                new java.util.concurrent.Callable<DashboardController.ProfilInfo>() {
                    @Override public DashboardController.ProfilInfo call() throws Exception {
                        return DashboardController.bukaProfil(app.sesi());
                    }
                },
                new TugasLatar.Hasil<DashboardController.ProfilInfo>() {
                    @Override public void sukses(DashboardController.ProfilInfo info) {
                        comboUkm.removeAllItems();
                        for (PengurusUKM p : app.sesi().pengurus()) {
                            comboUkm.addItem(new UkPilihan(p.ukmId, p.namaUKM));
                        }
                        for (int i = 0; i < comboUkm.getItemCount(); i++) {
                            UkPilihan u = (UkPilihan) comboUkm.getItemAt(i);
                            if (u.ukmId == app.sesi().ukmAktif()) comboUkm.setSelectedIndex(i);
                        }
                        UKM ukm = info.ukm;
                        kolomNama.setText(ukm == null ? "-" : ukm.namaUKM);
                        comboBidang.removeAllItems();
                        if (ukm != null) comboBidang.addItem(ukm.bidangKegiatan);
                        for (String b : info.bidangList) {
                            if (ukm == null || !b.equals(ukm.bidangKegiatan)) comboBidang.addItem(b);
                        }
                        kolomDeskripsi.setText(ukm == null || ukm.deskripsi == null ? "" : ukm.deskripsi);
                        kolomKontak.setText(ukm == null || ukm.kontakPengurus == null ? "" : ukm.kontakPengurus);
                        comboStatus.setSelectedItem(ukm == null ? "Buka" : ukm.statusRekrutmen());
                        boolean bolehUbahProfil = app.sesi().bolehUbahProfil();
                        boolean bolehMedsos = app.sesi().bolehUbahMedsos();
                        tombolSimpanProfil.setEnabled(bolehUbahProfil);
                        tombolTambahMedsos.setEnabled(bolehMedsos);
                        labelHak.setText(bolehUbahProfil ? " "
                                : "Profil organisasi hanya dapat diubah oleh "
                                  + "Ketua UKM (admin utama).");
                        labelHakMedsos.setText(bolehMedsos ? " "
                                : "Media sosial hanya dapat dikelola oleh Ketua dan "
                                  + "Pengurus UKM.");
                    }
                    @Override public void galat(Exception e) {
                        tangani("memuat profil UKM", e);
                    }
                });
    }

    private void muatMedsos() {
        if (!app.sesi().bolehPengurus()) return;
        TugasLatar.jalankan(null, "memuat media sosial",
                new java.util.concurrent.Callable<java.util.List<MediaSosial>>() {
                    @Override public java.util.List<MediaSosial> call() throws Exception {
                        return DashboardController.daftarMedsos(app.sesi());
                    }
                },
                new TugasLatar.Hasil<java.util.List<MediaSosial>>() {
                    @Override public void sukses(java.util.List<MediaSosial> daftar) {
                        daftarMedsos.removeAll();
                        idMedsos.clear();
                        if (daftar.isEmpty()) {
                            daftarMedsos.add(Ui.keadaanKosong("Belum ada tautan media sosial",
                                    "Belum ada tautan media sosial.", null, null));
                        } else {
                            for (MediaSosial m : daftar) {
                                idMedsos.add(Integer.valueOf(m.mediaSosialId));
                                daftarMedsos.add(kartuMedsos(m));
                                daftarMedsos.add(Box.createVerticalStrut(8));
                            }
                        }
                        daftarMedsos.revalidate();
                        daftarMedsos.repaint();
                    }
                    @Override public void galat(Exception e) {
                        tangani("memuat media sosial", e);
                    }
                });
    }

    /** Kartu satu tautan media sosial. */
    private JPanel kartuMedsos(final MediaSosial m) {
        JPanel kartu = Ui.kartu();
        kartu.setLayout(new BoxLayout(kartu, BoxLayout.X_AXIS));
        kartu.setAlignmentX(Component.LEFT_ALIGNMENT);
        kartu.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        JPanel isi = new JPanel();
        isi.setOpaque(false);
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));
        JLabel platform = Ui.teks(m.platform);
        platform.setFont(Ui.font(12.5f, Font.BOLD));
        isi.add(platform);
        JLabel username = Ui.teks(m.username == null ? "-" : m.username);
        username.setFont(Ui.font(11.5f));
        username.setForeground(Ui.ABU_TEKS);
        isi.add(username);
        final String urlAsli = m.url == null ? "" : m.url.trim();
        if (urlAsli.isEmpty()) {
            JLabel url = Ui.teks("-");
            url.setFont(Ui.font(11f));
            url.setForeground(Ui.ABU_LEMBUT);
            isi.add(url);
        } else {
            JLabel url = new JLabel("<html><u>" + escapeHtml(urlAsli) + "</u></html>");
            url.setFont(Ui.font(11f));
            url.setForeground(Ui.BIRU);
            url.setCursor(java.awt.Cursor.getPredefinedCursor(
                    java.awt.Cursor.HAND_CURSOR));
            url.setToolTipText("Buka " + urlAsli);
            url.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                    bukaLink(urlAsli);
                }
            });
            isi.add(url);
        }

        kartu.add(isi);
        kartu.add(Ui.glueHorizontal());
        JButton hapus = Ui.tombolSekunder("Hapus");
        hapus.setEnabled(app.sesi().bolehUbahMedsos());
        hapus.setFont(Ui.font(11f, Font.BOLD));
        hapus.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                jalankan("menghapus media sosial", new Tugas() {
                    @Override public void jalankan() throws Exception {
                        DashboardController.hapusMedsos(app.sesi(), m.mediaSosialId);
                        muatMedsos();
                    }
                });
            }
        });
        kartu.add(hapus);
        return kartu;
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
