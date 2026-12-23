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
        comboUkm.setPreferredSize(new Dimension(220, 36));
        comboBidang.setPreferredSize(new Dimension(240, 36));
        comboStatus.setPreferredSize(new Dimension(160, 36));
        comboStatus.addItem("Buka");
        comboStatus.addItem("Tutup");
        kolomDeskripsi.setPreferredSize(new Dimension(420, 110));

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

        JPanel tengah = new JPanel(new BorderLayout(0, 12));
        tengah.setBackground(Ui.ABU_LATAR);
        tengah.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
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

        // Baris formulir: label lebar tetap di kiri, input di kanan —
        // memakai BorderLayout agar kolom selalu lurus.
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(7, 0, 7, 0);
        g.anchor = GridBagConstraints.WEST;
        g.fill = GridBagConstraints.HORIZONTAL;

        g.gridx = 0; g.gridy = 0; g.weightx = 0;
        form.add(Ui.labelKecil("UKM yang dikelola"), g);
        g.gridx = 1; g.gridy = 0; g.weightx = 1;
        form.add(comboUkm, g);

        g.gridx = 0; g.gridy = 1; g.weightx = 0;
        form.add(Ui.labelKecil("Nama UKM"), g);
        g.gridx = 1; g.gridy = 1; g.weightx = 1;
        form.add(kolomNama, g);

        g.gridx = 0; g.gridy = 2; g.weightx = 0;
        form.add(Ui.labelKecil("Bidang Kegiatan"), g);
        g.gridx = 1; g.gridy = 2; g.weightx = 1;
        form.add(comboBidang, g);

        g.gridx = 0; g.gridy = 3; g.weightx = 0;
        g.anchor = GridBagConstraints.NORTHWEST;
        form.add(Ui.labelKecil("Deskripsi"), g);
        g.gridx = 1; g.gridy = 3; g.weightx = 1;
        form.add(kolomDeskripsi, g);
        g.anchor = GridBagConstraints.WEST;

        g.gridx = 0; g.gridy = 4; g.weightx = 0;
        form.add(Ui.labelKecil("Kontak Pengurus"), g);
        g.gridx = 1; g.gridy = 4; g.weightx = 1;
        form.add(kolomKontak, g);

        g.gridx = 0; g.gridy = 5; g.weightx = 0;
        form.add(Ui.labelKecil("Status Rekrutmen"), g);
        g.gridx = 1; g.gridy = 5; g.weightx = 1;
        form.add(comboStatus, g);

        JButton simpan = tombolSimpanProfil;
        g.gridx = 1; g.gridy = 6; g.weightx = 0;
        g.fill = GridBagConstraints.NONE;
        g.insets = new Insets(12, 0, 0, 0);
        simpan.setPreferredSize(new Dimension(190, 42));
        form.add(simpan, g);
        simpan.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                jalankan("menyimpan profil", new Tugas() {
                    @Override public void jalankan() throws Exception {
                        DashboardController.simpanProfil(app.sesi(),
                                (String) comboBidang.getSelectedItem(),
                                kolomDeskripsi.getText(), kolomKontak.getText(),
                                (String) comboStatus.getSelectedItem());
                        // pop-up sukses sesuai mockup P011
                        javax.swing.JOptionPane.showMessageDialog(HalamanKelolaProfil.this,
                                "Profil UKM Berhasil Diperbarui", "Tel-Link",
                                javax.swing.JOptionPane.INFORMATION_MESSAGE);
                        muatProfil();
                    }
                });
            }
        });

        JPanel bungkus = Ui.kartu();
        bungkus.setLayout(new BoxLayout(bungkus, BoxLayout.Y_AXIS));
        JLabel judul = Ui.judul("Kelola Profil Organisasi", 15f);
        bungkus.add(judul);
        bungkus.add(Box.createVerticalStrut(4));
        JLabel ket = Ui.teks("Perbarui bidang kegiatan, deskripsi, kontak, dan status rekrutmen UKM Anda.");
        ket.setFont(Ui.font(12f));
        ket.setForeground(Ui.ABU_TEKS);
        bungkus.add(ket);
        labelHak.setFont(Ui.font(11.5f));
        labelHak.setForeground(Ui.ABU_TEKS);
        bungkus.add(labelHak);
        bungkus.add(Box.createVerticalStrut(16));
        form.setAlignmentX(Component.LEFT_ALIGNMENT);
        bungkus.add(form);

        luar.add(bungkus, BorderLayout.NORTH);
        return luar;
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
        form.add(Box.createVerticalStrut(10));
        form.add(Ui.labelKecil("Username"));
        form.add(Box.createVerticalStrut(4));
        form.add(kolomUsername);
        form.add(Box.createVerticalStrut(10));
        form.add(Ui.labelKecil("URL"));
        form.add(Box.createVerticalStrut(4));
        form.add(kolomUrl);
        form.add(Box.createVerticalStrut(12));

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
        jalankan("memuat profil UKM", new Tugas() {
            @Override public void jalankan() throws Exception {
                if (!app.sesi().bolehPengurus()) {
                    kolomNama.setText("Halaman ini hanya untuk Pengurus UKM.");
                    return;
                }
                DashboardController.ProfilInfo info = DashboardController.bukaProfil(app.sesi());
                // combo UKM dikelola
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
                // FR-04/FR-07: profil = Ketua; media sosial = Ketua+Pengurus.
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
        });
    }

    private void muatMedsos() {
        jalankan("memuat media sosial", new Tugas() {
            @Override public void jalankan() throws Exception {
                if (!app.sesi().bolehPengurus()) return;
                java.util.List<MediaSosial> daftar = DashboardController.daftarMedsos(app.sesi());
                daftarMedsos.removeAll();
                idMedsos.clear();
                if (daftar.isEmpty()) {
                    JPanel kosong = Ui.kartu();
                    kosong.setLayout(new BoxLayout(kosong, BoxLayout.Y_AXIS));
                    JLabel l = Ui.teks("Belum ada tautan media sosial.");
                    l.setForeground(Ui.ABU_TEKS);
                    l.setAlignmentX(Component.CENTER_ALIGNMENT);
                    kosong.add(l);
                    daftarMedsos.add(kosong);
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
        JLabel url = Ui.teks(m.url == null ? "-" : m.url);
        url.setFont(Ui.font(11f));
        url.setForeground(Ui.ABU_LEMBUT);
        isi.add(url);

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
}
