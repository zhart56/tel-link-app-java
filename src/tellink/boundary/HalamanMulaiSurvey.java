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
import javax.swing.JScrollPane;

/**
 * Boundary: HalamanMulaiSurvey (P012) — pengantar survey minat
 * (UC #5; FR-06).
 */
public class HalamanMulaiSurvey extends Layar {

    private static final long serialVersionUID = 1L;

    public HalamanMulaiSurvey(Aplikasi app) {
        super(app, "P012", "Survey Minat — Mulai");

        JPanel kartu = Ui.kartu();
        kartu.setLayout(new BoxLayout(kartu, BoxLayout.Y_AXIS));
        kartu.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel ikon = new JLabel();
        ikon.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        ikon.setFont(Ui.font(30f));
        ikon.setForeground(Ui.MERAH_TELKOM);
        ikon.setPreferredSize(new Dimension(48, 48));
        ikon.setMaximumSize(new Dimension(48, 48));
        ikon.setAlignmentX(Component.CENTER_ALIGNMENT);
        // kilau digambar sendiri (glyph ✦ tidak ada di Segoe UI)
        java.awt.Component kilau = Ui.ikonKilau(Ui.MERAH_TELKOM, 40);
        ikon.setLayout(new java.awt.BorderLayout());
        ikon.add(kilau, java.awt.BorderLayout.CENTER);
        kartu.add(ikon);
        kartu.add(Box.createVerticalStrut(8));

        JLabel judul = Ui.judul("Temukan UKM yang Tepat Untukmu!", 19f);
        judul.setAlignmentX(Component.CENTER_ALIGNMENT);
        kartu.add(judul);
        kartu.add(Box.createVerticalStrut(8));

        JLabel teks = Ui.teksBungkus(
                "Survei singkat ini memetakan minat Anda ke bidang kegiatan UKM yang "
                + "tersedia. Pilih kategori yang paling sesuai, dan sistem akan "
                + "memberikan rekomendasi UKM Telkom University untuk Anda "
                + "(pencocokan berbasis aturan, FR-06).", 420);
        teks.setForeground(Ui.ABU_TEKS);
        teks.setAlignmentX(Component.CENTER_ALIGNMENT);
        kartu.add(teks);
        kartu.add(Box.createVerticalStrut(18));

        // tiga langkah
        JPanel langkah = new JPanel(new java.awt.GridLayout(1, 3, 12, 12));
        langkah.setOpaque(false);
        langkah.setAlignmentX(Component.CENTER_ALIGNMENT);
        langkah.add(kartuLangkah("1", "Pilih minat",
                "Centang bidang kegiatan yang Anda minati."));
        langkah.add(kartuLangkah("2", "Kami cocokkan",
                "Sistem membandingkan minat dengan bidang UKM."));
        langkah.add(kartuLangkah("3", "Dapatkan rekomendasi",
                "Lihat daftar UKM yang paling relevan untuk Anda."));
        kartu.add(langkah);
        kartu.add(Box.createVerticalStrut(20));

        JButton mulai = Ui.tombol("Mulai Survey");
        mulai.setAlignmentX(Component.CENTER_ALIGNMENT);
        mulai.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                app.tampilkan("P013");
            }
        });
        kartu.add(mulai);

        JPanel tengah = new JPanel(new BorderLayout());
        tengah.setBackground(Ui.ABU_LATAR);
        tengah.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        tengah.add(kartu, BorderLayout.NORTH);
        add(tengah, BorderLayout.CENTER);
    }

    /** Kartu kecil satu langkah survey. */
    private JPanel kartuLangkah(String nomor, String judul, String keterangan) {
        JPanel p = Ui.kartu();
        p.setOpaque(false);
        p.setBackground(Ui.ABU_SOFT);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));

        JLabel n = Ui.teks(nomor);
        n.setFont(Ui.font(20f, Font.BOLD));
        n.setForeground(Ui.MERAH_MUDA);
        p.add(n);
        p.add(Box.createVerticalStrut(4));
        JLabel j = Ui.teks(judul);
        j.setFont(Ui.font(12.5f, Font.BOLD));
        p.add(j);
        p.add(Box.createVerticalStrut(4));
        JLabel k = Ui.teksBungkus(keterangan, 180);
        k.setFont(Ui.font(11f));
        k.setForeground(Ui.ABU_TEKS);
        p.add(k);
        return p;
    }
}
