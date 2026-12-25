package tellink.boundary;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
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
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import tellink.control.PendaftaranController;
import tellink.model.Mahasiswa;
import tellink.model.UKM;

/**
 * Boundary: FormulirPendaftaran (P004) — formulir pendaftaran UKM tiga
 * langkah (UC #2; FR-03): data diri -> motivasi -> konfirmasi.
 *
 * Tata letak: setiap baris = label kecil di atas + kotak isian seragam.
 * Data diri (nama/NIM/fakultas) diambil otomatis dari akun yang login dan
 * ditampilkan sebagai kotak baca-saja (abu muda bergaris); yang diisi
 * mahasiswa hanya kontak dan motivasi. Yang dipersistenkan tetap mengikuti
 * skema tabel pendaftaran (Query #3) — keputusan implementasi sama seperti
 * versi Node.js.
 */
public class FormulirPendaftaran extends Layar {

    private static final long serialVersionUID = 1L;

    /** Ukuran seragam semua kotak isian supaya kolomnya sejajar rapi. */
    private static final Dimension KOTAK = new Dimension(420, 38);
    private static final Dimension AREA = new Dimension(420, 120);
    private static final Color TEKS_GELAP = new Color(0x33, 0x33, 0x33);
    private static final Color TEKS_KETERANGAN = new Color(0x88, 0x88, 0x88);

    private final CardLayout langkah = new CardLayout();
    private final JPanel panelLangkah = new JPanel(langkah);

    // langkah 1 — data diri (otomatis dari akun; kontak diisi sendiri)
    private final JLabel labelNama = kotakNilai("-");
    private final JLabel labelNim = kotakNilai("-");
    private final JLabel labelFakultas = kotakNilai("-");
    private final JTextField kolomKontak = Ui.kolom(24);
    // langkah 2 — motivasi
    private final JTextArea kolomMotivasi = Ui.area(5, 26);
    // langkah 3 — ringkasan; dan baris konteks di atas kartu
    private final JLabel ringkasan = kotakInfo();
    private final JLabel judulUKM = new JLabel(" ");

    private final JPanel navigasi = new JPanel(new BorderLayout(8, 0));
    private final JButton kiri = Ui.tombolSekunder("< Sebelumnya");
    private final JButton kanan = Ui.tombol("Lanjut >");
    private final JButton kirim = Ui.tombol("Kirim Pendaftaran");
    private final JLabel labelProgress = Ui.teks("Langkah 1 dari 3");
    private final JProgressBar progress = new JProgressBar(0, 3);

    private UKM ukm;
    private int posisi = 1;

    public FormulirPendaftaran(Aplikasi app) {
        super(app, "P004", "Formulir Pendaftaran");

        kolomKontak.setFont(Ui.font(13f));
        kolomKontak.setPreferredSize(KOTAK);
        kolomMotivasi.setFont(Ui.font(13f));
        kolomMotivasi.setLineWrap(true);
        kolomMotivasi.setWrapStyleWord(true);

        judulUKM.setFont(Ui.font(12.5f, Font.BOLD));
        judulUKM.setForeground(Ui.ABU_TEKS);
        judulUKM.setBorder(BorderFactory.createEmptyBorder(0, 2, 0, 0));

        panelLangkah.setOpaque(false);

        // ----- langkah 1: data diri -----
        JPanel satu = Ui.kartu();
        satu.setLayout(new BoxLayout(satu, BoxLayout.Y_AXIS));
        satu.add(judulLangkah("Data Diri"));
        satu.add(baris("Nama", labelNama));
        satu.add(baris("NIM", labelNim));
        satu.add(baris("Fakultas", labelFakultas));
        satu.add(baris("Kontak yang bisa dihubungi", kolomKontak));
        satu.add(keterangan("Data diri diambil otomatis dari akun;"
                + "<br>hanya kontak yang perlu Anda isi."));
        panelLangkah.add(satu, "1");

        // ----- langkah 2: motivasi -----
        JScrollPane gulungMotivasi = Ui.gulung(kolomMotivasi);
        gulungMotivasi.setPreferredSize(AREA);
        JPanel dua = Ui.kartu();
        dua.setLayout(new BoxLayout(dua, BoxLayout.Y_AXIS));
        dua.add(judulLangkah("Motivasi"));
        dua.add(baris("Ceritakan alasan ingin bergabung", gulungMotivasi));
        dua.add(keterangan("Tuliskan singkat saja (2-4 kalimat)."));
        panelLangkah.add(dua, "2");

        // ----- langkah 3: konfirmasi -----
        JPanel tiga = Ui.kartu();
        tiga.setLayout(new BoxLayout(tiga, BoxLayout.Y_AXIS));
        tiga.add(judulLangkah("Konfirmasi"));
        tiga.add(ringkasan);
        tiga.add(keterangan("Dengan menekan tombol Kirim, data pendaftaran disimpan"
                + "<br>dengan status awal <b>Menunggu Verifikasi</b> dan Pengurus UKM"
                + "<br>menerima notifikasi."));
        panelLangkah.add(tiga, "3");

        // Kartu langkah diperlebar (760px) dan ditengahkan agar formulir
        // tidak sempit di kiri; wadah FlowLayout CENTER.
        for (JPanel kartu : new JPanel[] { satu, dua, tiga }) {
            kartu.setPreferredSize(new Dimension(760,
                    kartu.getPreferredSize().height));
        }
        JPanel wadah = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        wadah.setOpaque(false);
        wadah.add(panelLangkah);

        // ---- indikator kemajuan langkah ----
        labelProgress.setFont(Ui.font(12f, java.awt.Font.BOLD));
        labelProgress.setForeground(Ui.MERAH_TELKOM);
        progress.setValue(1);
        progress.setStringPainted(false);
        progress.setPreferredSize(new Dimension(420, 6));
        progress.setForeground(Ui.MERAH_MUDA);
        progress.setBackground(Ui.ABU_GARIS);
        progress.setBorderPainted(false);
        JPanel panelProgress = new JPanel();
        panelProgress.setOpaque(false);
        panelProgress.setLayout(new BoxLayout(panelProgress, BoxLayout.Y_AXIS));
        labelProgress.setAlignmentX(Component.LEFT_ALIGNMENT);
        panelProgress.add(labelProgress);
        panelProgress.add(Box.createVerticalStrut(5));
        progress.setAlignmentX(Component.LEFT_ALIGNMENT);
        progress.setMaximumSize(new Dimension(420, 6));
        panelProgress.add(progress);

        navigasi.setOpaque(false);
        navigasi.setBorder(BorderFactory.createEmptyBorder(Ui.RUANG_8, 0, 0, 0));
        JPanel navKiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        navKiri.setOpaque(false);
        navKiri.add(kiri);
        navigasi.add(navKiri, BorderLayout.WEST);
        JPanel navKanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        navKanan.setOpaque(false);
        navKanan.add(kanan);
        navKanan.add(kirim);
        navigasi.add(navKanan, BorderLayout.EAST);

        JPanel tengah = new JPanel(new BorderLayout(0, 10));
        tengah.setBackground(Ui.ABU_LATAR);
        tengah.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        tengah.add(judulUKM, BorderLayout.NORTH);
        tengah.add(panelProgress, BorderLayout.NORTH);
        tengah.add(wadah, BorderLayout.CENTER);
        tengah.add(navigasi, BorderLayout.SOUTH);
        add(tengah, BorderLayout.CENTER);
        kiri.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                maju(-1);
            }
        });
        kanan.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                maju(1);
            }
        });
        kirim.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                kirim();
            }
        });

        tampilkanLangkah(1);
        aturNavigasi();
    }

    // ----- navigasi langkah -----

    /**
     * Tampilkan kartu langkah ke-n (urutan komponen panelLangkah = urutan
     * penambahan: indeks 0 = "1", 1 = "2", 2 = "3"). Kartu lain dimatikan
     * secara eksplisit supaya pasti hanya satu kartu yang tampak.
     */
    private void tampilkanLangkah(int n) {
        for (Component c : panelLangkah.getComponents()) c.setVisible(false);
        langkah.show(panelLangkah, String.valueOf(n));
        panelLangkah.getComponent(n - 1).setVisible(true);
        panelLangkah.revalidate();
        panelLangkah.repaint();
    }

    /** Sesuaikan tombol navigasi dengan langkah aktif. */
    private void aturNavigasi() {
        kiri.setVisible(posisi > 1);
        kanan.setVisible(posisi < 3);
        kirim.setVisible(posisi == 3);
        labelProgress.setText("Langkah " + posisi + " dari 3 — "
                + (posisi == 1 ? "Data Diri" : posisi == 2 ? "Motivasi" : "Konfirmasi"));
        progress.setValue(posisi);
        progress.setStringPainted(false);
    }

    private void maju(int arah) {
        if (arah > 0 && !validasiLangkah()) return;
        posisi = Math.max(1, Math.min(3, posisi + arah));
        tampilkanLangkah(posisi);
        aturNavigasi();
        if (posisi == 3) perbaruiRingkasan();
    }

    /** Validasi isian langkah aktif sebelum boleh maju. */
    private boolean validasiLangkah() {
        if (posisi == 1 && kolomKontak.getText().trim().isEmpty()) {
            DialogBertema.pesanPeringatan(this,
                    "Isi kolom kontak yang bisa dihubungi terlebih dahulu.");
            kolomKontak.requestFocusInWindow();
            return false;
        }
        if (posisi == 2 && kolomMotivasi.getText().trim().isEmpty()) {
            DialogBertema.pesanPeringatan(this,
                    "Tuliskan motivasi Anda terlebih dahulu.");
            kolomMotivasi.requestFocusInWindow();
            return false;
        }
        return true;
    }

    private void perbaruiRingkasan() {
        if (ukm == null) return;
        Mahasiswa m = app.sesi().mahasiswa();
        String nimFak = m == null ? "-"
                : m.nim + " - " + m.fakultas + " (angkatan " + m.angkatan + ")";
        String kontak = kolomKontak.getText().trim();
        String motivasi = potong(kolomMotivasi.getText().trim(), 90);
        ringkasan.setText("<html><b>UKM tujuan:</b> " + ukm.namaUKM + "<br>"
                + "<b>Nama:</b> " + app.sesi().user().nama + "<br>"
                + "<b>NIM / Fakultas:</b> " + nimFak + "<br>"
                + "<b>Kontak:</b> " + (kontak.isEmpty() ? "-" : kontak) + "<br>"
                + "<b>Motivasi:</b> " + (motivasi.isEmpty() ? "-" : motivasi)
                + "</html>");
    }

    /** Rapikan spasi dan potong teks panjang agar ringkasan tetap rapi. */
    private static String potong(String teks, int maks) {
        String rapi = teks.replaceAll("\\s+", " ").trim();
        if (rapi.length() <= maks) return rapi;
        return rapi.substring(0, maks - 3) + "...";
    }

    @Override
    public void refresh(Object arg) throws java.sql.SQLException {
        final int ukmId = arg instanceof Integer ? ((Integer) arg).intValue() : 0;
        try {
            ukm = PendaftaranController.bukaFormulir(app.sesi(), ukmId);
            posisi = 1;
            kolomKontak.setText("");
            kolomMotivasi.setText("");
            judulUKM.setText("<html>Mendaftar ke: <b>" + ukm.namaUKM + "</b></html>");
            Mahasiswa m = app.sesi().mahasiswa();
            labelNama.setText(app.sesi().user().nama);
            labelNim.setText(m == null ? "-" : m.nim);
            labelFakultas.setText(m == null ? "-" : m.fakultas + " (angkatan " + m.angkatan + ")");
            tampilkanLangkah(1);
            aturNavigasi();
        } catch (tellink.util.GalatBisnis e) {
            // alur alternatif UC #2: tampilkan pesan lalu kembali ke detail UKM
            tangani("membuka formulir", e);
            app.tampilkan("P003", Integer.valueOf(ukmId));
        }
    }

    private void kirim() {
        if (ukm == null) return;
        jalankan("mengirim pendaftaran", new Tugas() {
            @Override public void jalankan() throws Exception {
                PendaftaranController.simpanPendaftaran(app.sesi(), ukm.ukmId,
                        kolomKontak.getText(), kolomMotivasi.getText());
                app.setFlash("sukses", "Pendaftaran berhasil dikirim!");
                app.tampilkan("P005");
            }
        });
    }

    // ----- pembantu tata letak -----

    /** Judul langkah di dalam kartu (tebal, rata kiri). */
    private static JLabel judulLangkah(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(Ui.font(15f, Font.BOLD));
        l.setForeground(TEKS_GELAP);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        l.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
        return l;
    }

    /**
     * Satu baris formulir: label kecil di atas + kotak isian di bawahnya.
     * Baris memakai GridBagLayout internal sehingga kotak selalu berukuran
     * preferensinya (KOTAK) dan sejajar di kiri kartu.
     */
    private static JPanel baris(String judul, Component input) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
        GridBagConstraints g = new GridBagConstraints();
        g.anchor = GridBagConstraints.WEST;
        g.gridx = 0; g.gridy = 0;
        p.add(Ui.labelKecil(judul), g);
        g.gridy = 1;
        g.insets = new Insets(5, 0, 0, 0);
        // Isian mengisi penuh lebar baris: mencegah GridBagLayout
        // memusatkan kolom dan menggeser label/kotak ke kanan.
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        p.add(input, g);
        return p;
    }

    /** Kotak nilai baca-saja (abu muda, bergaris) — meniru input terisi. */
    private static JLabel kotakNilai(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(Ui.font(13f, Font.ITALIC));
        l.setForeground(Ui.ABU_TEKS);
        l.setBackground(new Color(0xEE, 0xEE, 0xEE));
        l.setOpaque(true);
        l.setBorder(BorderFactory.createCompoundBorder(
                new Ui.RoundBorder(new Color(0xC9, 0xCD, 0xD3), 10, 1),
                BorderFactory.createEmptyBorder(9, 12, 9, 12)));
        l.setPreferredSize(KOTAK);
        return l;
    }

    /** Blok ringkasan berlatar abu muda (langkah 3), melebar penuh kartu. */
    private static JLabel kotakInfo() {
        JLabel l = new JLabel(" ");
        l.setFont(Ui.font(13f));
        l.setForeground(TEKS_GELAP);
        l.setBackground(Ui.ABU_SOFT);
        l.setOpaque(true);
        l.setBorder(BorderFactory.createCompoundBorder(
                new Ui.RoundBorder(Ui.ABU_GARIS, 12, 1),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    /** Keterangan kecil kelabu di bawah formulir (sudah ber-_br_ manual). */
    private static JLabel keterangan(String teks) {
        JLabel l = new JLabel("<html>" + teks + "</html>");
        l.setFont(Ui.font(11.5f));
        l.setForeground(TEKS_KETERANGAN);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        l.setBorder(BorderFactory.createEmptyBorder(12, 2, 0, 0));
        return l;
    }
}
