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

import tellink.control.SertifikatController;
import tellink.model.Sertifikat;
import tellink.util.Format;

/**
 * Boundary: HalamanDaftarSertifikat (P009) — portofolio sertifikat +
 * Badge Keaktifan turunan (UC #9; FR-10, min. 3 kegiatan per semester).
 */
public class HalamanDaftarSertifikat extends Layar {

    private static final long serialVersionUID = 1L;

    private final JPanel panelBadge = new JPanel();
    private final JPanel daftarPanel = new JPanel();
    private final JLabel labelInfo = Ui.teks(" ");
    private final JButton tombolDetail = Ui.tombolSekunder("Lihat Detail");

    public HalamanDaftarSertifikat(Aplikasi app) {
        super(app, "P009", "Portofolio Sertifikat & Badge");

        panelBadge.setOpaque(false);
        panelBadge.setLayout(new BoxLayout(panelBadge, BoxLayout.X_AXIS));

        daftarPanel.setOpaque(false);
        daftarPanel.setLayout(new BoxLayout(daftarPanel, BoxLayout.Y_AXIS));

        JPanel isi = new JPanel(new BorderLayout(0, 12));
        isi.setBackground(Ui.ABU_LATAR);
        isi.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        isi.add(panelBadge, BorderLayout.NORTH);
        JScrollPane daftarSertifikat = Ui.gulungBebas(daftarPanel);
        daftarSertifikat.getViewport().setBackground(Ui.ABU_LATAR);
        isi.add(daftarSertifikat, BorderLayout.CENTER);

        JPanel bawah = Ui.barisAlat(labelInfo, tombolDetail);
        bawah.setOpaque(false);
        isi.add(bawah, BorderLayout.SOUTH);

        JScrollPane gulir = new JScrollPane(isi);
        gulir.setBorder(BorderFactory.createEmptyBorder());
        gulir.getViewport().setBackground(Ui.ABU_LATAR);
        gulir.setHorizontalScrollBarPolicy(
                javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        add(gulir, BorderLayout.CENTER);

        tombolDetail.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                Sertifikat s = terpilih;
                if (s == null) {
                    DialogBertema.pesanPeringatan(HalamanDaftarSertifikat.this,
                            "Pilih salah satu sertifikat terlebih dahulu.");
                    return;
                }
                app.tampilkan("P010", Integer.valueOf(s.sertifikatId));
            }
        });
    }

    /** Sertifikat yang dipilih terakhir. */
    private Sertifikat terpilih;

    @Override
    public void refresh(Object arg) throws java.sql.SQLException {
        panelBadge.removeAll();
        daftarPanel.removeAll();
        daftarPanel.add(Ui.keadaanMemuat("Memuat sertifikat…"));
        panelBadge.revalidate();
        daftarPanel.revalidate();
        panelBadge.repaint();
        daftarPanel.repaint();
        TugasLatar.jalankan(null, "memuat sertifikat",
                new java.util.concurrent.Callable<SertifikatController.HasilSertifikat>() {
                    @Override public SertifikatController.HasilSertifikat call() throws Exception {
                        return SertifikatController.daftarSertifikat(app.sesi());
                    }
                },
                new TugasLatar.Hasil<SertifikatController.HasilSertifikat>() {
                    @Override public void sukses(SertifikatController.HasilSertifikat hasil) {
                        panelBadge.removeAll();
                        JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
                        kiri.setOpaque(false);
                        kiri.add(Ui.labelKecil("Badge Keaktifan"));
                        if (hasil.badge.isEmpty()) {
                            JLabel t = Ui.teks("belum ada (butuh minimal 3 kehadiran "
                                    + "terverifikasi dalam satu semester)");
                            t.setFont(Ui.font(12f));
                            t.setForeground(Ui.ABU_TEKS);
                            kiri.add(t);
                        } else {
                            for (SertifikatController.Badge b : hasil.badge) {
                                kiri.add(Ui.chip("Badge Keaktifan " + b.label
                                        + " — " + b.jumlah + " kegiatan", Ui.HIJAU));
                            }
                        }
                        panelBadge.add(kiri);
                        panelBadge.add(Ui.glueHorizontal());

                        daftarPanel.removeAll();
                        terpilih = null;
                        if (hasil.daftar.isEmpty()) {
                            daftarPanel.add(Ui.keadaanKosong("Belum ada badge",
                                    "Ikuti kegiatan UKM dan dapatkan minimal 3 kegiatan "
                                    + "terverifikasi untuk menerima Badge Keaktifan.",
                                    null, null));
                            labelInfo.setText("0 sertifikat");
                        } else {
                            for (Sertifikat s : hasil.daftar) {
                                daftarPanel.add(kartuSertifikat(s));
                                daftarPanel.add(Box.createVerticalStrut(10));
                            }
                            labelInfo.setText(hasil.daftar.size() + " sertifikat diperoleh");
                        }
                        panelBadge.revalidate();
                        panelBadge.repaint();
                        daftarPanel.revalidate();
                        daftarPanel.repaint();
                    }
                    @Override public void galat(Exception e) {
                        tangani("memuat sertifikat", e);
                    }
                });
    }

    /** Kartu satu sertifikat. */
    private JPanel kartuSertifikat(final Sertifikat s) {
        JPanel kartu = Ui.kartu();
        kartu.setLayout(new BoxLayout(kartu, BoxLayout.X_AXIS));
        kartu.setAlignmentX(Component.LEFT_ALIGNMENT);
        kartu.setCursor(java.awt.Cursor.getPredefinedCursor(
                java.awt.Cursor.HAND_CURSOR));
        kartu.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        // ikon bintang dalam kotak pink (gaya referensi desain)
        JComponent kotakIkon = Ui.kotakIkon(
                Ui.ikonBintang(Ui.MERAH_TELKOM, 26), 46);
        kotakIkon.setAlignmentY(Component.TOP_ALIGNMENT);

        JPanel isi = new JPanel();
        isi.setOpaque(false);
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));
        isi.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 0));
        isi.setAlignmentY(Component.TOP_ALIGNMENT);

        JLabel nama = Ui.teks(s.namaSertifikat);
        nama.setFont(Ui.font(13.5f, Font.BOLD));
        nama.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 4));
        isi.add(nama);
        isi.add(Box.createVerticalStrut(3));
        JLabel meta = Ui.teks((s.namaEvent == null ? "-" : s.namaEvent)
                + "  ·  " + (s.namaUKM == null ? "-" : s.namaUKM));
        meta.setFont(Ui.font(12f));
        meta.setForeground(Ui.ABU_TEKS);
        meta.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 4));
        isi.add(meta);
        isi.add(Box.createVerticalStrut(3));
        JLabel tanggal = Ui.teks("Diterbitkan " + Format.tanggal(s.tanggalTerbit));
        tanggal.setFont(Ui.font(11f));
        tanggal.setForeground(Ui.ABU_LEMBUT);
        tanggal.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 4));
        isi.add(tanggal);

        kartu.add(kotakIkon);
        kartu.add(isi);
        kartu.setToolTipText("Klik untuk melihat detail sertifikat");
        kartu.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                terpilih = s;
                app.tampilkan("P010", Integer.valueOf(s.sertifikatId));
            }
        });
        kartu.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        return kartu;
    }
}
