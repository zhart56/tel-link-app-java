package tellink.boundary;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.AbstractBorder;
import javax.swing.border.Border;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

import tellink.util.Format;

/**
 * Ui — design system bersama seluruh layar P001–P017.
 *
 * <p>Tujuan: tampilan yang modern, bersih, dan enak dibaca (NFR-04),
 * intuitif (NFR-05), serta tetap memakai dominasi merah khas Telkom
 * University (NFR-06).</p>
 *
 * <p>Seluruh komponen digambar sendiri (round-rect, gradien, shadow)
 * agar tampilan konsisten di semua operating system dan look and feel.</p>
 */
public final class Ui {

    /* ============================================================
     * PALET WARNA
     *
     * Diambil langsung dari token CSS referensi "RuangUKM Dashboard"
     * (index.css): --bg #FFF5F5, --surface #FFFFFF, --line #FECACA,
     * --primary #DC2626, --primary-dark #B91C1C, --text #1F2937,
     * --muted #6B7280. Sidebar memakai gradasi
     * linear-gradient(180deg,#991B1B,#DC2626 55%,#F43F5E).
     * ============================================================ */

    /** Merah utama (--primary) #DC2626. */
    public static final Color MERAH_TELKOM = new Color(0xDC, 0x26, 0x26);
    /** Merah aksi (tombol) — sama dengan primary. */
    public static final Color MERAH_MUDA = new Color(0xDC, 0x26, 0x26);
    /** Merah gelap (--primary-dark) #B91C1C — teks/aksen di atas latar terang. */
    public static final Color MERAH_GELAP = new Color(0xB9, 0x1C, 0x1C);
    /** Merah terang #F43F5E (bagian bawah gradasi sidebar). */
    public static final Color MERAH_TERANG = new Color(0xF4, 0x3F, 0x5E);
    /** Merah paling gelap #991B1B (bagian atas gradasi sidebar). */
    public static final Color MERAH_PEKAT = new Color(0x99, 0x1B, 0x1B);
    /** Alias lama — gradasi sidebar memakai MERAH_PEKAT. */
    public static final Color MERAH_SIDEBAR = MERAH_PEKAT;

    /** Lebar sidebar navigasi. */
    public static final int LEBAR_SIDEBAR = 272;

    /* ============================================================
     * TOKEN SPASI (kelipatan 4)
     * ============================================================ */
    public static final int RUANG_4 = 4;
    public static final int RUANG_8 = 8;
    public static final int RUANG_12 = 12;
    public static final int RUANG_16 = 16;
    public static final int RUANG_20 = 20;
    public static final int RUANG_24 = 24;
    public static final int RUANG_32 = 32;
    public static final int RUANG_40 = 40;

    /* ============================================================
     * TOKEN RADIUS
     * ============================================================ */
    public static final int RADIUS_KARTU = 24;
    public static final int RADIUS_INPUT = 12;
    public static final int RADIUS_PANEL = 16;
    public static final int RADIUS_CHIP = 999;

    /** Tinggi baku semua kolom input (publik). */
    public static final int TINGGI_INPUT = 42;

    /** Warna latar aplikasi. */
    public static final Color ABU_LATAR = new Color(0xFF, 0xF5, 0xF5);
    /** Latar kartu alternatif / baris tabel (--surface-2) #FEF2F2. */
    public static final Color ABU_SOFT = new Color(0xFE, 0xF2, 0xF2);
    /** Garis pembatas merah muda (--line) #FECACA. */
    public static final Color ABU_GARIS = new Color(0xFE, 0xCA, 0xCA);
    /** Teks sekunder (--muted) #6B7280. */
    public static final Color ABU_TEKS = new Color(0x6B, 0x72, 0x80);
    /** Teks redup #9CA3AF. */
    public static final Color ABU_LEMBUT = new Color(0x9C, 0xA3, 0xAF);

    /** Teks utama (--text) #1F2937. */
    public static final Color TEKS = new Color(0x1F, 0x29, 0x37);
    /** Putih (--surface). */
    public static final Color PUTIH = Color.WHITE;

    /** Hijau sukses. */
    public static final Color HIJAU = new Color(0x2E, 0x7D, 0x32);
    /** Latar hijau lembut. */
    public static final Color HIJAU_MUDA = new Color(0xE8, 0xF5, 0xE9);
    /** Kuning peringatan. */
    public static final Color KUNING_TUA = new Color(0xB2, 0x6A, 0x00);
    /** Latar kuning lembut. */
    public static final Color KUNING_MUDA = new Color(0xFF, 0xF3, 0xE0);
    /** Latar merah lembut (--primary-soft / --amber-soft) #FEF2F2. */
    public static final Color MERAH_LATAR = new Color(0xFE, 0xF2, 0xF2);
    /** Merah sangat muda untuk hover ringan #FEE2E2. */
    public static final Color MERAH_VERY_MUDA = new Color(0xFE, 0xE2, 0xE2);

    /* ============================================================
     * TIPOGRAFI
     * ============================================================ */

    private static final String[] FONT_CANDIDATE = {
        "Segoe UI", "Inter", "Roboto", "Helvetica Neue", "Arial"
    };

    private static String namaFont;
    private static int gayaFont;

    static {
        try {
            namaFont = null;
            for (String nama : FONT_CANDIDATE) {
                if (GraphicsEnvironment.getLocalGraphicsEnvironment()
                        .getAvailableFontFamilyNames().length > 0) {
                    java.util.Set<String> tersedia = new java.util.HashSet<String>();
                    for (String f : GraphicsEnvironment.getLocalGraphicsEnvironment()
                            .getAvailableFontFamilyNames()) {
                        tersedia.add(f.toLowerCase());
                    }
                    if (tersedia.contains(nama.toLowerCase())) {
                        namaFont = nama;
                        break;
                    }
                }
            }
            if (namaFont == null) namaFont = Font.SANS_SERIF;
        } catch (Throwable diabaikan) {
            namaFont = Font.SANS_SERIF;
        }
    }

    private Ui() { }

    /** Font dasar aplikasi. */
    public static Font font(float ukuran) {
        return font(ukuran, Font.PLAIN);
    }

    /** Font dasar aplikasi dengan gaya tertentu (PLAIN/BOLD). */
    public static Font font(float ukuran, int gaya) {
        return new Font(namaFont, gaya, Math.round(ukuran));
    }

    /* ============================================================
     * KOMPONEN DASAR
     * ============================================================ */

    /**
     * Pita judul dengan gradasi merah — kepala setiap layar.
     */
    public static JPanel pita(String judul, String subjudul) {
        return new PanelGradien(
                new Color(0xC6, 0x28, 0x28), MERAH_GELAP,
                BorderFactory.createEmptyBorder(14, 20, 14, 20));
    }

    /** Tombol utama merah membulat. */
    public static JButton tombol(String teks) {
        return new TombolModern(teks, MERAH_MUDA, PUTIH, true);
    }

    /** Tombol sekunder (putih bergaris merah). */
    public static JButton tombolSekunder(String teks) {
        return new TombolModern(teks, PUTIH, MERAH_TELKOM, false);
    }

    /** Tombol netral (abu terang). */
    public static JButton tombolNetral(String teks) {
        return new TombolModern(teks, new Color(0xEF, 0xF1, 0xF4),
                new Color(0x3C, 0x42, 0x4A), true);
    }

    /** Tombol navigasi pada bilah sisi (transparan, rata kiri). */
    public static JButton tombolNavigasi(String teks) {
        TombolModern b = new TombolModern(teks, new Color(0x00, 0x00, 0x00, 0),
                new Color(0xFF, 0xE3, 0xE3), false);
        b.setTanpaBorder(true);
        b.setHorizontalAlignment(JButton.LEFT);
        b.setFont(font(12.5f, Font.BOLD));
        b.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setOpaque(false);
        return b;
    }

    /** Kartu putih membulat dengan bayangan lembut. */
    public static JPanel kartu() {
        return new KartuPanel();
    }

    /** Kartu angka statistik (P003/P015). */
    public static JPanel kartuAngka(int nilai, String keterangan) {
        return kartuAngka(String.valueOf(nilai), keterangan);
    }

    /** Kartu angka statistik dengan nilai teks (mis. "94%"). */
    public static JPanel kartuAngka(String nilai, String keterangan) {
        KartuPanel p = new KartuPanel();
        p.setLayout(new javax.swing.BoxLayout(p, javax.swing.BoxLayout.Y_AXIS));
        JLabel angka = new JLabel(nilai == null ? "-" : nilai);
        angka.setFont(font(28f, Font.BOLD));
        angka.setForeground(MERAH_TELKOM);
        angka.setAlignmentX(JLabel.CENTER_ALIGNMENT);
        p.add(angka);
        p.add(strutVertikal(4));
        JLabel ket = new JLabel(keterangan);
        ket.setFont(font(11.5f));
        ket.setForeground(ABU_TEKS);
        ket.setAlignmentX(JLabel.CENTER_ALIGNMENT);
        ket.setHorizontalAlignment(JLabel.CENTER);
        p.add(ket);
        return p;
    }

    /** Chip status berwarna. */
    public static JLabel chip(String teks, Color warna) {
        JLabel l = new ChipBulat(warna);
        l.setText(teks);
        l.setFont(font(11f, Font.BOLD));
        l.setForeground(PUTIH);
        l.setOpaque(false);
        l.setBorder(BorderFactory.createEmptyBorder(4, 11, 4, 11));
        l.setAlignmentX(JLabel.LEFT_ALIGNMENT);
        return l;
    }

    /** Label pil: latar membulat penuh, bukan kotak opaque. */
    private static class ChipBulat extends JLabel {
        private static final long serialVersionUID = 1L;
        private final Color isi;

        ChipBulat(Color isi) {
            this.isi = isi;
            setOpaque(false);
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(isi);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1,
                    getHeight(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Warna chip sesuai status (padanan versi lama). */
    public static Color warnaStatus(String status) {
        if (status == null) return ABU_LEMBUT;
        if ("Diterima".equals(status) || "Aktif".equals(status) || "Selesai".equals(status)) {
            return HIJAU;
        }
        if ("Ditolak".equals(status) || "Nonaktif".equals(status)) return MERAH_MUDA;
        if ("Menunggu Verifikasi".equals(status) || "Terjadwal".equals(status)) return KUNING_TUA;
        return ABU_LEMBUT;
    }

    /** Latar lembut sesuai status (untuk kartu / baris tabel). */
    public static Color warnaLatarStatus(String status) {
        if ("Diterima".equals(status) || "Aktif".equals(status) || "Selesai".equals(status)) {
            return HIJAU_MUDA;
        }
        if ("Ditolak".equals(status) || "Nonaktif".equals(status)) return MERAH_LATAR;
        if ("Menunggu Verifikasi".equals(status) || "Terjadwal".equals(status)) return KUNING_MUDA;
        return ABU_SOFT;
    }

    /** Label kecil abu di atas input. */
    public static JLabel labelKecil(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(font(11.5f, Font.BOLD));
        l.setForeground(ABU_TEKS);
        return l;
    }

    /**
     * Kotak baca-saja bergaya input (dipakai untuk data yang tidak
     * dapat diubah pengguna, mis. Nama UKM pada P011). Memakai JLabel
     * agar warna teks pasti terbaca di semua look and feel.
     */
    public static JLabel kotakBacaSaja(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(font(13f));
        l.setForeground(TEKS);
        l.setOpaque(true);
        l.setBackground(ABU_SOFT);
        l.setBorder(BorderFactory.createCompoundBorder(
                new RoundBorder(ABU_GARIS, 10, 1),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        l.setPreferredSize(new Dimension(0, 36));
        return l;
    }

    /** Judul bagian (tebal, ukuran besar). */
    public static JLabel judul(String teks, float ukuran) {
        JLabel l = new JLabel(teks);
        l.setFont(font(ukuran, Font.BOLD));
        l.setForeground(TEKS);
        return l;
    }

    /** Label teks biasa. */
    public static JLabel teks(String isi) {
        JLabel l = new JLabel(isi);
        l.setFont(font(13f));
        l.setForeground(TEKS);
        return l;
    }

    /** Label teks dengan lebar tetap (untuk pembungkus teks panjang). */
    public static JLabel teksBungkus(String isi, int lebarPx) {
        JLabel l = new JLabel("<html><div style='width:" + lebarPx + "px'>"
                + isi + "</div></html>");
        l.setFont(font(13f));
        l.setForeground(TEKS);
        return l;
    }

    /** Spasi vertikal. */
    public static javax.swing.Box.Filler strutVertikal(int tinggi) {
        return (javax.swing.Box.Filler) javax.swing.Box.createVerticalStrut(tinggi);
    }

    /* ============================================================
     * INPUT
     * ============================================================ */

    /** Kolom teks bergaya modern (border pink, fokus merah). */
    public static JTextField kolom(int kolom) {
        JTextField t = new JTextField(kolom);
        gayaKolom(t);
        return t;
    }

    /** Kolom sandi bergaya modern (border pink, fokus merah). */
    public static JPasswordField sandi(int kolom) {
        JPasswordField t = new JPasswordField(kolom);
        gayaKolom(t);
        return t;
    }

    /** Kolom teks dengan tinggi & font khusus (mis. halaman login). */
    public static JTextField kolom(int kolom, int tinggi, float ukuranFont) {
        JTextField t = kolom(kolom);
        aturUkuran(t, tinggi, ukuranFont);
        return t;
    }

    /** Kolom sandi dengan tinggi & font khusus (mis. halaman login). */
    public static JPasswordField sandi(int kolom, int tinggi, float ukuranFont) {
        JPasswordField t = sandi(kolom);
        aturUkuran(t, tinggi, ukuranFont);
        return t;
    }

    /** Terapkan tinggi & font khusus pada kolom input. */
    private static void aturUkuran(JTextField t, int tinggi, float ukuranFont) {
        t.setFont(font(ukuranFont));
        Dimension u = new Dimension(0, tinggi);
        t.setPreferredSize(u);
        t.setMinimumSize(u);
        t.setMaximumSize(new Dimension(Integer.MAX_VALUE, tinggi));
    }

    /**
     * Gaya + ukuran baku kolom input. Tinggi dikunci agar BoxLayout
     * tidak merenggangkan kolom setinggi panel.
     */
    private static void gayaKolom(JTextField t) {
        t.setFont(font(13f));
        t.setForeground(TEKS);
        t.setBackground(PUTIH);
        t.setBorder(new RoundBorder(ABU_GARIS, 14, 1));
        t.setCaretColor(MERAH_TELKOM);
        t.setSelectionColor(MERAH_VERY_MUDA);
        t.setAlignmentX(Component.LEFT_ALIGNMENT);
        Dimension ukuran = new Dimension(0, TINGGI_INPUT);
        t.setPreferredSize(ukuran);
        t.setMinimumSize(ukuran);
        t.setMaximumSize(new Dimension(Integer.MAX_VALUE, TINGGI_INPUT));

        // Focus ring merah lembut, memberi umpan balik visual saat mengetik
        // dan sesuai gaya input pada referensi (ring focus 3px).
        t.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override public void focusGained(java.awt.event.FocusEvent e) {
                t.setBorder(new RoundBorder(MERAH_TELKOM, 14, 2));
                t.repaint();
            }
            @Override public void focusLost(java.awt.event.FocusEvent e) {
                t.setBorder(new RoundBorder(ABU_GARIS, 14, 1));
                t.repaint();
            }
        });
    }

    /** Area teks bergaya modern. */
    public static JTextArea area(int baris, int kolom) {
        JTextArea t = new JTextArea(baris, kolom);
        t.setFont(font(13f));
        t.setForeground(TEKS);
        t.setBackground(PUTIH);
        t.setLineWrap(true);
        t.setWrapStyleWord(true);
        t.setBorder(new RoundBorder(ABU_GARIS, 14, 1));
        t.setCaretColor(MERAH_TELKOM);
        t.setSelectionColor(MERAH_VERY_MUDA);
        return t;
    }

    /** Combo box bergaya modern dengan panah segitiga. */
    public static <T> JComboBox<T> combo() {
        final JComboBox<T> c = new JComboBox<T>();
        c.setFont(font(13f));
        c.setForeground(TEKS);
        c.setBackground(PUTIH);
        c.setBorder(new RoundBorder(ABU_GARIS, 14, 1));
        c.setFocusable(false);
        c.setUI(new BasicComboBoxUI() {
            @Override protected JButton createArrowButton() {
                // tombol panah digambar sendiri agar warna konsisten
                JButton b = new JButton() {
                    @Override protected void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setColor(ABU_TEKS);
                        int cx = getWidth() / 2;
                        int cy = getHeight() / 2 - 1;
                        int[] xs = { cx - 4, cx + 4, cx };
                        int[] ys = { cy - 2, cy - 2, cy + 3 };
                        g2.fillPolygon(xs, ys, 3);
                        g2.dispose();
                    }
                };
                b.setBorder(BorderFactory.createEmptyBorder());
                b.setBackground(PUTIH);
                b.setContentAreaFilled(false);
                b.setFocusPainted(false);
                b.setPreferredSize(new Dimension(24, 20));
                return b;
            }

            @Override public void paintCurrentValueBackground(
                    Graphics g, java.awt.Rectangle bounds, boolean hasFocus) {
                g.setColor(PUTIH);
                g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
            }

            @Override public void paintCurrentValue(
                    Graphics g, java.awt.Rectangle bounds, boolean hasFocus) {
                javax.swing.ListCellRenderer<Object> r = comboBox.getRenderer();
                Object nilai = comboBox.getSelectedItem();
                Component c = r.getListCellRendererComponent(listBox, nilai, -1,
                        false, false);
                c.setFont(font(13f));
                if (c instanceof JComponent) {
                    ((JComponent) c).setOpaque(false);
                }
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                        RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                currentValuePane.paintComponent(g2, c, comboBox,
                        bounds.x, bounds.y, bounds.width, bounds.height, false);
                g2.dispose();
            }
        });
        // Warna dipasang setelah setUI karena BasicComboBoxUI memasang
        // warna bawaan look and feel saat installUI.
        c.setFont(font(13f));
        c.setForeground(TEKS);
        c.setBackground(PUTIH);
        c.setOpaque(true);
        c.setBorder(BorderFactory.createCompoundBorder(
                new RoundBorder(ABU_GARIS, 14, 1),
                BorderFactory.createEmptyBorder(0, 8, 0, 2)));
        c.setRenderer(new javax.swing.DefaultListCellRenderer() {
            @Override public java.awt.Component getListCellRendererComponent(
                    javax.swing.JList<?> list, Object value, int index,
                    boolean selected, boolean focused) {
                super.getListCellRendererComponent(list, value, index, selected, focused);
                setFont(font(13f));
                setBorder(BorderFactory.createEmptyBorder(7, 10, 7, 6));
                setBackground(selected ? MERAH_VERY_MUDA
                        : (focused ? ABU_SOFT : PUTIH));
                setForeground(TEKS);
                return this;
            }
        });
        c.setPreferredSize(new Dimension(0, 36));
        return c;
    }

    /* ============================================================
     * TABEL
     * ============================================================ */

    /** Model tabel yang selnya tidak bisa diedit. */
    public static DefaultTableModel modelTabel(String[] kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override public boolean isCellEditable(int baris, int kolom) {
                return false;
            }
        };
    }

    /** Tabel bergaya modern (header tanpa garis kasar, baris zebris). */
    public static JTable tabel(DefaultTableModel model) {
        final JTable t = new JTable(model) {
            @Override public java.awt.Component prepareRenderer(
                    javax.swing.table.TableCellRenderer renderer, int row, int column) {
                java.awt.Component c = super.prepareRenderer(renderer, row, column);
                boolean selected = false;
                if (c instanceof JLabel) {
                    JLabel l = (JLabel) c;
                    l.setFont(font(12.5f));
                    l.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 8));
                    l.setForeground(TEKS);
                }
                if (!selected) {
                    c.setBackground(row % 2 == 0 ? PUTIH : ABU_SOFT);
                }
                return c;
            }
        };
        t.setRowHeight(38);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setSelectionBackground(new Color(0xFC, 0xE4, 0xEC));
        t.setSelectionForeground(TEKS);
        t.setFillsViewportHeight(true);
        t.setBorder(BorderFactory.createLineBorder(ABU_GARIS));
        t.setAutoResizeMode(JTable.AUTO_RESIZE_LAST_COLUMN);

        JTableHeader header = t.getTableHeader();
        header.setFont(font(12f, Font.BOLD));
        header.setBackground(ABU_LATAR);
        header.setForeground(ABU_TEKS);
        header.setPreferredSize(new Dimension(0, 38));
        header.setReorderingAllowed(false);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, ABU_GARIS));
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer();
        renderer.setBackground(ABU_LATAR);
        renderer.setFont(font(12f, Font.BOLD));
        renderer.setForeground(ABU_TEKS);
        renderer.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 8));
        header.setDefaultRenderer(renderer);
        return t;
    }

    /** Bungkus komponen dalam scroll bergaya modern. */
    public static JScrollPane gulung(JComponent isi) {
        JScrollPane sp = new JScrollPane(isi);
        sp.getViewport().setBackground(PUTIH);
        sp.setBorder(new RoundBorder(ABU_GARIS, 12, 1));
        sp.getVerticalScrollBar().setUnitIncrement(18);
        sp.getHorizontalScrollBar().setUnitIncrement(18);
        sp.getVerticalScrollBar().setUI(new ScrollbarModern());
        sp.getHorizontalScrollBar().setUI(new ScrollbarModern());
        return sp;
    }

    /** Scroll tanpa bingkai (untuk daftar di dalam kartu). */
    public static JScrollPane gulungBebas(JComponent isi) {
        JScrollPane sp = new JScrollPane(isi);
        sp.getViewport().setBackground(PUTIH);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.getVerticalScrollBar().setUnitIncrement(18);
        sp.getVerticalScrollBar().setUI(new ScrollbarModern());
        sp.getHorizontalScrollBar().setUI(new ScrollbarModern());
        return sp;
    }

    /* ============================================================
     * LAYOUT BANTU
     * ============================================================ */

    /** Baris alat (biasanya di bawah/atas panel) dengan jarak seragam. */
    public static JPanel barisAlat(java.awt.Component... komponen) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.X_AXIS));
        p.setBorder(BorderFactory.createEmptyBorder(6, 4, 6, 4));
        for (java.awt.Component c : komponen) {
            p.add(c);
            p.add(strutHorizontal(8));
        }
        p.add(glueHorizontal());
        return p;
    }

    /** Baris alat dengan peregangan di akhir. */
    public static JPanel barisAlatRataKanan(java.awt.Component... komponen) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.X_AXIS));
        p.setBorder(BorderFactory.createEmptyBorder(6, 4, 6, 4));
        p.add(glueHorizontal());
        for (java.awt.Component c : komponen) {
            p.add(c);
            p.add(strutHorizontal(8));
        }
        return p;
    }

    /** Spasi horizontal. */
    public static javax.swing.Box.Filler strutHorizontal(int lebar) {
        return (javax.swing.Box.Filler) javax.swing.Box.createHorizontalStrut(lebar);
    }

    /** Peregangan untuk mengisi ruang kosong pada baris. */
    public static javax.swing.Box.Filler glueHorizontal() {
        return (javax.swing.Box.Filler) javax.swing.Box.createHorizontalGlue();
    }

    /** Panel kosong transparan. */
    public static JPanel panelKosong() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        return p;
    }

    /**
     * Keadaan kosong seragam: ikon garis + judul + 1 kalimat + aksi opsional.
     */
    public static JPanel keadaanKosong(String judul, String pesan,
            String labelAksi, java.awt.event.ActionListener aksi) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new javax.swing.BoxLayout(p, javax.swing.BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createEmptyBorder(Ui.RUANG_40, Ui.RUANG_24,
                Ui.RUANG_40, Ui.RUANG_24));
        // ikon garis sederhana (lingkaran putus-putus)
        JLabel ikon = new JLabel("○");
        ikon.setFont(Ui.font(36f));
        ikon.setForeground(Ui.ABU_LEMBUT);
        ikon.setAlignmentX(JLabel.CENTER_ALIGNMENT);
        p.add(ikon);
        p.add(Ui.strutVertikal(Ui.RUANG_12));
        JLabel j = new JLabel(judul);
        j.setFont(Ui.font(15f, Font.BOLD));
        j.setForeground(Ui.TEKS);
        j.setAlignmentX(JLabel.CENTER_ALIGNMENT);
        p.add(j);
        p.add(Ui.strutVertikal(Ui.RUANG_8));
        JLabel psn = new JLabel("<html><div style='width:320px;text-align:center'>"
                + pesan + "</div></html>");
        psn.setFont(Ui.font(13f));
        psn.setForeground(Ui.ABU_TEKS);
        psn.setAlignmentX(JLabel.CENTER_ALIGNMENT);
        p.add(psn);
        if (labelAksi != null && aksi != null) {
            p.add(Ui.strutVertikal(Ui.RUANG_16));
            JButton b = Ui.tombolSekunder(labelAksi);
            b.setAlignmentX(JButton.CENTER_ALIGNMENT);
            b.addActionListener(aksi);
            p.add(b);
        }
        return p;
    }

    /** Keadaan memuat seragam. */
    public static JPanel keadaanMemuat(String pesan) {
        JPanel p = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER, 8, 8));
        p.setOpaque(false);
        JLabel l = new JLabel(pesan == null ? "Memuat…" : pesan);
        l.setFont(Ui.font(13f));
        l.setForeground(Ui.ABU_TEKS);
        p.add(l);
        return p;
    }

    /* ============================================================
     * KELAS GAMBAR KUSTOM
     * ============================================================ */

    /** Border membulat. */
    public static class RoundBorder extends AbstractBorder {
        private final Color warna;
        private final int radius;
        private final int tebal;

        public RoundBorder(Color warna, int radius, int tebal) {
            this.warna = warna;
            this.radius = radius;
            this.tebal = tebal;
        }

        @Override public void paintBorder(Component c, Graphics g, int x, int y,
                int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(warna);
            g2.setStroke(new BasicStroke(tebal));
            g2.drawRoundRect(x, y, w - 1, h - 1, radius, radius);
            g2.dispose();
        }

        @Override public Insets getBorderInsets(Component c) {
            Insets i = new Insets(tebal + 6, tebal + 8, tebal + 6, tebal + 8);
            return i;
        }
    }

    /** Kartu putih membulat dengan bayangan lembut (radius 1.5rem). */
    public static class KartuPanel extends JPanel {
        private static final long serialVersionUID = 1L;
        private final int radius = 24;
        private float hover = 0f;
        private float targetHover = 0f;
        private final javax.swing.Timer animationTimer;

        public KartuPanel() {
            setOpaque(false);
            setBackground(PUTIH);
            setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

            animationTimer = new javax.swing.Timer(32, new java.awt.event.ActionListener() {
                @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                    float delta = targetHover - hover;
                    if (Math.abs(delta) < 0.015f) {
                        hover = targetHover;
                        animationTimer.stop();
                    } else {
                        hover += delta * 0.28f;
                    }
                    repaint();
                }
            });
            animationTimer.setRepeats(false);

            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { setHover(true); }
                @Override public void mouseExited(MouseEvent e) { setHover(false); }
            });
        }

        /**
         * Tinggi maksimum kartu selalu mengikuti tinggi isinya.
         * Tanpa ini, kartu dalam daftar BoxLayout vertikal tertarik
         * mengisi seluruh viewport saat itemnya sedikit (mis. satu
         * notifikasi menjadi kartu raksasa setinggi layar).
         * Lebar maksimum dibiarkan mengikuti pengaturan pemanggil.
         */
        @Override public Dimension getMaximumSize() {
            Dimension maks = super.getMaximumSize();
            Dimension pref = getPreferredSize();
            return new Dimension(maks.width, Math.max(pref.height, 1));
        }

        /** Aktifkan kartu dan pasang pengaman hover pada keturunannya. */
        @Override public Component add(Component komponen) {
            super.add(komponen);
            pasangHover(komponen);
            return komponen;
        }

        private void setHover(boolean aktif) {
            targetHover = aktif ? 1f : 0f;
            if (!animationTimer.isRunning()) animationTimer.start();
            repaint();
        }

        /**
         * Menempelkan listener hover pada anak agar kartu tetap terangkat
         * ketika kursor berada di atas teks, tombol, atau panel di dalamnya.
         */
        private void pasangHover(Component komponen) {
            if (komponen == null) return;
            komponen.addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) {
                    KartuPanel kartu = findKartu(e.getComponent());
                    if (kartu != null) kartu.setHover(true);
                }
                @Override public void mouseExited(MouseEvent e) {
                    KartuPanel kartu = findKartu(e.getComponent());
                    if (kartu != null) kartu.setHover(false);
                }
                @Override public void mouseClicked(MouseEvent e) {
                    // Klik pada anak (teks/ikon) diteruskan ke listener
                    // kartu induk: di Swing listener induk TIDAK menerima
                    // klik yang terjadi di atas komponen anak.
                    KartuPanel kartu = findKartu(e.getComponent());
                    if (kartu == null || kartu == e.getComponent()) return;
                    java.awt.event.MouseEvent klik = new java.awt.event.MouseEvent(
                            kartu, e.getID(),
                            e.getWhen(), e.getModifiersEx(),
                            Math.max(0, e.getX() - kartu.getX()
                                    + e.getComponent().getX()),
                            Math.max(0, e.getY() - kartu.getY()
                                    + e.getComponent().getY()),
                            e.getClickCount(), e.isPopupTrigger());
                    for (java.awt.event.MouseListener ml
                            : kartu.getMouseListeners()) {
                        if (ml != this) ml.mouseClicked(klik);
                    }
                }
            });
            if (komponen instanceof java.awt.Container) {
                for (Component anak : ((java.awt.Container) komponen).getComponents()) {
                    pasangHover(anak);
                }
            }
        }

        private static KartuPanel findKartu(Component c) {
            Component parent = c;
            while (parent != null) {
                if (parent instanceof KartuPanel) return (KartuPanel) parent;
                parent = parent.getParent();
            }
            return null;
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();

            // Bayangan halus saat idle, lalu membesar halus saat hover
            // (setara card-hover pada referensi React).
            int alpha = 16 + Math.round(28f * hover);
            int offset = 2 + Math.round(3f * hover);
            g2.setColor(new Color(0xDC, 0x26, 0x26, alpha));
            g2.fillRoundRect(1, offset, w - 2, h - offset, radius, radius);

            // badan kartu
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, w - 1, h - 1, radius, radius);

            // garis tepi merah muda
            g2.setColor(hover > 0.45f ? new Color(0xFC, 0xA5, 0xA5) : ABU_GARIS);
            g2.drawRoundRect(0, 0, w - 1, h - 1, radius, radius);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Panel hero bergradasi dengan pola titik (dashboard). */
    public static JPanel panelHero(Border border) {
        return new PanelHero(border);
    }

    /** Panel kaca transparan (frosted) dengan sudut membulat. */
    public static JPanel panelKaca(final int radius) {
        return new JPanel() {
            private static final long serialVersionUID = 1L;

            {
                setOpaque(false);
            }

            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight();
                g2.setColor(new Color(0xFF, 0xFF, 0xFF, 40));
                g2.fillRoundRect(0, 0, w - 1, h - 1, radius * 2, radius * 2);
                g2.setColor(new Color(0xFF, 0xFF, 0xFF, 70));
                g2.drawRoundRect(0, 0, w - 1, h - 1, radius * 2, radius * 2);
                g2.dispose();
            }
        };
    }

    /** Panel hero: gradasi 120deg + pola titik putih halus. */
    public static class PanelHero extends JPanel {
        private static final long serialVersionUID = 1L;
        private double fase = 0d;
        private final javax.swing.Timer animationTimer;

        PanelHero(Border border) {
            setOpaque(false);
            setLayout(new javax.swing.BoxLayout(this, javax.swing.BoxLayout.Y_AXIS));
            setBorder(border);

            // Animasi hanya berjalan ketika panel terlihat agar tidak
            // membuang CPU pada layar yang sedang tidak aktif.
            animationTimer = new javax.swing.Timer(45, new java.awt.event.ActionListener() {
                @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                    fase += 0.08d;
                    repaint();
                }
            });
            addHierarchyListener(new java.awt.event.HierarchyListener() {
                @Override public void hierarchyChanged(java.awt.event.HierarchyEvent e) {
                    if (isShowing()) animationTimer.start();
                    else animationTimer.stop();
                }
            });
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            g2.setPaint(new GradientPaint(0, 0, MERAH_PEKAT, w, h, MERAH_TERANG));
            g2.fillRect(0, 0, w, h);
            // pola titik (pattern-dots)
            g2.setColor(new Color(0xFF, 0xFF, 0xFF, 40));
            for (int y = 10; y < h; y += 18) {
                for (int x = 10; x < w; x += 18) {
                    g2.fillOval(x, y, 2, 2);
                }
            }
            // cincin dekoratif bergerak sangat halus (tanpa mengganggu teks)
            int mengambang = (int) Math.round(Math.sin(fase) * 6d);
            g2.setColor(new Color(0xFF, 0xFF, 0xFF, 26));
            g2.fillOval(w - 190, -80 + mengambang, 240, 240);
            g2.setColor(new Color(0xFF, 0xFF, 0xFF, 18));
            g2.fillOval(-90, h - 160 - mengambang, 210, 210);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Panel bergradasi (kepala layar, banner). */
    public static class PanelGradien extends JPanel {
        private static final long serialVersionUID = 1L;
        private final Color atas;
        private final Color bawah;

        public PanelGradien(Color atas, Color bawah, Border border) {
            this.atas = atas;
            this.bawah = bawah;
            setOpaque(false);
            setLayout(new javax.swing.BoxLayout(this, javax.swing.BoxLayout.Y_AXIS));
            setBorder(border);
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setPaint(new GradientPaint(0, 0, atas, getWidth(), getHeight(), bawah));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Pembungkus transisi layar: fade + gerak vertikal singkat saat
     * pengguna berpindah menu. Dipakai pada shell P002-P017 agar
     * navigasi terasa hidup tanpa menambah dependensi/framework.
     */
    public static class PanelTransisi extends JPanel {
        private static final long serialVersionUID = 1L;
        private float alpha = 1f;
        private int geser = 0;
        private final javax.swing.Timer animationTimer;

        public PanelTransisi(JComponent isi) {
            setOpaque(false);
            setLayout(new BorderLayout());
            if (isi != null) add(isi, BorderLayout.CENTER);
            animationTimer = new javax.swing.Timer(16, new java.awt.event.ActionListener() {
                @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                    alpha += (1f - alpha) * 0.24f;
                    geser = Math.max(0, geser - 1);
                    if (alpha > 0.985f && geser == 0) {
                        alpha = 1f;
                        animationTimer.stop();
                    }
                    repaint();
                }
            });
            animationTimer.setInitialDelay(0);
        }

        /** Mulai animasi masuk; aman dipanggil sebelum frame terlihat. */
        public void mulaiAnimasi() {
            if (!isShowing()) {
                alpha = 1f;
                geser = 0;
                repaint();
                return;
            }
            if (animationTimer.isRunning()) animationTimer.stop();
            alpha = 0.18f;
            geser = 8;
            animationTimer.start();
            repaint();
        }

        @Override public void paint(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            if (alpha < 0.999f) {
                g2.setComposite(java.awt.AlphaComposite.getInstance(
                        java.awt.AlphaComposite.SRC_OVER, alpha));
            }
            if (geser > 0) g2.translate(0, geser);
            super.paint(g2);
            g2.dispose();
        }
    }

    /** Tombol membulat yang digambar sendiri agar warna selalu terlihat. */
    public static class TombolModern extends JButton {
        private static final long serialVersionUID = 1L;
        private Color warnaLatar;
        private Color warnahover;
        private final boolean terisi;
        private boolean tanpaBorder;
        private boolean hover;
        private boolean rataKiri;
        private boolean pil;
        private boolean titikAktif;
        private String ikon;

        public TombolModern(String teks, Color latar, Color teksWarna, boolean terisi) {
            super(teks);
            this.warnaLatar = latar;
            this.terisi = terisi;
            setFont(font(12.5f, Font.BOLD));
            setForeground(teksWarna);
            setOpaque(false);
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setUI(new BasicButtonUI());
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
            });
        }

        /** Ubah warna latar tombol (dipakai untuk status aktif / nonaktif). */
        public void setWarnaLatar(Color c) {
            this.warnaLatar = c;
            repaint();
        }

        /** Ubah warna teks tombol. */
        public void setWarnaTeks(Color c) {
            setForeground(c);
            repaint();
        }

        /** Warna latar khusus saat kursor di atas tombol. */
        public void setWarnaHover(Color c) {
            this.warnahover = c;
            repaint();
        }

        /** Sembunyikan garis tepi tombol (untuk tombol navigasi). */
        public void setTanpaBorder(boolean nilai) {
            this.tanpaBorder = nilai;
            repaint();
        }

        /** Rata kiri (dipakai menu bilah sisi). */
        public void setRataKiri(boolean nilai) {
            this.rataKiri = nilai;
            repaint();
        }

        /** Bentuk pil penuh (lengkung = tinggi tombol). */
        public void setPil(boolean nilai) {
            this.pil = nilai;
            repaint();
        }

        /** Nama ikon garis yang digambar di kiri teks. */
        public void setIkon(String nama) {
            this.ikon = nama;
            repaint();
        }

        /** Titik merah kecil di ujung kanan (menu aktif, gaya referensi). */
        public void setTitikAktif(boolean nilai) {
            this.titikAktif = nilai;
            repaint();
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            int arc = pil ? h : 12;

            Color latar = warnaLatar;
            if (hover && isEnabled()) {
                latar = warnahover != null ? warnahover
                        : (terisi ? MERAH_TERANG
                                : (tanpaBorder ? new Color(0xFF, 0xFF, 0xFF, 34)
                                        : new Color(0xFD, 0xEC, 0xEA)));
            }
            if (!isEnabled()) {
                latar = terisi ? new Color(0xD8, 0xDA, 0xDE) : PUTIH;
            }

            if (terisi) {
                g2.setColor(latar);
                g2.fillRoundRect(0, 0, w - 1, h - 1, arc, arc);
            } else {
                g2.setColor(latar);
                g2.fillRoundRect(0, 0, w - 1, h - 1, arc, arc);
                if (!tanpaBorder) {
                    g2.setColor(new Color(0xE0, 0xA0, 0xA0));
                    g2.drawRoundRect(0, 0, w - 1, h - 1, arc, arc);
                }
            }

            g2.setFont(getFont());
            java.awt.FontMetrics fm = g2.getFontMetrics();
            Color warnaTeks = isEnabled() ? getForeground() : ABU_LEMBUT;
            g2.setColor(warnaTeks);
            int teksX;
            if (ikon != null && !ikon.isEmpty()) {
                int sisiIkon = 18;
                int lebarTeks = fm.stringWidth(getText());
                int total = sisiIkon + 10 + lebarTeks;
                int mulai = rataKiri ? getInsets().left : (w - total) / 2;
                gambarIkon(g2, ikon, mulai, (h - sisiIkon) / 2, sisiIkon, warnaTeks);
                teksX = mulai + sisiIkon + 10;
            } else if (rataKiri) {
                teksX = getInsets().left;
            } else {
                teksX = (w - fm.stringWidth(getText())) / 2;
            }
            int teksY = (h - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(getText(), teksX, teksY);

            if (titikAktif) {
                g2.setColor(MERAH_TELKOM);
                g2.fillOval(w - 22, (h - 6) / 2, 6, 6);
            }
            g2.dispose();
        }
    }

    /** Scrollbar tipis bergaya modern. */
    public static class ScrollbarModern extends BasicScrollBarUI {
        @Override protected void configureScrollBarColors() {
            trackColor = ABU_SOFT;
            thumbColor = new Color(0xC5, 0xC9, 0xCF);
        }

        @Override protected javax.swing.JButton createDecreaseButton(int orientation) {
            return nol();
        }

        @Override protected javax.swing.JButton createIncreaseButton(int orientation) {
            return nol();
        }

        private javax.swing.JButton nol() {
            javax.swing.JButton b = new javax.swing.JButton();
            b.setPreferredSize(new Dimension(0, 0));
            b.setMinimumSize(new Dimension(0, 0));
            b.setMaximumSize(new Dimension(0, 0));
            return b;
        }

        @Override protected void paintTrack(Graphics g, javax.swing.JComponent c,
                java.awt.Rectangle r) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setColor(trackColor);
            g2.fillRect(r.x, r.y, r.width, r.height);
            g2.dispose();
        }

        @Override protected void paintThumb(Graphics g, javax.swing.JComponent c,
                java.awt.Rectangle r) {
            if (r.isEmpty() || !scrollbar.isEnabled()) return;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(thumbColor);
            g2.fillRoundRect(r.x + 2, r.y + 2,
                    Math.max(1, r.width - 4), Math.max(1, r.height - 4), 8, 8);
            g2.dispose();
        }
    }

    /* ============================================================
     * IKON GAMBAR SENDIRI
     *
     * Karakter Unicode seperti ✓ (U+2713), ★ (U+2605), dan ✦ (U+2726)
     * TIDAK tersedia pada Segoe UI sehingga ter-render sebagai kotak
     * kosong (tofu). Ikon di bawah digambar manual agar pasti tampil
     * di font apa pun.
     * ============================================================ */

    /**
     * Kotak ikon: latar pink lembut #FBEFF2 dengan sudut membulat,
     * berisi ikon/glyph merah di tengah. Dipakai konsisten di kartu
     * agar ikon tampil seragam sesuai referensi desain.
     *
     * @param isi     komponen ikon (mis. JLabel dengan glyph atau ikon gambar)
     * @param ukuran  sisi kotak dalam piksel
     */
    public static JComponent kotakIkon(JComponent isi, int ukuran) {
        JPanel wadah = new JPanel(new BorderLayout());
        wadah.setOpaque(true);
        wadah.setBackground(MERAH_LATAR);
        wadah.setPreferredSize(new Dimension(ukuran, ukuran));
        wadah.setMaximumSize(new Dimension(ukuran, ukuran));
        int pad = Math.max(6, ukuran / 4);
        wadah.setBorder(BorderFactory.createEmptyBorder(pad, pad, pad, pad));
        wadah.add(isi, BorderLayout.CENTER);
        return wadah;
    }

    /**
     * Ikon garis 24×24 untuk menu bilah sisi. Digambar manual dengan
     * {@link java.awt.Graphics2D} agar konsisten dan tidak bergantung
     * pada font/emoji.
     *
     * @param nama "rumah", "kalender", "clipboard", "lonceng", "medali",
     *             "daftar", "grid", "orang", "kelola", "grafik", "keluar"
     */
    public static void gambarIkon(Graphics2D g, String nama, int x, int y,
            int sisi, Color warna) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.translate(x, y);
        g2.scale(sisi / 24.0, sisi / 24.0);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(warna);
        g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND,
                BasicStroke.JOIN_ROUND));

        if ("rumah".equals(nama)) {
            g2.drawLine(3, 11, 12, 4);
            g2.drawLine(12, 4, 21, 11);
            g2.drawRoundRect(5, 11, 14, 9, 2, 2);
            g2.drawRect(10, 15, 4, 5);
        } else if ("kalender".equals(nama)) {
            g2.drawRoundRect(3, 5, 18, 16, 3, 3);
            g2.drawLine(3, 10, 21, 10);
            g2.drawLine(8, 2, 8, 7);
            g2.drawLine(16, 2, 16, 7);
            g2.fillRect(7, 13, 3, 3);
            g2.fillRect(11, 13, 3, 3);
            g2.fillRect(15, 13, 3, 3);
        } else if ("clipboard".equals(nama)) {
            g2.drawRoundRect(5, 4, 14, 17, 3, 3);
            g2.drawRoundRect(9, 2, 6, 4, 2, 2);
            g2.drawLine(8, 9, 16, 9);
            g2.drawLine(8, 13, 16, 13);
            g2.drawLine(8, 17, 13, 17);
        } else if ("lonceng".equals(nama)) {
            java.awt.geom.GeneralPath p = new java.awt.geom.GeneralPath();
            p.moveTo(6, 17);
            p.lineTo(6, 11);
            p.curveTo(6, 7, 8.5, 5, 12, 5);
            p.curveTo(15.5, 5, 18, 7, 18, 11);
            p.lineTo(18, 17);
            p.lineTo(20, 19);
            p.lineTo(4, 19);
            p.closePath();
            g2.draw(p);
            g2.fillOval(10, 19, 4, 4);
        } else if ("medali".equals(nama)) {
            g2.drawOval(7, 3, 10, 10);
            g2.drawLine(9, 12, 7, 21);
            g2.drawLine(15, 12, 17, 21);
            g2.drawLine(7, 21, 9, 17);
            g2.drawLine(17, 21, 15, 17);
        } else if ("daftar".equals(nama)) {
            g2.drawRoundRect(4, 3, 16, 18, 3, 3);
            g2.drawLine(8, 8, 16, 8);
            g2.drawLine(8, 12, 16, 12);
            g2.drawLine(8, 16, 13, 16);
        } else if ("grid".equals(nama)) {
            g2.drawRoundRect(3, 3, 7, 7, 2, 2);
            g2.drawRoundRect(14, 3, 7, 7, 2, 2);
            g2.drawRoundRect(3, 14, 7, 7, 2, 2);
            g2.drawRoundRect(14, 14, 7, 7, 2, 2);
        } else if ("orang".equals(nama)) {
            g2.drawOval(9, 3, 6, 6);
            java.awt.geom.GeneralPath p = new java.awt.geom.GeneralPath();
            p.moveTo(4, 20);
            p.curveTo(4, 15, 7, 12, 12, 12);
            p.curveTo(17, 12, 20, 15, 20, 20);
            g2.draw(p);
        } else if ("kelola".equals(nama)) {
            g2.drawRoundRect(3, 5, 18, 16, 3, 3);
            g2.drawLine(3, 10, 21, 10);
            g2.drawLine(8, 2, 8, 7);
            g2.drawLine(16, 2, 16, 7);
            g2.drawLine(12, 13, 12, 19);
            g2.drawLine(9, 16, 15, 16);
        } else if ("grafik".equals(nama)) {
            g2.fillRoundRect(4, 12, 4, 8, 1, 1);
            g2.fillRoundRect(10, 8, 4, 12, 1, 1);
            g2.fillRoundRect(16, 4, 4, 16, 1, 1);
            g2.drawLine(2, 22, 22, 22);
        } else if ("keluar".equals(nama)) {
            g2.drawRoundRect(3, 4, 10, 16, 2, 2);
            g2.drawLine(12, 12, 21, 12);
            g2.drawLine(18, 9, 21, 12);
            g2.drawLine(18, 15, 21, 12);
        } else {
            g2.fillRoundRect(5, 5, 14, 14, 4, 4);
        }
        g2.dispose();
    }

    /**
     * Ikon centang dalam lingkaran (untuk poin manfaat pada P001).
     *
     * @param warnaLatar   warna lingkaran
     * @param warnaCentang warna tanda centang (harus kontras dengan latar)
     * @param ukuran       diameter dalam piksel
     */
    public static JComponent ikonCentang(
            final Color warnaLatar, final Color warnaCentang, final int ukuran) {
        return new JComponent() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                int s = Math.min(getWidth(), getHeight());
                g2.setColor(warnaLatar);
                g2.fillOval(0, 0, s, s);
                // tanda centang dengan warna kontras agar terlihat jelas
                g2.setColor(warnaCentang);
                g2.setStroke(new BasicStroke(Math.max(2f, s / 7f),
                        BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                int x1 = s / 4, y1 = s / 2;
                int x2 = (int) (s * 0.42), y2 = (int) (s * 0.68);
                int x3 = (int) (s * 0.78), y3 = (int) (s * 0.34);
                g2.drawPolyline(new int[] { x1, x2, x3 }, new int[] { y1, y2, y3 }, 3);
                g2.dispose();
            }
        };
    }

    /** Ikon lonceng (notifikasi) — digambar agar tidak bergantung font. */
    public static JComponent ikonLonceng(Color warna, int ukuran) {
        return new JComponent() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(warna);
                int w = getWidth(), h = getHeight();
                // badan lonceng
                g2.fillArc(w / 6, h / 6, w * 2 / 3, h * 2 / 3, 0, 180);
                g2.fillRect(w / 4, h / 2, w / 2, h / 3);
                // dasar lonceng
                g2.fillRoundRect(w / 3, h * 4 / 5, w / 3, h / 8, 4, 4);
                // ketukan atas
                g2.fillRoundRect(w * 45 / 100, h / 10, w / 10, h / 8, 3, 3);
                g2.dispose();
            }
        };
    }

    /** Ikon bintang lima (untuk portofolio sertifikat P009). */
    public static JComponent ikonBintang(Color warna, int ukuran) {
        return new JComponent() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                int s = Math.min(getWidth(), getHeight());
                int cx = getWidth() / 2;
                int cy = getHeight() / 2;
                double luar = s / 2.0;
                double dalam = luar * 0.42;
                int[] xs = new int[10];
                int[] ys = new int[10];
                for (int i = 0; i < 10; i++) {
                    double r = (i % 2 == 0) ? luar : dalam;
                    double sudut = Math.toRadians(-90 + i * 36);
                    xs[i] = (int) Math.round(cx + r * Math.cos(sudut));
                    ys[i] = (int) Math.round(cy + r * Math.sin(sudut));
                }
                g2.setColor(warna);
                g2.fillPolygon(xs, ys, 10);
                g2.dispose();
            }
        };
    }

    /** Ikon kilau (sparkle) untuk banner survey P012. */
    public static JComponent ikonKilau(Color warna, int ukuran) {
        return new JComponent() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();
                int cx = w / 2;
                int cy = h / 2;
                g2.setColor(warna);
                // bintang empat sisi (kilau) — 8 titik: ujung panjang
                // berselang-seling dengan sudut cekung.
                int r = Math.min(w, h) / 2;
                int ir = Math.max(2, (int) Math.round(r * 0.30));
                int[] xs = {cx, cx + ir, cx + r, cx + ir,
                        cx, cx - ir, cx - r, cx - ir};
                int[] ys = {cy - r, cy - ir, cy, cy + ir,
                        cy + r, cy + ir, cy, cy - ir};
                g2.fillPolygon(xs, ys, 8);
                g2.dispose();
            }
        };
    }

    /* ============================================================
     * BANTU LAIN
     * ============================================================ */

    /** Monogram dua huruf untuk logo UKM (dipakai kartu & header). */
    public static String monogram(String nama) {
        return Format.monogram(nama);
    }

    /**
     * Memakai look and feel bawaan sistem. Komponen Tel-Link digambar
     * sendiri sehingga tampilan tetap konsisten apa pun look and feel.
     */
    public static void pakaiLookAndFeelSistem() {
        try {
            javax.swing.UIManager.setLookAndFeel(
                    javax.swing.UIManager.getSystemLookAndFeelClassName());
        } catch (Exception diabaikan) {
            // kembali ke look and feel bawaan
        }
    }
}
