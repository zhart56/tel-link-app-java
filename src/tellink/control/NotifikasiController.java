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
        // pusat notifikasi dibuka. Retry bersifat best-effort dan tidak boleh
        // menutupi daftar notifikasi yang tetap dapat dibaca.
        try {
            DataNotifikasi.prosesRetry(5);
        } catch (Exception e) {
            System.err.println("[Notifikasi] Retry tidak selesai: "
                    + pesanRingkas(e));
        }
        return DataNotifikasi.untukUser(sesi.user().userId);
    }

    public static void tandaiBaca(Sesi sesi, int notifId) throws SQLException {
        DataNotifikasi.tandaiBaca(sesi.user().userId, notifId);
    }

    public static void tandaiSemuaBaca(Sesi sesi) throws SQLException {
        DataNotifikasi.tandaiSemuaBaca(sesi.user().userId);
    }

    /** Hapus satu notifikasi milik pengguna yang sedang masuk. */
    public static void hapusNotifikasi(Sesi sesi, int notifId) throws SQLException {
        DataNotifikasi.hapus(sesi.user().userId, notifId);
    }

    /** Hapus seluruh notifikasi milik pengguna yang sedang masuk. */
    public static void hapusSemuaNotifikasi(Sesi sesi) throws SQLException {
        DataNotifikasi.hapusSemua(sesi.user().userId);
    }

    /** Jumlah belum dibaca (badge navbar). */
    public static int jumlahBelumBaca(Sesi sesi) throws SQLException {
        return sesi.sudahMasuk() ? DataNotifikasi.belumBaca(sesi.user().userId) : 0;
    }

    private static String pesanRingkas(Exception error) {
        String pesan = error.getMessage();
        if (pesan == null || pesan.trim().isEmpty()) pesan = error.getClass().getSimpleName();
        pesan = pesan.replace('\r', ' ').replace('\n', ' ').trim();
        return pesan.length() > 180 ? pesan.substring(0, 180) + "..." : pesan;
    }
}
