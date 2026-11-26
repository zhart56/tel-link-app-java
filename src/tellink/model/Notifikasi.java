package tellink.model;

/** Entity: baris tabel notifikasi (P008). */
public class Notifikasi {
    public final int notifikasiId;
    public final String judul;
    public final String pesan;
    public final String tanggal; // 'YYYY-MM-DD HH:MM:SS'
    public final boolean dibaca;

    public Notifikasi(int notifikasiId, String judul, String pesan, String tanggal, boolean dibaca) {
        this.notifikasiId = notifikasiId;
        this.judul = judul;
        this.pesan = pesan;
        this.tanggal = tanggal;
        this.dibaca = dibaca;
    }
}
