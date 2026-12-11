package tellink.util;

import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/**
 * Totp — autentikasi berbasis waktu (RFC 6238) untuk aplikasi authenticator.
 *
 * <p>Rahasia disimpan sebagai Base32 (RFC 4648). Kode terdiri dari 6 digit
 * yang berubah setiap 30 detik; verifikasi menerima jendela ±1 langkah
 * untuk menoleransi perbedaan jam perangkat.</p>
 */
public final class Totp {

    private static final char[] ABJAD_B32 = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567".toCharArray();
    private static final SecureRandom ACAK = new SecureRandom();
    private static final int UKURAN_RAHASIA = 20;
    private static final long LANGKAH_DETIK = 30L;

    private Totp() { }

    /** Buat rahasia baru (Base32, 20 byte acak -> 32 karakter). */
    public static String buatRahasia() {
        byte[] kunci = new byte[UKURAN_RAHASIA];
        ACAK.nextBytes(kunci);
        return keBase32(kunci);
    }

    /** Kode 6 digit saat ini dari rahasia Base32. */
    public static String kodeSaatIni(String rahasiaBase32) {
        return kodePada(rahasiaBase32,
                System.currentTimeMillis() / 1000L);
    }

    /** Kode 6 digit untuk waktu epoch tertentu (detik). */
    public static String kodePada(String rahasiaBase32, long epochDetik) {
        byte[] kunci = dariBase32(rahasiaBase32);
        long langkah = epochDetik / LANGKAH_DETIK;
        byte[] pesan = new byte[8];
        for (int i = 7; i >= 0; i--) {
            pesan[i] = (byte) (langkah & 0xFF);
            langkah >>= 8;
        }
        try {
            Mac mac = Mac.getInstance("HmacSHA1");
            mac.init(new SecretKeySpec(kunci, "HmacSHA1"));
            byte[] hash = mac.doFinal(pesan);
            int offset = hash[hash.length - 1] & 0x0F;
            int biner = ((hash[offset] & 0x7F) << 24)
                    | ((hash[offset + 1] & 0xFF) << 16)
                    | ((hash[offset + 2] & 0xFF) << 8)
                    | (hash[offset + 3] & 0xFF);
            return String.format("%06d", biner % 1_000_000);
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            throw new IllegalStateException("HMAC-SHA1 tidak tersedia", e);
        }
    }

    /** Benar bila kode cocok pada langkah saat ini atau ±1 langkah. */
    public static boolean cocok(String rahasiaBase32, String kode) {
        if (rahasiaBase32 == null || kode == null) return false;
        long sekarang = System.currentTimeMillis() / 1000L;
        String bersih = kode.trim();
        for (long geser = -LANGKAH_DETIK; geser <= LANGKAH_DETIK; geser += LANGKAH_DETIK) {
            if (kodePada(rahasiaBase32, sekarang + geser).equals(bersih)) {
                return true;
            }
        }
        return false;
    }

    /** URI otpauth untuk QR enrolmen (dipindai aplikasi authenticator). */
    public static String uriOtp(String email, String rahasiaBase32) {
        String label = "Tel-Link:" + (email == null ? "" : email.trim());
        return "otpauth://totp/" + label
                + "?secret=" + rahasiaBase32 + "&issuer=Tel-Link&digits=6";
    }

    // ------------------------------------------------------------ Base32
    static String keBase32(byte[] data) {
        StringBuilder out = new StringBuilder((data.length * 8 + 4) / 5);
        int akumulator = 0;
        int sisaBit = 0;
        for (byte b : data) {
            akumulator = (akumulator << 8) | (b & 0xFF);
            sisaBit += 8;
            while (sisaBit >= 5) {
                sisaBit -= 5;
                out.append(ABJAD_B32[(akumulator >>> sisaBit) & 0x1F]);
            }
        }
        if (sisaBit > 0) {
            out.append(ABJAD_B32[(akumulator << (5 - sisaBit)) & 0x1F]);
        }
        return out.toString();
    }

    static byte[] dariBase32(String teks) {
        String bersih = teks == null ? "" : teks.trim().toUpperCase()
                .replace(" ", "").replace("-", "");
        byte[] hasil = new byte[bersih.length() * 5 / 8];
        int akumulator = 0;
        int sisaBit = 0;
        int posisi = 0;
        for (int i = 0; i < bersih.length(); i++) {
            int nilai = indeksBase32(bersih.charAt(i));
            if (nilai < 0) {
                throw new IllegalArgumentException(
                        "Rahasia authenticator tidak valid.");
            }
            akumulator = (akumulator << 5) | nilai;
            sisaBit += 5;
            while (sisaBit >= 8) {
                sisaBit -= 8;
                hasil[posisi++] = (byte) ((akumulator >>> sisaBit) & 0xFF);
            }
        }
        if (posisi == hasil.length) return hasil;
        byte[] pas = new byte[posisi];
        System.arraycopy(hasil, 0, pas, 0, posisi);
        return pas;
    }

    private static int indeksBase32(char c) {
        if (c >= 'A' && c <= 'Z') return c - 'A';
        if (c >= '2' && c <= '7') return c - '2' + 26;
        return -1;
    }
}
