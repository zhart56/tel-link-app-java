package tellink.sesi;

import java.sql.SQLException;
import java.util.Collections;
import java.util.List;

import tellink.entity.DataUKM;
import tellink.entity.DataUser;
import tellink.model.Mahasiswa;
import tellink.model.PengurusUKM;
import tellink.model.UKM;
import tellink.model.User;

/**
 * Sesi login pengguna (pengganti express-session pada versi Node.js).
 * Menyimpan: user, profil mahasiswa, daftar UKM yang diurus, UKM aktif,
 * tantangan OTP login, dan pesan flash sekali-baca.
 */
public class Sesi {

    /**
     * Tantangan kode authenticator (TOTP) tahap login kedua.
     *
     * <p>Kode hanya berlaku selama masa berlaku tertentu dan memiliki
     * batas percobaan agarOTP tidak dapat ditebak tanpa batas.</p>
     */
    public static class Tantangan {
        /** Identitas yang diketik pengguna (email atau NIM). */
        public final String identitas;
        /** Email kanonik akun tujuan challenge. */
        public final String email;
        /** Kode OTP sementara; hanya hidup di memori proses. */
        public final String kode;
        /** Rahasia TOTP (Base32); null pada challenge lama/kode tetap. */
        public final String rahasia;
        /** True bila akun belum enroll authenticator (rahasia baru dibuat). */
        public final boolean perluEnroll;
        /** Waktu kedaluwarsa challenge dalam milidetik epoch. */
        public final long kedaluwarsaPada;
        /** Jumlah percobaan kode yang salah. */
        private int percobaan;

        public Tantangan(String identitas, String email, String kode, long kedaluwarsaPada) {
            this(identitas, email, kode, null, false, kedaluwarsaPada);
        }

        public Tantangan(String identitas, String email, String kode,
                         String rahasia, boolean perluEnroll,
                         long kedaluwarsaPada) {
            this.identitas = identitas;
            this.email = email;
            this.kode = kode;
            this.rahasia = rahasia;
            this.perluEnroll = perluEnroll;
            this.kedaluwarsaPada = kedaluwarsaPada;
        }

        public boolean kedaluwarsa(long sekarang) {
            return sekarang > kedaluwarsaPada;
        }

        public int tambahPercobaan() {
            return ++percobaan;
        }

        public int percobaan() {
            return percobaan;
        }
    }

    private User user;
    private Mahasiswa mahasiswa;
    private List<PengurusUKM> pengurus = Collections.<PengurusUKM>emptyList();
    private int ukmAktif;
    private Tantangan tantanganOtp;
    private String[] flash; // { tipe, teks } sekali-baca

    public boolean sudahMasuk() {
        return user != null;
    }

    public User user() {
        return user;
    }

    public Mahasiswa mahasiswa() {
        return mahasiswa;
    }

    public List<PengurusUKM> pengurus() {
        return pengurus;
    }

    /**
     * Admin Aplikasi: satu akun pemeliharaan khusus (role "admin").
     * Bukan aktor bisnis UKM; berhak atas seluruh UKM untuk keperluan
     * pemeliharaan dan pengawasan aplikasi (lihat Panel Admin P018).
     */
    public boolean isAdmin() {
        return user != null && "admin".equals(user.role);
    }

    /** Apakah pengguna berhak membuka area Pengurus UKM (NFR-01 RBAC). */
    public boolean bolehPengurus() {
        return isAdmin() || (user != null && !pengurus.isEmpty());
    }

    /** Hanya Ketua yang boleh mengubah profil UKM (admin aplikasi bebas). */
    public boolean bolehUbahProfil() {
        if (isAdmin()) return true;
        PengurusUKM aktif = pengurusAktif();
        return aktif != null && aktif.adminLevel != null
                && "Ketua".equals(aktif.adminLevel);
    }

    /** Ketua dan Pengurus yang boleh memverifikasi pendaftaran. */
    public boolean bolehVerifikasiPendaftaran() {
        if (isAdmin()) return true;
        PengurusUKM aktif = pengurusAktif();
        if (aktif == null || aktif.adminLevel == null) return false;
        return "Ketua".equals(aktif.adminLevel) || "Pengurus".equals(aktif.adminLevel);
    }

    /** Ketua dan Pengurus yang boleh mengelola event. */
    public boolean bolehKelolaEvent() {
        if (isAdmin()) return true;
        PengurusUKM aktif = pengurusAktif();
        if (aktif == null || aktif.adminLevel == null) return false;
        return "Ketua".equals(aktif.adminLevel) || "Pengurus".equals(aktif.adminLevel);
    }

    /**
     * Untuk Admin Aplikasi, daftar kepengurusan disintesiskan menjadi
     * Ketua pada SELURUH UKM agar seluruh alur per-UKM yang ada tetap
     * bekerja tanpa jalur khusus di controller.
     */
    private void sintesisAdmin() throws SQLException {
        if (!isAdmin()) return;
        java.util.List<PengurusUKM> semua =
                new java.util.ArrayList<PengurusUKM>();
        for (UKM u : DataUKM.semuaUKM()) {
            semua.add(new PengurusUKM(user.userId, u.ukmId, u.namaUKM,
                    "Admin Aplikasi", "Ketua"));
        }
        pengurus = semua;
    }

    /** Ketua dan Pengurus yang boleh mengelola tautan media sosial. */
    public boolean bolehUbahMedsos() {
        return bolehKelolaEvent();
    }

    public int ukmAktif() {
        return ukmAktif;
    }

    public void setUkmAktif(int ukmId) {
        this.ukmAktif = ukmId;
    }

    public Tantangan tantanganOtp() {
        return tantanganOtp;
    }

    public void setTantanganOtp(Tantangan t) {
        this.tantanganOtp = t;
    }

    /** UKM yang sedang dikelola: dipakai layar P011/P015/P016/P017. */
    public PengurusUKM pengurusAktif() {
        for (PengurusUKM p : pengurus) {
            if (p.ukmId == ukmAktif) return p;
        }
        return pengurus.isEmpty() ? null : pengurus.get(0);
    }

    /** Pastikan ukmAktif valid; kembalikan pengurus aktifnya. */
    public PengurusUKM pastikanUkmAktif() {
        if (pengurus.isEmpty()) return null;
        for (PengurusUKM p : pengurus) {
            if (p.ukmId == ukmAktif) return p;
        }
        ukmAktif = pengurus.get(0).ukmId;
        return pengurus.get(0);
    }

    /** Masuk sesi lalu muat seluruh data turunannya dari basis data. */
    public void masuk(User u) throws SQLException {
        if (u == null) throw new IllegalArgumentException("User tidak boleh null.");
        // Muat seluruh dependensi ke variabel lokal terlebih dahulu. Bila
        // salah satu query gagal, sesi lama tetap utuh dan user belum masuk.
        User profil = DataUser.profil(u.userId);
        Mahasiswa mhs = DataUser.profilMahasiswa(u.userId);
        List<PengurusUKM> p = DataUser.pengurusDikelola(u.userId);

        this.user = profil != null ? profil : u;
        this.mahasiswa = mhs;
        this.pengurus = p;
        sintesisAdmin();
        if (!pengurus.isEmpty()) pastikanUkmAktif();
    }

    /** Muat ulang profil, mahasiswa, dan kepengurusan dari basis data. */
    public void muatUlang() throws SQLException {
        if (user == null) return;
        User profil = DataUser.profil(user.userId);
        Mahasiswa mhs = DataUser.profilMahasiswa(user.userId);
        List<PengurusUKM> p = DataUser.pengurusDikelola(user.userId);
        this.user = profil != null ? profil : user;
        this.mahasiswa = mhs;
        this.pengurus = p;
        sintesisAdmin();
        if (!pengurus.isEmpty()) pastikanUkmAktif();
    }

    /** Keluar (UC #12): kosongkan seluruh keadaan sesi. */
    public void kosongkan() {
        user = null;
        mahasiswa = null;
        pengurus = Collections.<PengurusUKM>emptyList();
        ukmAktif = 0;
        tantanganOtp = null;
        flash = null;
    }

    public void setFlash(String tipe, String teks) {
        this.flash = new String[] { tipe, teks };
    }

    /** Ambil pesan flash lalu hapus (sekali-baca). */
    public String[] ambilFlash() {
        String[] f = flash;
        flash = null;
        return f;
    }
}
