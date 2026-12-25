package tellink.control;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import tellink.entity.DataMinat;
import tellink.model.JawabanSurvey;
import tellink.model.Minat;
import tellink.sesi.Sesi;
import tellink.util.GalatBisnis;

/**
 * Controller: SurveyController — survei minat & rekomendasi (UC #5; FR-06).
 * Layar: P012 (mulai), P013 (pertanyaan), P014 (hasil rekomendasi).
 */
public final class SurveyController {

    private SurveyController() { }

    /** Data untuk P013: seluruh pilihan minat + id yang sudah dipilih user. */
    public static class HasilIsian {
        public final List<Minat> daftarMinat;
        public final List<Integer> dipilih;

        public HasilIsian(List<Minat> daftarMinat, List<Integer> dipilih) {
            this.daftarMinat = daftarMinat;
            this.dipilih = dipilih;
        }
    }

    public static HasilIsian isian(Sesi sesi) throws SQLException {
        List<Minat> semua = DataMinat.daftarMinat();
        List<Integer> dipilih = new ArrayList<Integer>();
        for (Minat m : DataMinat.minatUser(sesi.user().userId)) {
            dipilih.add(Integer.valueOf(m.minatId));
        }
        return new HasilIsian(semua, dipilih);
    }

    /** Simpan jawaban; alur alternatif UC #5: batal/tidak memilih -> galat. */
    public static void simpanJawaban(Sesi sesi, int[] minatIds) throws SQLException {
        simpanJawaban(sesi, minatIds, null);
    }

    /**
     * Simpan jawaban lengkap survey 3 bagian (FR-06 revisi): pilihan
     * minat (bagian 2) + data diri/tujuan & preferensi (bagian 1 & 3).
     */
    public static void simpanJawaban(Sesi sesi, int[] minatIds,
            JawabanSurvey lanjutan) throws SQLException {
        if (sesi == null || !sesi.sudahMasuk() || sesi.mahasiswa() == null) {
            throw new GalatBisnis("Survey minat hanya tersedia untuk akun mahasiswa.");
        }
        int[] bersih = minatIds == null ? new int[0] : minatIds;
        if (bersih.length == 0) {
            throw new GalatBisnis("Pilih minimal satu minat untuk melihat rekomendasi.");
        }
        DataMinat.simpanMinat(sesi.user().userId, bersih);
        DataMinat.simpanJawabanLanjutan(sesi.user().userId, lanjutan);
    }

    /** Jawaban bagian 1 & 3 yang tersimpan untuk prefill, atau null. */
    public static JawabanSurvey jawabanLanjutan(Sesi sesi) throws SQLException {
        if (sesi == null || !sesi.sudahMasuk()) return null;
        return DataMinat.jawabanLanjutan(sesi.user().userId);
    }

    /** Hasil rekomendasi untuk P014. */
    public static DataMinat.HasilRekomendasi hasilRekomendasi(Sesi sesi) throws SQLException {
        return DataMinat.rekomendasi(sesi.user().userId);
    }
}
