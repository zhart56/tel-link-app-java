package tellink.control;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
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

    private static final String GALAT_ALASAN_WAJIB =
            "Alasan penolakan wajib diisi (minimal 10 karakter).";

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
     * API lama tetap tersedia. Penerimaan tetap valid, sedangkan penolakan
     * tanpa alasan sengaja ditolak agar keputusan tidak pernah tanpa alasan.
     */
    public static void verifikasi(Sesi sesi, int pendaftaranId, boolean terima)
            throws SQLException {
        verifikasi(sesi, pendaftaranId, terima, null);
    }

    /**
     * Query #9 (DPPL Bab 3) + notifikasi hasil verifikasi (FR-13/FR-09).
     * Update status dan pembuatan notifikasi terjadi dalam satu transaksi.
     */
    public static void verifikasi(Sesi sesi, int pendaftaranId, boolean terima, String alasan)
            throws SQLException {
        final String alasanBersih;
        if (terima) {
            alasanBersih = null;
        } else {
            String tmp = alasan == null ? "" : alasan.trim();
            if (tmp.length() < 10) throw new GalatBisnis(GALAT_ALASAN_WAJIB);
            if (tmp.length() > 255) {
                throw new GalatBisnis("Alasan penolakan maksimal 255 karakter.");
            }
            alasanBersih = tmp;
        }

        final PengurusUKM aktif = DashboardController.ukmAktif(sesi);
        if (!sesi.bolehVerifikasiPendaftaran()) {
            throw new GalatBisnis("Hanya Ketua atau Pengurus UKM aktif yang dapat "
                    + "memverifikasi pendaftaran.");
        }

        final String keputusan = terima ? "Diterima" : "Ditolak";
        Database.transaksi(new Database.TugasTransaksi() {
            @Override public void jalankan(Connection c) throws SQLException {
                Pendaftar baris = DataPendaftaran.detailVerifikasi(
                        c, pendaftaranId, aktif.ukmId);
                if (baris == null) {
                    throw new GalatBisnis("Pendaftaran tidak ditemukan atau bukan "
                            + "dari UKM aktif Anda.");
                }
                if (!"Menunggu Verifikasi".equals(baris.status)) {
                    throw new GalatBisnis("Pendaftaran sudah diproses sebelumnya.");
                }

                DataPendaftaran.verifikasiStatus(pendaftaranId, sesi.user().userId,
                        keputusan, alasanBersih);

                // Pastikan update benar-benar mengenai baris pending. Ini juga
                // mencegah notifikasi bila ada verifikasi bersamaan.
                Pendaftar sesudah = DataPendaftaran.detailVerifikasi(
                        c, pendaftaranId, aktif.ukmId);
                if (sesudah == null || !keputusan.equals(sesudah.status)) {
                    throw new GalatBisnis("Pendaftaran sudah diproses sebelumnya.");
                }

                String namaUKM = baris.namaUKM == null ? aktif.namaUKM : baris.namaUKM;
                String judul = terima ? "Pendaftaran Diterima" : "Pendaftaran Ditolak";
                String pesan = terima
                        ? "Selamat! Pendaftaran Anda ke " + namaUKM
                            + " diterima oleh " + aktif.jabatan + " (" + sesi.user().nama + ")."
                        : "Pendaftaran Anda ke " + namaUKM
                            + " ditolak. Alasan: " + alasanBersih;
                simpanNotifikasiVerifikasi(c, pendaftaranId, baris.userId,
                        judul, pesan, keputusan);
            }
        });

        // Delivery outbox lain bersifat best-effort; outbox verifikasi ini
        // sudah ditandai SENT karena inbox dibuat dalam transaksi yang sama.
        DataNotifikasi.prosesRetry(5);
    }

    /**
     * Simpan notifikasi inbox secara atomik dengan perubahan status.
     * Dedupe memakai outbox dan pengecekan judul+pesan+pengguna.
     */
    private static void simpanNotifikasiVerifikasi(Connection c, int pendaftaranId,
                                                    int userId, String judul, String pesan,
                                                    String keputusan) throws SQLException {
        String dedupeKey = "pendaftaran:" + pendaftaranId + ":" + keputusan
                + ":mahasiswa:" + userId;
        DataNotifikasi.enqueue(c, dedupeKey, userId, judul, pesan);

        if (!notifikasiSudahAda(c, userId, judul, pesan)) {
            insertNotifikasi(c, userId, judul, pesan);
        }

        // Inbox telah dibuat dalam transaksi ini; jangan biarkan outbox
        // mengirim ulang notifikasi yang sama saat proses retry dijalankan.
        Database.eksekusi(c,
                "UPDATE notification_outbox\n"
              + "   SET delivery_status = 'SENT', sent_at = COALESCE(sent_at, CURRENT_TIMESTAMP)\n"
              + " WHERE dedupe_key = :dedupe",
                Database.p("dedupe", dedupeKey));
    }

    /** Cek apakah kombinasi pengguna, judul, dan pesan sudah ada. */
    private static boolean notifikasiSudahAda(Connection c, int userId,
                                              String judul, String pesan) throws SQLException {
        try (PreparedStatement ps = Database.siapkan(c,
                "SELECT COUNT(*) FROM notifikasi\n"
              + " WHERE user_id = :user_id AND judul = :judul AND pesan = :pesan",
                Database.p("user_id", Integer.valueOf(userId),
                  "judul", judul, "pesan", pesan));
             ResultSet rs = ps.executeQuery()) {
            return rs.next() && rs.getInt(1) > 0;
        }
    }

    /** Insert inbox; fallback tanpa kategori hanya bila kolom belum tersedia. */
    private static void insertNotifikasi(Connection c, int userId,
                                         String judul, String pesan) throws SQLException {
        String sql = "INSERT INTO notifikasi\n"
                + "  (user_id, judul, pesan, isRead, tanggal, kategori)\n"
                + "VALUES (:user_id, :judul, :pesan, 0, CURRENT_TIMESTAMP, 'Pendaftaran')";
        try (PreparedStatement ps = Database.siapkan(c, sql,
                Database.p("user_id", Integer.valueOf(userId), "judul", judul, "pesan", pesan))) {
            ps.executeUpdate();
        } catch (SQLException e) {
            if (e.getErrorCode() != 1054) throw e; // Unknown column 'kategori'
            String sqlTanpaKategori = "INSERT INTO notifikasi\n"
                    + "  (user_id, judul, pesan, isRead, tanggal)\n"
                    + "VALUES (:user_id, :judul, :pesan, 0, CURRENT_TIMESTAMP)";
            try (PreparedStatement ps = Database.siapkan(c, sqlTanpaKategori,
                    Database.p("user_id", Integer.valueOf(userId), "judul", judul, "pesan", pesan))) {
                ps.executeUpdate();
            }
        }
    }
}
