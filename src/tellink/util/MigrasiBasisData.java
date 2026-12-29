package tellink.util;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * MigrasiBasisData — penmigrationian skema aditif dan idempoten untuk
 * instalasi desktop yang sudah memiliki basis data versi lama.
 *
 * <p>Migrasi tidak menghapus data pengguna. Kolom/tabel baru dibuat
 * hanya bila belum ada. Jalankan migrasi SQL yang sama persis juga
 * tersedia pada {@code sql/03-migrasi.sql}.</p>
 */
public final class MigrasiBasisData {

    private static boolean sudahDijalankan;

    private MigrasiBasisData() { }

    /** Titik masuk CLI: {@code java tellink.util.MigrasiBasisData}. */
    public static void main(String[] args) {
        try {
            terapkan();
            System.out.println("Migrasi basis data selesai (idempoten).");
        } catch (SQLException e) {
            System.out.println("Migrasi gagal: " + e.getMessage());
            System.exit(1);
        }
    }

    /** Terapkan seluruh migrasi lokal sekali per proses. */
    public static synchronized void terapkan() throws SQLException {
        if (sudahDijalankan) return;
        Connection c = Database.koneksi();

        // P004: Simpan kontak dan motivasi yang sudah dikumpulkan pengguna.
        if (!kolomAda(c, "pendaftaran", "kontak")) {
            Database.eksekusi("ALTER TABLE pendaftaran ADD COLUMN kontak VARCHAR(100) NULL", null);
        }
        if (!kolomAda(c, "pendaftaran", "motivasi")) {
            Database.eksekusi("ALTER TABLE pendaftaran ADD COLUMN motivasi TEXT NULL", null);
        }

        // FR-13: penolakan wajib disertai alasan yang tersimpan pada baris
        // pendaftaran yang sama.
        if (!kolomAda(c, "pendaftaran", "alasan_penolakan")) {
            Database.eksekusi(
                    "ALTER TABLE pendaftaran ADD COLUMN alasan_penolakan VARCHAR(255) NULL",
                    null);
        }

        // Daftar ulang mempertahankan keputusan lama pada baris pendaftaran.
        if (!kolomAda(c, "pendaftaran", "riwayat_status")) {
            Database.eksekusi(
                    "ALTER TABLE pendaftaran ADD COLUMN riwayat_status VARCHAR(255) NULL",
                    null);
        }

        // FR-09: kategori notifikasi memakai enum yang sama pada DB lama dan baru.
        if (!kolomAda(c, "notifikasi", "kategori")) {
            Database.eksekusi(
                    "ALTER TABLE notifikasi ADD COLUMN kategori "
                  + "ENUM('Pendaftaran','Event','Sistem','Badge') NOT NULL DEFAULT 'Sistem'",
                    null);
        } else {
            try {
                Database.eksekusi(
                        "ALTER TABLE notifikasi MODIFY COLUMN kategori "
                      + "ENUM('Pendaftaran','Event','Sistem','Badge') NOT NULL DEFAULT 'Sistem'",
                        null);
            } catch (SQLException e) {
                // Enum lama mungkin masih memuat nilai yang tidak ada pada
                // enum baru. Normalkan sementara, lalu terapkan enum kontrak.
                try {
                    Database.eksekusi(
                            "ALTER TABLE notifikasi MODIFY COLUMN kategori VARCHAR(20) NULL",
                            null);
                    Database.eksekusi(
                            "UPDATE notifikasi SET kategori = 'Sistem' "
                          + "WHERE kategori IS NULL OR kategori NOT IN "
                          + "('Pendaftaran','Event','Sistem','Badge')", null);
                    Database.eksekusi(
                            "ALTER TABLE notifikasi MODIFY COLUMN kategori "
                          + "ENUM('Pendaftaran','Event','Sistem','Badge') NOT NULL DEFAULT 'Sistem'",
                            null);
                } catch (SQLException fallback) {
                    fallback.addSuppressed(e);
                    throw fallback;
                }
            }
        }

        // FR-07: Tambahkan platform SRS tanpa membuang platform lama.
        Database.eksekusi(
                "ALTER TABLE media_sosial MODIFY COLUMN platform ENUM("
              + "'Instagram','Facebook','Line','TikTok','Telegram','Twitter/X',"
              + "'YouTube','Website','Twitter') NOT NULL", null);
        // Data contoh lama memakai YouTube; selaraskan demo dengan platform SRS.
        Database.eksekusi(
                "UPDATE media_sosial SET platform = 'Telegram', "
              + "username = 'UKM Robotik', URL = 'https://t.me/ukmrobotik' "
              + "WHERE ukm_id = 4 AND platform = 'YouTube'", null);

        // FR-10/FR-14: Kehadiran terverifikasi dipisahkan dari sertifikat.
        Database.eksekusi(
                "CREATE TABLE IF NOT EXISTS kehadiran ("
              + "kehadiran_id INT UNSIGNED NOT NULL AUTO_INCREMENT, "
              + "user_id INT UNSIGNED NOT NULL, "
              + "event_id INT UNSIGNED NOT NULL, "
              + "confirmed_by INT UNSIGNED NOT NULL, "
              + "confirmed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, "
              + "PRIMARY KEY (kehadiran_id), "
              + "UNIQUE KEY uq_kehadiran_user_event (user_id, event_id), "
              + "CONSTRAINT fk_kehadiran_user FOREIGN KEY (user_id) REFERENCES users (user_id) ON DELETE CASCADE, "
              + "CONSTRAINT fk_kehadiran_event FOREIGN KEY (event_id) REFERENCES `event` (event_id) ON DELETE CASCADE, "
              + "CONSTRAINT fk_kehadiran_confirmer FOREIGN KEY (confirmed_by) REFERENCES users (user_id) ON DELETE CASCADE"
              + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci", null);

        Database.eksekusi(
                "CREATE TABLE IF NOT EXISTS badge_keaktifan ("
              + "badge_id INT UNSIGNED NOT NULL AUTO_INCREMENT, "
              + "user_id INT UNSIGNED NOT NULL, "
              + "ukm_id INT UNSIGNED NOT NULL, "
              + "tahun_akademik SMALLINT UNSIGNED NOT NULL, "
              + "semester TINYINT UNSIGNED NOT NULL, "
              + "issued_by INT UNSIGNED NOT NULL, "
              + "issued_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, "
              + "PRIMARY KEY (badge_id), "
              + "UNIQUE KEY uq_badge_periode (user_id, ukm_id, tahun_akademik, semester), "
              + "CONSTRAINT fk_badge_user FOREIGN KEY (user_id) REFERENCES users (user_id) ON DELETE CASCADE, "
              + "CONSTRAINT fk_badge_ukm FOREIGN KEY (ukm_id) REFERENCES ukm (ukm_id) ON DELETE CASCADE, "
              + "CONSTRAINT fk_badge_publisher FOREIGN KEY (issued_by) REFERENCES users (user_id) ON DELETE CASCADE"
              + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci", null);

        // NFR-07: Antrean notifikasi dengan dedupe dan status retry.
        Database.eksekusi(
                "CREATE TABLE IF NOT EXISTS notification_outbox ("
              + "outbox_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT, "
              + "recipient_id INT UNSIGNED NOT NULL, "
              + "dedupe_key VARCHAR(190) NOT NULL, "
              + "judul VARCHAR(120) NOT NULL, "
              + "pesan TEXT NOT NULL, "
              + "delivery_status ENUM('PENDING','SENT','FAILED') NOT NULL DEFAULT 'PENDING', "
              + "attempt_count INT UNSIGNED NOT NULL DEFAULT 0, "
              + "next_retry_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP, "
              + "last_error VARCHAR(500) NULL, "
              + "created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, "
              + "sent_at TIMESTAMP NULL, "
              + "PRIMARY KEY (outbox_id), UNIQUE KEY uq_outbox_dedupe (dedupe_key), "
              + "KEY idx_outbox_pending (delivery_status, next_retry_at), "
              + "CONSTRAINT fk_outbox_user FOREIGN KEY (recipient_id) REFERENCES users (user_id) ON DELETE CASCADE"
              + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci", null);

        // FR-06 (revisi): jawaban lanjutan survey minat (3 bagian) —
        // data diri & tujuan, serta preferensi kegiatan, dipisahkan dari
        // pilihan minat agar rekomendasi tetap berbasis tabel minat.
        Database.eksekusi(
                "CREATE TABLE IF NOT EXISTS survey_jawaban ("
              + "user_id INT UNSIGNED NOT NULL, "
              + "semester TINYINT UNSIGNED NULL, "
              + "tujuan VARCHAR(80) NULL, "
              + "jenis_kegiatan VARCHAR(200) NULL, "
              + "komitmen_waktu VARCHAR(40) NULL, "
              + "waktu_latihan VARCHAR(40) NULL, "
              + "kesediaan_lomba VARCHAR(40) NULL, "
              + "diperbarui TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP "
              + "  ON UPDATE CURRENT_TIMESTAMP, "
              + "PRIMARY KEY (user_id), "
              + "CONSTRAINT fk_surveyjawab_user FOREIGN KEY (user_id) "
              + "  REFERENCES users (user_id) ON DELETE CASCADE"
              + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci", null);

        // Authenticator: rahasia TOTP per pengguna (NULL = belum enroll).
        if (!kolomAda(c, "users", "totp_secret")) {
            Database.eksekusi(
                    "ALTER TABLE users ADD COLUMN totp_secret VARCHAR(32) NULL",
                    null);
        }

        // Dead-letter 9999-12-31 memerlukan DATETIME, bukan TIMESTAMP 2038.
        pastikanNextRetryDatetime(c);

        // Event menyimpan tanggal + jam: DATE lama dinaikkan ke DATETIME.
        pastikanEventTanggalDatetime(c);

        // Objek bentukan ini bersifat opsional: aplikasi tetap boleh start
        // ketika akun DB tidak memiliki hak CREATE TRIGGER/VIEW.
        buatTriggerPendaftaran(c);
        buatViewPendukung(c);

        sudahDijalankan = true;
    }

    private static boolean kolomAda(Connection c, String tabel, String kolom)
            throws SQLException {
        DatabaseMetaData md = c.getMetaData();
        try (ResultSet rs = md.getColumns(c.getCatalog(), null, tabel, kolom)) {
            if (rs.next()) return true;
        }
        try (ResultSet rs = md.getColumns(c.getCatalog(), null,
                tabel.toUpperCase(), kolom.toUpperCase())) {
            return rs.next();
        }
    }

    /** Ubah kolom outbox lama dari TIMESTAMP ke DATETIME bila perlu. */
    private static void pastikanNextRetryDatetime(Connection c) {
        try {
            if (!kolomAda(c, "notification_outbox", "next_retry_at")) return;
            boolean perluUbah = true;
            try (PreparedStatement ps = Database.siapkan(c,
                      "SELECT DATA_TYPE FROM information_schema.COLUMNS\n"
                    + " WHERE TABLE_SCHEMA = DATABASE()\n"
                    + "   AND TABLE_NAME = 'notification_outbox'\n"
                    + "   AND COLUMN_NAME = 'next_retry_at'", null);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    perluUbah = !"datetime".equalsIgnoreCase(rs.getString("DATA_TYPE"));
                }
            }
            if (perluUbah) {
                Database.eksekusi(c,
                        "ALTER TABLE notification_outbox\n"
                      + "  MODIFY COLUMN next_retry_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP",
                        null);
            }
        } catch (SQLException e) {
            logMigrasi("tipe next_retry_at tidak dapat dipastikan", e);
        }
    }

    /** Ubah kolom event.tanggal lama dari DATE ke DATETIME bila perlu. */
    private static void pastikanEventTanggalDatetime(Connection c) {
        try {
            if (!kolomAda(c, "event", "tanggal")) return;
            boolean perluUbah = true;
            try (PreparedStatement ps = Database.siapkan(c,
                      "SELECT DATA_TYPE FROM information_schema.COLUMNS\n"
                    + " WHERE TABLE_SCHEMA = DATABASE()\n"
                    + "   AND TABLE_NAME = 'event'\n"
                    + "   AND COLUMN_NAME = 'tanggal'", null);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    perluUbah = !"datetime".equalsIgnoreCase(rs.getString("DATA_TYPE"));
                }
            }
            if (perluUbah) {
                Database.eksekusi(c,
                        "ALTER TABLE `event`\n"
                      + "  MODIFY COLUMN tanggal DATETIME NOT NULL",
                        null);
            }
        } catch (SQLException e) {
            logMigrasi("tipe event.tanggal tidak dapat dipastikan", e);
        }
    }

    /** Buat trigger pendaftaran bila belum ada; kegagalan tidak halt startup. */
    private static void buatTriggerPendaftaran(Connection c) {
        try {
            boolean ada = triggerAda(c, "trg_pendaftaran_baru");
            if (ada && !triggerUsang(c)) return;
            if (ada) {
                Database.eksekusi(c, "DROP TRIGGER IF EXISTS trg_pendaftaran_baru", null);
            }
            try {
                Database.eksekusi(c, sqlTriggerPendaftaran(true), null);
            } catch (SQLException e) {
                if (e.getErrorCode() != 1054) throw e;
                // Instalasi lama mungkin belum memiliki kolom kategori.
                Database.eksekusi(c, sqlTriggerPendaftaran(false), null);
            }
        } catch (SQLException e) {
            logMigrasi("trigger trg_pendaftaran_baru tidak dapat dibuat", e);
        }
    }

    /** True bila trigger lama masih memakai pesan 'UKM #<id>' (perlu dibuat ulang). */
    private static boolean triggerUsang(Connection c) throws SQLException {
        try (PreparedStatement ps = Database.siapkan(c,
                  "SELECT COUNT(*) FROM information_schema.TRIGGERS\n"
                + " WHERE TRIGGER_SCHEMA = DATABASE() AND TRIGGER_NAME = :nama\n"
                + "   AND (ACTION_STATEMENT LIKE '%UKM #%' OR ACTION_STATEMENT LIKE '%ke UKM %')",
                Database.p("nama", "trg_pendaftaran_baru"));
             ResultSet rs = ps.executeQuery()) {
            return rs.next() && rs.getInt(1) > 0;
        }
    }

    /** Statement trigger lengkap; JDBC tidak memerlukan DELIMITER. */
    private static String sqlTriggerPendaftaran(boolean denganKategori) {
        String kolom = denganKategori
                ? "(user_id, judul, pesan, tanggal, kategori)"
                : "(user_id, judul, pesan, tanggal)";
        String nilai = denganKategori
                ? "CURRENT_TIMESTAMP, 'Pendaftaran');"
                : "CURRENT_TIMESTAMP);";
        return "CREATE TRIGGER trg_pendaftaran_baru\n"
             + "AFTER INSERT ON pendaftaran\n"
             + "FOR EACH ROW\n"
             + "BEGIN\n"
             + "  IF COALESCE(@tel_link_seed_mode, 0) = 0 THEN\n"
             + "    INSERT INTO notifikasi " + kolom + "\n"
             + "    VALUES (NEW.user_id,\n"
             + "            'Pendaftaran Dicatat',\n"
             + "            CONCAT('Pendaftaran Anda ke ',\n"
             + "                   (SELECT nama_UKM FROM ukm WHERE ukm_id = NEW.ukm_id),\n"
             + "                   ' berhasil dicatat dan menunggu verifikasi.'),\n"
             + "            " + nilai + "\n"
             + "  END IF;\n"
             + "END";
    }

    /** Periksa trigger melalui information_schema agar idempoten. */
    private static boolean triggerAda(Connection c, String nama) throws SQLException {
        try (PreparedStatement ps = Database.siapkan(c,
                  "SELECT COUNT(*) FROM information_schema.TRIGGERS\n"
                + " WHERE TRIGGER_SCHEMA = DATABASE() AND TRIGGER_NAME = :nama",
                Database.p("nama", nama));
             ResultSet rs = ps.executeQuery()) {
            return rs.next() && rs.getInt(1) > 0;
        }
    }

    /** Buat tiga view P015/P016 secara idempoten dan tahan tanpa hak CREATE. */
    private static void buatViewPendukung(Connection c) {
        buatView(c, "v_statistik_ukm",
                "CREATE OR REPLACE VIEW v_statistik_ukm AS\n"
              + "SELECT u.ukm_id,\n"
              + "       u.nama_UKM,\n"
              + "       u.bidang_kegiatan,\n"
              + "       COUNT(DISTINCT CASE WHEN p.status = 'Diterima'\n"
              + "                           THEN p.user_id END) AS jumlah_anggota,\n"
              + "       COUNT(DISTINCT e.event_id) AS jumlah_event\n"
              + "FROM ukm u\n"
              + "     LEFT JOIN pendaftaran p ON p.ukm_id = u.ukm_id\n"
              + "     LEFT JOIN `event` e     ON e.ukm_id = u.ukm_id\n"
              + "GROUP BY u.ukm_id, u.nama_UKM, u.bidang_kegiatan");
        buatView(c, "v_pendaftaran_menunggu",
                "CREATE OR REPLACE VIEW v_pendaftaran_menunggu AS\n"
              + "SELECT p.pendaftaran_id,\n"
              + "       p.user_id,\n"
              + "       p.ukm_id,\n"
              + "       usr.name AS nama_pendaftar,\n"
              + "       usr.email,\n"
              + "       mhs.NIM,\n"
              + "       k.nama_UKM,\n"
              + "       p.tanggal_daftar,\n"
              + "       p.kontak,\n"
              + "       p.motivasi,\n"
              + "       p.alasan_penolakan\n"
              + "FROM pendaftaran p\n"
              + "     JOIN users usr     ON usr.user_id = p.user_id\n"
              + "     LEFT JOIN mahasiswa mhs ON mhs.user_id = p.user_id\n"
              + "     JOIN ukm k         ON k.ukm_id = p.ukm_id\n"
              + "WHERE p.status = 'Menunggu Verifikasi'");
        buatView(c, "v_pendaftaran_antrean",
                "CREATE OR REPLACE VIEW v_pendaftaran_antrean AS\n"
              + "SELECT p.pendaftaran_id,\n"
              + "       p.user_id,\n"
              + "       p.ukm_id,\n"
              + "       usr.name AS nama_pendaftar,\n"
              + "       mhs.NIM,\n"
              + "       k.nama_UKM,\n"
              + "       p.tanggal_daftar,\n"
              + "       p.status,\n"
              + "       p.kontak,\n"
              + "       p.motivasi,\n"
              + "       p.alasan_penolakan,\n"
              + "       p.verified_by,\n"
              + "       ver.name AS nama_verifikator\n"
              + "FROM pendaftaran p\n"
              + "     JOIN users usr ON usr.user_id = p.user_id\n"
              + "     LEFT JOIN mahasiswa mhs ON mhs.user_id = p.user_id\n"
              + "     JOIN ukm k ON k.ukm_id = p.ukm_id\n"
              + "     LEFT JOIN users ver ON ver.user_id = p.verified_by");
    }

    private static void buatView(Connection c, String nama, String sql) {
        try {
            Database.eksekusi(c, sql, null);
        } catch (SQLException e) {
            logMigrasi("view " + nama + " tidak dapat dibuat", e);
        }
    }

    /** Tulis pesan log ringkas tanpa menghentikan startup aplikasi. */
    private static void logMigrasi(String pesan, SQLException error) {
        String detail = error.getMessage();
        if (detail == null || detail.trim().isEmpty()) detail = error.getClass().getSimpleName();
        detail = detail.replace('\r', ' ').replace('\n', ' ').trim();
        if (detail.length() > 180) detail = detail.substring(0, 180) + "...";
        System.err.println("[Migrasi] " + pesan + ": " + detail);
    }
}
