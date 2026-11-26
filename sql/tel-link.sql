-- ============================================================
-- Sintaks SQL Basis Data Aplikasi Tel-Link
-- Sistem Informasi Unit Kegiatan Mahasiswa (UKM)
-- DBMS: MySQL 8.0 / MariaDB 10.4 (XAMPP) - InnoDB - utf8mb4
-- Skema mengikuti SRS Tel-Link (Revisi G) Lampiran B dan
--          DPPL Tel-Link (Revisi G) Bab 3
-- Catatan: tabel event ditulis `event` (backtick) karena
--          EVENT adalah kata kunci bawaan SQL.
-- ============================================================

-- ---------- Bagian 1: Pembuatan basis data ----------
CREATE DATABASE IF NOT EXISTS tel_link
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE tel_link;

-- ---------- Bagian 2: Struktur tabel (DDL) ----------
DROP TABLE IF EXISTS notification_outbox;
DROP TABLE IF EXISTS badge_keaktifan;
DROP TABLE IF EXISTS kehadiran;
DROP TABLE IF EXISTS analytics;
DROP TABLE IF EXISTS sertifikat;
DROP TABLE IF EXISTS notifikasi;
DROP TABLE IF EXISTS minat_mahasiswa;
DROP TABLE IF EXISTS minat;
DROP TABLE IF EXISTS media_sosial;
DROP TABLE IF EXISTS pendaftaran;
DROP TABLE IF EXISTS `event`;
DROP TABLE IF EXISTS pengurus_ukm;
DROP TABLE IF EXISTS mahasiswa;
DROP TABLE IF EXISTS ukm;
DROP TABLE IF EXISTS users;

-- Tabel: users
CREATE TABLE users (
    user_id    INT UNSIGNED NOT NULL AUTO_INCREMENT,
    email      VARCHAR(100) NOT NULL,
    password   VARCHAR(255) NOT NULL,
    name       VARCHAR(100) NOT NULL,
    role       ENUM('mahasiswa', 'pengurus_ukm')
                          NOT NULL DEFAULT 'mahasiswa',
    created_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id),
    UNIQUE KEY uq_users_email (email)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

-- Tabel: ukm
CREATE TABLE ukm (
    ukm_id          INT UNSIGNED NOT NULL AUTO_INCREMENT,
    nama_UKM        VARCHAR(100) NOT NULL,
    deskripsi       TEXT         NULL,
    bidang_kegiatan VARCHAR(60)  NOT NULL,
    kontak_pengurus VARCHAR(100) NULL,
    status          ENUM('Aktif', 'Nonaktif')
                                 NOT NULL DEFAULT 'Aktif',
    PRIMARY KEY (ukm_id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

-- Tabel: mahasiswa
CREATE TABLE mahasiswa (
    user_id  INT UNSIGNED NOT NULL,
    NIM      VARCHAR(15)  NOT NULL,
    fakultas VARCHAR(80)  NOT NULL,
    angkatan YEAR         NOT NULL,
    PRIMARY KEY (user_id),
    UNIQUE KEY uq_mahasiswa_nim (NIM),
    CONSTRAINT fk_mahasiswa_user FOREIGN KEY (user_id)
        REFERENCES users (user_id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

-- Tabel: pengurus_ukm
CREATE TABLE pengurus_ukm (
    user_id     INT UNSIGNED NOT NULL,
    ukm_id      INT UNSIGNED NOT NULL,
    admin_level ENUM('Ketua', 'Pengurus', 'Anggota')
                             NOT NULL DEFAULT 'Anggota',
    jabatan     VARCHAR(50)  NULL,
    PRIMARY KEY (user_id, ukm_id),
    CONSTRAINT fk_pengurus_user FOREIGN KEY (user_id)
        REFERENCES users (user_id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_pengurus_ukm FOREIGN KEY (ukm_id)
        REFERENCES ukm (ukm_id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

-- Tabel: event
CREATE TABLE `event` (
    event_id   INT UNSIGNED  NOT NULL AUTO_INCREMENT,
    ukm_id     INT UNSIGNED  NOT NULL,
    nama_event VARCHAR(120)  NOT NULL,
    tanggal    DATE          NOT NULL,
    lokasi     VARCHAR(150)  NULL,
    kapasitas  INT UNSIGNED  NULL,
    PRIMARY KEY (event_id),
    CONSTRAINT fk_event_ukm FOREIGN KEY (ukm_id)
        REFERENCES ukm (ukm_id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

-- Tabel: pendaftaran
CREATE TABLE pendaftaran (
    pendaftaran_id INT UNSIGNED NOT NULL AUTO_INCREMENT,
    user_id        INT UNSIGNED NOT NULL,
    ukm_id         INT UNSIGNED NOT NULL,
    tanggal_daftar DATE         NOT NULL,
    status         ENUM('Menunggu Verifikasi', 'Diterima', 'Ditolak')
                                NOT NULL DEFAULT 'Menunggu Verifikasi',
    verified_by    INT UNSIGNED NULL,
    kontak         VARCHAR(100) NULL,
    motivasi       TEXT         NULL,
    PRIMARY KEY (pendaftaran_id),
    UNIQUE KEY uq_pendaftaran_user_ukm (user_id, ukm_id),
    CONSTRAINT fk_pendaftaran_user FOREIGN KEY (user_id)
        REFERENCES users (user_id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_pendaftaran_ukm FOREIGN KEY (ukm_id)
        REFERENCES ukm (ukm_id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_pendaftaran_verifikator FOREIGN KEY (verified_by)
        REFERENCES users (user_id)
        ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

-- Tabel: media_sosial
CREATE TABLE media_sosial (
    media_sosial_id INT UNSIGNED NOT NULL AUTO_INCREMENT,
    ukm_id          INT UNSIGNED NOT NULL,
    platform        ENUM('Instagram', 'Facebook', 'Line', 'TikTok',
                         'Telegram', 'Twitter/X') NOT NULL,
    username        VARCHAR(80)  NULL,
    URL             VARCHAR(255) NULL,
    PRIMARY KEY (media_sosial_id),
    UNIQUE KEY uq_medsos_ukm_platform (ukm_id, platform),
    CONSTRAINT fk_medsos_ukm FOREIGN KEY (ukm_id)
        REFERENCES ukm (ukm_id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

-- Tabel: minat
CREATE TABLE minat (
    minat_id   INT UNSIGNED NOT NULL AUTO_INCREMENT,
    nama_minat VARCHAR(60)  NOT NULL,
    deskripsi  VARCHAR(255) NULL,
    PRIMARY KEY (minat_id),
    UNIQUE KEY uq_minat_nama (nama_minat)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

-- Tabel: minat_mahasiswa
CREATE TABLE minat_mahasiswa (
    user_id  INT UNSIGNED NOT NULL,
    minat_id INT UNSIGNED NOT NULL,
    PRIMARY KEY (user_id, minat_id),
    CONSTRAINT fk_minatmah_user FOREIGN KEY (user_id)
        REFERENCES mahasiswa (user_id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_minatmah_minat FOREIGN KEY (minat_id)
        REFERENCES minat (minat_id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

-- Tabel: notifikasi
CREATE TABLE notifikasi (
    notifikasi_id INT UNSIGNED NOT NULL AUTO_INCREMENT,
    user_id       INT UNSIGNED NOT NULL,
    judul         VARCHAR(120) NOT NULL,
    pesan         TEXT         NULL,
    isRead        TINYINT(1)   NOT NULL DEFAULT 0,
    tanggal       TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (notifikasi_id),
    CONSTRAINT fk_notifikasi_user FOREIGN KEY (user_id)
        REFERENCES users (user_id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

-- Tabel: sertifikat
CREATE TABLE sertifikat (
    sertifikat_id   INT UNSIGNED NOT NULL AUTO_INCREMENT,
    user_id         INT UNSIGNED NOT NULL,
    event_id        INT UNSIGNED NOT NULL,
    nama_sertifikat VARCHAR(120) NOT NULL,
    tanggal_terbit  DATE         NOT NULL,
    PRIMARY KEY (sertifikat_id),
    UNIQUE KEY uq_sertifikat_user_event (user_id, event_id),
    CONSTRAINT fk_sertifikat_user FOREIGN KEY (user_id)
        REFERENCES users (user_id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_sertifikat_event FOREIGN KEY (event_id)
        REFERENCES `event` (event_id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

-- Tabel: kehadiran (konfirmasi kehadiran terverifikasi, FR-14/FR-10)
CREATE TABLE kehadiran (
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
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

-- Tabel: badge_keaktifan (penerbitan idempoten per semester)
CREATE TABLE badge_keaktifan (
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
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

-- Tabel: notification_outbox (retry otomatis, NFR-07)
CREATE TABLE notification_outbox (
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
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

-- Tabel: analytics
CREATE TABLE analytics (
    analytics_id   INT UNSIGNED NOT NULL AUTO_INCREMENT,
    ukm_id         INT UNSIGNED NOT NULL,
    jumlah_anggota INT UNSIGNED NOT NULL DEFAULT 0,
    jumlah_event   INT UNSIGNED NOT NULL DEFAULT 0,
    engagement     DECIMAL(5,2) NOT NULL DEFAULT 0.00,
    PRIMARY KEY (analytics_id),
    UNIQUE KEY uq_analytics_ukm (ukm_id),
    CONSTRAINT fk_analytics_ukm FOREIGN KEY (ukm_id)
        REFERENCES ukm (ukm_id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE INDEX idx_ukm_nama ON ukm (nama_UKM);
CREATE INDEX idx_event_ukm_tanggal ON `event` (ukm_id, tanggal);
CREATE INDEX idx_pendaftaran_status ON pendaftaran (ukm_id, status);
CREATE INDEX idx_notifikasi_user ON notifikasi (user_id, isRead);

-- ---------- Bagian 3: Data contoh (DML) ----------
-- Data pengguna dan UKM
INSERT INTO users (user_id, email, password, name, role) VALUES
(1, 'budi@student.ac.id',  'rahasia_budi',  'Budi Santoso',  'mahasiswa'),
(2, 'siti@student.ac.id',  'rahasia_siti',  'Siti Rahma',    'mahasiswa'),
(3, 'andi@student.ac.id',  'rahasia_andi',  'Andi Wijaya',   'pengurus_ukm'),
(4, 'dewi@student.ac.id',  'rahasia_dewi',  'Dewi Lestari',  'pengurus_ukm'),
(5, 'rizky@student.ac.id', 'rahasia_rizky', 'Rizky Pratama', 'pengurus_ukm'),
(6, 'farah@student.ac.id', 'rahasia_farah', 'Farah Amalia',  'pengurus_ukm');

INSERT INTO mahasiswa (user_id, NIM, fakultas, angkatan) VALUES
(1, '2310512001', 'Fakultas Informatika', 2023),
(2, '2410512002', 'Fakultas Ekonomi dan Bisnis', 2024),
(3, '2310512003', 'Fakultas Teknik', 2023);

INSERT INTO ukm (ukm_id, nama_UKM, deskripsi, bidang_kegiatan,
                 kontak_pengurus, status) VALUES
(1, 'UKM Basket', 'Unit kegiatan olahraga bola basket.',
   'Olahraga', '0812-3456-7890', 'Aktif'),
(2, 'UKM Fotografi', 'Wadah mahasiswa pecinta fotografi.',
   'Seni dan Media', '0813-2222-1111', 'Aktif'),
(3, 'UKM Paduan Suara', 'Paduan suara mahasiswa kampus.',
   'Musik', '0815-8888-7777', 'Aktif'),
(4, 'UKM Robotik', 'Tim riset dan kompetisi robotika.',
   'Teknologi', '0817-9999-0000', 'Aktif'),
(5, 'UKM Tari Saman', 'Pelestari tarian tradisional Saman.',
   'Seni dan Budaya', '0819-4444-3333', 'Nonaktif');

-- User 1 dan 2: mahasiswa yang juga kepala divisi di UKM lain
-- (peran utama akun tetap mahasiswa). User 3 menjabat di dua
-- UKM sekaligus; hal ini dimungkinkan oleh PK komposit.
INSERT INTO pengurus_ukm (user_id, ukm_id, admin_level, jabatan) VALUES
(3, 1, 'Ketua',    'Ketua Umum'),
(4, 2, 'Ketua',    'Ketua Umum'),
(3, 3, 'Pengurus', 'Ketua Divisi Dokumentasi'),
(5, 1, 'Anggota',  'Sekretaris'),
(6, 3, 'Ketua',    'Dirigen'),
(1, 4, 'Pengurus', 'Kepala Divisi Humas'),
(2, 5, 'Pengurus', 'Kepala Divisi Acara');

-- Data kegiatan dan pendaftaran
INSERT INTO `event` (event_id, ukm_id, nama_event, tanggal, lokasi,
                   kapasitas) VALUES
(1, 1, 'Basket 3v3 Challenge', '2026-09-19', 'GOR Kampus', 48),
(2, 2, 'Workshop Fotografi Dasar', '2026-11-08', 'Lab Multimedia', 30),
(3, 3, 'Konser Amal Akhir Tahun', '2026-12-05', 'Auditorium', 200),
(4, 4, 'Lomba Line Follower', '2026-11-28', 'Lab Robotika', 24);

INSERT INTO pendaftaran (pendaftaran_id, user_id, ukm_id, tanggal_daftar,
                         status, verified_by) VALUES
(1, 1, 1, '2026-09-02', 'Diterima', 5),
(2, 2, 3, '2026-10-01', 'Menunggu Verifikasi', NULL),
(3, 3, 4, '2026-09-25', 'Diterima', 1);

INSERT INTO media_sosial (ukm_id, platform, username, URL) VALUES
(1, 'Instagram', '@ukmbasket', 'https://instagram.com/ukmbasket'),
(2, 'Instagram', '@ukmfotografi', 'https://instagram.com/ukmfotografi'),
(4, 'Telegram', 'UKM Robotik', 'https://t.me/ukmrobotik');

-- Data minat dan notifikasi
INSERT INTO minat (minat_id, nama_minat, deskripsi) VALUES
(1, 'Olahraga', 'Cabang olahraga kompetitif dan rekreasi.'),
(2, 'Musik', 'Vokal, instrumental, dan paduan suara.'),
(3, 'Teknologi', 'Robotika, pemrograman, dan inovasi digital.'),
(4, 'Seni dan Media', 'Fotografi, videografi, dan desain.'),
(5, 'Seni dan Budaya', 'Tarian tradisional dan seni pertunjukan.');

INSERT INTO minat_mahasiswa (user_id, minat_id) VALUES
(1, 1), (1, 3),
(2, 2), (2, 5),
(3, 3);

INSERT INTO notifikasi (user_id, judul, pesan, tanggal, isRead) VALUES
(1, 'Pendaftaran Diterima',
 'Selamat! Pendaftaran Anda ke UKM Basket diterima.',
 '2026-09-03 10:00:00', 1),
(1, 'Event Baru',
 'UKM Basket mengadakan Basket 3v3 Challenge.',
 '2026-09-10 08:30:00', 1),
(2, 'Pendaftaran Dicatat',
 'Pendaftaran Anda ke UKM Paduan Suara menunggu verifikasi.',
 '2026-10-01 09:12:00', 0);

-- Data sertifikat dan analitik
INSERT INTO sertifikat (user_id, event_id, nama_sertifikat,
                        tanggal_terbit) VALUES
(1, 1, 'Peserta Basket 3v3 Challenge 2026', '2026-09-21'),
(3, 1, 'Juara 2 Basket 3v3 Challenge 2026', '2026-09-21');

INSERT INTO analytics (ukm_id, jumlah_anggota, jumlah_event, engagement)
VALUES
(1, 45, 8, 78.50),
(2, 27, 6, 81.00),
(4, 32, 5, 64.20);

-- ---------- Bagian 4: Query pendukung dan pelaporan ----------
-- Statistik UKM untuk dashboard pengurus
SELECT u.ukm_id,
       u.nama_UKM,
       COUNT(p.pendaftaran_id) AS jumlah_pendaftar,
       SUM(CASE WHEN p.status = 'Diterima' THEN 1 ELSE 0 END)
           AS jumlah_anggota
FROM ukm u
     LEFT JOIN pendaftaran p ON p.ukm_id = u.ukm_id
GROUP BY u.ukm_id, u.nama_UKM
ORDER BY jumlah_pendaftar DESC, u.nama_UKM ASC;

-- Rekomendasi UKM sesuai minat mahasiswa
SELECT DISTINCT u.ukm_id, u.nama_UKM, u.bidang_kegiatan
FROM ukm u
     JOIN minat m            ON m.nama_minat = u.bidang_kegiatan
     JOIN minat_mahasiswa mm ON mm.minat_id = m.minat_id
WHERE mm.user_id = 1
  AND u.ukm_id NOT IN (SELECT p.ukm_id
                       FROM pendaftaran p
                       WHERE p.user_id = 1);

-- Daftar event mendatang beserta penyelenggara
SELECT e.nama_event, u.nama_UKM, e.tanggal, e.lokasi, e.kapasitas
FROM `event` e
     JOIN ukm u ON u.ukm_id = e.ukm_id
WHERE e.tanggal >= CURRENT_DATE
ORDER BY e.tanggal ASC;

-- Notifikasi belum dibaca milik mahasiswa
SELECT notifikasi_id, judul, pesan, tanggal
FROM notifikasi
WHERE user_id = 1 AND isRead = 0
ORDER BY tanggal DESC;

-- Sertifikat yang telah diterbitkan
SELECT s.sertifikat_id, usr.name AS nama_penerima, e.nama_event,
       s.nama_sertifikat, s.tanggal_terbit
FROM sertifikat s
     JOIN users usr ON usr.user_id = s.user_id
     JOIN `event` e ON e.event_id  = s.event_id
ORDER BY s.tanggal_terbit DESC;

-- Daftar pendaftaran menunggu verifikasi
SELECT p.pendaftaran_id, usr.name AS nama_pendaftar, mhs.NIM,
       k.nama_UKM, p.tanggal_daftar
FROM pendaftaran p
     JOIN users usr     ON usr.user_id = p.user_id
     JOIN mahasiswa mhs ON mhs.user_id = p.user_id
     JOIN ukm k         ON k.ukm_id    = p.ukm_id
WHERE p.status = 'Menunggu Verifikasi'
ORDER BY p.tanggal_daftar ASC;

-- Memverifikasi pendaftaran
UPDATE pendaftaran
SET status      = 'Diterima',
    verified_by = 6
WHERE pendaftaran_id = 2;

-- Menandai notifikasi sebagai telah dibaca
UPDATE notifikasi
SET isRead = 1
WHERE user_id = 1 AND isRead = 0;

-- ---------- Bagian 5: Objek basis data tambahan ----------
DROP VIEW IF EXISTS v_statistik_ukm;
DROP VIEW IF EXISTS v_pendaftaran_menunggu;
DROP TRIGGER IF EXISTS trg_pendaftaran_baru;
DROP PROCEDURE IF EXISTS sp_verifikasi_pendaftaran;

-- View statistik UKM
CREATE OR REPLACE VIEW v_statistik_ukm AS
SELECT u.ukm_id,
       u.nama_UKM,
       u.bidang_kegiatan,
       COUNT(DISTINCT CASE WHEN p.status = 'Diterima'
                           THEN p.user_id END) AS jumlah_anggota,
       COUNT(DISTINCT e.event_id) AS jumlah_event
FROM ukm u
     LEFT JOIN pendaftaran p ON p.ukm_id = u.ukm_id
     LEFT JOIN `event` e     ON e.ukm_id = u.ukm_id
GROUP BY u.ukm_id, u.nama_UKM, u.bidang_kegiatan;

-- View antrean verifikasi pendaftaran
CREATE OR REPLACE VIEW v_pendaftaran_menunggu AS
SELECT p.pendaftaran_id, usr.name AS nama_pendaftar, mhs.NIM,
       k.nama_UKM, p.tanggal_daftar
FROM pendaftaran p
     JOIN users usr     ON usr.user_id = p.user_id
     JOIN mahasiswa mhs ON mhs.user_id = p.user_id
     JOIN ukm k         ON k.ukm_id    = p.ukm_id
WHERE p.status = 'Menunggu Verifikasi';

-- Trigger notifikasi pendaftaran baru
DELIMITER //
CREATE TRIGGER trg_pendaftaran_baru
AFTER INSERT ON pendaftaran
FOR EACH ROW
BEGIN
    INSERT INTO notifikasi (user_id, judul, pesan, tanggal)
    VALUES (NEW.user_id,
            'Pendaftaran Dicatat',
            CONCAT('Pendaftaran Anda ke UKM #', NEW.ukm_id,
                   ' berhasil dicatat dan menunggu verifikasi.'),
            CURRENT_TIMESTAMP);
END//
DELIMITER ;

-- Prosedur verifikasi pendaftaran
DELIMITER //
CREATE PROCEDURE sp_verifikasi_pendaftaran(
    IN p_pendaftaran_id INT,
    IN p_verifikator_id INT,
    IN p_status_baru    VARCHAR(20)
)
BEGIN
    UPDATE pendaftaran
    SET status      = p_status_baru,
        verified_by = p_verifikator_id
    WHERE pendaftaran_id = p_pendaftaran_id;
END//
DELIMITER ;

CALL sp_verifikasi_pendaftaran(2, 6, 'Diterima');

-- Query aplikasi #1-#10 (placeholder :param, dieksekusi oleh
-- aplikasi lewat prepared statement) tercantum lengkap pada
-- dokumen 'Sintaks SQL Tel-Link.pdf' Bagian 5 dan DPPL Bab 3.
