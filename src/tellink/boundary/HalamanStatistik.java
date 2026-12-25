package tellink.boundary;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JViewport;

import tellink.control.DashboardController;
import tellink.model.PengurusUKM;
import tellink.model.Statistik;

/**
 * Boundary: HalamanStatistik (P015) — statistik aktivitas UKM
 * (UC #7; FR-08): metrik dari view v_statistik_ukm + tabel analytics.
 *
 * <p>Konten: baris KPI ringkas, dua kolom grafik (donut status pendaftaran
 * dan bar chart aktivitas; sebaris pada lebar ≥840px area konten, bertumpuk
 * di bawahnya), serta kartu engagement bergauge 270°. Semua grafik adalah
 * panel kustom boundary yang hanya menggambar data dari model Statistik.</p>
 */
public class HalamanStatistik extends Layar {

    private static final long serialVersionUID = 1L;

    /** Ambang lebar viewport untuk dua kolom grafik sebaris (≥1240 sebaris). */
    private static final int AMBANG_DUA_KOLOM = 820;

    private final JComboBox<HalamanKelolaProfil.UkPilihan> comboUkm =
            Ui.<HalamanKelolaProfil.UkPilihan>combo();
    private final JPanel panelAngka = new JPanel(new GridBagLayout());
    private final JLabel labelCatatan = Ui.teks(" ");
    private JScrollPane daftarAngka;
    private PanelDuaKolom panelGrafik;
    private boolean duaKolom = true;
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
        daftarAngka = Ui.gulungBebas(wadahAngka);
        daftarAngka.getViewport().setBackground(Ui.ABU_LATAR);
        // Saat ukuran jendela berubah, tentukan ulang sebaris/bertumpuk
        // berdasarkan lebar viewport (sudah bernilai baru pada event ini).
        daftarAngka.getViewport().addComponentListener(
                new java.awt.event.ComponentAdapter() {
                    @Override public void componentResized(java.awt.event.ComponentEvent e) {
                        aturKolomGrafik();
                    }
                });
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
        panelGrafik = null;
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
                            panelAngka.add(Ui.keadaanKosong(
                                    "Data Statistik Belum Tersedia",
                                    "Belum ada data aktivitas untuk UKM "
                                    + (aktif == null ? "" : aktif.namaUKM) + ". "
                                    + "Metrik akan tampil setelah ada pendaftaran atau event.",
                                    null, null), gridAtas(0, false));
                        } else {
                            panelAngka.add(barisAngka(
                                    "Anggota UKM", s.jumlahAnggota,
                                    "Event terjadwal", s.jumlahEvent,
                                    "Total pendaftar", s.totalPendaftar), gridAtas(0, true));
                            int lebar = daftarAngka.getViewport().getWidth();
                            boolean mauDua = lebar <= 0 || lebar >= AMBANG_DUA_KOLOM;
                            panelGrafik = new PanelDuaKolom(
                                    kartuStatus(s), kartuAktivitas(s), mauDua);
                            duaKolom = mauDua;
                            panelAngka.add(panelGrafik, gridAtas(1, true));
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

    /** Sesuaikan sebaris/bertumpuk panel grafik dengan lebar viewport kini. */
    private void aturKolomGrafik() {
        if (panelGrafik == null) return;
        int lebar = daftarAngka == null ? 0 : daftarAngka.getViewport().getWidth();
        if (lebar <= 0) return;
        boolean dua = lebar >= AMBANG_DUA_KOLOM;
        if (dua != duaKolom) {
            duaKolom = dua;
            panelGrafik.aturDuaKolom(dua);
            panelAngka.revalidate();
            panelAngka.repaint();
        }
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

    /** Kartu "Status Pendaftaran": donut + legenda tiga baris. */
    private JPanel kartuStatus(Statistik s) {
        JPanel kartu = Ui.kartu();
        kartu.setLayout(new BorderLayout(0, 12));
        kartu.add(Ui.judul("Status Pendaftaran", 14f), BorderLayout.NORTH);

        JPanel isi = new JPanel(new BorderLayout(14, 0));
        isi.setOpaque(false);
        PanelDonutStatus donut = new PanelDonutStatus(
                s.totalPendaftar,
                new int[] { s.diterima, s.menunggu, s.ditolak },
                new Color[] { Ui.GRAFIK_DITERIMA, Ui.GRAFIK_MENUNGGU, Ui.GRAFIK_DITOLAK },
                "Total Pendaftar");
        isi.add(donut, BorderLayout.WEST);

        JPanel legenda = new JPanel();
        legenda.setOpaque(false);
        legenda.setLayout(new BoxLayout(legenda, BoxLayout.Y_AXIS));
        legenda.add(barisLegenda("Diterima", s.diterima, s.totalPendaftar,
                Ui.GRAFIK_DITERIMA));
        legenda.add(Box.createVerticalStrut(10));
        legenda.add(barisLegenda("Menunggu Verifikasi", s.menunggu,
                s.totalPendaftar, Ui.GRAFIK_MENUNGGU));
        legenda.add(Box.createVerticalStrut(10));
        legenda.add(barisLegenda("Ditolak", s.ditolak, s.totalPendaftar,
                Ui.GRAFIK_DITOLAK));
        JPanel wadahLegenda = new JPanel(new GridBagLayout());
        wadahLegenda.setOpaque(false);
        GridBagConstraints gl = new GridBagConstraints();
        gl.gridx = 0;
        gl.gridy = 0;
        gl.weightx = 1;
        gl.anchor = GridBagConstraints.WEST;
        wadahLegenda.add(legenda, gl);
        isi.add(wadahLegenda, BorderLayout.CENTER);

        kartu.add(isi, BorderLayout.CENTER);
        return kartu;
    }

    /** Satu baris legenda: titik warna + nama status + jumlah dan persen. */
    private JPanel barisLegenda(String nama, int jumlah, int total, Color warna) {
        JPanel baris = new JPanel();
        baris.setOpaque(false);
        baris.setLayout(new BoxLayout(baris, BoxLayout.X_AXIS));
        baris.setAlignmentX(Component.LEFT_ALIGNMENT);
        JComponent titik = titikWarna(warna);
        titik.setAlignmentY(Component.CENTER_ALIGNMENT);
        baris.add(titik);
        baris.add(Box.createHorizontalStrut(8));
        JLabel lbl = new JLabel(nama + " \u00B7 " + jumlah
                + " (" + persen1(jumlah, total) + "%)");
        lbl.setFont(Ui.font(12f));
        lbl.setForeground(Ui.TEKS);
        lbl.setAlignmentY(Component.CENTER_ALIGNMENT);
        baris.add(lbl);
        baris.add(Box.createHorizontalGlue());
        return baris;
    }

    /** Titik bulat kecil penanda warna legenda (selalu berpasangan teks). */
    private static JComponent titikWarna(final Color warna) {
        JComponent c = new JComponent() {
            private static final long serialVersionUID = 1L;

            @Override public Dimension getPreferredSize() {
                return new Dimension(10, 10);
            }
            @Override public Dimension getMinimumSize() {
                return getPreferredSize();
            }
            @Override public Dimension getMaximumSize() {
                return getPreferredSize();
            }
            @Override protected void paintComponent(java.awt.Graphics g) {
                java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
                g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
                        java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(warna);
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        c.setOpaque(false);
        return c;
    }

    /** Kartu "Aktivitas UKM": bar chart horizontal tiga metrik. */
    private JPanel kartuAktivitas(Statistik s) {
        JPanel kartu = Ui.kartu();
        kartu.setLayout(new BorderLayout(0, 12));
        kartu.add(Ui.judul("Aktivitas UKM", 14f), BorderLayout.NORTH);
        java.util.List<PanelBatangAktivitas.Batang> data =
                new java.util.ArrayList<PanelBatangAktivitas.Batang>();
        data.add(new PanelBatangAktivitas.Batang(
                "Anggota", s.jumlahAnggota, Ui.GRAFIK_ANGGOTA));
        data.add(new PanelBatangAktivitas.Batang(
                "Event terjadwal", s.jumlahEvent, Ui.GRAFIK_EVENT));
        data.add(new PanelBatangAktivitas.Batang(
                "Total pendaftar", s.totalPendaftar, Ui.GRAFIK_PENDAFTAR));
        kartu.add(new PanelBatangAktivitas(data), BorderLayout.CENTER);
        return kartu;
    }

    /** Kartu engagement (snapshot analytics) dengan gauge busur 270°. */
    private JPanel kartuEngagement(Statistik s, String catatan) {
        JPanel kartu = Ui.kartu();
        kartu.setLayout(new BorderLayout(0, 10));

        JPanel kepala = new JPanel(new BorderLayout());
        kepala.setOpaque(false);
        kepala.add(Ui.judul("Engagement (snapshot analytics)", 14f),
                BorderLayout.WEST);
        if (s.engagement != null) {
            JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
            kanan.setOpaque(false);
            kanan.add(Ui.chip("Snapshot publik", Ui.HIJAU));
            kepala.add(kanan, BorderLayout.EAST);
        }
        kartu.add(kepala, BorderLayout.NORTH);

        JPanel tengah = new JPanel();
        tengah.setOpaque(false);
        tengah.setLayout(new BoxLayout(tengah, BoxLayout.Y_AXIS));
        PanelGaugeEngagement gauge = new PanelGaugeEngagement(s.engagement,
                s.engagement == null ? "\u2014"
                        : persen1(s.engagement, 100.0) + "%");
        gauge.setAlignmentX(Component.CENTER_ALIGNMENT);
        tengah.add(gauge);
        JLabel ket = Ui.teksBungkus(
                "Realisasi kehadiran dari snapshot analytics UKM.", 260);
        ket.setFont(Ui.font(11f));
        ket.setForeground(Ui.ABU_TEKS);
        ket.setHorizontalAlignment(JLabel.CENTER);
        ket.setAlignmentX(Component.CENTER_ALIGNMENT);
        tengah.add(ket);
        kartu.add(tengah, BorderLayout.CENTER);

        // catatan snapshot tetap satu-satunya teks terbungkus penuh di kartu ini
        JLabel lblCatatanKartu = Ui.teksBungkus(catatan, 420);
        lblCatatanKartu.setFont(Ui.font(11f));
        lblCatatanKartu.setForeground(Ui.ABU_TEKS);
        lblCatatanKartu.setAlignmentX(Component.LEFT_ALIGNMENT);
        kartu.add(lblCatatanKartu, BorderLayout.SOUTH);

        return kartu;
    }

    /** Persen satu desimal dengan pemisah desimal koma (Bahasa Indonesia). */
    private static String persen1(double bagian, double total) {
        if (total <= 0) return "0,0";
        double p = Math.max(0, Math.min(100, 100.0 * bagian / total));
        return String.format(java.util.Locale.ROOT, "%.1f", p).replace('.', ',');
    }

    /**
     * Wadah dua kartu grafik: sebaris (lebar sama, tinggi maksimum) saat
     * duaKolom true, bertumpuk (masing-masing setinggi preferred-nya) bila
     * false. Mode diatur dari lebar viewport, bukan dikunci saat konstruksi.
     */
    private static final class PanelDuaKolom extends JPanel {
        private static final long serialVersionUID = 1L;
        private final Component kiri;
        private final Component kanan;
        private boolean duaKolom;

        PanelDuaKolom(Component kiri, Component kanan, boolean duaKolom) {
            super(null);
            setOpaque(false);
            this.kiri = kiri;
            this.kanan = kanan;
            add(kiri);
            add(kanan);
            this.duaKolom = duaKolom;
        }

        void aturDuaKolom(boolean dua) {
            duaKolom = dua;
            revalidate();
            repaint();
        }

        @Override public Dimension getPreferredSize() {
            Dimension a = kiri.getPreferredSize();
            Dimension b = kanan.getPreferredSize();
            int gap = 12;
            if (duaKolom) {
                return new Dimension(a.width + gap + b.width,
                        Math.max(a.height, b.height));
            }
            return new Dimension(Math.max(a.width, b.width),
                    a.height + gap + b.height);
        }

        @Override public void doLayout() {
            int w = getWidth();
            int gap = 12;
            if (duaKolom) {
                int kiriW = Math.max(0, (w - gap) / 2);
                int h = getHeight();
                kiri.setBounds(0, 0, kiriW, h);
                kanan.setBounds(kiriW + gap, 0, Math.max(0, w - kiriW - gap), h);
            } else {
                int hk = kiri.getPreferredSize().height;
                int hn = kanan.getPreferredSize().height;
                kiri.setBounds(0, 0, w, hk);
                kanan.setBounds(0, hk + gap, w, hn);
            }
        }
    }
}
