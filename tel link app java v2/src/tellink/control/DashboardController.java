package tellink.control;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import tellink.entity.DataStatistik;
import tellink.entity.DataUKM;
import tellink.model.MediaSosial;
import tellink.model.PengurusUKM;
import tellink.model.Statistik;
import tellink.model.UKM;
import tellink.sesi.Sesi;
import tellink.util.GalatBisnis;

/**
 * Controller: DashboardController — dashboard pengurus UKM.
 * UC #3 (kelola profil, FR-04), UC #6 (media sosial, FR-07), UC #7 (statistik, FR-08).
 * Layar: P011 (profil + tab media sosial) dan P015 (statistik).
 */
public final class DashboardController {

    private DashboardController() { }

    /** Bidang tetap untuk dropdown P011 (melengkapi data yang ada di basis data). */
    private static final String[] BIDANG_TETAP = {
        "Olahraga", "Musik", "Teknologi", "Seni dan Media", "Seni dan Budaya",
        "Bahasa", "Literasi" };

    /** Validasi URL per platform (UC #6 alur alternatif "Galat Format"). */
    private static final Map<String, Pattern> POLA_PLATFORM = new LinkedHashMap<String, Pattern>();
    static {
        POLA_PLATFORM.put("Instagram", Pattern.compile("(?i)^(https?://)?(www\\.)?instagram\\.com/"));
        POLA_PLATFORM.put("Facebook", Pattern.compile("(?i)^(https?://)?(www\\.)?facebook\\.com/"));
        POLA_PLATFORM.put("Line", Pattern.compile("(?i)^(https?://)?(www\\.)?line\\.me/"));
        POLA_PLATFORM.put("TikTok", Pattern.compile("(?i)^(https?://)?(www\\.)?tiktok\\.com/"));
        POLA_PLATFORM.put("Telegram", Pattern.compile("(?i)^(https?://)?(www\\.)?t\\.me/"));
        POLA_PLATFORM.put("Twitter/X", Pattern.compile("(?i)^(https?://)?(www\\.)?(twitter|x)\\.com/"));
    }

    /** Daftar pilihan platform normatif SRS (FR-07). */
    public static String[] daftarPlatform() {
        return POLA_PLATFORM.keySet().toArray(new String[0]);
    }

    /** Data untuk tab Info Profil P011. */
    public static class ProfilInfo {
        public final PengurusUKM aktif;
        public final UKM ukm;
        public final List<String> bidangList;

        public ProfilInfo(PengurusUKM aktif, UKM ukm, List<String> bidangList) {
            this.aktif = aktif;
            this.ukm = ukm;
            this.bidangList = bidangList;
        }
    }

    /** Tentukan UKM aktif (dipakai bersama P011/P015/P016/P017). */
    public static PengurusUKM ukmAktif(Sesi sesi) {
        if (!sesi.bolehPengurus()) {
            throw new GalatBisnis("Halaman ini hanya untuk Pengurus UKM.");
        }
        return sesi.pastikanUkmAktif();
    }

    public static ProfilInfo bukaProfil(Sesi sesi) throws SQLException {
        PengurusUKM aktif = ukmAktif(sesi);
        UKM ukm = DataUKM.detailUKM(aktif.ukmId);
        // gabungkan bidang dari basis data + daftar tetap, urutkan, tanpa duplikat
        List<String> gabungan = new ArrayList<String>();
        for (String b : DataUKM.daftarBidang()) {
            if (!gabungan.contains(b)) gabungan.add(b);
        }
        for (String b : BIDANG_TETAP) {
            if (!gabungan.contains(b)) gabungan.add(b);
        }
        Collections.sort(gabungan);
        return new ProfilInfo(aktif, ukm, gabungan);
    }

    /**
     * Query #4 (DPPL Bab 3). Status rekrutmen P011: Buka=Aktif, Tutup=Nonaktif.
     * Setelah menyimpan, sesi dimuat ulang agar tampilan ikut perbarui.
     */
    public static void simpanProfil(Sesi sesi, String bidangKegiatan, String deskripsi,
                                    String kontak, String statusRekrutmen) throws SQLException {
        // FR-04: hanya Ketua UKM (admin utama) yang boleh mengubah profil.
        if (!sesi.bolehUbahProfil()) {
            throw new GalatBisnis(
                    "Hanya Ketua UKM aktif yang dapat mengubah profil UKM.");
        }
        PengurusUKM aktif = ukmAktif(sesi);
        String bidang = bidangKegiatan == null ? "" : bidangKegiatan.trim();
        if (bidang.isEmpty()) {
            throw new GalatBisnis("Bidang kegiatan wajib dipilih.");
        }
        String statusDb;
        if ("Buka".equals(statusRekrutmen)) statusDb = "Aktif";
        else if ("Tutup".equals(statusRekrutmen)) statusDb = "Nonaktif";
        else throw new GalatBisnis("Status rekrutmen tidak valid.");
        int berubah = DataUKM.updateProfil(aktif.ukmId, bidang,
                deskripsi == null ? "" : deskripsi.trim(),
                kontak == null ? "" : kontak.trim(), statusDb);
        if (berubah != 1) throw new GalatBisnis("UKM tidak ditemukan.");
        sesi.muatUlang();
    }

    public static List<MediaSosial> daftarMedsos(Sesi sesi) throws SQLException {
        PengurusUKM aktif = ukmAktif(sesi);
        return DataUKM.mediaSosial(aktif.ukmId);
    }

    /**
     * UC #6: validasi lalu simpan tautan media sosial
     * (Validate Social Media Link + Simpan Social Media pada DPPL).
     */
    public static void simpanMedsos(Sesi sesi, String platform, String username, String url)
            throws SQLException {
        // FR-07: media sosial dikelola Ketua dan Pengurus UKM aktif.
        if (!sesi.bolehUbahMedsos()) {
            throw new GalatBisnis(
                    "Hanya Ketua atau Pengurus UKM aktif yang dapat mengubah media sosial.");
        }
        PengurusUKM aktif = ukmAktif(sesi);
        String u = url == null ? "" : url.trim();
        String nama = username == null ? "" : username.trim();
        if (platform == null || platform.isEmpty() || nama.isEmpty() || u.isEmpty()) {
            throw new GalatBisnis("Platform, username, dan URL wajib diisi.");
        }
        if (nama.length() > 80) throw new GalatBisnis("Username maksimal 80 karakter.");
        if (u.length() > 255) throw new GalatBisnis("URL maksimal 255 karakter.");
        Pattern pola = POLA_PLATFORM.get(platform);
        if (pola == null) {
            throw new GalatBisnis("Platform media sosial tidak didukung.");
        }
        boolean urlValid = false;
        try {
            java.net.URI uri = java.net.URI.create(u);
            String host = uri.getHost();
            urlValid = ("https".equalsIgnoreCase(uri.getScheme()) || "http".equalsIgnoreCase(uri.getScheme()))
                    && host != null && pola.matcher(u).find();
        } catch (RuntimeException diabaikan) {
            // Format URL tidak valid.
        }
        if (!urlValid) {
            // UC #6 alternative flow + mockup P011 "Galat Format"
            throw new GalatBisnis("Format URL tidak valid untuk " + platform
                    + ". Masukkan URL resmi yang valid.");
        }
        DataUKM.simpanMediaSosial(aktif.ukmId, platform, nama, u);
    }

    public static void hapusMedsos(Sesi sesi, int mediaSosialId) throws SQLException {
        // FR-07: media sosial dikelola Ketua dan Pengurus UKM aktif.
        if (!sesi.bolehUbahMedsos()) {
            throw new GalatBisnis(
                    "Hanya Ketua atau Pengurus UKM aktif yang dapat mengubah media sosial.");
        }
        PengurusUKM aktif = ukmAktif(sesi);
        DataUKM.hapusMediaSosial(aktif.ukmId, mediaSosialId);
    }

    public static Statistik statistikUKM(Sesi sesi) throws SQLException {
        PengurusUKM aktif = ukmAktif(sesi);
        return DataStatistik.statistikUKM(aktif.ukmId);
    }
}
