package tellink.control;

import java.sql.SQLException;
import java.util.List;

import tellink.entity.DataNotifikasi;
import tellink.model.Notifikasi;
import tellink.sesi.Sesi;

/**
 * Controller: NotifikasiController — pusat notifikasi (UC #8; FR-09; P008).
 */
public final class NotifikasiController {

    private NotifikasiController() { }

    public static List<Notifikasi> daftarNotifikasi(Sesi sesi) throws SQLException {
        // NFR-07: coba kirim ulang notifikasi yang tertunda setiap kali
        // pusat notifikasi dibuka.
        DataNotifikasi.prosesRetry(5);
        return DataNotifikasi.untukUser(sesi.user().userId);
    }

    public static void tandaiBaca(Sesi sesi, int notifId) throws SQLException {
        DataNotifikasi.tandaiBaca(sesi.user().userId, notifId);
    }

    public static void tandaiSemuaBaca(Sesi sesi) throws SQLException {
        DataNotifikasi.tandaiSemuaBaca(sesi.user().userId);
    }

    /** Jumlah belum dibaca (badge navbar). */
    public static int jumlahBelumBaca(Sesi sesi) throws SQLException {
        return sesi.sudahMasuk() ? DataNotifikasi.belumBaca(sesi.user().userId) : 0;
    }
}
