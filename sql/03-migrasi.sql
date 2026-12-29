-- ============================================================
-- Tel-Link 03 - Migrasi Basis Data (idempoten)
-- --------------------------------------------------------
-- Untuk instalasi yang masih memakai skema lama,
-- naikkan ke skema Tel-Link saat ini (00-schema.sql).
--
-- Sifat: aman dijalankan berulang kali. Semua penambahan kolom
-- memakai penjaga information_schema.COLUMNS; tabel/view/trigger
-- memakai IF EXISTS / OR REPLACE.
--
-- Catatan: file ini memakai blok DELIMITER untuk trigger dan
-- procedure. Impor dengan:
--   mysql -u root tel_link < sql/03-migrasi.sql
-- atau lewat skrip pendukung: python sql/impor_sql.py sql/03-migrasi.sql
-- ============================================================

USE tel_link;

-- ---------- 1. Pastikan seluruh tabel Tel-Link ada ----------
CREATE TABLE IF NOT EXISTS users (
    user_id    INT UNSIGNED NOT NULL AUTO_INCREMENT,
    email      VARCHAR(100) NOT NULL,
    password   VARCHAR(255) NOT NULL,
    name       VARCHAR(100) NOT NULL,
    role       ENUM('mahasiswa', 'pengurus_ukm') NOT NULL DEFAULT 'mahasiswa',
    totp_secret VARCHAR(32) NULL,
    created_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id),
    UNIQUE KEY uq_users_email (email),
    KEY idx_users_role (role)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS ukm (
    ukm_id          INT UNSIGNED NOT NULL AUTO_INCREMENT,
    nama_UKM        VARCHAR(100) NOT NULL,
    deskripsi       TEXT         NULL,
    bidang_kegiatan VARCHAR(60)  NOT NULL,
    kontak_pengurus VARCHAR(100) NULL,
    status          ENUM('Aktif', 'Nonaktif') NOT NULL DEFAULT 'Aktif',
    PRIMARY KEY (ukm_id),
    KEY idx_ukm_nama (nama_UKM)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS mahasiswa (
    user_id  INT UNSIGNED NOT NULL,
    NIM      VARCHAR(15)  NOT NULL,
    fakultas VARCHAR(80)  NOT NULL,
    angkatan YEAR         NOT NULL,
    PRIMARY KEY (user_id),
    UNIQUE KEY uq_mahasiswa_nim (NIM),
    CONSTRAINT fk_mahasiswa_user FOREIGN KEY (user_id) REFERENCES users (user_id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS pengurus_ukm (
    user_id     INT UNSIGNED NOT NULL,
    ukm_id      INT UNSIGNED NOT NULL,
    admin_level ENUM('Ketua', 'Pengurus', 'Anggota') NOT NULL DEFAULT 'Anggota',
    jabatan     VARCHAR(50)  NULL,
    PRIMARY KEY (user_id, ukm_id),
    CONSTRAINT fk_pengurus_user FOREIGN KEY (user_id) REFERENCES users (user_id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_pengurus_ukm FOREIGN KEY (ukm_id) REFERENCES ukm (ukm_id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `event` (
    event_id   INT UNSIGNED  NOT NULL AUTO_INCREMENT,
    ukm_id     INT UNSIGNED  NOT NULL,
    nama_event VARCHAR(120)  NOT NULL,
    tanggal    DATETIME      NOT NULL,
    lokasi     VARCHAR(150)  NULL,
    kapasitas  INT UNSIGNED  NULL,
    PRIMARY KEY (event_id),
    KEY idx_event_ukm_tanggal (ukm_id, tanggal),
    CONSTRAINT fk_event_ukm FOREIGN KEY (ukm_id) REFERENCES ukm (ukm_id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS pendaftaran (
    pendaftaran_id  INT UNSIGNED NOT NULL AUTO_INCREMENT,
    user_id         INT UNSIGNED NOT NULL,
    ukm_id          INT UNSIGNED NOT NULL,
    tanggal_daftar  DATE         NOT NULL,
    status          ENUM('Menunggu Verifikasi', 'Diterima', 'Ditolak')
                                NOT NULL DEFAULT 'Menunggu Verifikasi',
    verified_by     INT UNSIGNED NULL,
    kontak          VARCHAR(100) NULL,
    motivasi        TEXT         NULL,
    PRIMARY KEY (pendaftaran_id),
    UNIQUE KEY uq_pendaftaran_user_ukm (user_id, ukm_id),
    KEY idx_pendaftaran_status (ukm_id, status),
    CONSTRAINT fk_pendaftaran_user FOREIGN KEY (user_id) REFERENCES users (user_id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_pendaftaran_ukm FOREIGN KEY (ukm_id) REFERENCES ukm (ukm_id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_pendaftaran_verifikator FOREIGN KEY (verified_by) REFERENCES users (user_id)
        ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS media_sosial (
    media_sosial_id INT UNSIGNED NOT NULL AUTO_INCREMENT,
    ukm_id          INT UNSIGNED NOT NULL,
    platform        ENUM('Instagram', 'Facebook', 'Line', 'TikTok',
                         'Telegram', 'Twitter/X') NOT NULL,
    username        VARCHAR(80)  NULL,
    URL             VARCHAR(255) NULL,
    PRIMARY KEY (media_sosial_id),
    UNIQUE KEY uq_medsos_ukm_platform (ukm_id, platform),
    CONSTRAINT fk_medsos_ukm FOREIGN KEY (ukm_id) REFERENCES ukm (ukm_id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS minat (
    minat_id   INT UNSIGNED NOT NULL AUTO_INCREMENT,
    nama_minat VARCHAR(60)  NOT NULL,
    deskripsi  VARCHAR(255) NULL,
    PRIMARY KEY (minat_id),
    UNIQUE KEY uq_minat_nama (nama_minat)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS minat_mahasiswa (
    user_id  INT UNSIGNED NOT NULL,
    minat_id INT UNSIGNED NOT NULL,
    PRIMARY KEY (user_id, minat_id),
    CONSTRAINT fk_minatmah_user FOREIGN KEY (user_id) REFERENCES mahasiswa (user_id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_minatmah_minat FOREIGN KEY (minat_id) REFERENCES minat (minat_id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS notifikasi (
    notifikasi_id INT UNSIGNED NOT NULL AUTO_INCREMENT,
    user_id       INT UNSIGNED NOT NULL,
    judul         VARCHAR(120) NOT NULL,
    pesan         TEXT         NULL,
    isRead        TINYINT(1)   NOT NULL DEFAULT 0,
    tanggal       TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (notifikasi_id),
    KEY idx_notifikasi_user (user_id, isRead),
    CONSTRAINT fk_notifikasi_user FOREIGN KEY (user_id) REFERENCES users (user_id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS sertifikat (
    sertifikat_id   INT UNSIGNED NOT NULL AUTO_INCREMENT,
    user_id         INT UNSIGNED NOT NULL,
    event_id        INT UNSIGNED NOT NULL,
    nama_sertifikat VARCHAR(120) NOT NULL,
    tanggal_terbit  DATE         NOT NULL,
    PRIMARY KEY (sertifikat_id),
    UNIQUE KEY uq_sertifikat_user_event (user_id, event_id),
    CONSTRAINT fk_sertifikat_user FOREIGN KEY (user_id) REFERENCES users (user_id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_sertifikat_event FOREIGN KEY (event_id) REFERENCES `event` (event_id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS kehadiran (
    kehadiran_id INT UNSIGNED NOT NULL AUTO_INCREMENT,
    user_id      INT UNSIGNED NOT NULL,
    event_id     INT UNSIGNED NOT NULL,
    confirmed_by INT UNSIGNED NOT NULL,
    confirmed_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (kehadiran_id),
    UNIQUE KEY uq_kehadiran_user_event (user_id, event_id),
    CONSTRAINT fk_kehadiran_user FOREIGN KEY (user_id) REFERENCES users (user_id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_kehadiran_event FOREIGN KEY (event_id) REFERENCES `event` (event_id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_kehadiran_confirmer FOREIGN KEY (confirmed_by) REFERENCES users (user_id)
        ON DELETE CASCADE ON UPDATE CASCADE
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
    CONSTRAINT fk_badge_user FOREIGN KEY (user_id) REFERENCES users (user_id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_badge_ukm FOREIGN KEY (ukm_id) REFERENCES ukm (ukm_id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_badge_publisher FOREIGN KEY (issued_by) REFERENCES users (user_id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS notification_outbox (
    outbox_id       BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    recipient_id    INT UNSIGNED NOT NULL,
    dedupe_key      VARCHAR(190) NOT NULL,
    judul           VARCHAR(120) NOT NULL,
    pesan           TEXT         NOT NULL,
    delivery_status ENUM('PENDING', 'SENT', 'FAILED') NOT NULL DEFAULT 'PENDING',
    attempt_count   INT UNSIGNED NOT NULL DEFAULT 0,
    next_retry_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_error      VARCHAR(500) NULL,
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    sent_at         TIMESTAMP    NULL,
    PRIMARY KEY (outbox_id),
    UNIQUE KEY uq_outbox_dedupe (dedupe_key),
    KEY idx_outbox_pending (delivery_status, next_retry_at),
    CONSTRAINT fk_outbox_user FOREIGN KEY (recipient_id) REFERENCES users (user_id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS analytics (
    analytics_id   INT UNSIGNED NOT NULL AUTO_INCREMENT,
    ukm_id         INT UNSIGNED NOT NULL,
    jumlah_anggota INT UNSIGNED NOT NULL DEFAULT 0,
    jumlah_event   INT UNSIGNED NOT NULL DEFAULT 0,
    engagement     DECIMAL(5,2) NOT NULL DEFAULT 0.00,
    PRIMARY KEY (analytics_id),
    UNIQUE KEY uq_analytics_ukm (ukm_id),
    CONSTRAINT fk_analytics_ukm FOREIGN KEY (ukm_id) REFERENCES ukm (ukm_id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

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
    CONSTRAINT fk_surveyjawab_user FOREIGN KEY (user_id) REFERENCES users (user_id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

-- ---------- 2. Kolom baru pada tabel yang sudah ada ----------
-- 2.0 users.totp_secret (rahasia authenticator/TOTP login)
SET @sql = (SELECT IF(COUNT(*) = 0,
    'ALTER TABLE users ADD COLUMN totp_secret VARCHAR(32) NULL',
    'DO 0')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'users'
      AND COLUMN_NAME = 'totp_secret');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 2.0b users.role: tambah nilai 'admin' (Admin Aplikasi)
ALTER TABLE users MODIFY COLUMN role ENUM('mahasiswa', 'pengurus_ukm', 'admin')
    NOT NULL DEFAULT 'mahasiswa';

-- 2.1 pendaftaran.kontak
SET @sql = (SELECT IF(COUNT(*) = 0,
    'ALTER TABLE pendaftaran ADD COLUMN kontak VARCHAR(100) NULL',
    'DO 0')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'pendaftaran'
      AND COLUMN_NAME = 'kontak');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 2.2 pendaftaran.motivasi
SET @sql = (SELECT IF(COUNT(*) = 0,
    'ALTER TABLE pendaftaran ADD COLUMN motivasi TEXT NULL',
    'DO 0')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'pendaftaran'
      AND COLUMN_NAME = 'motivasi');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 2.3 pendaftaran.alasan_penolakan
SET @sql = (SELECT IF(COUNT(*) = 0,
    'ALTER TABLE pendaftaran ADD COLUMN alasan_penolakan VARCHAR(255) NULL',
    'DO 0')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'pendaftaran'
      AND COLUMN_NAME = 'alasan_penolakan');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 2.4 pendaftaran.riwayat_status (riwayat keputusan lama saat daftar ulang)
SET @sql = (SELECT IF(COUNT(*) = 0,
    'ALTER TABLE pendaftaran ADD COLUMN riwayat_status VARCHAR(255) NULL',
    'DO 0')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'pendaftaran'
      AND COLUMN_NAME = 'riwayat_status');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 2.5 notifikasi.kategori
SET @sql = (SELECT IF(COUNT(*) = 0,
    'ALTER TABLE notifikasi ADD COLUMN kategori ENUM(''Pendaftaran'',''Event'',''Sistem'',''Badge'') NOT NULL DEFAULT ''Sistem''',
    'ALTER TABLE notifikasi MODIFY COLUMN kategori ENUM(''Pendaftaran'',''Event'',''Sistem'',''Badge'') NOT NULL DEFAULT ''Sistem''')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'notifikasi'
      AND COLUMN_NAME = 'kategori');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = (SELECT IF(COUNT(*) = 0,
    'ALTER TABLE notifikasi ADD KEY idx_notifikasi_kategori (kategori)',
    'DO 0')
    FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'notifikasi'
      AND INDEX_NAME = 'idx_notifikasi_kategori');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 2.6 notification_outbox.next_retry_at: TIMESTAMP -> DATETIME
--     TIMESTAMP MySQL/MariaDB berakhir 2038-01-19 sehingga nilai
--     dead-letter 9999-12-31 yang dipakai retry akan-error.
SET @sql = (SELECT IF(COUNT(*) = 1 AND DATA_TYPE = 'timestamp',
    'ALTER TABLE notification_outbox MODIFY COLUMN next_retry_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP',
    'DO 0')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'notification_outbox'
      AND COLUMN_NAME = 'next_retry_at');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 2.7 event.tanggal: DATE -> DATETIME (menyimpan tanggal + jam event).
--     Nilai DATE lama otomatis menjadi DATETIME pukul 00:00:00 sehingga
--     tetap terbaca aman. Idempoten: hanya diubah bila masih DATE.
SET @sql = (SELECT IF(COUNT(*) = 1 AND DATA_TYPE <> 'datetime',
    'ALTER TABLE `event` MODIFY COLUMN tanggal DATETIME NOT NULL',
    'DO 0')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'event'
      AND COLUMN_NAME = 'tanggal');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- ---------- 3. Normalisasi data lama ----------
-- 3.1 Platform media sosial YouTube diubah menjadi Telegram
--     (enum versi lama masih memuat YouTube).
UPDATE media_sosial SET platform = 'Telegram' WHERE platform = 'YouTube';

-- 3.2 Pendaftaran Ditolak versi lama belum punya alasan; isi nilai
--     bawaan agar constraint penolakan bisa dipasang tanpa gagal.
UPDATE pendaftaran
   SET alasan_penolakan = 'Alasan penolakan tidak direkam pada versi lama sistem.'
 WHERE status = 'Ditolak'
   AND (alasan_penolakan IS NULL OR CHAR_LENGTH(alasan_penolakan) < 10);

-- ---------- 4. Constraint penolakan wajib beralasan ----------
SET @sql = (SELECT IF(COUNT(*) = 0,
    'ALTER TABLE pendaftaran ADD CONSTRAINT chk_pendaftaran_alasan CHECK (status <> ''Ditolak'' OR (alasan_penolakan IS NOT NULL AND CHAR_LENGTH(alasan_penolakan) >= 10))',
    'DO 0')
    FROM information_schema.TABLE_CONSTRAINTS
    WHERE CONSTRAINT_SCHEMA = DATABASE() AND TABLE_NAME = 'pendaftaran'
      AND CONSTRAINT_NAME = 'chk_pendaftaran_alasan');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- ---------- 5. View pendukung (dibuat ulang agar sinkron) ----------
CREATE OR REPLACE VIEW v_statistik_ukm AS
SELECT u.ukm_id,
       u.nama_UKM,
       u.bidang_kegiatan,
       COUNT(DISTINCT CASE WHEN p.status = 'Diterima' THEN p.user_id END) AS jumlah_anggota,
       COUNT(DISTINCT e.event_id) AS jumlah_event
  FROM ukm u
       LEFT JOIN pendaftaran p ON p.ukm_id = u.ukm_id
       LEFT JOIN `event` e     ON e.ukm_id = u.ukm_id
 GROUP BY u.ukm_id, u.nama_UKM, u.bidang_kegiatan;

CREATE OR REPLACE VIEW v_pendaftaran_menunggu AS
SELECT p.pendaftaran_id,
       p.user_id,
       p.ukm_id,
       usr.name AS nama_pendaftar,
       usr.email,
       mhs.NIM,
       k.nama_UKM,
       p.tanggal_daftar,
       p.kontak,
       p.motivasi,
       p.alasan_penolakan
  FROM pendaftaran p
       JOIN users usr          ON usr.user_id = p.user_id
       LEFT JOIN mahasiswa mhs ON mhs.user_id = p.user_id
       JOIN ukm k              ON k.ukm_id = p.ukm_id
 WHERE p.status = 'Menunggu Verifikasi';

CREATE OR REPLACE VIEW v_pendaftaran_antrean AS
SELECT p.pendaftaran_id,
       p.user_id,
       p.ukm_id,
       usr.name AS nama_pendaftar,
       mhs.NIM,
       k.nama_UKM,
       p.tanggal_daftar,
       p.status,
       p.kontak,
       p.motivasi,
       p.alasan_penolakan,
       p.verified_by,
       ver.name AS nama_verifikator
  FROM pendaftaran p
       JOIN users usr          ON usr.user_id = p.user_id
       LEFT JOIN mahasiswa mhs ON mhs.user_id = p.user_id
       JOIN ukm k              ON k.ukm_id = p.ukm_id
       LEFT JOIN users ver     ON ver.user_id = p.verified_by;

-- ---------- 6. Trigger notifikasi pendaftaran baru ----------
DROP TRIGGER IF EXISTS trg_pendaftaran_baru;
DELIMITER //
CREATE TRIGGER trg_pendaftaran_baru
AFTER INSERT ON pendaftaran
FOR EACH ROW
BEGIN
    IF COALESCE(@tel_link_seed_mode, 0) = 0 THEN
        INSERT INTO notifikasi (user_id, judul, pesan, tanggal, kategori)
        VALUES (NEW.user_id,
                'Pendaftaran Dicatat',
                CONCAT('Pendaftaran Anda ke ',
                       (SELECT nama_UKM FROM ukm WHERE ukm_id = NEW.ukm_id),
                       ' berhasil dicatat dan menunggu verifikasi.'),
                CURRENT_TIMESTAMP,
                'Pendaftaran');
    END IF;
END//
DELIMITER ;

-- ---------- 7. Procedure verifikasi pendaftaran ----------
-- Penolakan wajib disertai alasan minimal 10 karakter; penerimaan
-- selalu menyimpan alasan_penolakan NULL.
DROP PROCEDURE IF EXISTS sp_verifikasi_pendaftaran;
DELIMITER //
CREATE PROCEDURE sp_verifikasi_pendaftaran(
    IN p_pendaftaran_id INT,
    IN p_verifikator_id INT,
    IN p_status_baru    VARCHAR(20),
    IN p_alasan         VARCHAR(255)
)
BEGIN
    DECLARE v_alasan VARCHAR(255);

    IF p_status_baru NOT IN ('Menunggu Verifikasi', 'Diterima', 'Ditolak') THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Status pendaftaran tidak valid';
    END IF;

    SET v_alasan = NULLIF(TRIM(COALESCE(p_alasan, '')), '');

    IF p_status_baru = 'Ditolak'
       AND (v_alasan IS NULL OR CHAR_LENGTH(v_alasan) < 10) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Alasan penolakan wajib diisi minimal 10 karakter';
    END IF;

    UPDATE pendaftaran
       SET status = p_status_baru,
           verified_by = p_verifikator_id,
           alasan_penolakan = CASE
               WHEN p_status_baru = 'Ditolak' THEN v_alasan
               ELSE NULL
           END
     WHERE pendaftaran_id = p_pendaftaran_id
       AND status = 'Menunggu Verifikasi';
END//
DELIMITER ;
