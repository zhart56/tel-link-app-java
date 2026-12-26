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
 * Login desktop dua tahap: kredensial (NIM/email + kata sandi) lalu kode
 * authenticator TOTP 6 digit. Rancangan produksi SRS memakai OAuth 2.0/OIDC
 * ke SSO kampus; TOTP lokal di bawah ini adalah penyesuaian mode prototipe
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
        // Authenticator: pakai rahasia tersimpan; bila akun belum enroll,
        // buat rahasia baru untuk challenge (difinalisasi saat kode cocok).
        String rahasia = u.totpSecret;
        boolean enroll = rahasia == null || rahasia.isEmpty();
        if (enroll) {
            rahasia = tellink.util.Totp.buatRahasia();
        }
        String kode = tellink.util.Totp.kodeSaatIni(rahasia);
        long kedaluwarsa = System.currentTimeMillis() + TTL_OTP_MILLIS;
        sesi.setTantanganOtp(
                new Sesi.Tantangan(id, u.email, kode, rahasia, enroll, kedaluwarsa));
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
        // Authenticator: cocokkan dengan TOTP dari rahasia challenge
        // (challenge lama tanpa rahasia dibandingkan dengan kode tetap).
        boolean cocok = t.rahasia != null
                ? tellink.util.Totp.cocok(t.rahasia, kodeMasuk)
                : samaSecret(t.kode, kodeMasuk);
        if (!cocok) {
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
        // Enrolmen authenticator selesai: simpan rahasia TOTP untuk login berikut.
        if (t.perluEnroll && t.rahasia != null) {
            DataUser.simpanTotpSecret(u.userId, t.rahasia);
        }
        // Challenge baru dibuang hanya setelah seluruh profil sesi berhasil
        // dimuat; bila koneksi gagal, pengguna dapat mencoba kode kembali.
        sesi.masuk(u);
        sesi.setTantanganOtp(null);
    }

    /**
     * Daftar akun mahasiswa baru pada mode Daftar Akun P001.
     * E-mail dan NIM harus unik; sandi minimal 6 karakter. Akun dibuat
     * dengan peran {@code mahasiswa} beserta profil mahasiswa.
     */
    public static void daftarAkun(String nama, String nim, String email,
                                  String sandi, String konfirmasiSandi,
                                  String fakultas, int angkatan,
                                  String rahasiaTotp, String kodeKonfirmasi)
            throws SQLException {
        String namaBersih = nama == null ? "" : nama.trim();
        String nimBersih = nim == null ? "" : nim.trim();
        String emailBersih =
                (email == null ? "" : email.trim()).toLowerCase();
        String fakultasBersih =
                fakultas == null ? "" : fakultas.trim();
        String sandiBersih = sandi == null ? "" : sandi;
        if (namaBersih.isEmpty() || namaBersih.length() > 100) {
            throw new GalatBisnis("Nama wajib diisi (maksimal 100 karakter).");
        }
        if (!nimBersih.matches("\\d{8,15}")) {
            throw new GalatBisnis("NIM harus berisi 8 sampai 15 angka.");
        }
        if (!emailBersih.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")
                || emailBersih.length() > 100) {
            throw new GalatBisnis("Alamat e-mail tidak valid.");
        }
        if (sandiBersih.length() < 6) {
            throw new GalatBisnis("Kata sandi minimal 6 karakter.");
        }
        if (konfirmasiSandi == null || !sandiBersih.equals(konfirmasiSandi)) {
            throw new GalatBisnis("Konfirmasi kata sandi tidak cocok.");
        }
        if (fakultasBersih.isEmpty() || fakultasBersih.length() > 80) {
            throw new GalatBisnis("Fakultas wajib dipilih.");
        }
        if (angkatan < 2000 || angkatan > 2100) {
            throw new GalatBisnis("Tahun angkatan tidak valid.");
        }
        if (rahasiaTotp == null || rahasiaTotp.isEmpty()
                || !tellink.util.Totp.cocok(rahasiaTotp, kodeKonfirmasi)) {
            throw new GalatBisnis(
                    "Kode authenticator tidak cocok. Pindai QR lalu "
                            + "masukkan kode 6 digit yang tampil.");
        }
        if (tellink.util.Database.angka(
                "SELECT COUNT(*) FROM users WHERE email = :email",
                tellink.util.Database.p("email", emailBersih)) > 0) {
            throw new GalatBisnis("Alamat e-mail sudah terdaftar.");
        }
        if (tellink.util.Database.angka(
                "SELECT COUNT(*) FROM mahasiswa WHERE NIM = :nim",
                tellink.util.Database.p("nim", nimBersih)) > 0) {
            throw new GalatBisnis("NIM sudah terdaftar.");
        }
        int idUser = tellink.util.Database.eksekusiKunci(
                "INSERT INTO users (email, password, name, role, totp_secret) "
                        + "VALUES (:email, :sandi, :nama, 'mahasiswa', :rahasia)",
                tellink.util.Database.p(
                        "email", emailBersih,
                        "sandi", sandiBersih,
                        "nama", namaBersih,
                        "rahasia", rahasiaTotp));
        if (idUser <= 0) {
            throw new GalatBisnis("Gagal membuat akun. Coba lagi.");
        }
        tellink.util.Database.eksekusi(
                "INSERT INTO mahasiswa (user_id, NIM, fakultas, angkatan) "
                        + "VALUES (:uid, :nim, :fakultas, :angkatan)",
                tellink.util.Database.p(
                        "uid", idUser,
                        "nim", nimBersih,
                        "fakultas", fakultasBersih,
                        "angkatan", angkatan));
    }

    /** Buat rahasia TOTP baru (untuk enrolmen QR pada P001). */
    public static String buatRahasiaTotp() {
        return tellink.util.Totp.buatRahasia();
    }

    /** Kode TOTP saat ini dari rahasia (untuk simulasi & pengujian). */
    public static String kodeTotp(String rahasia) {
        return tellink.util.Totp.kodeSaatIni(rahasia);
    }

    /** URI otpauth untuk QR enrolmen authenticator. */
    public static String uriOtp(String email, String rahasia) {
        return tellink.util.Totp.uriOtp(email, rahasia);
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
