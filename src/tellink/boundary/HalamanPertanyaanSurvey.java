package tellink.boundary;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;

import tellink.control.SurveyController;
import tellink.model.JawabanSurvey;
import tellink.model.Minat;
import tellink.util.GalatBisnis;

/**
 * Boundary: HalamanPertanyaanSurvey (P013) — survey minat 3 bagian
 * (UC #5; FR-06 revisi).
 *
 * <p>Berbeda dengan versi awal yang hanya satu langkah centang, kini
 * survey disusun seperti formulir survey pada umumnya:</p>
 * <ol>
 *   <li><b>Bagian 1 — Data Diri &amp; Tujuan:</b> identitas terisi
 *       otomatis, semester, dan tujuan utama bergabung (pilihan tunggal).</li>
 *   <li><b>Bagian 2 — Minat Bidang:</b> kartu kategori minat dari tabel
 *       <code>minat</code> (boleh lebih dari satu, minimal satu).</li>
 *   <li><b>Bagian 3 — Preferensi Kegiatan:</b> jenis kegiatan, komitmen
 *       waktu, waktu latihan, dan kesediaan berlomba.</li>
 * </ol>
 *
 * <p>Setiap bagian divalidasi sebelum lanjut, dengan indikator progres
 * dan navigasi Kembali/Lanjut. Jawaban bagian 1 &amp; 3 disimpan pada
 * tabel <code>survey_jawaban</code>; bagian 2 tetap di
 * <code>minat_mahasiswa</code>.</p>
 */
public class HalamanPertanyaanSurvey extends Layar {

    private static final long serialVersionUID = 1L;

    /** Label ringkas tiap langkah (ditampilkan pada bilah progres). */
    private static final String[] NAMA_BAGIAN = {
        "1 · Data Diri", "2 · Minat Bidang", "3 · Preferensi" };

    /** Langkah aktif wizard: 1..3. */
    private int langkah = 1;

    /* ---------- Bagian 1: data diri & tujuan ---------- */
    private final JComboBox<String> comboSemester = Ui.combo();
    private final JLabel labelIdentitas = Ui.teks(" ");
    private final ButtonGroup grupTujuan = new ButtonGroup();
    private final JRadioButton[] radioTujuan = radio(grupTujuan,
            "Mengembangkan skill & kemampuan baru",
            "Mencari komunitas & teman baru",
            "Menambah prestasi & pengalaman lomba",
            "Menjaga hobi di sela kuliah");

    /* ---------- Bagian 2: minat bidang (dari DB) ---------- */
    private final JPanel panelPilihan = new PanelSelebar();

    /* ---------- Bagian 3: preferensi kegiatan ---------- */
    private final JCheckBox cekKompetisi = cekBesar("Kompetisi / lomba antar kampus");
    private final JCheckBox cekLatihan = cekBesar("Latihan rutin mingguan");
    private final JCheckBox cekKepanitiaan = cekBesar("Kepanitiaan & penyelenggaraan event");
    private final JCheckBox cekProyek = cekBesar("Proyek kolaboratif & komunitas");
    private final ButtonGroup grupKomitmen = new ButtonGroup();
    private final JRadioButton[] radioKomitmen = radio(grupKomitmen,
            "Kurang dari 3 jam / minggu",
            "3–6 jam / minggu",
            "Lebih dari 6 jam / minggu");
    private final JComboBox<String> comboWaktu = Ui.combo();
    private final ButtonGroup grupLomba = new ButtonGroup();
    private final JRadioButton[] radioLomba = radio(grupLomba,
            "Ya, siap!",
            "Masih ragu-ragu",
            "Tidak untuk saat ini");

    /* ---------- Kerangka wizard ---------- */
    private final PanelSelebar tumpukLangkah = new PanelSelebar();
    private final CardLayout kartuLangkah = new CardLayout();
    private final PanelProgres progres = new PanelProgres();
    private final JLabel labelJudulBagian = new JLabel(" ");
    private final JLabel labelHint = new JLabel(" ");
    private final JButton tombolBatal = Ui.tombolSekunder("Batal");
    private final JButton tombolKembali = Ui.tombolSekunder("< Kembali");
    private final JButton tombolLanjut = Ui.tombol("Lanjut >");
    private final JButton tombolSimpan = Ui.tombol("Lihat Rekomendasi >");

    public HalamanPertanyaanSurvey(Aplikasi app) {
        super(app, "P013", "Survey Minat — Pertanyaan");

        // --- pengaturan komponen isian ---
        String[] isiSemester = new String[9];
        isiSemester[0] = "- Pilih semester -";
        for (int i = 1; i <= 8; i++) isiSemester[i] = "Semester " + i;
        for (String s : isiSemester) comboSemester.addItem(s);
        comboSemester.setFont(Ui.font(14f));
        comboSemester.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        comboSemester.setAlignmentX(Component.LEFT_ALIGNMENT);

        String[] isiWaktu = { "- Pilih waktu -", "Pagi", "Siang", "Sore",
                "Malam", "Akhir pekan", "Fleksibel" };
        for (String s : isiWaktu) comboWaktu.addItem(s);
        comboWaktu.setFont(Ui.font(14f));
        comboWaktu.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        comboWaktu.setAlignmentX(Component.LEFT_ALIGNMENT);

        // --- kerangka wizard: tumpuk tiga bagian ---
        tumpukLangkah.setLayout(kartuLangkah);
        tumpukLangkah.add(bagian1(), "1");
        tumpukLangkah.add(bagian2(), "2");
        tumpukLangkah.add(bagian3(), "3");

        // --- kepala: judul bagian + bilah progres ---
        labelJudulBagian.setFont(Ui.font(16f, Font.BOLD));
        labelJudulBagian.setForeground(Ui.TEKS);
        labelJudulBagian.setMaximumSize(new Dimension(Integer.MAX_VALUE,
                labelJudulBagian.getPreferredSize().height));
        labelJudulBagian.setAlignmentX(Component.LEFT_ALIGNMENT);
        labelHint.setFont(Ui.font(12.5f));
        labelHint.setForeground(Ui.ABU_TEKS);
        labelHint.setMaximumSize(new Dimension(Integer.MAX_VALUE,
                labelHint.getPreferredSize().height));
        labelHint.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel kepala = new JPanel();
        kepala.setOpaque(false);
        kepala.setLayout(new BoxLayout(kepala, BoxLayout.Y_AXIS));
        kepala.add(labelJudulBagian);
        kepala.add(labelHint);
        kepala.add(Box.createVerticalStrut(10));
        kepala.add(progres);
        kepala.add(Box.createVerticalStrut(10));

        // --- isi tengah bergulir ---
        JScrollPane gulir = Ui.gulungBebas(tumpukLangkah);
        gulir.getViewport().setOpaque(true);
        gulir.getViewport().setBackground(Ui.ABU_LATAR);
        gulir.setHorizontalScrollBarPolicy(
                javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        // --- baris navigasi bawah ---
        tombolBatal.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                app.tampilkan("P002");
            }
        });
        tombolKembali.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                if (langkah > 1) {
                    langkah--;
                    tampilkanLangkah();
                }
            }
        });
        tombolLanjut.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                jalankan("memeriksa isian", new Tugas() {
                    @Override public void jalankan() {
                        validasiLangkah(langkah);
                        langkah++;
                        tampilkanLangkah();
                    }
                });
            }
        });
        tombolSimpan.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                kirim();
            }
        });

        JPanel bawah = Ui.barisAlatRataKanan(
                tombolBatal, tombolKembali, tombolLanjut, tombolSimpan);
        bawah.setOpaque(false);

        // PanelSelebar: lebar panel luar selalu mengikuti viewport
        // scroll luar, sehingga kepala & tombol bawah tidak terpotong.
        JPanel isi = new PanelSelebar();
        isi.setLayout(new BorderLayout(0, 12));
        isi.setOpaque(true);
        isi.setBackground(Ui.ABU_LATAR);
        isi.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        isi.add(kepala, BorderLayout.NORTH);
        isi.add(gulir, BorderLayout.CENTER);
        isi.add(bawah, BorderLayout.SOUTH);

        JScrollPane luar = Ui.gulungBebas(isi);
        luar.getViewport().setOpaque(true);
        luar.getViewport().setBackground(Ui.ABU_LATAR);
        luar.setHorizontalScrollBarPolicy(
                javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        add(luar, BorderLayout.CENTER);

        tampilkanLangkah();
    }

    /* ============================================================
     * PEMBANGUN TIGA BAGIAN
     * ============================================================ */

    /** Bagian 1 — identitas, semester, tujuan bergabung. */
    private JPanel bagian1() {
        JPanel kartu = Ui.kartu();
        kartu.setLayout(new BoxLayout(kartu, BoxLayout.Y_AXIS));
        kartu.setAlignmentX(Component.LEFT_ALIGNMENT);

        kartu.add(kepalaBagian("BAGIAN 1 DARI 3 · DATA DIRI & TUJUAN",
                "Kenalan dulu, yuk",
                "Data dirimu terisi otomatis dari akun Telkom University."));
        kartu.add(Box.createVerticalStrut(6));
        JPanel kotakIdentitas = new JPanel(new BorderLayout());
        kotakIdentitas.setOpaque(true);
        kotakIdentitas.setBackground(Ui.ABU_SOFT);
        kotakIdentitas.setBorder(BorderFactory.createCompoundBorder(
                new Ui.RoundBorder(Ui.ABU_GARIS, 12, 1),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)));
        kotakIdentitas.setAlignmentX(Component.LEFT_ALIGNMENT);
        kotakIdentitas.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        kotakIdentitas.add(labelIdentitas, BorderLayout.CENTER);
        kartu.add(kotakIdentitas);

        kartu.add(pertanyaan("Q1", "Berapa semester yang sedang kamu tempuh?"));
        kartu.add(comboSemester);
        kartu.add(pertanyaan("Q2", "Apa tujuan utamamu bergabung dengan UKM?"));
        kartu.add(barisOpsi(radioTujuan));
        kartu.add(Box.createVerticalStrut(4));
        return kartu;
    }

    /** Bagian 2 — kategori minat dari basis data. */
    private JPanel bagian2() {
        JPanel kartu = Ui.kartu();
        kartu.setLayout(new BoxLayout(kartu, BoxLayout.Y_AXIS));
        kartu.setAlignmentX(Component.LEFT_ALIGNMENT);

        kartu.add(kepalaBagian("BAGIAN 2 DARI 3 · MINAT BIDANG",
                "Pilih bidang kegiatan yang kamu minati",
                "Boleh memilih lebih dari satu. Minimal satu untuk melihat rekomendasi."));
        kartu.add(Box.createVerticalStrut(6));

        panelPilihan.setOpaque(false);
        panelPilihan.setLayout(new BoxLayout(panelPilihan, BoxLayout.Y_AXIS));
        panelPilihan.setAlignmentX(Component.LEFT_ALIGNMENT);
        kartu.add(panelPilihan);
        return kartu;
    }

    /** Bagian 3 — preferensi kegiatan & komitmen. */
    private JPanel bagian3() {
        JPanel kartu = Ui.kartu();
        kartu.setLayout(new BoxLayout(kartu, BoxLayout.Y_AXIS));
        kartu.setAlignmentX(Component.LEFT_ALIGNMENT);

        kartu.add(kepalaBagian("BAGIAN 3 DARI 3 · PREFERENSI KEGIATAN",
                "Seperti apa kegiatan yang cocok untukmu?",
                "Jawaban ini membantu UKM menawarkan aktivitas yang tepat."));
        kartu.add(pertanyaan("Q3",
                "Jenis kegiatan yang paling kamu sukai (boleh lebih dari satu)"));
        kartu.add(barisOpsi(cekKompetisi, cekLatihan, cekKepanitiaan, cekProyek));
        kartu.add(pertanyaan("Q4", "Komitmen waktu yang bisa kamu berikan per minggu?"));
        kartu.add(barisOpsi(radioKomitmen));
        kartu.add(pertanyaan("Q5", "Waktu latihan yang paling cocok dengan jadwalmu?"));
        kartu.add(comboWaktu);
        kartu.add(pertanyaan("Q6", "Apakah kamu bersedia mewakili kampus dalam lomba?"));
        kartu.add(barisOpsi(radioLomba));
        kartu.add(Box.createVerticalStrut(4));
        return kartu;
    }

    /* ============================================================
     * MUAT DATA & PREFILL
     * ============================================================ */

    @Override
    public void refresh(Object arg) throws java.sql.SQLException {
        panelPilihan.removeAll();
        panelPilihan.add(Ui.keadaanMemuat("Memuat pilihan minat…"));
        panelPilihan.revalidate();
        panelPilihan.repaint();
        TugasLatar.jalankan(null, "memuat pilihan minat",
                new java.util.concurrent.Callable<SurveyController.HasilIsian>() {
                    @Override public SurveyController.HasilIsian call() throws Exception {
                        return SurveyController.isian(app.sesi());
                    }
                },
                new TugasLatar.Hasil<SurveyController.HasilIsian>() {
                    @Override public void sukses(SurveyController.HasilIsian hasil) {
                        if (app.sesi().mahasiswa() != null) {
                            labelIdentitas.setText(
                                    "Nama: " + app.sesi().user().nama
                                    + "   ·   NIM: " + app.sesi().mahasiswa().nim
                                    + "   ·   " + app.sesi().mahasiswa().fakultas);
                        } else {
                            labelIdentitas.setText("Nama: " + app.sesi().user().nama);
                        }

                        panelPilihan.removeAll();
                        JPanel grid = new JPanel(new GridLayout(0, 2, 14, 14));
                        grid.setOpaque(false);
                        grid.setAlignmentX(Component.LEFT_ALIGNMENT);
                        for (Minat m : hasil.daftarMinat) {
                            grid.add(kartuMinat(m,
                                    hasil.dipilih.contains(Integer.valueOf(m.minatId))));
                        }
                        panelPilihan.add(grid);
                        panelPilihan.revalidate();
                        panelPilihan.repaint();

                        try {
                            isiPrefill(SurveyController.jawabanLanjutan(app.sesi()));
                        } catch (Exception diabaikan) { }
                        tampilkanLangkah();
                    }
                    @Override public void galat(Exception e) {
                        tangani("memuat pilihan minat", e);
                    }
                });
    }

    /** Isi ulang jawaban bagian 1 & 3 dari data tersimpan (jika ada). */
    private void isiPrefill(JawabanSurvey j) {
        if (j == null) return;
        if (j.semester != null && j.semester.intValue() >= 1
                && j.semester.intValue() < comboSemester.getItemCount()) {
            comboSemester.setSelectedIndex(j.semester.intValue());
        }
        pilihRadio(grupTujuan, j.tujuan);
        centang(cekKompetisi, j.jenisKegiatan, "Kompetisi");
        centang(cekLatihan, j.jenisKegiatan, "Latihan");
        centang(cekKepanitiaan, j.jenisKegiatan, "Kepanitiaan");
        centang(cekProyek, j.jenisKegiatan, "Proyek");
        pilihRadio(grupKomitmen, j.komitmenWaktu);
        if (j.waktuLatihan != null) {
            comboWaktu.setSelectedItem(j.waktuLatihan);
        }
        pilihRadio(grupLomba, j.kesediaanLomba);
    }

    /* ============================================================
     * NAVIGASI & VALIDASI WIZARD
     * ============================================================ */

    /**
     * Pindah ke langkah tertentu tanpa validasi — khusus alat
     * tangkapan layar/pengujian (paksa tampil satu bagian).
     */
    public void paksaLangkah(int nomor) {
        langkah = Math.max(1, Math.min(3, nomor));
        tampilkanLangkah();
    }

    /** Sinkronkan kartu aktif, progres, dan tombol navigasi. */
    private void tampilkanLangkah() {
        kartuLangkah.show(tumpukLangkah, String.valueOf(langkah));
        String judul;
        String hint;
        if (langkah == 1) {
            judul = "Langkah 1 dari 3 — Data Diri & Tujuan";
            hint = "Lengkapi isian di bawah, lalu tekan Lanjut.";
        } else if (langkah == 2) {
            judul = "Langkah 2 dari 3 — Minat Bidang";
            hint = "Centang bidang kegiatan yang kamu minati (minimal satu).";
        } else {
            judul = "Langkah 3 dari 3 — Preferensi Kegiatan";
            hint = "Isi preferensimu, lalu tekan Lihat Rekomendasi.";
        }
        labelJudulBagian.setText(judul);
        labelHint.setText(hint);
        tombolKembali.setVisible(langkah > 1);
        tombolLanjut.setVisible(langkah < 3);
        tombolSimpan.setVisible(langkah == 3);
        progres.repaint();
    }

    /** Validasi isian langkah aktif sebelum berpindah/menyimpan. */
    private void validasiLangkah(int l) {
        if (l == 1) {
            if (comboSemester.getSelectedIndex() <= 0
                    || teksTerpilih(grupTujuan) == null) {
                throw new GalatBisnis(
                        "Lengkapi Bagian 1: pilih semester dan tujuan utamamu.");
            }
        } else if (l == 2) {
            java.util.List<Integer> pilihan = new java.util.ArrayList<Integer>();
            kumpulkan(panelPilihan, pilihan);
            if (pilihan.isEmpty()) {
                throw new GalatBisnis(
                        "Pilih minimal satu minat untuk melihat rekomendasi.");
            }
        } else {
            String jenis = jenisKegiatanTerpilih();
            if (jenis.isEmpty() || teksTerpilih(grupKomitmen) == null
                    || comboWaktu.getSelectedIndex() <= 0
                    || teksTerpilih(grupLomba) == null) {
                throw new GalatBisnis(
                        "Lengkapi Bagian 3: jenis kegiatan, komitmen waktu, "
                        + "waktu latihan, dan kesediaan lomba.");
            }
        }
    }

    /* ============================================================
     * KIRIM
     * ============================================================ */

    private void kirim() {
        jalankan("menyimpan jawaban survey", new Tugas() {
            @Override public void jalankan() throws Exception {
                validasiLangkah(3);
                java.util.List<Integer> pilihan = new java.util.ArrayList<Integer>();
                kumpulkan(panelPilihan, pilihan);
                int[] ids = new int[pilihan.size()];
                for (int i = 0; i < ids.length; i++) {
                    ids[i] = pilihan.get(i).intValue();
                }
                Integer semester = comboSemester.getSelectedIndex() <= 0
                        ? null
                        : Integer.valueOf(comboSemester.getSelectedIndex());
                JawabanSurvey lanjutan = new JawabanSurvey(
                        semester,
                        teksTerpilih(grupTujuan),
                        jenisKegiatanTerpilih(),
                        teksTerpilih(grupKomitmen),
                        String.valueOf(comboWaktu.getSelectedItem()),
                        teksTerpilih(grupLomba));
                SurveyController.simpanJawaban(app.sesi(), ids, lanjutan);
                app.setFlash("sukses",
                        "Survey berhasil disimpan. Berikut rekomendasi UKM untuk Anda.");
                app.tampilkan("P014");
            }
        });
    }

    /** Gabungkan checkbox jenis kegiatan menjadi teks dipisah koma. */
    private String jenisKegiatanTerpilih() {
        StringBuilder sb = new StringBuilder();
        JCheckBox[] semua = { cekKompetisi, cekLatihan, cekKepanitiaan, cekProyek };
        for (JCheckBox c : semua) {
            if (c.isSelected()) {
                if (sb.length() > 0) sb.append(", ");
                sb.append(c.getText());
            }
        }
        return sb.toString();
    }

    /* ============================================================
     * KOMPONEN & BANTU
     * ============================================================ */

    /** Panel yang lebarnya selalu mengikuti viewport (anti-scroll horizontal). */
    private static class PanelSelebar extends JPanel
            implements javax.swing.Scrollable {
        private static final long serialVersionUID = 1L;

        PanelSelebar() {
            setOpaque(false);
        }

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

    /** Bilah progres tiga segmen bergaya pil. */
    private class PanelProgres extends JPanel {
        private static final long serialVersionUID = 1L;

        PanelProgres() {
            setOpaque(false);
            setPreferredSize(new Dimension(0, 44));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            setAlignmentX(Component.LEFT_ALIGNMENT);
        }

        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            int jarak = 8;
            int lebar = Math.max(60,
                    (w - jarak * (NAMA_BAGIAN.length - 1)) / NAMA_BAGIAN.length);
            g2.setFont(Ui.font(12.5f, Font.BOLD));
            FontMetrics fm = g2.getFontMetrics();
            for (int i = 0; i < NAMA_BAGIAN.length; i++) {
                int x = i * (lebar + jarak);
                boolean aktif = (i + 1) <= langkah;
                boolean saatIni = (i + 1) == langkah;
                if (aktif) {
                    g2.setColor(saatIni ? Ui.MERAH_TELKOM : Ui.MERAH_TERANG);
                    g2.fillRoundRect(x, 0, lebar - 1, h - 1, h, h);
                } else {
                    g2.setColor(Ui.MERAH_LATAR);
                    g2.fillRoundRect(x, 0, lebar - 1, h - 1, h, h);
                    g2.setColor(Ui.ABU_GARIS);
                    g2.drawRoundRect(x, 0, lebar - 1, h - 1, h, h);
                }
                g2.setColor(aktif ? Ui.PUTIH : Ui.ABU_TEKS);
                String label = NAMA_BAGIAN[i];
                g2.drawString(label,
                        x + (lebar - fm.stringWidth(label)) / 2,
                        (h + fm.getAscent() - fm.getDescent()) / 2 - 1);
            }
            g2.dispose();
        }
    }

    /** Kepala bagian: chip label + judul + deskripsi. */
    private JPanel kepalaBagian(String chip, String judul, String deskripsi) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel c = Ui.chip(chip, Ui.MERAH_TELKOM);
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(c);
        p.add(Box.createVerticalStrut(6));

        JLabel j = Ui.judul(judul, 17f);
        j.setMaximumSize(new Dimension(Integer.MAX_VALUE,
                j.getPreferredSize().height));
        j.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(j);
        p.add(Box.createVerticalStrut(3));

        JLabel d = Ui.teks(deskripsi);
        d.setFont(Ui.font(12.5f));
        d.setForeground(Ui.ABU_TEKS);
        d.setMaximumSize(new Dimension(Integer.MAX_VALUE,
                d.getPreferredSize().height));
        d.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(d);
        p.add(Box.createVerticalStrut(6));
        return p;
    }

    /** Label pertanyaan bernomor. */
    private JLabel pertanyaan(String nomor, String teks) {
        JLabel l = new JLabel(nomor + ".  " + teks);
        l.setFont(Ui.font(14f, Font.BOLD));
        l.setForeground(Ui.TEKS);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        l.setBorder(BorderFactory.createEmptyBorder(10, 0, 5, 0));
        return l;
    }

    /** Grid dua kolom untuk pilihan (radio/checkbox). */
    private JPanel barisOpsi(Component... opsi) {
        JPanel grid = new JPanel(new GridLayout(0, 1, 8, 8));
        grid.setOpaque(false);
        grid.setAlignmentX(Component.LEFT_ALIGNMENT);
        for (Component c : opsi) grid.add(c);
        grid.setMaximumSize(new Dimension(Integer.MAX_VALUE,
                grid.getPreferredSize().height));
        return grid;
    }

    /** Radio besar bergaya aplikasi; teks juga menjadi action command. */
    private static JRadioButton[] radio(ButtonGroup grup, String... teks) {
        JRadioButton[] r = new JRadioButton[teks.length];
        for (int i = 0; i < teks.length; i++) {
            r[i] = new JRadioButton(teks[i]);
            r[i].setFont(Ui.font(13.5f));
            r[i].setOpaque(true);
            r[i].setBackground(Ui.PUTIH);
            r[i].setFocusPainted(false);
            r[i].setActionCommand(teks[i]);
            r[i].setPreferredSize(new Dimension(0, 36));
            r[i].setMinimumSize(new Dimension(0, 36));
            r[i].setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
            r[i].setBorder(BorderFactory.createCompoundBorder(
                    new Ui.RoundBorder(Ui.ABU_GARIS, 10, 1),
                    BorderFactory.createEmptyBorder(6, 12, 6, 12)));
            final JRadioButton rr = r[i];
            rr.addChangeListener(new javax.swing.event.ChangeListener() {
                public void stateChanged(javax.swing.event.ChangeEvent e) {
                    rr.setBackground(rr.isSelected() ? Ui.MERAH_LATAR : Ui.PUTIH);
                    rr.repaint();
                }
            });
            grup.add(r[i]);
        }
        return r;
    }

    /** Checkbox besar bergaya aplikasi. */
    private static JCheckBox cekBesar(String teks) {
        JCheckBox c = new JCheckBox(teks);
        c.setFont(Ui.font(13.5f));
        c.setOpaque(true);
        c.setBackground(Ui.PUTIH);
        c.setFocusPainted(false);
        c.setPreferredSize(new Dimension(0, 36));
        c.setMinimumSize(new Dimension(0, 36));
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        c.setBorder(BorderFactory.createCompoundBorder(
                new Ui.RoundBorder(Ui.ABU_GARIS, 10, 1),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)));
        final JCheckBox cc = c;
        cc.addChangeListener(new javax.swing.event.ChangeListener() {
            public void stateChanged(javax.swing.event.ChangeEvent e) {
                cc.setBackground(cc.isSelected() ? Ui.MERAH_LATAR : Ui.PUTIH);
                cc.repaint();
            }
        });
        return c;
    }

    /** Teks opsi terpilih dari grup radio, atau null bila kosong. */
    private static String teksTerpilih(ButtonGroup grup) {
        if (grup.getSelection() == null) return null;
        return grup.getSelection().getActionCommand();
    }

    /** Pilih radio yang action command-nya cocok dengan teks tersimpan. */
    private static void pilihRadio(ButtonGroup grup, String teks) {
        if (teks == null) return;
        java.util.Enumeration<javax.swing.AbstractButton> e = grup.getElements();
        while (e.hasMoreElements()) {
            javax.swing.AbstractButton b = e.nextElement();
            if (teks.equals(b.getActionCommand())) {
                b.setSelected(true);
                return;
            }
        }
    }

    /** Centang checkbox bila teks tersimpan memuat kata kunci. */
    private static void centang(JCheckBox c, String tersimpan, String kunci) {
        c.setSelected(tersimpan != null && tersimpan.contains(kunci));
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

    /** Rekursif mengumpulkan checkbox minat yang tercentang. */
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
