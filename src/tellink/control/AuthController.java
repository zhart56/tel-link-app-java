package tellink.control;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.sql.SQLException;

import tellink.entity.DataUser;
import tellink.model.User;
import tellink.sesi.Sesi;
import tellink.util.GalatBisnis;

/**
 * Controller: AuthController — login/logout (UC #10, #12; FR-01, FR-12; P001).
 * Login desktop menyimulasikan SSO Telkom University: kredensial + kode
 * verifikasi (OTP). Implementasi produksi SRS meminta OAuth 2.0/OIDC ke
 * SSO kampus; OTP lokal di bawah ini adalah penyesuaian mode prototipe
 * desktop dan sengaja dibatasi waktu serta jumlah percobaan.
 */
public final class AuthController {

    /** Masa berlaku challenge OTP: lima menit. */
    private static final long TTL_OTP_MILLIS = 5L * 60L * 1000L;
    /** Jumlah kode salah maksimum sebelum challenge dicabut. */
    private static final int MAKS_PERCOBAAN_OTP = 5;

    private static final SecureRandom ACAK = new SecureRandom();

    private AuthController() { }

    /** Buat kode verifikasi 6 digit memakai generator cryptographically secure. */
    private static String buatKodeOtp() {
        return String.format("%06d", ACAK.nextInt(1_000_000));
    }

    /**
     * Tahap 1: periksa kredensial. Bila cocok, buat tantangan OTP dan
     * kembalikan kodenya (untuk keperluan demo kode ditampilkan di layar).
     * Identitas dapat berupa email resmi atau NIM.
     */
    public static String tahapKredensial(Sesi sesi, String identitas, String sandi)
            throws SQLException {
        String id = identitas == null ? "" : identitas.trim().toLowerCase();
        // Percobaan kredensial baru menggantikan challenge lama.
        sesi.setTantanganOtp(null);
        User u = DataUser.loginByIdentitas(id);
        String sandiMasuk = sandi == null ? "" : sandi;
        if (u == null || !samaSecret(u.password, sandiMasuk)) {
            // Jangan membocorkan apakah email/NIM terdaftar.
            throw new GalatBisnis("Password/Username salah, tolong isi kredensial yang sesuai");
        }
        String kode = buatKodeOtp();
        long kedaluwarsa = System.currentTimeMillis() + TTL_OTP_MILLIS;
        sesi.setTantanganOtp(new Sesi.Tantangan(id, u.email, kode, kedaluwarsa));
        return kode;
    }

    /**
     * Tahap 2: verifikasi kode OTP lalu masuk sesi (memuat peran lengkap:
     * user + mahasiswa + pengurus, pengganti muatUlangSesi versi Node.js).
     *
     * <p>Metode lama yang menerima email tetap dipertahankan untuk
     * kompatibilitas. Kode diverifikasi terhadap challenge yang sudah
     * terikat akun, sehingga input email/NIM tidak dapat mengganti akun
     * tujuan challenge.</p>
     */
    public static void tahapVerifikasi(Sesi sesi, String email, String kode)
            throws SQLException {
        tahapVerifikasiInternal(sesi, email, kode);
    }

    /** Bentuk ringkas verifikasi OTP tanpa parameter identitas. */
    public static void tahapVerifikasi(Sesi sesi, String kode) throws SQLException {
        tahapVerifikasiInternal(sesi, null, kode);
    }

    private static void tahapVerifikasiInternal(Sesi sesi, String identitas, String kode)
            throws SQLException {
        Sesi.Tantangan t = sesi.tantanganOtp();
        if (t == null) {
            throw new GalatBisnis("Sesi verifikasi tidak ditemukan. Silakan masuk kembali.");
        }
        long sekarang = System.currentTimeMillis();
        if (t.kedaluwarsa(sekarang)) {
            sesi.setTantanganOtp(null);
            throw new GalatBisnis("Kode verifikasi telah kedaluwarsa. Silakan masuk kembali.");
        }

        String id = identitas == null ? "" : identitas.trim().toLowerCase();
        if (id.length() > 0 && !id.equalsIgnoreCase(t.identitas)
                && !id.equalsIgnoreCase(t.email)) {
            throw new GalatBisnis("Kode verifikasi tidak sesuai dengan akun ini.");
        }

        String kodeMasuk = kode == null ? "" : kode.trim();
        if (!samaSecret(t.kode, kodeMasuk)) {
            int percobaan = t.tambahPercobaan();
            int tersisa = MAKS_PERCOBAAN_OTP - percobaan;
            if (tersisa <= 0) {
                sesi.setTantanganOtp(null);
                throw new GalatBisnis("Terlalu banyak percobaan. Silakan masuk kembali.");
            }
            throw new GalatBisnis("Kode verifikasi salah. Sisa percobaan: " + tersisa + ".");
        }

        User u = DataUser.login(t.email);
        if (u == null) {
            sesi.setTantanganOtp(null);
            throw new GalatBisnis("Akun tidak ditemukan.");
        }
        // Challenge baru dibuang hanya setelah seluruh profil sesi berhasil
        // dimuat; bila koneksi gagal, pengguna dapat mencoba kode kembali.
        sesi.masuk(u);
        sesi.setTantanganOtp(null);
    }

    /** Perbandingan waktu-tetap untuk rahasia pendek seperti OTP/sandi demo. */
    private static boolean samaSecret(String a, String b) {
        byte[] kiri = (a == null ? "" : a).getBytes(StandardCharsets.UTF_8);
        byte[] kanan = (b == null ? "" : b).getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(kiri, kanan);
    }

    /** Keluar (UC #12): kosongkan sesi dan kembali ke P001. */
    public static void keluar(Sesi sesi) {
        sesi.kosongkan();
    }
}
