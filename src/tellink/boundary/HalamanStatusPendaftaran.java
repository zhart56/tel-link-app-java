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

import tellink.control.PendaftaranController;
import tellink.model.Pendaftaran;
import tellink.util.Format;

/**
 * Boundary: HalamanStatusPendaftaran (P005) — riwayat dan status
 * pendaftaran milik mahasiswa yang login (UC #2; FR-03).
 */
public class HalamanStatusPendaftaran extends Layar {

    private static final long serialVersionUID = 1L;

    private final JPanel daftarPanel = new JPanel();
    private final JLabel labelInfo = Ui.teks(" ");

    public HalamanStatusPendaftaran(Aplikasi app) {
        super(app, "P005", "Status Pendaftaran Saya");

        daftarPanel.setOpaque(false);
        daftarPanel.setLayout(new BoxLayout(daftarPanel, BoxLayout.Y_AXIS));

        JPanel isi = new JPanel(new BorderLayout(0, 12));
        isi.setBackground(Ui.ABU_LATAR);
        isi.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        JScrollPane daftarGulir = Ui.gulungBebas(daftarPanel);
        daftarGulir.getViewport().setBackground(Ui.ABU_LATAR);
        isi.add(daftarGulir, BorderLayout.CENTER);

        JButton cariUkm = Ui.tombolSekunder("Cari UKM Lain");
        cariUkm.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                app.tampilkan("P002");
            }
        });
        labelInfo.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 12));
        JPanel bawah = Ui.barisAlat(labelInfo, cariUkm);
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
        daftarPanel.add(Ui.keadaanMemuat("Memuat status pendaftaran…"));
        daftarPanel.revalidate();
        daftarPanel.repaint();
        TugasLatar.jalankan(null, "memuat status pendaftaran",
                new java.util.concurrent.Callable<java.util.List<Pendaftaran>>() {
                    @Override public java.util.List<Pendaftaran> call() throws Exception {
                        return PendaftaranController.statusSaya(app.sesi());
                    }
                },
                new TugasLatar.Hasil<java.util.List<Pendaftaran>>() {
                    @Override public void sukses(java.util.List<Pendaftaran> daftar) {
                        daftarPanel.removeAll();
                        if (daftar.isEmpty()) {
                            daftarPanel.add(Ui.keadaanKosong("Belum ada pendaftaran",
                                    "Mulai dari menu Beranda untuk menemukan UKM yang Anda minati.",
                                    "Cari UKM", new java.awt.event.ActionListener() {
                                        @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                                            app.tampilkan("P002");
                                        }
                                    }));
                            labelInfo.setText("0 pendaftaran");
                        } else {
                            for (Pendaftaran p : daftar) {
                                daftarPanel.add(kartuPendaftaran(p));
                                daftarPanel.add(Box.createVerticalStrut(10));
                            }
                            labelInfo.setText(daftar.size() + " pendaftaran tercatat");
                        }
                        daftarPanel.revalidate();
                        daftarPanel.repaint();
                    }
                    @Override public void galat(Exception e) {
                        tangani("memuat status pendaftaran", e);
                    }
                });
    }

    /** Kartu status satu pendaftaran. */
    private JPanel kartuPendaftaran(final Pendaftaran p) {
        JPanel kartu = Ui.kartu();
        kartu.setLayout(new BoxLayout(kartu, BoxLayout.X_AXIS));
        kartu.setAlignmentX(Component.LEFT_ALIGNMENT);
        kartu.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        kartu.setCursor(java.awt.Cursor.getPredefinedCursor(
                java.awt.Cursor.HAND_CURSOR));
        kartu.setToolTipText("Klik untuk melihat detail pendaftaran");

        JPanel isi = new JPanel();
        isi.setOpaque(false);
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));

        JLabel nama = Ui.teks(p.namaUKM == null ? "-" : p.namaUKM);
        nama.setFont(Ui.font(14f, Font.BOLD));
        nama.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 4));
        isi.add(nama);
        isi.add(Box.createVerticalStrut(3));
        JLabel meta = Ui.teks("Pendaftaran #" + p.pendaftaranId + "  ·  "
                + Format.tanggal(p.tanggalDaftar));
        meta.setFont(Ui.font(11.5f));
        meta.setForeground(Ui.ABU_TEKS);
        meta.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 4));
        isi.add(meta);
        if (p.namaVerifikator != null) {
            JLabel ver = Ui.teks("Diverifikasi oleh " + p.namaVerifikator);
            ver.setFont(Ui.font(11f));
            ver.setForeground(Ui.ABU_LEMBUT);
            ver.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 4));
            isi.add(ver);
        }
        if ("Ditolak".equals(p.status) && p.alasanPenolakan != null
                && !p.alasanPenolakan.isEmpty()) {
            JLabel alasan = Ui.teksBungkus(
                    "Alasan penolakan: " + escapeHtml(p.alasanPenolakan), 430);
            alasan.setFont(Ui.font(11f));
            alasan.setForeground(Ui.ABU_TEKS);
            alasan.setBorder(BorderFactory.createEmptyBorder(3, 0, 0, 4));
            isi.add(alasan);
        }
        JLabel petunjuk = Ui.teks("Klik untuk lihat detail");
        petunjuk.setFont(Ui.font(10.5f));
        petunjuk.setForeground(Ui.ABU_LEMBUT);
        petunjuk.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 4));
        isi.add(petunjuk);

        kartu.add(isi);
        kartu.add(Ui.glueHorizontal());
        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        kanan.setOpaque(false);
        final JLabel status = Ui.chip(p.status, Ui.warnaStatus(p.status));
        status.setFont(Ui.font(11.5f, Font.BOLD));
        status.setCursor(java.awt.Cursor.getPredefinedCursor(
                java.awt.Cursor.HAND_CURSOR));
        status.setToolTipText("Klik untuk melihat detail status");
        kanan.add(status);
        if ("Ditolak".equals(p.status)) {
            final JButton daftarUlang = Ui.tombolSekunder("Daftar Ulang");
            daftarUlang.addActionListener(new java.awt.event.ActionListener() {
                @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                    app.tampilkan("P004", Integer.valueOf(p.ukmId));
                }
            });
            kanan.add(daftarUlang);
        }
        kartu.add(kanan);

        java.awt.event.MouseAdapter buka = new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                bukaDetail(p);
            }
        };
        pasangKlik(kartu, buka);

        // Jangan biarkan BoxLayout meregangkan kartu setinggi viewport.
        kartu.setMaximumSize(new Dimension(Integer.MAX_VALUE, 240));
        return kartu;
    }

    /** Pasang listener klik ke komponen dan seluruh anak non-tombol. */
    private static void pasangKlik(Component komponen, java.awt.event.MouseAdapter aksi) {
        if (komponen == null) return;
        // Jangan ganggu tombol (mis. "Daftar Ulang") yang punya aksi sendiri.
        if (komponen instanceof JButton) return;
        if (komponen instanceof javax.swing.AbstractButton) return;
        komponen.addMouseListener(aksi);
        if (komponen instanceof java.awt.Container) {
            for (Component anak : ((java.awt.Container) komponen).getComponents()) {
                pasangKlik(anak, aksi);
            }
        }
    }

    /** Dialog detail satu pendaftaran (saat kartu/status diklik). */
    private void bukaDetail(final Pendaftaran p) {
        java.util.List<String> opsi = new java.util.ArrayList<String>();
        if ("Ditolak".equals(p.status) && p.ukmId > 0) {
            opsi.add("Daftar Ulang");
        }
        if (p.ukmId > 0) {
            opsi.add("Lihat Detail UKM");
        }
        opsi.add("Tutup");

        StringBuilder pesan = new StringBuilder();
        pesan.append(p.namaUKM == null ? "-" : p.namaUKM).append("\n\n");
        pesan.append("ID pendaftaran: #").append(p.pendaftaranId).append("\n");
        pesan.append("Tanggal daftar: ").append(Format.tanggal(p.tanggalDaftar)).append("\n");
        pesan.append("Status: ").append(p.status == null ? "-" : p.status).append("\n");
        pesan.append("Verifikator: ").append(
                p.namaVerifikator == null || p.namaVerifikator.isEmpty()
                        ? "-" : p.namaVerifikator).append("\n");
        if (p.alasanPenolakan != null && !p.alasanPenolakan.trim().isEmpty()) {
            pesan.append("\nAlasan penolakan:\n").append(p.alasanPenolakan.trim()).append("\n");
        }
        if (p.riwayatStatus != null && !p.riwayatStatus.trim().isEmpty()) {
            pesan.append("\nRiwayat status:\n").append(p.riwayatStatus.trim()).append("\n");
        }

        int pilihan = DialogBertema.pilihan(this, "Detail Pendaftaran",
                pesan.toString(), opsi.toArray(new String[0]), opsi.size() - 1);
        if (pilihan < 0 || pilihan >= opsi.size()) return;
        String dipilih = opsi.get(pilihan);
        if ("Daftar Ulang".equals(dipilih)) {
            app.tampilkan("P004", Integer.valueOf(p.ukmId));
        } else if ("Lihat Detail UKM".equals(dipilih)) {
            app.tampilkan("P003", Integer.valueOf(p.ukmId));
        }
    }

    /** Cegah teks alasan pengguna diperlakukan sebagai markup Swing. */
    private static String escapeHtml(String teks) {
        String amp = String.valueOf((char) 38);
        return teks.replace("&", amp + "amp;")
                .replace("<", amp + "lt;")
                .replace(">", amp + "gt;");
    }
}
