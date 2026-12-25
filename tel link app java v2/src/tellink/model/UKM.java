package tellink.model;

/** Entity: baris tabel ukm. */
public class UKM {
    public final int ukmId;
    public final String namaUKM;
    public final String deskripsi;
    public final String bidangKegiatan;
    public final String kontakPengurus;
    public final String status; // Aktif / Nonaktif

    public UKM(int ukmId, String namaUKM, String deskripsi, String bidangKegiatan,
               String kontakPengurus, String status) {
        this.ukmId = ukmId;
        this.namaUKM = namaUKM;
        this.deskripsi = deskripsi;
        this.bidangKegiatan = bidangKegiatan;
        this.kontakPengurus = kontakPengurus;
        this.status = status;
    }

    /** Status rekrutmen P011: Aktif=Buka, Nonaktif=Tutup. */
    public String statusRekrutmen() {
        return "Aktif".equals(status) ? "Buka" : "Tutup";
    }
}
