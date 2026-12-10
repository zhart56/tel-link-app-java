package tellink.model;

/**
 * Entity: baris antrean pendaftar satu UKM (P016) — hasil JOIN
 * pendaftaran + users + mahasiswa + ukm.
 */
public class Pendaftar {
    public final int pendaftaranId;
    public final int userId;
    public final int ukmId;
    public final String namaUKM;
    public final String tanggalDaftar;
    public final String status;
    public final Integer verifiedBy;
    public final String namaPendaftar;
    public final String email;
    public final String nim;
    public final String fakultas;
    public final String angkatan;
    public final String kontak;
    public final String motivasi;
    public final String alasanPenolakan;
    public final String riwayatStatus;

    public Pendaftar(int pendaftaranId, int userId, int ukmId, String namaUKM,
                     String tanggalDaftar, String status, Integer verifiedBy,
                     String namaPendaftar, String email, String nim, String fakultas,
                     String angkatan, String kontak, String motivasi,
                     String alasanPenolakan, String riwayatStatus) {
        this.pendaftaranId = pendaftaranId;
        this.userId = userId;
        this.ukmId = ukmId;
        this.namaUKM = namaUKM;
        this.tanggalDaftar = tanggalDaftar;
        this.status = status;
        this.verifiedBy = verifiedBy;
        this.namaPendaftar = namaPendaftar;
        this.email = email;
        this.nim = nim;
        this.fakultas = fakultas;
        this.angkatan = angkatan;
        this.kontak = kontak;
        this.motivasi = motivasi;
        this.alasanPenolakan = alasanPenolakan;
        this.riwayatStatus = riwayatStatus;
    }
}
