package tellink.control;

import java.sql.SQLException;
import java.util.List;

import tellink.entity.DataNotifikasi;
import tellink.entity.DataPendaftaran;
import tellink.entity.DataUKM;
import tellink.entity.DataUser;
import tellink.model.Pendaftaran;
import tellink.model.PengurusUKM;
import tellink.model.UKM;
import tellink.sesi.Sesi;
import tellink.util.GalatBisnis;

/**
 * Controller: PendaftaranController — pendaftaran online UKM (UC #2; FR-03).
 * Layar: P004 (formulir 3 langkah) dan P005 (status pendaftaran).
 */
public final class PendaftaranController {

    private PendaftaranController() { }

    /**
     * Pendaftaran UKM hanya untuk akun mahasiswa. Pengurus UKM dan Admin
     * Aplikasi tidak boleh mendaftar/gabung ke UKM lain.
     */
    private static void wajibMahasiswa(Sesi sesi) {
        if (sesi == null || !sesi.sudahMasuk() || sesi.user() == null) {
            throw new GalatBisnis("Silakan masuk terlebih dahulu.");
        }
        if (!"mahasiswa".equals(sesi.user().role)) {
            throw new GalatBisnis(
                    "Pendaftaran UKM hanya tersedia untuk akun mahasiswa. "
                    + "Akun pengurus/admin tidak dapat bergabung ke UKM lain.");
        }
    }

    /**
     * Buka formulir P004: kembalikan UKM, atau lempar GalatBisnis sesuai
     * alur alternatif UC #2 (sudah terdaftar / rekrutmen ditutup).
     */
    public static UKM bukaFormulir(Sesi sesi, int ukmId) throws SQLException {
        wajibMahasiswa(sesi);
        UKM ukm = DataUKM.detailUKM(ukmId);
        if (ukm == null) throw new GalatBisnis("UKM tidak ditemukan.");
        Pendaftaran sudah = DataPendaftaran.punyaPendaftaran(sesi.user().userId, ukm.ukmId);
        if (sudah != null && !"Ditolak".equals(sudah.status)) {
            throw new GalatBisnis("Anda sudah terdaftar di " + ukm.namaUKM
                    + " (status: " + sudah.status + ").");
        }
        if (!"Aktif".equals(ukm.status)) {
            // UC #2 alternative flow: masa pendaftaran ditutup
            throw new GalatBisnis("Pendaftaran sedang ditutup. Coba lagi saat rekrutmen dibuka.");
        }
        return ukm;
    }

    /**
     * Simpan pendaftaran (Query #3). Trigger trg_pendaftaran_baru otomatis
     * membuat notifikasi untuk Mahasiswa; di sini ditambahkan notifikasi ke
     * Pengurus UKM terkait (FR-03: "mengirimkan notifikasi ke Pengurus UKM").
     */
    public static int simpanPendaftaran(Sesi sesi, int ukmId) throws SQLException {
        return simpanPendaftaran(sesi, ukmId, null, null);
    }

    /**
     * Simpan pendaftaran (Query #3) beserta kontak dan motivasi P004.
     * Controller memvalidasi isian; boundary hanya memfasilitasi.
     */
    public static int simpanPendaftaran(Sesi sesi, int ukmId, String kontak, String motivasi)
            throws SQLException {
        wajibMahasiswa(sesi);
        UKM ukm = DataUKM.detailUKM(ukmId);
        if (ukm == null) throw new GalatBisnis("UKM tidak ditemukan.");
        if (!"Aktif".equals(ukm.status)) {
            throw new GalatBisnis("Pendaftaran sedang ditutup.");
        }
        String k = kontak == null ? "" : kontak.trim();
        String m = motivasi == null ? "" : motivasi.trim();
        if (k.isEmpty()) throw new GalatBisnis("Kontak yang dapat dihubungi wajib diisi.");
        if (k.length() > 100) throw new GalatBisnis("Kontak maksimal 100 karakter.");
        if (m.isEmpty()) throw new GalatBisnis("Motivasi wajib diisi.");
        if (m.length() > 2000) throw new GalatBisnis("Motivasi maksimal 2000 karakter.");

        Pendaftaran sebelumnya = DataPendaftaran.punyaPendaftaran(
                sesi.user().userId, ukmId);
        if (sebelumnya != null && "Ditolak".equals(sebelumnya.status)) {
            int pendaftaranId = DataPendaftaran.simpanUlang(sebelumnya, k, m);
            if (pendaftaranId < 0) {
                throw new GalatBisnis("Pendaftaran tidak dapat didaftarkan ulang. "
                        + "Silakan muat ulang formulir.");
            }
            kabariPengurus(sesi, ukm, "daftar ulang ke");
            return pendaftaranId;
        }

        int pendaftaranId;
        try {
            pendaftaranId = DataPendaftaran.simpan(sesi.user().userId, ukmId, k, m);
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) { // UNIQUE uq_pendaftaran_user_ukm
                throw new GalatBisnis("Anda sudah terdaftar di " + ukm.namaUKM
                        + ". Lihat Status Pendaftaran.");
            }
            throw e;
        }
        kabariPengurus(sesi, ukm, "mendaftar ke");
        return pendaftaranId;
    }

    /** Beri tahu pengurus UKM bahwa ada antrean verifikasi baru. */
    private static void kabariPengurus(Sesi sesi, UKM ukm, String kegiatan)
            throws SQLException {
        List<PengurusUKM> pengurus = DataUser.pengurusByUKM(ukm.ukmId);
        for (PengurusUKM p : pengurus) {
            DataNotifikasi.simpan(p.userId, "Pendaftar Baru",
                    sesi.user().nama + " " + kegiatan + " " + ukm.namaUKM
                    + " dan menunggu verifikasi (P016).");
        }
    }

    /** Riwayat pendaftaran milik mahasiswa yang login (P005). */
    public static List<Pendaftaran> statusSaya(Sesi sesi) throws SQLException {
        return DataPendaftaran.statusSaya(sesi.user().userId);
    }
}
