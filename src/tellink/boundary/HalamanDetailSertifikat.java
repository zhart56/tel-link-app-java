package tellink.boundary;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

import tellink.control.SertifikatController;
import tellink.model.SertifikatDetail;
import tellink.util.Format;

/**
 * Boundary: HalamanDetailSertifikat (P010) — detail satu sertifikat
 * (UC #9; FR-10), disajikan seperti sertifikat cetak.
 */
public class HalamanDetailSertifikat extends Layar {

    private static final long serialVersionUID = 1L;

    private final JPanel isi = new JPanel();

    public HalamanDetailSertifikat(Aplikasi app) {
        super(app, "P010", "Detail Sertifikat");

        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));
        isi.setOpaque(false);
        isi.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        add(Ui.gulungBebas(isi), BorderLayout.CENTER);
    }

    @Override
    public void refresh(Object arg) throws java.sql.SQLException {
        final int sertifikatId = arg instanceof Integer ? ((Integer) arg).intValue() : 0;
        isi.removeAll();
        isi.add(Ui.keadaanMemuat("Memuat detail sertifikat…"));
        isi.revalidate();
        isi.repaint();
        TugasLatar.jalankan(null, "memuat detail sertifikat",
                new java.util.concurrent.Callable<SertifikatDetail>() {
                    @Override public SertifikatDetail call() throws Exception {
                        return SertifikatController.getDetailSertifikat(app.sesi(), sertifikatId);
                    }
                },
                new TugasLatar.Hasil<SertifikatDetail>() {
                    @Override public void sukses(SertifikatDetail s) {
                        isi.removeAll();
                        if (s == null) {
                            JPanel kosong = Ui.kartu();
                            kosong.setLayout(new BoxLayout(kosong, BoxLayout.Y_AXIS));
                            JLabel j = Ui.judul("Sertifikat tidak ditemukan", 16f);
                            j.setAlignmentX(Component.CENTER_ALIGNMENT);
                            kosong.add(j);
                            isi.add(kosong);
                        } else {
                            isi.add(kartuSertifikat(s));
                        }
                        isi.add(Box.createVerticalStrut(14));
                        JPanel aksi = Ui.barisAlatRataKanan();
                        JButton kembali = Ui.tombolSekunder("Kembali");
                        kembali.addActionListener(new java.awt.event.ActionListener() {
                            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                                app.tampilkan("P009");
                            }
                        });
                        aksi.add(kembali);
                        isi.add(aksi);
                        isi.revalidate();
                        isi.repaint();
                    }
                    @Override public void galat(Exception e) {
                        tangani("memuat detail sertifikat", e);
                    }
                });
    }

    /** Tampilan sertifikat bergaya cetak. */
    private JPanel kartuSertifikat(SertifikatDetail s) {
        JPanel kartu = Ui.kartu();
        kartu.setLayout(new BoxLayout(kartu, BoxLayout.Y_AXIS));
        kartu.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel kop = Ui.teks("SERTIFIKAT");
        kop.setFont(Ui.font(22f, Font.BOLD));
        kop.setForeground(Ui.MERAH_TELKOM);
        kop.setAlignmentX(Component.CENTER_ALIGNMENT);
        kartu.add(kop);

        JLabel sub = Ui.teks("Keaktifan Unit Kegiatan Mahasiswa");
        sub.setFont(Ui.font(11.5f));
        sub.setForeground(Ui.ABU_LEMBUT);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);
        kartu.add(sub);
        kartu.add(Box.createVerticalStrut(18));

        JLabel klein = Ui.teks("Diberikan kepada");
        klein.setFont(Ui.font(11.5f));
        klein.setForeground(Ui.ABU_TEKS);
        klein.setAlignmentX(Component.CENTER_ALIGNMENT);
        kartu.add(klein);

        JLabel menerima = Ui.teks(s.namaPenerima == null ? "-" : s.namaPenerima);
        menerima.setFont(Ui.font(19f, Font.BOLD));
        menerima.setAlignmentX(Component.CENTER_ALIGNMENT);
        kartu.add(menerima);

        JLabel namaSert = Ui.teks(s.namaSertifikat);
        namaSert.setFont(Ui.font(13f, Font.BOLD));
        namaSert.setForeground(Ui.MERAH_MUDA);
        namaSert.setAlignmentX(Component.CENTER_ALIGNMENT);
        kartu.add(namaSert);
        kartu.add(Box.createVerticalStrut(18));

        // detail
        JPanel detail = Ui.kartu();
        detail.setOpaque(false);
        detail.setBackground(Ui.ABU_SOFT);
        detail.setLayout(new BoxLayout(detail, BoxLayout.Y_AXIS));
        detail.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        detail.add(baris("Event", s.namaEvent == null ? "-" : s.namaEvent));
        detail.add(baris("Penyelenggara", s.namaUKM == null ? "-" : s.namaUKM));
        detail.add(baris("Tanggal Event",
                s.tanggalEvent == null ? "-" : Format.tanggal(s.tanggalEvent)));
        detail.add(baris("Lokasi", s.lokasi == null ? "-" : s.lokasi));
        detail.add(baris("Tanggal Terbit", Format.tanggal(s.tanggalTerbit)));
        kartu.add(detail);

        kartu.add(Box.createVerticalStrut(14));
        JLabel ttd = Ui.teks("Tel-Link · Telkom University");
        ttd.setFont(Ui.font(11.5f, Font.BOLD));
        ttd.setForeground(Ui.MERAH_MUDA);
        ttd.setAlignmentX(Component.CENTER_ALIGNMENT);
        kartu.add(ttd);
        return kartu;
    }

    /** Baris label:nilai. */
    private JPanel baris(String judul, String nilai) {
        JPanel p = new JPanel(new BorderLayout(12, 0));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(3, 0, 3, 0));
        JLabel l = Ui.teks(judul);
        l.setFont(Ui.font(11.5f, Font.BOLD));
        l.setForeground(Ui.ABU_TEKS);
        p.add(l, BorderLayout.WEST);
        JLabel v = Ui.teks(nilai);
        v.setFont(Ui.font(12.5f));
        p.add(v, BorderLayout.CENTER);
        return p;
    }
}
