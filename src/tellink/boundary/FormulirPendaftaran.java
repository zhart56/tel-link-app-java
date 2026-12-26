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
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.BasicStroke;
import java.awt.FontMetrics;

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
    private final JPanel panelStepper = new PanelStepper();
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
        satu.add(baris("Nama (otomatis dari akun)", labelNama));
        satu.add(baris("NIM (otomatis dari akun)", labelNim));
        satu.add(baris("Fakultas (otomatis dari akun)", labelFakultas));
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

        // Kartu langkah selebar kolom (680px); tinggi alami (tidak dikunci)
        // agar konten yang membungkus tetap terlihat.
        for (JPanel kartu : new JPanel[] { satu, dua, tiga }) {
            kartu.setPreferredSize(new Dimension(680,
                    kartu.getPreferredSize().height));
            kartu.setMaximumSize(new Dimension(680, Integer.MAX_VALUE));
        }
        panelLangkah.setPreferredSize(new Dimension(680,
                panelLangkah.getPreferredSize().height));
        panelLangkah.setMaximumSize(new Dimension(680, Integer.MAX_VALUE));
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
        navigasi.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));
        JPanel navKiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        navKiri.setOpaque(false);
        navKiri.add(kiri);
        navigasi.add(navKiri, BorderLayout.WEST);
        JPanel navKanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        navKanan.setOpaque(false);
        navKanan.add(kanan);
        navKanan.add(kirim);
        navigasi.add(navKanan, BorderLayout.EAST);
        // ukuran navigasi ditetapkan SETELAH anak-anaknya ditambahkan
        navigasi.setPreferredSize(new Dimension(680, 44));
        navigasi.setMaximumSize(new Dimension(680, 44));

        JPanel stepper = panelStepper;

        JPanel kolom = new JPanel();
        kolom.setOpaque(false);
        kolom.setLayout(new BoxLayout(kolom, BoxLayout.Y_AXIS));
        kolom.setMaximumSize(new Dimension(680, Integer.MAX_VALUE));
        stepper.setAlignmentX(Component.LEFT_ALIGNMENT);
        kolom.add(stepper);
        kolom.add(Box.createVerticalStrut(2));
        wadah.setAlignmentX(Component.LEFT_ALIGNMENT);
        kolom.add(wadah);
        kolom.add(Box.createVerticalStrut(8));
        navigasi.setAlignmentX(Component.LEFT_ALIGNMENT);
        kolom.add(navigasi);
        // jangan kunci tinggi kolom dari preferred (sebelum layout) — biarkan
        // BoxLayout menghitung tinggi alami
        kolom.setMaximumSize(new Dimension(680, Integer.MAX_VALUE));

        JPanel pembungkus = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        pembungkus.setOpaque(false);
        pembungkus.add(kolom);

        JPanel tengah = new JPanel(new BorderLayout(0, 10));
        tengah.setBackground(Ui.ABU_LATAR);
        tengah.setBorder(BorderFactory.createEmptyBorder(8, 14, 4, 14));
        judulUKM.setAlignmentX(Component.LEFT_ALIGNMENT);
        tengah.add(judulUKM, BorderLayout.NORTH);
        tengah.add(pembungkus, BorderLayout.CENTER);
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
        panelStepper.repaint();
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
        daftarPanelMemuat();
        TugasLatar.jalankan(null, "membuka formulir",
                new java.util.concurrent.Callable<UKM>() {
                    @Override public UKM call() throws Exception {
                        return PendaftaranController.bukaFormulir(app.sesi(), ukmId);
                    }
                },
                new TugasLatar.Hasil<UKM>() {
                    @Override public void sukses(UKM h) {
                        ukm = h;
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
                    }
                    @Override public void galat(Exception e) {
                        if (e instanceof tellink.util.GalatBisnis) {
                            tangani("membuka formulir", e);
                            app.tampilkan("P003", Integer.valueOf(ukmId));
                        } else {
                            tangani("membuka formulir", e);
                        }
                    }
                });
    }
    private void daftarPanelMemuat() { }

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
        l.setFont(Ui.font(13f));
        l.setForeground(Ui.LABEL);
        l.setBackground(Ui.ABU_SOFT);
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

    /** Stepper bernomor. */
    private class PanelStepper extends JPanel {
        private static final long serialVersionUID = 1L;

        PanelStepper() {
            setOpaque(false);
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setPreferredSize(new Dimension(680, 50));
            setMaximumSize(new Dimension(680, 50));
        }

        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            String[] label = { "Data Diri", "Motivasi", "Konfirmasi" };
            int n = 3;
            int w = getWidth();
            int y = 16;
            int r = 14;
            int gap = (w - 2 * r * n) / (n - 1);
            int x = 0;
            int[] cx = new int[n];
            for (int i = 0; i < n; i++) {
                cx[i] = x + r;
                x += 2 * r + gap;
            }
            // garis penghubung
            for (int i = 0; i < n - 1; i++) {
                g2.setColor(i < posisi - 1 ? Ui.PRIMARY : Ui.ABU_GARIS);
                g2.setStroke(new BasicStroke(2f));
                g2.drawLine(cx[i] + r, y, cx[i + 1] - r, y);
            }
            for (int i = 0; i < n; i++) {
                boolean selesai = i < posisi - 1;
                boolean aktif = i == posisi - 1;
                Color latar = selesai || aktif ? Ui.PRIMARY : Ui.ABU_SOFT;
                Color teksWarna = selesai || aktif ? Ui.PUTIH : Ui.MUTED;
                g2.setColor(latar);
                g2.fillOval(cx[i] - r, y - r, 2 * r, 2 * r);
                g2.setColor(selesai || aktif ? Ui.PRIMARY : Ui.ABU_GARIS);
                g2.drawOval(cx[i] - r, y - r, 2 * r, 2 * r);
                g2.setFont(Ui.font(11f, Font.BOLD));
                g2.setColor(teksWarna);
                String t = selesai ? "✓" : String.valueOf(i + 1);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(t, cx[i] - fm.stringWidth(t) / 2,
                        y + fm.getAscent() / 2);
                g2.setFont(Ui.font(9f));
                g2.setColor(Ui.MUTED);
                String lbl = label[i];
                fm = g2.getFontMetrics();
                int tx = cx[i] - fm.stringWidth(lbl) / 2;
                if (tx < 0) tx = 0;
                if (tx + fm.stringWidth(lbl) > w) tx = w - fm.stringWidth(lbl);
                g2.drawString(lbl, tx, y + 26);
            }
            g2.dispose();
        }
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
