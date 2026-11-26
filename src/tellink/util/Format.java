package tellink.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/** Bantu format tampilan (tanggal Indonesia, monogram UKM) — dipakai boundary. */
public final class Format {

    private static final String[] NAMA_HARI = {
        "Minggu", "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu" };
    private static final String[] NAMA_BULAN = {
        "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember" };

    private Format() { }

    /** '2026-09-19' -> 'Sabtu, 19 September 2026' (format mockup DPPL). */
    public static String tanggal(String iso) {
        if (iso == null || iso.isEmpty()) return "-";
        String tgl = iso.length() > 10 ? iso.substring(0, 10) : iso;
        try {
            LocalDate d = LocalDate.parse(tgl, DateTimeFormatter.ISO_LOCAL_DATE);
            return NAMA_HARI[d.getDayOfWeek().getValue() % 7] + ", " + d.getDayOfMonth()
                    + " " + NAMA_BULAN[d.getMonthValue() - 1] + " " + d.getYear();
        } catch (RuntimeException gagal) {
            return iso;
        }
    }

    /** '2026-10-01 09:12:00' -> '1 Oktober 2026 09.12'. */
    public static String waktu(String nilai) {
        if (nilai == null || nilai.isEmpty()) return "-";
        String[] bagian = nilai.split(" ");
        String jam = bagian.length > 1 ? bagian[1].replace(":", ".").substring(0, 5) : "";
        return tanggal(bagian[0]) + (jam.isEmpty() ? "" : " " + jam);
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
