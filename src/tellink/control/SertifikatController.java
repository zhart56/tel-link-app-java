package tellink.control;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import tellink.entity.DataKehadiran;
import tellink.entity.DataSertifikat;
import tellink.model.Sertifikat;
import tellink.model.SertifikatDetail;
import tellink.sesi.Sesi;

/**
 * Controller: SertifikatController — badge & sertifikat digital (UC #9; FR-10).
 * Layar: P009 (daftar) dan P010 (detail).
 * Badge Keaktifan diturunkan dari kehadiran terverifikasi:
 * minimal 3 dalam satu semester akademik (FR-10).
 */
public final class SertifikatController {

    private SertifikatController() { }

    /** Badge keaktifan turunan: semester dengan >= 3 kehadiran terverifikasi. */
    public static class Badge {
        public final int tahun;
        public final int semester;
        public final int jumlah;
        public final String label;

        public Badge(int tahun, int semester, int jumlah, String label) {
            this.tahun = tahun;
            this.semester = semester;
            this.jumlah = jumlah;
            this.label = label;
        }
    }

    /** Hasil untuk P009: daftar sertifikat + badge turunan per tahun. */
    public static class HasilSertifikat {
        public final List<Sertifikat> daftar;
        public final List<Badge> badge;

        public HasilSertifikat(List<Sertifikat> daftar, List<Badge> badge) {
            this.daftar = daftar;
            this.badge = badge;
        }
    }

    public static HasilSertifikat daftarSertifikat(Sesi sesi) throws SQLException {
        List<Sertifikat> daftar = DataSertifikat.daftar(sesi.user().userId);
        List<Badge> badge = new ArrayList<Badge>();
        for (DataKehadiran.BadgePeriode b : DataKehadiran.badgePengguna(sesi.user().userId)) {
            badge.add(new Badge(b.tahunAkademik, b.semester, b.jumlah, b.label()));
        }
        return new HasilSertifikat(daftar, badge);
    }

    /** Detail satu sertifikat (P010); null bila tidak ditemukan. */
    public static SertifikatDetail getDetailSertifikat(Sesi sesi, int sertifikatId)
            throws SQLException {
        return DataSertifikat.detail(sesi.user().userId, sertifikatId);
    }
}
