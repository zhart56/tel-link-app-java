package tellink.model;

/**
 * Entity: baris tabel survey_jawaban — jawaban bagian 1 & 3 survey minat
 * (FR-06 revisi). Pilihan minat (bagian 2) tetap tersimpan di tabel
 * minat_mahasiswa.
 */
public class JawabanSurvey {
    public final Integer semester;
    public final String tujuan;
    public final String jenisKegiatan;
    public final String komitmenWaktu;
    public final String waktuLatihan;
    public final String kesediaanLomba;

    public JawabanSurvey(Integer semester, String tujuan, String jenisKegiatan,
            String komitmenWaktu, String waktuLatihan, String kesediaanLomba) {
        this.semester = semester;
        this.tujuan = tujuan;
        this.jenisKegiatan = jenisKegiatan;
        this.komitmenWaktu = komitmenWaktu;
        this.waktuLatihan = waktuLatihan;
        this.kesediaanLomba = kesediaanLomba;
    }
}
