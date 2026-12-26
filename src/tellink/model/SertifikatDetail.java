package tellink.model;

/** Entity: detail satu sertifikat + nama penerima (P010). */
public class SertifikatDetail extends Sertifikat {
    public final String namaPenerima;

    public SertifikatDetail(int sertifikatId, String namaSertifikat, String tanggalTerbit,
                            String namaEvent, String tanggalEvent, String lokasi,
                            String namaUKM, String namaPenerima) {
        super(sertifikatId, namaSertifikat, tanggalTerbit, namaEvent, tanggalEvent, lokasi, namaUKM);
        this.namaPenerima = namaPenerima;
    }
}
