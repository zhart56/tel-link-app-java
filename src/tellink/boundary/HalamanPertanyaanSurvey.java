package tellink.boundary;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

import tellink.control.SurveyController;
import tellink.model.Minat;

/**
 * Boundary: HalamanPertanyaanSurvey (P013) — pilihan minat (UC #5; FR-06).
 * Setiap minat disajikan sebagai kartu yang dapat diklik.
 */
public class HalamanPertanyaanSurvey extends Layar {

    private static final long serialVersionUID = 1L;

    private final JPanel panelPilihan = new PanelSelebar();

    /** Panel yang lebarnya selalu mengikuti viewport (anti-scroll horizontal). */
    private static class PanelSelebar extends JPanel
            implements javax.swing.Scrollable {
        private static final long serialVersionUID = 1L;

        @Override public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override public int getScrollableUnitIncrement(
                java.awt.Rectangle r, int orientasi, int arah) {
            return 16;
        }

        @Override public int getScrollableBlockIncrement(
                java.awt.Rectangle r, int orientasi, int arah) {
            return r.height;
        }

        @Override public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }
    private final JButton tombolSimpan = Ui.tombol("Lihat Rekomendasi >");

    public HalamanPertanyaanSurvey(Aplikasi app) {
        super(app, "P013", "Survey Minat — Pilih Minat");

        JPanel judulPanel = new JPanel();
        judulPanel.setOpaque(false);
        judulPanel.setLayout(new BoxLayout(judulPanel, BoxLayout.Y_AXIS));
        JLabel j = Ui.judul("Pilih bidang kegiatan yang kamu minati", 16f);
        judulPanel.add(j);
        JLabel k = Ui.teks("Boleh memilih lebih dari satu. Kriteria minimal satu untuk melihat rekomendasi.");
        k.setFont(Ui.font(12f));
        k.setForeground(Ui.ABU_TEKS);
        judulPanel.add(k);

        panelPilihan.setOpaque(false);
        panelPilihan.setLayout(new BoxLayout(panelPilihan, BoxLayout.Y_AXIS));

        JPanel isi = new JPanel(new BorderLayout(0, 12));
        isi.setBackground(Ui.ABU_LATAR);
        isi.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        isi.add(judulPanel, BorderLayout.NORTH);
        JScrollPane daftarMinat = Ui.gulungBebas(panelPilihan);
        daftarMinat.getViewport().setBackground(Ui.ABU_LATAR);
        isi.add(daftarMinat, BorderLayout.CENTER);

        JButton batal = Ui.tombolSekunder("Batal");
        batal.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                app.tampilkan("P002");
            }
        });
        JPanel bawah = Ui.barisAlatRataKanan(batal, tombolSimpan);
        bawah.setOpaque(false);
        isi.add(bawah, BorderLayout.SOUTH);

        JScrollPane gulir = new JScrollPane(isi);
        gulir.setBorder(BorderFactory.createEmptyBorder());
        gulir.getViewport().setBackground(Ui.ABU_LATAR);
        gulir.setHorizontalScrollBarPolicy(
                javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        add(gulir, BorderLayout.CENTER);

        tombolSimpan.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                kirim();
            }
        });
    }

    @Override
    public void refresh(Object arg) throws java.sql.SQLException {
        jalankan("memuat pilihan minat", new Tugas() {
            @Override public void jalankan() throws Exception {
                SurveyController.HasilIsian hasil = SurveyController.isian(app.sesi());
                panelPilihan.removeAll();
                JPanel grid = new JPanel(new GridLayout(0, 2, 14, 14));
                grid.setOpaque(false);
                grid.setAlignmentX(Component.LEFT_ALIGNMENT);
                for (Minat m : hasil.daftarMinat) {
                    grid.add(kartuMinat(m, hasil.dipilih.contains(Integer.valueOf(m.minatId))));
                }
                // Kunci tinggi alami agar GridLayout tidak meregang setinggi
                // viewport (kartu jadi kurus dan tinggi).
                Dimension alami = grid.getPreferredSize();
                grid.setMaximumSize(new Dimension(Integer.MAX_VALUE, alami.height));
                panelPilihan.add(grid);
                panelPilihan.revalidate();
                panelPilihan.repaint();
            }
        });
    }

    /** Kartu pilihan minat yang dapat diklik. */
    private JPanel kartuMinat(final Minat m, boolean terpilihAwal) {
        final JPanel kartu = Ui.kartu();
        kartu.setLayout(new BoxLayout(kartu, BoxLayout.X_AXIS));
        kartu.setAlignmentX(Component.LEFT_ALIGNMENT);
        kartu.setCursor(java.awt.Cursor.getPredefinedCursor(
                java.awt.Cursor.HAND_CURSOR));
        kartu.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        final JCheckBox centang = new JCheckBox();
        centang.setName(String.valueOf(m.minatId));
        centang.setSelected(terpilihAwal);
        centang.setOpaque(false);
        centang.setFocusPainted(false);
        centang.setPreferredSize(new Dimension(24, 24));
        centang.setAlignmentY(Component.TOP_ALIGNMENT);

        JPanel isi = new JPanel();
        isi.setOpaque(false);
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));
        isi.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));

        JLabel nama = Ui.teks(m.namaMinat);
        nama.setFont(Ui.font(13.5f, Font.BOLD));
        isi.add(nama);
        isi.add(Box.createVerticalStrut(4));
        JLabel deskripsi = Ui.teksBungkus(
                m.deskripsi == null ? "" : m.deskripsi, 300);
        deskripsi.setFont(Ui.font(11.5f));
        deskripsi.setForeground(Ui.ABU_TEKS);
        isi.add(deskripsi);

        kartu.add(centang);
        kartu.add(isi);
        kartu.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                // Klik langsung pada checkbox sudah diproses oleh action
                // listener-nya. Tanpa guard ini kartu akan membalik status
                // checkbox untuk kedua kali.
                if (e.getSource() == centang) return;
                centang.setSelected(!centang.isSelected());
                segarkanGaya(kartu, centang.isSelected());
            }
        });
        centang.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                segarkanGaya(kartu, centang.isSelected());
            }
        });
        segarkanGaya(kartu, centang.isSelected());
        return kartu;
    }

    /** Gaya kartu menyesuaikan status centang. */
    private void segarkanGaya(JPanel kartu, boolean terpilih) {
        kartu.setBackground(terpilih ? Ui.MERAH_LATAR : Ui.PUTIH);
        kartu.repaint();
    }

    private void kirim() {
        jalankan("menyimpan jawaban survey", new Tugas() {
            @Override public void jalankan() throws Exception {
                java.util.List<Integer> pilihan = new java.util.ArrayList<Integer>();
                for (java.awt.Component c : panelPilihan.getComponents()) {
                    kumpulkan(c, pilihan);
                }
                int[] ids = new int[pilihan.size()];
                for (int i = 0; i < ids.length; i++) ids[i] = pilihan.get(i).intValue();
                SurveyController.simpanJawaban(app.sesi(), ids);
                app.setFlash("sukses",
                        "Minat berhasil disimpan. Berikut rekomendasi UKM untuk Anda.");
                app.tampilkan("P014");
            }
        });
    }

    /** Rekursif collects checkbox yang tercentang di dalam panel. */
    private void kumpulkan(java.awt.Component c, java.util.List<Integer> pilihan) {
        if (c instanceof JCheckBox) {
            JCheckBox cb = (JCheckBox) c;
            if (cb.isSelected() && cb.getName() != null) {
                pilihan.add(Integer.valueOf(cb.getName()));
            }
        } else if (c instanceof java.awt.Container) {
            for (java.awt.Component anak : ((java.awt.Container) c).getComponents()) {
                kumpulkan(anak, pilihan);
            }
        }
    }
}
