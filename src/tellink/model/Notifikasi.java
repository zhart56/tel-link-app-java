package tellink.model;

/** Entity: baris tabel notifikasi (P008). */
public class Notifikasi {
    public final int notifikasiId;
    public final String judul;
    public final String pesan;
    public final String tanggal; // 'YYYY-MM-DD HH:MM:SS'
    public final boolean dibaca;
    public final String kategori;

    /**
     * Constructor tanpa kategori untuk kompatibilitas pemanggil lama.
     * Notifikasi tanpa kategori eksplisit dikategorikan sebagai Sistem.
     */
    public Notifikasi(int notifikasiId, String judul, String pesan, String tanggal, boolean dibaca) {
        this(notifikasiId, judul, pesan, tanggal, dibaca, "Sistem");
    }

    /** Constructor dengan kategori notifikasi. */
    public Notifikasi(int notifikasiId, String judul, String pesan, String tanggal,
                      boolean dibaca, String kategori) {
        this.notifikasiId = notifikasiId;
        this.judul = judul;
        this.pesan = pesan;
        this.tanggal = tanggal;
        this.dibaca = dibaca;
        this.kategori = kategori == null ? "Sistem" : kategori;
    }
}
