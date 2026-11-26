package tellink.model;

/** Entity: baris tabel mahasiswa. */
public class Mahasiswa {
    public final int userId;
    public final String nim;
    public final String fakultas;
    public final int angkatan;

    public Mahasiswa(int userId, String nim, String fakultas, int angkatan) {
        this.userId = userId;
        this.nim = nim;
        this.fakultas = fakultas;
        this.angkatan = angkatan;
    }
}
