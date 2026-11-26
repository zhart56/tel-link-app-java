package tellink.model;

/** Entity: baris tabel pendaftaran milik satu mahasiswa (P005). */
public class Pendaftaran {
    public final int pendaftaranId;
    public final int ukmId;
    public final String namaUKM;
    public final String tanggalDaftar;
    public final String status;
    public final Integer verifiedBy;
    public final String namaVerifikator;

    public Pendaftaran(int pendaftaranId, int ukmId, String namaUKM, String tanggalDaftar,
                       String status, Integer verifiedBy, String namaVerifikator) {
        this.pendaftaranId = pendaftaranId;
        this.ukmId = ukmId;
        this.namaUKM = namaUKM;
        this.tanggalDaftar = tanggalDaftar;
        this.status = status;
        this.verifiedBy = verifiedBy;
        this.namaVerifikator = namaVerifikator;
    }
}
