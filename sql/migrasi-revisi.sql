-- ============================================================
-- Migrasi Revisi G untuk instalasi Tel-Link versi lama.
-- Jalankan sekali pada basis data lama; aplikasi juga memiliki migrasi
-- Java idempoten (tellink.util.MigrasiBasisData) yang aman diulang.
-- Jalankan lewat phpMySQL: tel_link, atau:
--   java -cp "out;lib\mysql-connector-j-8.0.33.jar" tellink.util.MigrasiBasisData
-- ============================================================
USE tel_link;

-- P004: kontak dan motivasi yang sebelumnya tervalidasi tetapi hilang.
ALTER TABLE pendaftaran ADD COLUMN kontak VARCHAR(100) NULL;
ALTER TABLE pendaftaran ADD COLUMN motivasi TEXT NULL;

-- FR-07: platform media sosial sesuai SRS. Nilai lama dipertahankan
-- pada enum agar data lama tidak hilang; UI hanya menampilkan enam
-- platform normatif.
ALTER TABLE media_sosial MODIFY COLUMN platform ENUM(
    'Instagram','Facebook','Line','TikTok','Telegram','Twitter/X',
    'YouTube','Website','Twitter'
) NOT NULL;

-- Selaraskan data demo lama yang memakai YouTube ke platform SRS.
UPDATE media_sosial
   SET platform = 'Telegram', username = 'UKM Robotik',
       URL = 'https://t.me/ukmrobotik'
 WHERE ukm_id = 4 AND platform = 'YouTube';

-- FR-10/FR-14: kehadiran terverifikasi dan penerbitan badge.
CREATE TABLE IF NOT EXISTS kehadiran (
    kehadiran_id INT UNSIGNED NOT NULL AUTO_INCREMENT,
    user_id      INT UNSIGNED NOT NULL,
    event_id     INT UNSIGNED NOT NULL,
    confirmed_by INT UNSIGNED NOT NULL,
    confirmed_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (kehadiran_id),
    UNIQUE KEY uq_kehadiran_user_event (user_id, event_id),
    CONSTRAINT fk_kehadiran_user FOREIGN KEY (user_id)
        REFERENCES users (user_id) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_kehadiran_event FOREIGN KEY (event_id)
        REFERENCES `event` (event_id) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_kehadiran_confirmer FOREIGN KEY (confirmed_by)
        REFERENCES users (user_id) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS badge_keaktifan (
    badge_id       INT UNSIGNED NOT NULL AUTO_INCREMENT,
    user_id        INT UNSIGNED NOT NULL,
    ukm_id         INT UNSIGNED NOT NULL,
    tahun_akademik SMALLINT UNSIGNED NOT NULL,
    semester       TINYINT UNSIGNED NOT NULL,
    issued_by      INT UNSIGNED NOT NULL,
    issued_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (badge_id),
    UNIQUE KEY uq_badge_periode (user_id, ukm_id, tahun_akademik, semester),
    CONSTRAINT fk_badge_user FOREIGN KEY (user_id)
        REFERENCES users (user_id) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_badge_ukm FOREIGN KEY (ukm_id)
        REFERENCES ukm (ukm_id) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_badge_publisher FOREIGN KEY (issued_by)
        REFERENCES users (user_id) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

-- NFR-07: outbox untuk dedupe, attempt, backoff, dan retry notifikasi.
CREATE TABLE IF NOT EXISTS notification_outbox (
    outbox_id       BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    recipient_id    INT UNSIGNED NOT NULL,
    dedupe_key      VARCHAR(190) NOT NULL,
    judul           VARCHAR(120) NOT NULL,
    pesan           TEXT         NOT NULL,
    delivery_status ENUM('PENDING','SENT','FAILED') NOT NULL DEFAULT 'PENDING',
    attempt_count   INT UNSIGNED NOT NULL DEFAULT 0,
    next_retry_at   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_error      VARCHAR(500) NULL,
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    sent_at         TIMESTAMP    NULL,
    PRIMARY KEY (outbox_id),
    UNIQUE KEY uq_outbox_dedupe (dedupe_key),
    KEY idx_outbox_pending (delivery_status, next_retry_at),
    CONSTRAINT fk_outbox_user FOREIGN KEY (recipient_id)
        REFERENCES users (user_id) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

-- Catatan: pada skema baru (sql/tel-link.sql), (ukm_id, platform)
-- sudah UNIQUE. Pada basis data lama, DataUKM.simpanMediaSosial tetap
-- melakukan upsert secara eksplisit sehingga duplikat tidak dibuat.

-- FR-06 (revisi): jawaban lanjutan survey minat (3 bagian) — data diri
-- & tujuan, serta preferensi kegiatan. Satu baris per mahasiswa.
CREATE TABLE IF NOT EXISTS survey_jawaban (
    user_id        INT UNSIGNED NOT NULL,
    semester       TINYINT UNSIGNED NULL,
    tujuan         VARCHAR(80)  NULL,
    jenis_kegiatan VARCHAR(200) NULL,
    komitmen_waktu VARCHAR(40)  NULL,
    waktu_latihan  VARCHAR(40)  NULL,
    kesediaan_lomba VARCHAR(40) NULL,
    diperbarui     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
                   ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id),
    CONSTRAINT fk_surveyjawab_user FOREIGN KEY (user_id)
        REFERENCES users (user_id) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;