package tellink.boundary;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

import tellink.control.AdminController;

/**
 * Boundary: HalamanAdmin (P018) — panel pemeliharaan Admin Aplikasi.
 * Khusus satu akun admin: status aplikasi, antrean outbox gagal,
 * migrasi skema, dan reset data demo ke seed awal.
 */
public class HalamanAdmin extends Layar {

    private static final long serialVersionUID = 1L;

    private final JPanel daftarPanel = new JPanel();
    private final JLabel labelInfo = Ui.teks(" ");
    private final JButton tombolMuatUlang = Ui.tombolSekunder("Muat Ulang");
    private final JButton tombolMigrasi = Ui.tombolSekunder("Jalankan Migrasi Skema");
    private final JButton tombolReset = Ui.tombol("Reset Data Demo");

    public HalamanAdmin(Aplikasi app) {
        super(app, "P018", "Panel Admin Aplikasi");

        daftarPanel.setOpaque(false);
        daftarPanel.setLayout(new BoxLayout(daftarPanel, BoxLayout.Y_AXIS));

        JPanel isi = new JPanel(new BorderLayout(0, 12));
        isi.setBackground(Ui.ABU_LATAR);
        isi.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JPanel barAtas = new JPanel(new BorderLayout(0, 2));
        barAtas.setOpaque(false);
        JPanel barisInfo = Ui.barisAlat(labelInfo);
        barisInfo.setOpaque(false);
        JPanel barisAksi = Ui.barisAlat(tombolMuatUlang, tombolMigrasi, tombolReset);
        barisAksi.setOpaque(false);
        barAtas.add(barisInfo, BorderLayout.NORTH);
        barAtas.add(barisAksi, BorderLayout.SOUTH);
        isi.add(barAtas, BorderLayout.NORTH);

        JScrollPane gulir = Ui.gulungBebas(daftarPanel);
        gulir.getViewport().setBackground(Ui.ABU_LATAR);
        isi.add(gulir, BorderLayout.CENTER);

        JScrollPane luar = new JScrollPane(isi);
        luar.setBorder(BorderFactory.createEmptyBorder());
        luar.getViewport().setBackground(Ui.ABU_LATAR);
        luar.setHorizontalScrollBarPolicy(
                javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        add(luar, BorderLayout.CENTER);

        tombolMuatUlang.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                muat();
            }
        });
        tombolMigrasi.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                boolean jawab = DialogBertema.konfirmasi(HalamanAdmin.this,
                        "Konfirmasi Migrasi",
                        "Jalankan migrasi skema idempoten pada basis data saat ini?",
                        "Jalankan", false);
                if (!jawab) return;
                jalankan("menjalankan migrasi skema", new Tugas() {
                    @Override public void jalankan() throws Exception {
                        AdminController.jalankanMigrasi(app.sesi());
                        app.setFlash("sukses", "Migrasi skema selesai dijalankan.");
                        muat();
                    }
                });
            }
        });
        tombolReset.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                boolean jawab1 = DialogBertema.konfirmasi(HalamanAdmin.this,
                        "Konfirmasi Reset Data Demo",
                        "Reset data demo akan MENGHAPUS seluruh data aplikasi "
                                + "dan membangun ulang dari seed awal. Lanjutkan?",
                        "Lanjutkan", true);
                if (!jawab1) return;
                boolean jawab2 = DialogBertema.konfirmasi(HalamanAdmin.this,
                        "Konfirmasi Reset Data Demo",
                        "Tindakan ini tidak dapat dibatalkan. "
                                + "Yakin ingin mereset data demo sekarang?",
                        "Ya, reset", true);
                if (!jawab2) return;
                jalankan("mereset data demo", new Tugas() {
                    @Override public void jalankan() throws Exception {
                        AdminController.resetDemo(app.sesi());
                        app.setFlash("sukses", "Data demo berhasil direset ke seed awal.");
                        muat();
                    }
                });
            }
        });
    }

    @Override
    public void refresh(Object arg) throws java.sql.SQLException {
        muat();
    }

    private void muat() {
        daftarPanel.removeAll();
        if (!app.sesi().isAdmin()) {
            tombolMuatUlang.setEnabled(false);
            tombolMigrasi.setEnabled(false);
            tombolReset.setEnabled(false);
            JPanel kartu = Ui.kartu();
            kartu.setLayout(new BoxLayout(kartu, BoxLayout.Y_AXIS));
            JLabel j = Ui.judul("Hanya untuk Admin Aplikasi", 15f);
            j.setAlignmentX(Component.CENTER_ALIGNMENT);
            kartu.add(j);
            kartu.add(Box.createVerticalStrut(6));
            JLabel k = Ui.teksBungkus(
                    "Panel pemeliharaan hanya dapat dibuka oleh satu "
                            + "akun Admin Aplikasi.", 360);
            k.setForeground(Ui.ABU_TEKS);
            k.setAlignmentX(Component.CENTER_ALIGNMENT);
            kartu.add(k);
            daftarPanel.add(Ui.keadaanKosong("Akses ditolak",
                    "Panel pemeliharaan hanya dapat dibuka oleh satu akun Admin Aplikasi.",
                    null, null));
            labelInfo.setText("Akses ditolak: bukan Admin Aplikasi.");
            daftarPanel.revalidate();
            daftarPanel.repaint();
            return;
        }
        tombolMuatUlang.setEnabled(true);
        tombolMigrasi.setEnabled(true);
        tombolReset.setEnabled(true);
        daftarPanel.add(Ui.keadaanMemuat("Memuat status aplikasi…"));
        daftarPanel.revalidate();
        daftarPanel.repaint();
        TugasLatar.jalankan(null, "memuat panel admin",
                new java.util.concurrent.Callable<AdminController.HasilAdmin>() {
                    @Override public AdminController.HasilAdmin call() throws Exception {
                        return AdminController.ringkasan(app.sesi());
                    }
                },
                new TugasLatar.Hasil<AdminController.HasilAdmin>() {
                    @Override public void sukses(AdminController.HasilAdmin h) {
                        daftarPanel.removeAll();
                        JPanel kartuStatus = Ui.kartu();
                        kartuStatus.setLayout(new BoxLayout(kartuStatus,
                                BoxLayout.Y_AXIS));
                        kartuStatus.setAlignmentX(Component.LEFT_ALIGNMENT);
                        JLabel judulStatus = Ui.judul("Status Aplikasi", 15f);
                        judulStatus.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
                        judulStatus.setAlignmentX(Component.LEFT_ALIGNMENT);
                        kartuStatus.add(judulStatus);
                        kartuStatus.add(Box.createVerticalStrut(3));
                        JLabel versi = Ui.teks("Server basis data: " + h.versiServer);
                        versi.setFont(Ui.font(11.5f));
                        versi.setForeground(Ui.ABU_TEKS);
                        versi.setAlignmentX(Component.LEFT_ALIGNMENT);
                        kartuStatus.add(versi);
                        kartuStatus.add(Box.createVerticalStrut(10));

                        JPanel grid = new JPanel(new GridLayout(0, 3, 12, 12));
                        grid.setOpaque(false);
                        grid.add(Ui.kartuAngka(String.valueOf(h.pengguna), "Pengguna"));
                        grid.add(Ui.kartuAngka(String.valueOf(h.ukm), "UKM"));
                        grid.add(Ui.kartuAngka(String.valueOf(h.event), "Event"));
                        grid.add(Ui.kartuAngka(
                                String.valueOf(h.pendaftaranMenunggu),
                                "Pendaftaran Menunggu"));
                        grid.add(Ui.kartuAngka(
                                String.valueOf(h.notifikasiBelumDibaca),
                                "Notifikasi Belum Dibaca"));
                        grid.add(Ui.kartuAngka(
                                String.valueOf(h.outboxPending), "Outbox Pending"));
                        grid.add(Ui.kartuAngka(
                                String.valueOf(h.outboxGagal), "Outbox Gagal"));
                        kartuStatus.add(grid);
                        daftarPanel.add(kartuStatus);
                        daftarPanel.add(Box.createVerticalStrut(12));

                        JPanel kartuOutbox = Ui.kartu();
                        kartuOutbox.setLayout(new BoxLayout(kartuOutbox,
                                BoxLayout.Y_AXIS));
                        kartuOutbox.setAlignmentX(Component.LEFT_ALIGNMENT);
                        JLabel judulOutbox = Ui.judul("Outbox Gagal (terbaru)", 14f);
                        judulOutbox.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
                        judulOutbox.setAlignmentX(Component.LEFT_ALIGNMENT);
                        kartuOutbox.add(judulOutbox);
                        kartuOutbox.add(Box.createVerticalStrut(6));
                        if (h.outboxGagalBaris.isEmpty()) {
                            JLabel kosong = Ui.teks("Tidak ada outbox gagal.");
                            kosong.setForeground(Ui.ABU_TEKS);
                            kosong.setAlignmentX(Component.LEFT_ALIGNMENT);
                            kartuOutbox.add(kosong);
                        } else {
                            for (String baris : h.outboxGagalBaris) {
                                JLabel l = Ui.teks(baris);
                                l.setFont(Ui.font(11.5f));
                                l.setForeground(Ui.MERAH_GELAP);
                                l.setAlignmentX(Component.LEFT_ALIGNMENT);
                                kartuOutbox.add(l);
                                kartuOutbox.add(Box.createVerticalStrut(3));
                            }
                        }
                        daftarPanel.add(kartuOutbox);
                        labelInfo.setText("Status aplikasi terakhir dimuat.");
                        daftarPanel.revalidate();
                        daftarPanel.repaint();
                    }
                    @Override public void galat(Exception e) {
                        tangani("memuat panel admin", e);
                    }
                });
    }
}
