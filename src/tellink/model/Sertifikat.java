package tellink.model;

/** Entity: baris sertifikat + event + UKM (P009). */
public class Sertifikat {
    public final int sertifikatId;
    public final String namaSertifikat;
    public final String tanggalTerbit;
    public final String namaEvent;
    public final String tanggalEvent;
    public final String lokasi;
    public final String namaUKM;

    public Sertifikat(int sertifikatId, String namaSertifikat, String tanggalTerbit,
                      String namaEvent, String tanggalEvent, String lokasi, String namaUKM) {
        this.sertifikatId = sertifikatId;
        this.namaSertifikat = namaSertifikat;
        this.tanggalTerbit = tanggalTerbit;
        this.namaEvent = namaEvent;
        this.tanggalEvent = tanggalEvent;
        this.lokasi = lokasi;
        this.namaUKM = namaUKM;
    }
}
