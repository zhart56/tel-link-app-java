package tellink.control;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import tellink.entity.DataNotifikasi;
import tellink.entity.DataPendaftaran;
import tellink.entity.DataUser;
import tellink.model.Pendaftar;
import tellink.model.PengurusUKM;
import tellink.sesi.Sesi;
import tellink.util.Database;
import tellink.util.GalatBisnis;

/**
 * Controller: VerifikasiController — verifikasi pendaftaran (UC #13; FR-13; P016).
 */
public final class VerifikasiController {

    private VerifikasiController() { }

    /** Data untuk P016. */
    public static class HasilPendaftar {
        public final PengurusUKM aktif;
        public final List<Pendaftar> daftar;
        public final String jabatanSaya;

        public HasilPendaftar(PengurusUKM aktif, List<Pendaftar> daftar, String jabatanSaya) {
            this.aktif = aktif;
            this.daftar = daftar;
            this.jabatanSaya = jabatanSaya;
        }
    }

    /** Daftar pendaftar UKM aktif + filter status + pencarian nama/NIM. */
    public static HasilPendaftar daftarPendaftar(Sesi sesi, String status, String cari)
            throws SQLException {
        PengurusUKM aktif = DashboardController.ukmAktif(sesi);
        String st = status == null || status.isEmpty() ? "Semua" : status;
        String cr = cari == null ? "" : cari.trim();
        List<Pendaftar> daftar = DataPendaftaran.antrean(aktif.ukmId, st, cr);
        String jabatanSaya = "-";
        for (PengurusUKM p : DataUser.pengurusDikelola(sesi.user().userId)) {
            if (p.ukmId == aktif.ukmId) {
                jabatanSaya = p.jabatan == null ? p.adminLevel : p.jabatan;
                break;
            }
        }
        return new HasilPendaftar(aktif, daftar, jabatanSaya);
    }

    /**
     * Query #9 (DPPL Bab 3) + notifikasi hasil verifikasi (FR-13/FR-09).
     * Update dan notifikasi berada dalam satu transaksi; verifikasi ganda
     * ditolak oleh predicate status pending.
     */
    public static void verifikasi(Sesi sesi, int pendaftaranId, boolean terima)
            throws SQLException {
        final PengurusUKM aktif = DashboardController.ukmAktif(sesi);
        final String keputusan = terima ? "Diterima" : "Ditolak";
        Database.transaksi(new Database.TugasTransaksi() {
            @Override public void jalankan(Connection c) throws SQLException {
                Pendaftar baris = DataPendaftaran.detailVerifikasi(c, pendaftaranId, aktif.ukmId);
                if (baris == null) {
                    throw new GalatBisnis("Data pendaftaran tidak ditemukan pada UKM Anda.");
                }
                if (!"Menunggu Verifikasi".equals(baris.status)) {
                    throw new GalatBisnis("Pendaftaran sudah diproses sebelumnya.");
                }
                int berubah = DataPendaftaran.verifikasi(c, pendaftaranId, aktif.ukmId,
                        sesi.user().userId, keputusan);
                if (berubah != 1) {
                    throw new GalatBisnis("Pendaftaran sudah diproses sebelumnya.");
                }
                String namaUKM = baris.namaUKM == null ? aktif.namaUKM : baris.namaUKM;
                    DataNotifikasi.enqueue(c,
                            "pendaftaran:" + pendaftaranId + ":" + keputusan + ":mahasiswa:"
                                    + baris.userId,
                            baris.userId,
                            terima ? "Pendaftaran Diterima" : "Pendaftaran Ditolak",
                            terima
                                ? "Selamat! Pendaftaran Anda ke " + namaUKM + " diterima oleh "
                                    + aktif.jabatan + " (" + sesi.user().nama + ")."
                                : "Pendaftaran Anda ke " + namaUKM
                                    + " belum dapat diterima saat ini. Silakan coba pada rekrutmen berikutnya.");
            }
        });
        // Delivery lokal bersifat best-effort; kegagalan tidak membatalkan
        // keputusan verifikasi dan outbox akan dicoba lagi pada P008.
        DataNotifikasi.prosesRetry(5);
    }
}
