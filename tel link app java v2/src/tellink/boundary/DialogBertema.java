package tellink.boundary;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

/**
 * Dialog bertema Tel-Link — pengganti JOptionPane di lapisan boundary.
 *
 * <p>Semua dialog memakai palet yang sama, satu tombol aman terfokus untuk
 * aksi destruktif, Esc = batal, Enter mengikuti fokus aman.</p>
 */
public final class DialogBertema {

    private DialogBertema() { }

    private static JDialog buatDialog(Component parent, String judul) {
        Window w = (parent == null) ? null : SwingUtilities.getWindowAncestor(parent);
        JDialog d = new JDialog(w, judul, JDialog.ModalityType.APPLICATION_MODAL);
        d.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        return d;
    }

    /** Pesan sukses singkat. */
    public static void pesanSukses(Component parent, String pesan) {
        tampilkanPesan(parent, "Berhasil", pesan, Ui.HIJAU, Ui.HIJAU_MUDA, "OK");
    }

    /** Pesan galat / peringatan. */
    public static void pesanGagal(Component parent, String pesan) {
        tampilkanPesan(parent, "Gagal", pesan, Ui.MERAH_MUDA, Ui.MERAH_LATAR, "Tutup");
    }

    /** Pesan peringatan (GalatBisnis). */
    public static void pesanPeringatan(Component parent, String pesan) {
        tampilkanPesan(parent, "Perhatian", pesan, Ui.KUNING_TUA, Ui.KUNING_MUDA, "OK");
    }

    private static void tampilkanPesan(Component parent, String judul, String pesan,
            Color warna, Color latar, String labelTombol) {
        final JDialog d = buatDialog(parent, judul);
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Ui.PUTIH);
        root.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        atas.setOpaque(false);
        JLabel titik = new JLabel(" ");
        titik.setOpaque(true);
        titik.setBackground(warna);
        titik.setPreferredSize(new Dimension(10, 10));
        atas.add(titik);
        JLabel lblJudul = new JLabel(judul);
        lblJudul.setFont(Ui.font(15f, Font.BOLD));
        lblJudul.setForeground(Ui.TEKS);
        atas.add(lblJudul);
        root.add(atas, BorderLayout.NORTH);

        JLabel isi = new JLabel("<html><div style='width:360px'>" + escape(pesan) + "</div></html>");
        isi.setFont(Ui.font(13f));
        isi.setForeground(Ui.TEKS);
        isi.setBorder(BorderFactory.createEmptyBorder(12, 0, 12, 0));
        root.add(isi, BorderLayout.CENTER);

        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bawah.setOpaque(false);
        JButton ok = Ui.tombol(labelTombol);
        ok.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) { d.dispose(); }
        });
        bawah.add(ok);
        root.add(bawah, BorderLayout.SOUTH);

        d.setContentPane(root);
        d.pack();
        d.setLocationRelativeTo(parent);
        d.getRootPane().setDefaultButton(ok);
        // Esc = batal/tutup
        d.getRootPane().registerKeyboardAction(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) { d.dispose(); }
        }, javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_ESCAPE, 0),
                javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW);
        d.setVisible(true);
    }

    /** Konfirmasi sederhana. Kembalikan true bila pengguna menyetujui. */
    public static boolean konfirmasi(Component parent, String judul, String isi,
            String labelPositif, boolean destruktif) {
        final boolean[] hasil = new boolean[] { false };
        final JDialog d = buatDialog(parent, judul);
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Ui.PUTIH);
        root.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JLabel lblJudul = new JLabel(judul);
        lblJudul.setFont(Ui.font(15f, Font.BOLD));
        lblJudul.setForeground(Ui.TEKS);
        lblJudul.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        root.add(lblJudul, BorderLayout.NORTH);

        JLabel isiLbl = new JLabel("<html><div style='width:380px'>" + escape(isi) + "</div></html>");
        isiLbl.setFont(Ui.font(13f));
        isiLbl.setForeground(Ui.TEKS);
        root.add(isiLbl, BorderLayout.CENTER);

        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bawah.setOpaque(false);
        JButton batal = Ui.tombolSekunder("Batal");
        JButton positif = destruktif ? Ui.tombolNetral(labelPositif) : Ui.tombol(labelPositif);
        if (destruktif) {
            // tombol bahaya: merah solid
            positif = new Ui.TombolModern(labelPositif, Ui.MERAH_MUDA, Ui.PUTIH, true);
        }
        batal.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) { d.dispose(); }
        });
        positif.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) { hasil[0] = true; d.dispose(); }
        });
        // default focus aman = Batal untuk aksi destruktif
        if (destruktif) {
            bawah.add(positif);
            bawah.add(batal);
            d.getRootPane().setDefaultButton(batal);
        } else {
            bawah.add(batal);
            bawah.add(positif);
            d.getRootPane().setDefaultButton(positif);
        }
        root.add(bawah, BorderLayout.SOUTH);

        d.setContentPane(root);
        d.pack();
        d.setLocationRelativeTo(parent);
        d.getRootPane().registerKeyboardAction(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) { d.dispose(); }
        }, javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_ESCAPE, 0),
                javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW);
        // Enter mengikuti default button
        d.setVisible(true);
        return hasil[0];
    }

    /** Konfirmasi dua lapis (untuk aksi berbahaya admin). */
    public static boolean konfirmasiDuaLapis(Component parent, String judul, String isi) {
        if (!konfirmasi(parent, judul, isi, "Lanjut", true)) return false;
        return konfirmasi(parent, "Konfirmasi ulang", "Apakah Anda yakin? Tindakan ini tidak dapat dibatalkan.", "Ya, lanjutkan", true);
    }

    /**
     * Dialog input teks area bertema. Mengembalikan teks yang divalidasi,
     * atau null bila dibatalkan / tidak valid.
     */
    public static String inputArea(Component parent, String judul, String label,
            int minLen, int maxLen) {
        final javax.swing.JTextArea area = Ui.area(6, 32);
        javax.swing.JScrollPane gulir = new javax.swing.JScrollPane(area);
        gulir.setPreferredSize(new java.awt.Dimension(430, 165));

        JPanel isiDialog = new JPanel(new java.awt.BorderLayout(0, 8));
        isiDialog.setOpaque(false);
        isiDialog.add(new javax.swing.JLabel(label), java.awt.BorderLayout.NORTH);
        isiDialog.add(gulir, java.awt.BorderLayout.CENTER);

        final String[] hasil = new String[] { null };
        final JDialog d = buatDialog(parent, judul);
        JPanel root = new JPanel(new java.awt.BorderLayout());
        root.setBackground(Ui.PUTIH);
        root.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        JLabel lblJudul = new JLabel(judul);
        lblJudul.setFont(Ui.font(15f, Font.BOLD));
        lblJudul.setForeground(Ui.TEKS);
        lblJudul.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        root.add(lblJudul, java.awt.BorderLayout.NORTH);
        root.add(isiDialog, java.awt.BorderLayout.CENTER);

        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bawah.setOpaque(false);
        JButton batal = Ui.tombolSekunder("Batal");
        JButton ok = Ui.tombol("OK");
        batal.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) { d.dispose(); }
        });
        ok.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                String alasan = area.getText() == null ? "" : area.getText().trim();
                if (alasan.length() < minLen) {
                    DialogBertema.pesanPeringatan(d, "Alasan wajib diisi minimal "
                            + minLen + " karakter.");
                    return;
                }
                if (alasan.length() > maxLen) {
                    DialogBertema.pesanPeringatan(d, "Alasan maksimal " + maxLen
                            + " karakter.");
                    return;
                }
                hasil[0] = alasan;
                d.dispose();
            }
        });
        bawah.add(batal);
        bawah.add(ok);
        root.add(bawah, java.awt.BorderLayout.SOUTH);
        d.setContentPane(root);
        d.pack();
        d.setLocationRelativeTo(parent);
        d.getRootPane().setDefaultButton(ok);
        d.getRootPane().registerKeyboardAction(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) { d.dispose(); }
        }, javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_ESCAPE, 0),
                javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW);
        d.setVisible(true);
        return hasil[0];
    }

    /**
     * Dialog pilihan (pengganti showOptionDialog). Mengembalikan indeks opsi
     * yang dipilih, atau -1 bila ditutup.
     */
    public static int pilihan(Component parent, String judul, String pesan,
            String[] opsi, int defaultIndex) {
        final int[] hasil = new int[] { -1 };
        final JDialog d = buatDialog(parent, judul);
        JPanel root = new JPanel(new java.awt.BorderLayout());
        root.setBackground(Ui.PUTIH);
        root.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        JLabel lblJudul = new JLabel(judul);
        lblJudul.setFont(Ui.font(15f, Font.BOLD));
        lblJudul.setForeground(Ui.TEKS);
        lblJudul.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        root.add(lblJudul, java.awt.BorderLayout.NORTH);
        JLabel isi = new JLabel("<html><div style='width:360px'>"
                + escape(pesan) + "</div></html>");
        isi.setFont(Ui.font(13f));
        isi.setForeground(Ui.TEKS);
        root.add(isi, java.awt.BorderLayout.CENTER);

        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bawah.setOpaque(false);
        for (int i = 0; i < opsi.length; i++) {
            final int idx = i;
            JButton b = (i == opsi.length - 1) ? Ui.tombolSekunder(opsi[i])
                    : Ui.tombol(opsi[i]);
            b.addActionListener(new java.awt.event.ActionListener() {
                public void actionPerformed(java.awt.event.ActionEvent e) {
                    hasil[0] = idx;
                    d.dispose();
                }
            });
            bawah.add(b);
        }
        root.add(bawah, java.awt.BorderLayout.SOUTH);
        d.setContentPane(root);
        d.pack();
        d.setLocationRelativeTo(parent);
        d.getRootPane().registerKeyboardAction(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) { d.dispose(); }
        }, javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_ESCAPE, 0),
                javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW);
        d.setVisible(true);
        return hasil[0];
    }

    private static String escape(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\n", "<br>");
    }
}
