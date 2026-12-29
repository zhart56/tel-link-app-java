package tellink.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Bantu format tampilan (tanggal Indonesia, monogram UKM) — dipakai boundary. */
public final class Format {

    private static final String[] NAMA_HARI = {
        "Minggu", "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu" };
    private static final String[] NAMA_BULAN = {
        "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember" };

    private static final DateTimeFormatter POLA_DATETIME =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private Format() { }

    /** '2026-09-19' -> 'Sabtu, 19 September 2026' (format mockup DPPL). */
    public static String tanggal(String iso) {
        if (iso == null || iso.isEmpty()) return "-";
        String tgl = iso.length() > 10 ? iso.substring(0, 10) : iso;
        try {
            LocalDate d = LocalDate.parse(tgl, DateTimeFormatter.ISO_LOCAL_DATE);
            return NAMA_HARI[d.getDayOfWeek().getValue() % 7] + ", " + d.getDayOfMonth()
                    + " " + namaBulan(d.getMonthValue()) + " " + d.getYear();
        } catch (RuntimeException gagal) {
            return iso;
        }
    }

    /** Nama bulan Indonesia untuk nomor bulan 1-12. */
    public static String namaBulan(int bulan) {
        return NAMA_BULAN[bulan - 1];
    }

    /**
     * '2026-10-01 09:12:00' -> 'Kamis, 1 Oktober 2026 09.12'.
     * Nilai tanpa jam (tanggal saja) tetap tampil sebagai tanggal.
     */
    public static String waktu(String nilai) {
        if (nilai == null || nilai.trim().isEmpty()) return "-";
        LocalDateTime dt = keDateTime(nilai);
        if (dt == null) return tanggal(nilai);
        String hasil = tanggal(nilai);
        if (nilai.trim().length() > 10) {
            hasil += " " + jam(dt);
        }
        return hasil;
    }

    /** Jam dari datetime, mis. '09.12' (kosong bila nilai tidak valid). */
    public static String jam(String nilai) {
        LocalDateTime dt = keDateTime(nilai);
        return dt == null ? "" : jam(dt);
    }

    /** Format jam 'HH.mm' dari LocalDateTime. */
    public static String jam(LocalDateTime waktu) {
        return String.format(Locale.ROOT, "%02d.%02d",
                Integer.valueOf(waktu.getHour()), Integer.valueOf(waktu.getMinute()));
    }

    /**
     * Baca nilai tanggal/datetime basis data. Menerima 'YYYY-MM-DD' maupun
     * 'YYYY-MM-DD HH:mm[:ss]' (termasuk pemisah 'T').
     * @return LocalDateTime, atau null bila tidak dapat dibaca.
     */
    public static LocalDateTime keDateTime(String nilai) {
        if (nilai == null) return null;
        String s = nilai.trim();
        if (s.isEmpty()) return null;
        try {
            if (s.length() == 10) {
                return LocalDate.parse(s, DateTimeFormatter.ISO_LOCAL_DATE).atStartOfDay();
            }
            s = s.replace('T', ' ');
            if (s.length() > 19) s = s.substring(0, 19);
            if (s.length() == 16) s = s + ":00";
            return LocalDateTime.parse(s, POLA_DATETIME);
        } catch (RuntimeException gagal) {
            return null;
        }
    }

    /**
     * Normalisasi input tanggal/datetime ke 'YYYY-MM-DD HH:mm:ss'.
     * Tanggal saja dianggap pukul 00:00:00. Null bila tidak valid.
     */
    public static String normalisasiDateTime(String nilai) {
        LocalDateTime dt = keDateTime(nilai);
        return dt == null ? null : dt.format(POLA_DATETIME);
    }

    /** Waktu sekarang (presisi detik) untuk validasi masa lalu/terjadwal. */
    public static LocalDateTime sekarang() {
        return LocalDateTime.now().withNano(0);
    }

    /** True bila tanggal/jam event sudah lewat atau tepat sekarang. */
    public static boolean sudahLewat(String nilai) {
        LocalDateTime dt = keDateTime(nilai);
        return dt != null && !dt.isAfter(LocalDateTime.now());
    }

    /** Dua huruf pertama nama UKM untuk monogram logo. */
    public static String monogram(String nama) {
        String bersih = (nama == null ? "?" : nama).replace("UKM", "").trim();
        String[] kata = bersih.split("\\s+");
        StringBuilder sb = new StringBuilder();
        int ambil = 0;
        for (String k : kata) {
            if (k.isEmpty()) continue;
            sb.append(Character.toUpperCase(k.charAt(0)));
            if (++ambil == 2) break;
        }
        String hasil = sb.toString();
        return hasil.isEmpty() ? "UK" : hasil;
    }

    /** Teks aman: null -> "". */
    public static String teks(Object o) {
        return o == null ? "" : String.valueOf(o);
    }

    /** Tanggal hari ini dalam format ISO 'yyyy-MM-dd'. */
    public static String hariIni() {
        return LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);
    }

    /** Tahun berjalan, mis. "2026". */
    public static String tahunSekarang() {
        return String.valueOf(LocalDate.now().getYear());
    }
}
