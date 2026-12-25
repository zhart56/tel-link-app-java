package tellink.model;

/** Entity: baris tabel minat (P013). */
public class Minat {
    public final int minatId;
    public final String namaMinat;
    public final String deskripsi;

    public Minat(int minatId, String namaMinat, String deskripsi) {
        this.minatId = minatId;
        this.namaMinat = namaMinat;
        this.deskripsi = deskripsi;
    }
}
