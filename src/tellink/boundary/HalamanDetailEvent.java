package tellink.boundary;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

import tellink.control.EventController;
import tellink.model.EventDetail;
import tellink.util.Format;

/**
 * Boundary: HalamanDetailEvent (P007) — detail satu event (UC #4; FR-05).
 */
public class HalamanDetailEvent extends Layar {

    private static final long serialVersionUID = 1L;

    private final JPanel isi = new JPanel();

    public HalamanDetailEvent(Aplikasi app) {
        super(app, "P007", "Detail Event");

        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));
        isi.setOpaque(false);
        isi.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        add(Ui.gulungBebas(isi), BorderLayout.CENTER);
    }

    @Override
    public void refresh(Object arg) throws java.sql.SQLException {
        final int eventId = arg instanceof Integer ? ((Integer) arg).intValue() : 0;
        isi.removeAll();
        isi.add(Ui.keadaanMemuat("Memuat detail event..."));
        isi.revalidate();
        isi.repaint();
        TugasLatar.jalankan(null, "memuat detail event",
                new java.util.concurrent.Callable<EventDetail>() {
                    @Override public EventDetail call() throws Exception {
                        return EventController.getDetailEvent(eventId);
                    }
                },
                new TugasLatar.Hasil<EventDetail>() {
                    @Override public void sukses(EventDetail ev) {
                        isi.removeAll();
                        if (ev == null) {
                            JPanel kosong = Ui.kartu();
                            kosong.setLayout(new BoxLayout(kosong, BoxLayout.Y_AXIS));
                            JLabel j = Ui.judul("Halaman tidak ditemukan", 16f);
                            j.setAlignmentX(Component.CENTER_ALIGNMENT);
                            kosong.add(j);
                            isi.add(kosong);
                        } else {
                            isi.add(kartuEvent(ev));
                        }
                        isi.add(Box.createVerticalStrut(14));
                        JPanel aksi = Ui.barisAlatRataKanan();
                        JButton kembali = Ui.tombolSekunder("Kembali ke Daftar Event");
                        kembali.addActionListener(new java.awt.event.ActionListener() {
                            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                                app.tampilkan("P006");
                            }
                        });
                        aksi.add(kembali);
                        isi.add(aksi);
                        isi.revalidate();
                        isi.repaint();
                    }
                    @Override public void galat(Exception e) {
                        tangani("memuat detail event", e);
                    }
                });
    }

    /** Kartu utama berisi detail event. */
    private JPanel kartuEvent(EventDetail ev) {
        JPanel kartu = Ui.kartu();
        kartu.setLayout(new BoxLayout(kartu, BoxLayout.Y_AXIS));
        kartu.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel nama = Ui.judul(ev.namaEvent, 20f);
        nama.setMaximumSize(new Dimension(Integer.MAX_VALUE,
                nama.getPreferredSize().height));
        nama.setAlignmentX(Component.LEFT_ALIGNMENT);
        kartu.add(nama);
        kartu.add(Box.createVerticalStrut(4));

        JLabel sponsoring = Ui.teks(ev.namaUKM + "  ·  " + ev.bidangKegiatan);
        sponsoring.setFont(Ui.font(12.5f, Font.BOLD));
        sponsoring.setForeground(Ui.MERAH_MUDA);
        sponsoring.setMaximumSize(new Dimension(Integer.MAX_VALUE,
                sponsoring.getPreferredSize().height));
        sponsoring.setAlignmentX(Component.LEFT_ALIGNMENT);
        kartu.add(sponsoring);
        kartu.add(Box.createVerticalStrut(16));

        // kotak informasi
        JPanel info = new JPanel(new java.awt.GridLayout(0, 2, 14, 14));
        info.setOpaque(false);
        info.setAlignmentX(Component.LEFT_ALIGNMENT);
        info.setMaximumSize(new Dimension(Integer.MAX_VALUE, 190));
        info.add(kotakInfo("Tanggal & Jam", Format.waktu(ev.tanggal)));
        info.add(kotakInfo("Lokasi", ev.lokasi == null ? "-" : ev.lokasi));
        info.add(kotakInfo("Kapasitas", ev.kapasitas + " peserta"));
        info.add(kotakInfo("Penyelenggara", ev.namaUKM));
        kartu.add(info);
        return kartu;
    }

    /** Kotak informasi kecil dengan judul dan nilai. */
    private JPanel kotakInfo(String judul, String nilai) {
        JPanel p = Ui.kartu();
        p.setOpaque(false);
        p.setBackground(Ui.ABU_SOFT);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        JLabel j = Ui.teks(judul);
        j.setFont(Ui.font(11f, Font.BOLD));
        j.setForeground(Ui.ABU_TEKS);
        p.add(j);
        p.add(Box.createVerticalStrut(4));
        JLabel v = Ui.teks(nilai);
        v.setFont(Ui.font(13f, Font.BOLD));
        p.add(v);
        return p;
    }
}
