package tellink.control;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import tellink.sesi.Sesi;
import tellink.util.Database;
import tellink.util.GalatBisnis;
import tellink.util.MigrasiBasisData;

/**
 * Controller: AdminController — Panel Admin Aplikasi (P018).
 * Khusus satu akun Admin Aplikasi (pemeliharaan): status aplikasi,
 * migrasi skema, dan reset data demo ke seed awal.
 */
public final class AdminController {

    private AdminController() { }

    /** Ringkasan status aplikasi untuk panel admin. */
    public static class HasilAdmin {
        public final String versiServer;
        public final int pengguna;
        public final int ukm;
        public final int event;
        public final int pendaftaranMenunggu;
        public final int notifikasiBelumDibaca;
        public final int outboxGagal;
        public final int outboxPending;
        public final List<String> outboxGagalBaris;

        public HasilAdmin(String versiServer, int pengguna, int ukm, int event,
                          int pendaftaranMenunggu, int notifikasiBelumDibaca,
                          int outboxGagal, int outboxPending,
                          List<String> outboxGagalBaris) {
            this.versiServer = versiServer;
            this.pengguna = pengguna;
            this.ukm = ukm;
            this.event = event;
            this.pendaftaranMenunggu = pendaftaranMenunggu;
            this.notifikasiBelumDibaca = notifikasiBelumDibaca;
            this.outboxGagal = outboxGagal;
            this.outboxPending = outboxPending;
            this.outboxGagalBaris = outboxGagalBaris;
        }
    }

    private static void wajibAdmin(Sesi sesi) {
        if (sesi == null || !sesi.isAdmin()) {
            throw new GalatBisnis(
                    "Hanya Admin Aplikasi yang dapat mengakses panel pemeliharaan.");
        }
    }

    /** Status ringkas aplikasi (hanya Admin Aplikasi). */
    public static HasilAdmin ringkasan(Sesi sesi) throws SQLException {
        wajibAdmin(sesi);
        String versi = Database.satu("SELECT VERSION()", Database.p(),
                rs -> rs.getString(1));
        List<String> gagal = Database.daftar(
                "SELECT dedupe_key, recipient_id, COALESCE(last_error, '-') "
                        + "FROM notification_outbox "
                        + "WHERE delivery_status = 'FAILED' "
                        + "ORDER BY outbox_id DESC LIMIT 10",
                Database.p(),
                rs -> rs.getString(1) + "  ->  penerima #" + rs.getInt(2)
                        + "  (" + rs.getString(3) + ")");
        return new HasilAdmin(versi,
                Database.angka("SELECT COUNT(*) FROM users", Database.p()),
                Database.angka("SELECT COUNT(*) FROM ukm", Database.p()),
                Database.angka("SELECT COUNT(*) FROM `event`", Database.p()),
                Database.angka("SELECT COUNT(*) FROM pendaftaran "
                        + "WHERE status = 'Menunggu Verifikasi'", Database.p()),
                Database.angka("SELECT COUNT(*) FROM notifikasi "
                        + "WHERE isRead = 0", Database.p()),
                Database.angka("SELECT COUNT(*) FROM notification_outbox "
                        + "WHERE delivery_status = 'FAILED'", Database.p()),
                Database.angka("SELECT COUNT(*) FROM notification_outbox "
                        + "WHERE delivery_status = 'PENDING'", Database.p()),
                gagal);
    }

    /** Jalankan migrasi skema idempoten (aman diulang). */
    public static void jalankanMigrasi(Sesi sesi) throws SQLException {
        wajibAdmin(sesi);
        MigrasiBasisData.terapkan();
    }

    /**
     * Reset data demo: bangun ulang skema + seed (00, 01, 02) seperti
     * impor fresh. Hanya Admin Aplikasi; pemanggil wajib konfirmasi
     * di boundary sebelum memanggil ini.
     */
    public static void resetDemo(Sesi sesi) throws SQLException {
        wajibAdmin(sesi);
        Path folderSql = cariFolderSql();
        String[] berkas = { "00-schema.sql", "01-seed.sql",
                "02-seed-lengkap.sql" };
        Connection c = Database.koneksi();
        for (String nama : berkas) {
            Path jalur = folderSql.resolve(nama);
            String teks;
            try {
                teks = new String(Files.readAllBytes(jalur),
                        StandardCharsets.UTF_8);
            } catch (java.io.IOException e) {
                throw new SQLException("Gagal membaca berkas SQL: " + nama, e);
            }
            for (String stmt : pecahPernyataan(teks)) {
                try (Statement st = c.createStatement()) {
                    st.execute(stmt);
                }
            }
        }
        sesi.muatUlang();
    }

    /** Cari folder sql/ dengan berjalan ke atas dari direktori kerja. */
    private static Path cariFolderSql() throws SQLException {
        Path kini = Paths.get("").toAbsolutePath();
        for (int i = 0; i < 6 && kini != null; i++) {
            Path calon = kini.resolve("sql").resolve("00-schema.sql");
            if (Files.exists(calon)) return kini.resolve("sql");
            kini = kini.getParent();
        }
        throw new GalatBisnis("Folder sql tidak ditemukan dari direktori kerja "
                + Paths.get("").toAbsolutePath()
                + ". Jalankan aplikasi dari root repo tel-link-app-java.");
    }

    /**
     * Pecah teks SQL menjadi pernyataan, menghormati DELIMITER,
     * komentar (--, #, /* *\/), dan string berkutip.
     * Port dari logika impor_sql.py pada folder sql.
     */
    static List<String> pecahPernyataan(String teks) {
        List<String> hasil = new ArrayList<String>();
        String delimiter = ";";
        StringBuilder buf = new StringBuilder();
        int n = teks.length();
        int i = 0;
        while (i < n) {
            if (i == 0 || teks.charAt(i - 1) == '\n') {
                int j = teks.indexOf('\n', i);
                String baris = teks.substring(i, j < 0 ? n : j).trim();
                if (baris.toUpperCase().startsWith("DELIMITER ")) {
                    delimiter = baris.substring("DELIMITER ".length()).trim();
                    i = (j < 0 ? n : j + 1);
                    continue;
                }
            }
            char c = teks.charAt(i);
            if (c == '-' && i + 1 < n && teks.charAt(i + 1) == '-') {
                int j = teks.indexOf('\n', i);
                i = (j < 0 ? n : j + 1);
                continue;
            }
            if (c == '#') {
                int j = teks.indexOf('\n', i);
                i = (j < 0 ? n : j + 1);
                continue;
            }
            if (c == '/' && i + 1 < n && teks.charAt(i + 1) == '*') {
                int j = teks.indexOf("*/", i + 2);
                i = (j < 0 ? n : j + 2);
                continue;
            }
            if (c == '\'' || c == '"' || c == '`') {
                char kutip = c;
                buf.append(c);
                i++;
                while (i < n) {
                    char d = teks.charAt(i);
                    buf.append(d);
                    if (d == '\\' && i + 1 < n) {
                        buf.append(teks.charAt(i + 1));
                        i += 2;
                        continue;
                    }
                    if (d == kutip) {
                        if (i + 1 < n && teks.charAt(i + 1) == kutip) {
                            buf.append(teks.charAt(i + 1));
                            i += 2;
                            continue;
                        }
                        i++;
                        break;
                    }
                    i++;
                }
                continue;
            }
            if (teks.startsWith(delimiter, i)) {
                String stmt = buf.toString().trim();
                if (!stmt.isEmpty()) hasil.add(stmt);
                buf.setLength(0);
                i += delimiter.length();
                continue;
            }
            buf.append(c);
            i++;
        }
        String sisa = buf.toString().trim();
        if (!sisa.isEmpty()) hasil.add(sisa);
        return hasil;
    }

    /** Folder sql untuk diagnostik (dipakai boundary bila perlu). */
    public static File folderSql() throws SQLException {
        return cariFolderSql().toFile();
    }
}
