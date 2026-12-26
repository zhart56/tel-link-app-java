package tellink.boundary;

import tellink.sesi.Sesi;

/**
 * Antarmuka konteks aplikasi yang diberikan BingkaiUtama kepada setiap
 * layar: akses sesi, navigasi antar layar P002-P017, dan pesan flash.
 * (Pengganti res.redirect() + req.session pada versi Node.js.)
 */
public interface Aplikasi {

    Sesi sesi();

    /** Navigasi: tampilkan layar berkode P002..P017 tanpa argumen. */
    void tampilkan(String kodeLayar);

    /** Navigasi dengan argumen (mis. P003 butuh ukm_id). */
    void tampilkan(String kodeLayar, Object arg);

    /** Pesan sekali-baca (pengganti session.flash). */
    void setFlash(String tipe, String teks);

    /** Perbarui navigasi: badge notifikasi + tombol area pengurus. */
    void perbaruiNav();
}
