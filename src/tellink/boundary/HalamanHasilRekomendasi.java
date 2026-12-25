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
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

import tellink.control.SurveyController;
import tellink.entity.DataMinat;
import tellink.model.Minat;
import tellink.model.Rekomendasi;

/**
 * Boundary: HalamanHasilRekomendasi (P014) — hasil rekomendasi UKM
 * sesuai minat (UC #5; FR-06, rule-based).
 */
public class HalamanHasilRekomendasi extends Layar {

    private static final long serialVersionUID = 1L;

    private final JLabel labelMinat = Ui.teks(" ");
    private final JPanel daftarPanel = new JPanel();

    public HalamanHasilRekomendasi(Aplikasi app) {
        super(app, "P014", "Hasil Rekomendasi UKM");

        daftarPanel.setOpaque(false);
        daftarPanel.setLayout(new BoxLayout(daftarPanel, BoxLayout.Y_AXIS));

        JPanel isi = new JPanel(new BorderLayout(0, 12));
        isi.setBackground(Ui.ABU_LATAR);
        isi.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        isi.add(labelMinat, BorderLayout.NORTH);
        JScrollPane daftarRekomendasi = Ui.gulungBebas(daftarPanel);
        daftarRekomendasi.getViewport().setBackground(Ui.ABU_LATAR);
        isi.add(daftarRekomendasi, BorderLayout.CENTER);

        JButton ulang = Ui.tombolSekunder("Isi Ulang Survey");
        ulang.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                app.tampilkan("P013");
            }
        });
        JPanel bawah = Ui.barisAlatRataKanan(ulang);
        bawah.setOpaque(false);
        isi.add(bawah, BorderLayout.SOUTH);

        JScrollPane gulir = new JScrollPane(isi);
        gulir.setBorder(BorderFactory.createEmptyBorder());
        gulir.getViewport().setBackground(Ui.ABU_LATAR);
        gulir.setHorizontalScrollBarPolicy(
                javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        add(gulir, BorderLayout.CENTER);
    }

    @Override
    public void refresh(Object arg) throws java.sql.SQLException {
        daftarPanel.removeAll();
        daftarPanel.add(Ui.keadaanMemuat("Memuat hasil rekomendasi…"));
        daftarPanel.revalidate();
        daftarPanel.repaint();
        TugasLatar.jalankan(null, "memuat hasil rekomendasi",
                new java.util.concurrent.Callable<DataMinat.HasilRekomendasi>() {
                    @Override public DataMinat.HasilRekomendasi call() throws Exception {
                        return SurveyController.hasilRekomendasi(app.sesi());
                    }
                },
                new TugasLatar.Hasil<DataMinat.HasilRekomendasi>() {
                    @Override public void sukses(DataMinat.HasilRekomendasi hasil) {
                        StringBuilder minatTeks = new StringBuilder("Minat Anda: ");
                        if (hasil.minat.isEmpty()) {
                            minatTeks.append("-");
                        } else {
                            for (Minat m : hasil.minat) {
                                if (minatTeks.length() > "Minat Anda: ".length()) minatTeks.append(", ");
                                minatTeks.append(m.namaMinat);
                            }
                        }
                        labelMinat.setText("<html><b>" + minatTeks + "</b></html>");

                        daftarPanel.removeAll();
                        if (hasil.cocok.isEmpty()) {
                            daftarPanel.add(Ui.keadaanKosong("Belum ada UKM yang cocok",
                                    "Coba pilih minat lain, atau isi ulang survey untuk memperbarui.",
                                    "Isi Ulang Survey", new java.awt.event.ActionListener() {
                                        @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                                            app.tampilkan("P013");
                                        }
                                    }));
                        } else {
                            for (Rekomendasi r : hasil.cocok) {
                                daftarPanel.add(kartuRekomendasi(r));
                                daftarPanel.add(Box.createVerticalStrut(10));
                            }
                        }
                        rataKiri(daftarPanel);
                        daftarPanel.revalidate();
                        daftarPanel.repaint();
                    }
                    @Override public void galat(Exception e) {
                        tangani("memuat hasil rekomendasi", e);
                    }
                });
    }

    /** Samakan alignment isi kartu agar tidak bergeser di BoxLayout. */
    private static void rataKiri(java.awt.Container induk) {
        for (Component c : induk.getComponents()) {
            if (c instanceof javax.swing.JComponent) {
                ((javax.swing.JComponent) c)
                        .setAlignmentX(Component.LEFT_ALIGNMENT);
            }
            if (c instanceof java.awt.Container) {
                rataKiri((java.awt.Container) c);
            }
        }
    }

    /** Kunci tinggi kartu pada ukuran alaminya. */
    private static void kunciTinggiKartu(java.awt.Container induk) {
        for (Component c : induk.getComponents()) {
            if (c instanceof Ui.KartuPanel) {
                Dimension p = c.getPreferredSize();
                ((javax.swing.JComponent) c).setMaximumSize(
                        new Dimension(Integer.MAX_VALUE, p.height));
            }
        }
    }

    /** Kartu satu UKM rekomendasi. */
    private JPanel kartuRekomendasi(final Rekomendasi r) {
        JPanel kartu = Ui.kartu();
        kartu.setLayout(new BoxLayout(kartu, BoxLayout.X_AXIS));
        kartu.setAlignmentX(Component.LEFT_ALIGNMENT);
        kartu.setCursor(java.awt.Cursor.getPredefinedCursor(
                java.awt.Cursor.HAND_CURSOR));
        kartu.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JLabel mono = new JLabel(tellink.util.Format.monogram(r.ukm.namaUKM),
                javax.swing.SwingConstants.CENTER);
        mono.setFont(Ui.font(18f, Font.BOLD));
        mono.setForeground(java.awt.Color.WHITE);
        mono.setOpaque(true);
        mono.setBackground(Ui.MERAH_TELKOM);
        mono.setPreferredSize(new Dimension(56, 56));
        mono.setMaximumSize(new Dimension(56, 56));
        mono.setAlignmentY(Component.TOP_ALIGNMENT);

        JPanel isi = new JPanel();
        isi.setOpaque(false);
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));
        isi.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 0));
        isi.setAlignmentY(Component.TOP_ALIGNMENT);

        JLabel nama = Ui.judul(r.ukm.namaUKM, 15f);
        nama.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 4));
        isi.add(nama);
        isi.add(Box.createVerticalStrut(4));

        JPanel barisChip = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        barisChip.setOpaque(false);
        barisChip.add(Ui.chip(r.ukm.bidangKegiatan,
                new java.awt.Color(0x55, 0x5F, 0x6B)));
        if (r.alasan != null && !r.alasan.isEmpty()) {
            JLabel lblAlasan = Ui.teksBungkus("Cocok dengan: " + r.alasan, 480);
            lblAlasan.setFont(Ui.font(12f, Font.BOLD));
            lblAlasan.setForeground(Ui.HIJAU);
            lblAlasan.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 4));
            isi.add(lblAlasan);
            isi.add(Box.createVerticalStrut(4));
        }
        isi.add(barisChip);

        isi.add(Box.createVerticalStrut(6));
        JLabel deskripsi = Ui.teksBungkus(
                r.ukm.deskripsi == null ? "" : r.ukm.deskripsi, 480);
        deskripsi.setFont(Ui.font(12f));
        deskripsi.setForeground(Ui.ABU_TEKS);
        deskripsi.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 4));
        isi.add(deskripsi);

        final JButton lihatDetail = Ui.tombolSekunder("Lihat Detail");
        lihatDetail.setAlignmentX(Component.LEFT_ALIGNMENT);
        lihatDetail.setCursor(java.awt.Cursor.getPredefinedCursor(
                java.awt.Cursor.HAND_CURSOR));
        lihatDetail.setToolTipText("Buka detail UKM " + r.ukm.namaUKM);
        lihatDetail.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                bukaDetailUKM(r.ukm.ukmId);
            }
        });
        // Mouse event pada tombol jangan diteruskan ke listener kartu agar
        // satu klik tidak menghasilkan dua navigasi.
        lihatDetail.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                e.consume();
            }
        });
        isi.add(Box.createVerticalStrut(8));
        isi.add(lihatDetail);

        kartu.add(mono);
        kartu.add(isi);
        kartu.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                if (javax.swing.SwingUtilities.isDescendingFrom(
                        (java.awt.Component) e.getSource(), lihatDetail)) return;
                bukaDetailUKM(r.ukm.ukmId);
            }
        });
        return kartu;
    }

    /** Navigasi P003 hanya dilakukan untuk UKM yang memiliki id valid. */
    private void bukaDetailUKM(int ukmId) {
        if (ukmId <= 0) return;
        app.tampilkan("P003", Integer.valueOf(ukmId));
    }
}
