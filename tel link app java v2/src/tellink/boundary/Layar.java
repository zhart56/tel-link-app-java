package tellink.boundary;

import java.awt.BorderLayout;
import java.awt.Component;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;

import tellink.util.GalatBisnis;

/**
 * Basis seluruh layar aplikasi (P002-P017): JPanel dengan kode layar,
 * judul, dan penanganan galat yang seragam.
 *
 * <p>Tata letak standar: area konten berlatar abu di tengah dan bilah
 * aksi opsional di bawah. Judul layar ditampilkan pada header
 * BingkaiUtama.</p>
 */
public abstract class Layar extends JPanel {

    private static final long serialVersionUID = 1L;

    /** Tugas satu langkah yang boleh melempar galat (dipakai lewat lambda). */
    @FunctionalInterface
    public interface Tugas {
        void jalankan() throws Exception;
    }

    protected final Aplikasi app;
    private final String kode;
    private final String judul;

    protected Layar(Aplikasi app, String kode, String judul) {
        this.app = app;
        this.kode = kode;
        this.judul = judul;
        setLayout(new BorderLayout());
        setBackground(Ui.ABU_LATAR);
    }

    public String kodeLayar() {
        return kode;
    }

    public String judulLayar() {
        return judul;
    }

    /**
     * Dipanggil BingkaiUtama setiap kali layar ditampilkan.
     * Boleh melempar SQLException; BingkaiUtama akan menangkapnya dan
     * menampilkan pesan sesuai Skenario Eksepsional UC #1.
     */
    public void refresh(Object arg) throws java.sql.SQLException { }

    /**
     * Jalankan satu aksi (klik tombol) dengan penanganan galat seragam.
     */
    protected void jalankan(String aksi, Tugas tugas) {
        try {
            tugas.jalankan();
        } catch (Exception e) {
            tangani(aksi, e);
        }
    }

    /**
     * Penanganan galat seragam: GalatBisnis -> peringatan dengan pesan
     * ramah pengguna; selain itu (mis. SQLException) -> pesan sesuai
     * Skenario Eksepsional UC #1 ("Gagal memuat data. Mohon periksa
     * koneksi Anda.").
     */
    public void tangani(String aksi, Exception e) {
        System.err.println("[DIALOG] " + aksi + " -> " + e);
        if (e instanceof GalatBisnis) {
            DialogBertema.pesanPeringatan(this, e.getMessage());
        } else {
            DialogBertema.pesanGagal(this,
                    "Gagal memuat data. Mohon periksa koneksi Anda.\n\n"
                    + "Rincian (" + aksi + "): " + e.getMessage());
        }
    }

    /** Pesan sukses bertema. */
    protected void pesanSukses(String pesan) {
        DialogBertema.pesanSukses(this, pesan);
    }

    /** Pesan gagal bertema. */
    protected void pesanGagal(String pesan) {
        DialogBertema.pesanGagal(this, pesan);
    }

    /** Konfirmasi bertema. */
    protected boolean konfirmasi(String judul, String isi, String labelPositif,
            boolean destruktif) {
        return DialogBertema.konfirmasi(this, judul, isi, labelPositif, destruktif);
    }

    /* ============================================================
     * BANTU TATA LETAK
     * ============================================================ */

    /** Panel konten putih dengan padding, dibungkus scroll. */
    protected JScrollPane areaKonten(javax.swing.JComponent isi) {
        isi.setBackground(Ui.PUTIH);
        JScrollPane sp = Ui.gulungBebas(isi);
        sp.getViewport().setBackground(Ui.PUTIH);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        JPanel bungkus = new JPanel(new BorderLayout());
        bungkus.setBackground(Ui.PUTIH);
        bungkus.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        bungkus.add(sp, BorderLayout.CENTER);
        return sp;
    }

    /** Panel atas berisi baris alat (filter/cari). */
    protected JPanel barisAlatPanel(java.awt.Component... komponen) {
        JPanel p = Ui.barisAlat(komponen);
        p.setBackground(Ui.PUTIH);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Ui.ABU_GARIS),
                BorderFactory.createEmptyBorder(10, 4, 10, 4)));
        return p;
    }

    /** Panel bawah berisi baris aksi. */
    protected JPanel barisAksiPanel(java.awt.Component... komponen) {
        JPanel p = Ui.barisAlatRataKanan(komponen);
        p.setBackground(Ui.PUTIH);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Ui.ABU_GARIS),
                BorderFactory.createEmptyBorder(10, 4, 10, 4)));
        return p;
    }
}
