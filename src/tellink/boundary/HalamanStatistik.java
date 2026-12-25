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
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

import tellink.control.DashboardController;
import tellink.model.PengurusUKM;
import tellink.model.Statistik;

/**
 * Boundary: HalamanStatistik (P015) — statistik aktivitas UKM
 * (UC #7; FR-08): metrik dari view v_statistik_ukm + tabel analytics.
 */
public class HalamanStatistik extends Layar {

    private static final long serialVersionUID = 1L;

    private final JComboBox<HalamanKelolaProfil.UkPilihan> comboUkm =
            Ui.<HalamanKelolaProfil.UkPilihan>combo();
    private final JPanel panelAngka = new JPanel(new GridBagLayout());
    private final JLabel labelCatatan = Ui.teks(" ");
    /** Penjaga agar pengisian ulang combo (removeAllItems/addItem) tidak
     *  memicu muat() berulang tanpa henti. */
    private boolean mengisiCombo;

    public HalamanStatistik(Aplikasi app) {
        super(app, "P015", "Statistik Aktivitas UKM");

        comboUkm.setPreferredSize(new Dimension(220, 36));

        JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        atas.setOpaque(false);
        atas.add(Ui.labelKecil("UKM"));
        atas.add(comboUkm);
        comboUkm.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                if (mengisiCombo) return;
                if (comboUkm.getSelectedItem() instanceof HalamanKelolaProfil.UkPilihan) {
                    HalamanKelolaProfil.UkPilihan p =
                            (HalamanKelolaProfil.UkPilihan) comboUkm.getSelectedItem();
                    if (app.sesi().ukmAktif() == p.ukmId) return;
                    app.sesi().setUkmAktif(p.ukmId);
                    muat();
                }
            }
        });

        panelAngka.setOpaque(false);

        JPanel isi = new JPanel(new BorderLayout(0, 12));
        isi.setBackground(Ui.ABU_LATAR);
        isi.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        isi.add(atas, BorderLayout.NORTH);
        // panelAngka di NORTH agar tinggi grid mengikuti isinya (GridBagLayout
        // tidak memusatkan grid di tengah viewport → celah combo→grid ≤16px).
        JPanel wadahAngka = new JPanel(new BorderLayout());
        wadahAngka.setOpaque(false);
        wadahAngka.add(panelAngka, BorderLayout.NORTH);
        JScrollPane daftarAngka = Ui.gulungBebas(wadahAngka);
        daftarAngka.getViewport().setBackground(Ui.ABU_LATAR);
        isi.add(daftarAngka, BorderLayout.CENTER);


        JScrollPane gulir = new JScrollPane(isi);
        gulir.setBorder(BorderFactory.createEmptyBorder());
        gulir.getViewport().setBackground(Ui.ABU_LATAR);
        gulir.setHorizontalScrollBarPolicy(
                javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        add(gulir, BorderLayout.CENTER);
    }

    @Override
    public void refresh(Object arg) throws java.sql.SQLException {
        muat();
    }

    private void muat() {
        if (!app.sesi().bolehPengurus()) {
            panelAngka.removeAll();
            panelAngka.add(Ui.keadaanKosong("Akses terbatas",
                    "Halaman ini hanya untuk Pengurus UKM.", null, null), gridAtas(0, false));
            panelAngka.revalidate();
            panelAngka.repaint();
            return;
        }
        panelAngka.removeAll();
        panelAngka.add(Ui.keadaanMemuat("Memuat statistik..."), gridAtas(0, false));
        panelAngka.revalidate();
        panelAngka.repaint();
        TugasLatar.jalankan(null, "memuat statistik",
                new java.util.concurrent.Callable<Statistik>() {
                    @Override public Statistik call() throws Exception {
                        return DashboardController.statistikUKM(app.sesi());
                    }
                },
                new TugasLatar.Hasil<Statistik>() {
                    @Override public void sukses(Statistik s) {
                        PengurusUKM aktif = DashboardController.ukmAktif(app.sesi());
                        mengisiCombo = true;
                        try {
                            comboUkm.removeAllItems();
                            for (PengurusUKM p : app.sesi().pengurus()) {
                                comboUkm.addItem(new HalamanKelolaProfil.UkPilihan(p.ukmId, p.namaUKM));
                            }
                            for (int i = 0; i < comboUkm.getItemCount(); i++) {
                                if (comboUkm.getItemAt(i).ukmId == app.sesi().ukmAktif()) {
                                    comboUkm.setSelectedIndex(i);
                                    break;
                                }
                            }
                        } finally {
                            mengisiCombo = false;
                        }

                        final StringBuilder catatan = new StringBuilder("Catatan: ");
                        if (s.snapshotAnggota != null) {
                            catatan.append("snapshot publik mencatat ").append(s.snapshotAnggota)
                                    .append(" anggota dan ").append(s.snapshotEvent)
                                    .append(" event; realisasi internal dihitung dari tabel pendaftaran.");
                        } else {
                            catatan.append("UKM ini belum punya snapshot analytics; metrik dihitung "
                                    + "dari data pendaftaran internal.");
                        }
                        panelAngka.removeAll();
                        if (!s.adaData()) {
                            JPanel kosong = Ui.kartu();
                            kosong.setLayout(new BoxLayout(kosong, BoxLayout.Y_AXIS));
                            JLabel j = Ui.judul("Data Statistik Belum Tersedia", 15f);
                            j.setAlignmentX(Component.CENTER_ALIGNMENT);
                            kosong.add(j);
                            kosong.add(Box.createVerticalStrut(6));
                            JLabel k = Ui.teksBungkus(
                                    "Belum ada data aktivitas untuk UKM " + (aktif == null ? "" : aktif.namaUKM) + ". "
                                    + "Metrik akan tampil setelah ada pendaftaran atau event.",
                                    380);
                            k.setForeground(Ui.ABU_TEKS);
                            k.setAlignmentX(Component.CENTER_ALIGNMENT);
                            kosong.add(k);
                            kosong.add(Box.createVerticalStrut(14));
                            JPanel baris = new JPanel(new java.awt.GridLayout(1, 3, 12, 12));
                            baris.setOpaque(false);
                            baris.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
                            baris.add(Ui.kartuAngka("--", "Total Anggota"));
                            baris.add(Ui.kartuAngka("--", "Total Event"));
                            baris.add(Ui.kartuAngka("--", "Partisipasi"));
                            kosong.add(baris);
                            panelAngka.add(kosong, gridAtas(0, false));
                        } else {
                            panelAngka.add(barisAngka(
                                    "Anggota UKM", s.jumlahAnggota,
                                    "Event terjadwal", s.jumlahEvent,
                                    "Total pendaftar", s.totalPendaftar), gridAtas(0, true));
                            panelAngka.add(barisAngka(
                                    "Menunggu verifikasi", s.menunggu,
                                    "Diterima", s.diterima,
                                    "Ditolak", s.ditolak), gridAtas(1, true));
                            panelAngka.add(kartuEngagement(s, catatan.toString()), gridAtas(2, false));
                        }
                        panelAngka.revalidate();
                        panelAngka.repaint();
                    }
                    @Override public void galat(Exception e) {
                        tangani("memuat statistik", e);
                    }
                });
    }

    /** Konstrain GridBag untuk satu baris konten statistik. */
    private static GridBagConstraints gridAtas(int y, boolean jarakBawah) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = y;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.WEST;
        g.insets = new Insets(0, 0, jarakBawah ? 12 : 0, 0);
        return g;
    }

    /** Baris tiga kartu angka. */
    private JPanel barisAngka(String l1, int v1, String l2, int v2, String l3, int v3) {
        JPanel baris = new JPanel(new java.awt.GridLayout(1, 3, 12, 12));
        baris.setOpaque(false);
        baris.setAlignmentX(Component.LEFT_ALIGNMENT);
        baris.setMaximumSize(new Dimension(Integer.MAX_VALUE, 96));
        baris.add(Ui.kartuAngka(v1, l1));
        baris.add(Ui.kartuAngka(v2, l2));
        baris.add(Ui.kartuAngka(v3, l3));
        return baris;
    }

    /** Kartu engagement (snapshot analytics). */
    private JPanel kartuEngagement(Statistik s, String catatan) {
        JPanel kartu = Ui.kartu();
        kartu.setLayout(new BorderLayout(12, 0));

        JPanel kiri = new JPanel();
        kiri.setOpaque(false);
        kiri.setLayout(new BoxLayout(kiri, BoxLayout.Y_AXIS));
        JLabel j = Ui.teks("Engagement (snapshot analytics)");
        j.setFont(Ui.font(12.5f, Font.BOLD));
        j.setAlignmentX(Component.LEFT_ALIGNMENT);
        kiri.add(j);
        JLabel v = Ui.judul(
                s.engagement == null ? "-" : String.valueOf(s.engagement) + " %", 24f);
        v.setForeground(Ui.MERAH_TELKOM);
        v.setAlignmentX(Component.LEFT_ALIGNMENT);
        kiri.add(v);

        if (s.engagement != null) {
            final double persen = Math.max(0, Math.min(100, s.engagement.doubleValue()));
            JPanel bar = new JPanel() {
                private static final long serialVersionUID = 1L;

                @Override protected void paintComponent(java.awt.Graphics g) {
                    java.awt.Graphics2D g2 =
                            (java.awt.Graphics2D) g.create();
                    g2.setRenderingHint(
                            java.awt.RenderingHints.KEY_ANTIALIASING,
                            java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                    int w = getWidth();
                    int h = getHeight();
                    g2.setColor(Ui.ABU_SOFT);
                    g2.fillRoundRect(0, 0, w, h, h, h);
                    int isi = (int) Math.round(w * persen / 100.0);
                    if (isi > 0) {
                        g2.setColor(Ui.MERAH_TELKOM);
                        g2.fillRoundRect(0, 0, isi, h, h, h);
                    }
                    g2.dispose();
                }
            };
            bar.setOpaque(false);
            bar.setAlignmentX(Component.LEFT_ALIGNMENT);
            bar.setPreferredSize(new Dimension(220, 10));
            bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 10));
            kiri.add(Box.createVerticalStrut(10));
            kiri.add(bar);
            kiri.add(Box.createVerticalStrut(6));
            JLabel ket = Ui.teks("Realisasi kehadiran dari snapshot analytics UKM.");
            ket.setFont(Ui.font(11f));
            ket.setForeground(Ui.ABU_LEMBUT);
            ket.setAlignmentX(Component.LEFT_ALIGNMENT);
            kiri.add(ket);
        }

        kartu.add(kiri, BorderLayout.CENTER);
        // catatan menempel pada kartu engagement, terbungkus penuh
        JLabel lblCatatanKartu = Ui.teksBungkus(catatan, 420);
        lblCatatanKartu.setFont(Ui.font(11f));
        lblCatatanKartu.setForeground(Ui.ABU_TEKS);
        lblCatatanKartu.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblCatatanKartu.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        kiri.add(lblCatatanKartu);
        if (s.engagement != null) {
            JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
            kanan.setOpaque(false);
            kanan.add(Ui.chip("Snapshot publik", Ui.HIJAU));
            kartu.add(kanan, BorderLayout.EAST);
        }

        return kartu;
    }
}
