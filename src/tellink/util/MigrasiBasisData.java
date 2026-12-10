package tellink.util;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * MigrasiBasisData — penmigrationian skema aditif dan idempoten untuk
 * instalasi desktop yang sudah memiliki basis data versi lama.
 *
 * <p>Migrasi tidak menghapus data pengguna. Kolom/tabel baru dibuat
 * hanya bila belum ada. Jalankan migrasi SQL yang sama persis juga
 * tersedia pada {@code sql/migrasi-revisi.sql}.</p>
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
              + "next_retry_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, "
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
}
