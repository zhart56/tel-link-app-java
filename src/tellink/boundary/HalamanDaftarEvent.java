package tellink.boundary;

import java.awt.BorderLayout;
import java.awt.Color;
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
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

import tellink.control.EventController;
import tellink.model.EventDetail;
import tellink.model.UKM;
import tellink.util.Format;

/**
 * Boundary: HalamanDaftarEvent (P006) — daftar event seluruh UKM
 * (UC #4; FR-05) + filter penyelenggara. Data ditampilkan sebagai kartu.
 */
public class HalamanDaftarEvent extends Layar {

    private static final long serialVersionUID = 1L;

    private final JComboBox<UkmPilihan> comboUkm = Ui.<UkmPilihan>combo();
    private final JPanel daftarPanel = new JPanel();
    private final JLabel labelInfo = Ui.teks(" ");
    private java.util.List<EventDetail> daftar = new java.util.ArrayList<EventDetail>();
    private boolean sedangMuat = false;

    public HalamanDaftarEvent(Aplikasi app) {
        super(app, "P006", "Daftar Acara dan Event UKM");

        comboUkm.setPreferredSize(new Dimension(180, 32));

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        bar.setOpaque(false);
        bar.add(Ui.labelKecil("Penyelenggara"));
        bar.add(comboUkm);
        comboUkm.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                if (!sedangMuat) muat();
            }
        });

        daftarPanel.setOpaque(false);
        daftarPanel.setLayout(new BoxLayout(daftarPanel, BoxLayout.Y_AXIS));

        JPanel isi = new JPanel(new BorderLayout(0, 10));
        isi.setBackground(Ui.ABU_LATAR);
        isi.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        isi.add(bar, BorderLayout.NORTH);
        JScrollPane daftarEvent = Ui.gulungBebas(daftarPanel);
        daftarEvent.getViewport().setBackground(Ui.ABU_LATAR);
        isi.add(daftarEvent, BorderLayout.CENTER);

        JPanel bawah = Ui.barisAlat(labelInfo);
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
        muat();
    }

    private void muat() {
        UkmPilihan pilihan = (UkmPilihan) comboUkm.getSelectedItem();
        final int filterId = pilihan == null ? 0 : pilihan.ukmId;
        daftarPanel.removeAll();
        daftarPanel.add(Ui.keadaanMemuat("Memuat daftar event…"));
        daftarPanel.revalidate();
        daftarPanel.repaint();
        TugasLatar.jalankan(null, "memuat daftar event",
                new java.util.concurrent.Callable<EventController.HasilDaftarEvent>() {
                    @Override public EventController.HasilDaftarEvent call() throws Exception {
                        return EventController.requestDaftarEvent(Integer.valueOf(filterId));
                    }
                },
                new TugasLatar.Hasil<EventController.HasilDaftarEvent>() {
                    @Override public void sukses(EventController.HasilDaftarEvent hasil) {
                        sedangMuat = true;
                        comboUkm.removeAllItems();
                        comboUkm.addItem(new UkmPilihan(0, "Semua"));
                        for (UKM u : hasil.daftarUkm) {
                            comboUkm.addItem(new UkmPilihan(u.ukmId, u.namaUKM));
                        }
                        int posisi = 0;
                        for (int i = 0; i < comboUkm.getItemCount(); i++) {
                            if (comboUkm.getItemAt(i).ukmId == filterId) {
                                posisi = i;
                                break;
                            }
                        }
                        comboUkm.setSelectedIndex(posisi);
                        sedangMuat = false;

                        daftar = hasil.daftarEvent;
                        daftarPanel.removeAll();
                        if (daftar.isEmpty()) {
                            daftarPanel.add(Ui.keadaanKosong("Belum ada event",
                                    "Belum ada kegiatan yang terdaftar untuk filter ini.",
                                    null, null));
                            labelInfo.setText("0 event");
                        } else {
                            JPanel grid = new JPanel(new GridLayout(0, 2, 12, 12)) {
                                @Override public Dimension getMaximumSize() {
                                    Dimension p = getPreferredSize();
                                    return new Dimension(Integer.MAX_VALUE, p.height);
                                }
                            };
                            grid.setOpaque(false);
                            grid.setAlignmentX(Component.LEFT_ALIGNMENT);
                            for (EventDetail e : daftar) {
                                grid.add(kartuEvent(e));
                            }
                            daftarPanel.add(grid);
                            labelInfo.setText(daftar.size() + " event ditampilkan");
                        }
                        daftarPanel.revalidate();
                        daftarPanel.repaint();
                    }
                    @Override public void galat(Exception e) {
                        tangani("memuat daftar event", e);
                    }
                });
    }

    /** Kartu satu event. */
    private JPanel kartuEvent(final EventDetail evt) {
        JPanel kartu = Ui.kartu();
        kartu.setLayout(new BoxLayout(kartu, BoxLayout.X_AXIS));
        kartu.setCursor(java.awt.Cursor.getPredefinedCursor(
                java.awt.Cursor.HAND_CURSOR));
        kartu.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        kartu.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Blok tanggal ringkas.
        JPanel tanggal = new JPanel();
        tanggal.setOpaque(false);
        tanggal.setLayout(new BoxLayout(tanggal, BoxLayout.Y_AXIS));
        tanggal.setAlignmentY(Component.TOP_ALIGNMENT);
        JLabel hari = Ui.judul(evt.tanggal != null && evt.tanggal.length() >= 10
                ? evt.tanggal.substring(8, 10) : "-", 20f);
        hari.setForeground(Ui.MERAH_TELKOM);
        hari.setAlignmentX(Component.CENTER_ALIGNMENT);
        tanggal.add(hari);
        String blnTh = bulanSingkat(evt.tanggal);
        JLabel bulan = Ui.teks(blnTh);
        bulan.setFont(Ui.font(10f));
        bulan.setForeground(Ui.ABU_LEMBUT);
        bulan.setAlignmentX(Component.CENTER_ALIGNMENT);
        tanggal.add(bulan);
        tanggal.setPreferredSize(new Dimension(40, 40));
        tanggal.setMaximumSize(new Dimension(40, 48));

        JPanel isi = new JPanel();
        isi.setOpaque(false);
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));
        isi.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));
        isi.setAlignmentY(Component.TOP_ALIGNMENT);

        JPanel barisJudul = new JPanel(new BorderLayout(8, 0));
        barisJudul.setOpaque(false);
        barisJudul.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel nama = Ui.judul(evt.namaEvent, 14f);
        barisJudul.add(nama, BorderLayout.CENTER);
        String status = Format.sudahLewat(evt.tanggal) ? "Selesai" : "Terjadwal";
        JPanel statusWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        statusWrap.setOpaque(false);
        statusWrap.add(Ui.chip(status, Ui.warnaStatus(status)));
        barisJudul.add(statusWrap, BorderLayout.EAST);
        isi.add(barisJudul);

        isi.add(Box.createVerticalStrut(2));
        JLabel penyelenggara = Ui.teks(evt.namaUKM + "  ·  " + (evt.bidangKegiatan == null ? "-" : evt.bidangKegiatan));
        penyelenggara.setFont(Ui.font(11f, Font.BOLD));
        penyelenggara.setForeground(Ui.MERAH_MUDA);
        penyelenggara.setAlignmentX(Component.LEFT_ALIGNMENT);
        isi.add(penyelenggara);

        isi.add(Box.createVerticalStrut(4));
        JLabel meta = Ui.teks(Format.waktu(evt.tanggal) + "  ·  "
                + (evt.lokasi == null || evt.lokasi.isEmpty() ? "-" : evt.lokasi)
                + "  ·  " + evt.kapasitas + " peserta");
        meta.setFont(Ui.font(11f));
        meta.setForeground(Ui.ABU_TEKS);
        meta.setAlignmentX(Component.LEFT_ALIGNMENT);
        isi.add(meta);

        kartu.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                app.tampilkan("P007", Integer.valueOf(evt.eventId));
            }
        });
        kartu.add(tanggal);
        kartu.add(isi);
        return kartu;
    }

    /** Pilihan combo yang menyimpan ID UKM secara typed. */
    private static class UkmPilihan {
        final int ukmId;
        final String nama;

        UkmPilihan(int ukmId, String nama) {
            this.ukmId = ukmId;
            this.nama = nama;
        }

        @Override public String toString() {
            return nama;
        }
    }

    /** Baris label:nilai kecil. */
    /** Bulan singkat untuk blok tanggal kartu. */
    private static String bulanSingkat(String tanggal) {
        if (tanggal == null || tanggal.length() < 7) return "-";
        try {
            int bulan = Integer.parseInt(tanggal.substring(5, 7));
            String[] nama = {"Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
                    "Jul", "Agu", "Sep", "Okt", "Nov", "Des"};
            return bulan >= 1 && bulan <= 12 ? nama[bulan - 1] : "-";
        } catch (Exception e) {
            return "-";
        }
    }
}
