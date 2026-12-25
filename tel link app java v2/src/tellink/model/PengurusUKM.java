package tellink.model;

/** Entity: baris tabel pengurus_ukm (digabung nama UKM). */
public class PengurusUKM {
    public final int userId;
    public final int ukmId;
    public final String namaUKM;
    public final String jabatan;
    public final String adminLevel;

    public PengurusUKM(int userId, int ukmId, String namaUKM, String jabatan, String adminLevel) {
        this.userId = userId;
        this.ukmId = ukmId;
        this.namaUKM = namaUKM;
        this.jabatan = jabatan;
        this.adminLevel = adminLevel;
    }
}
