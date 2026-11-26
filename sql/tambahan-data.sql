-- ============================================================
-- TAMBahan DATA CONTOH (opsional) - Tel-Link
-- ------------------------------------------------------------
-- Berkas ini MELENGKAPI sql/tel-link.sql, TIDAK menggantikannya.
-- Dirancang untuk basis data hasil import sql/tel-link.sql
-- (users 1-6, ukm 1-5, event 1-4, pendaftaran 1-3, dst.), sehingga
-- semua ID di bawah LANJUTAN dari data awal. Jalankan SEKALI saja
-- lewat phpMyAdmin pada basis data tel_link, atau:
--   mysql -u root tel_link < sql/tambahan-data.sql
--
-- Bila data awal Anda sudah berubah (misal ID tidak sama),
-- sesuaikan nilai user_id / ukm_id / event_id di bawah.
-- Aman dijalankan ulang? TIDAK - ada ID eksplisit; bila sudah
-- pernah dijalankan, hapus dulu baris yang bentrok atau impor
-- ulang sql/tel-link.sql terlebih dahulu.
-- ============================================================
USE tel_link;

-- ---------- 1. Pengguna tambahan (user_id 7 - 14) ----------
-- 7-11 : mahasiswa baru (bisa login dengan NIM maupun email)
-- 12-14: pengurus baru untuk UKM 6-8
INSERT INTO users (user_id, email, password, name, role) VALUES
(7,  'nina@student.ac.id',  'rahasia_nina',  'Nina Kurnia',    'mahasiswa'),
(8,  'doni@student.ac.id',  'rahasia_doni',  'Doni Saputra',   'mahasiswa'),
(9,  'maya@student.ac.id',  'rahasia_maya',  'Maya Anggraini', 'mahasiswa'),
(10, 'rudi@student.ac.id',  'rahasia_rudi',  'Rudi Hartono',   'mahasiswa'),
(11, 'lisa@student.ac.id',  'rahasia_lisa',  'Lisa Puspita',   'mahasiswa'),
(12, 'yoga@student.ac.id',  'rahasia_yoga',  'Yoga Pratama',   'pengurus_ukm'),
(13, 'tari@student.ac.id',  'rahasia_tari',  'Tari Wulandari', 'pengurus_ukm'),
(14, 'hendra@student.ac.id','rahasia_hendra','Hendra Gunawan', 'pengurus_ukm');

-- ---------- 2. Profil mahasiswa ----------
INSERT INTO mahasiswa (user_id, NIM, fakultas, angkatan) VALUES
(7,  '2410512004', 'Fakultas Informatika',              2024),
(8,  '2410512005', 'Fakultas Ekonomi dan Bisnis',       2024),
(9,  '2310512006', 'Fakultas Komunikasi dan Bahasa',    2023),
(10, '2510512007', 'Fakultas Teknik',                   2025),
(11, '2510512008', 'Fakultas Ilmu Sosial dan Politik',  2025);

-- ---------- 3. UKM tambahan (ukm_id 6 - 10) ----------
INSERT INTO ukm (ukm_id, nama_UKM, deskripsi, bidang_kegiatan,
                 kontak_pengurus, status) VALUES
(6, 'UKM Futsal', 'Liga futsal antar-fakultas dan latihan rutin.',
   'Olahraga', '0811-1111-2222', 'Aktif'),
(7, 'UKM Teater', 'Kelompok seni pertunjukan dan sandiwara kampus.',
   'Seni dan Budaya', '0812-3333-4444', 'Aktif'),
(8, 'UKM Debat Bahasa', 'Latihan debat Inggris dan kompetisi nasional.',
   'Akademik', '0813-5555-6666', 'Aktif'),
(9, 'UKM Pencinta Alam', 'Ekspedisi, pendakian, dan konservasi alam.',
   'Lingkungan', '0814-7777-8888', 'Aktif'),
(10, 'UKM Musik Jazz', 'Kolektif jazz kampus dan sesi jamming mingguan.',
   'Musik', '0815-9999-0001', 'Nonaktif');

-- ---------- 4. Pengurus untuk UKM baru ----------
INSERT INTO pengurus_ukm (user_id, ukm_id, admin_level, jabatan) VALUES
(12, 6,  'Ketua',    'Ketua Umum'),
(13, 7,  'Ketua',    'Ketua Umum'),
(14, 8,  'Ketua',    'Ketua Umum'),
(12, 9,  'Pengurus', 'Kepala Divisi Peralatan'),
(13, 10, 'Anggota',  'Sekretaris');

-- ---------- 5. Event tambahan (event_id 5 - 11) ----------
-- Sebagian besar tanggal DI MASA DEPAN agar bisa dicoba di P006/P007;
-- dua event pertama sudah lewat agar kehadiran/badge punya bahan.
INSERT INTO `event` (event_id, ukm_id, nama_event, tanggal, lokasi,
                     kapasitas) VALUES
(5,  6,  'Liga Futsal Antar-Fakultas', '2026-11-14',
          'GOR Futsal Kampus', 64),
(6,  7,  'Pentas Teater "Suara Senja"', '2026-11-21',
          'Teater Terbuka', 120),
(7,  8,  'Turnamen Debat Bahasa Inggris', '2026-12-12',
          'Gedung Kuliah Bersama', 48),
(8,  9,  'Ekspedisi Gunung Api Weekend', '2026-12-19',
          'Basecamp Pendakian', 30),
(9,  6,  'Turnamen Futsal Semester Genap', '2027-02-06',
          'GOR Futsal Kampus', 96),
(10, 10, 'Jakarta Jazz Night Kampus', '2027-02-13',
          'Auditorium Utama', 250),
(11, 7,  'Workshop Akting Dasar', '2027-03-03',
          'Ruang Seni Lantai 2', 40);

-- ---------- 6. Pendaftaran tambahan (pendaftaran_id 4 - 10) ----------
INSERT INTO pendaftaran (pendaftaran_id, user_id, ukm_id, tanggal_daftar,
                         status, verified_by, kontak, motivasi) VALUES
(4, 7,  6,  '2026-10-12', 'Diterima',            12,
    '0812-0000-1111',
    'Ingin mengasah kemampuan futsal sekaligus menjalin pertemanan antar fakultas.'),
(5, 7,  8,  '2026-10-20', 'Menunggu Verifikasi', NULL,
    '0812-0000-1111',
    'Suka berdebat dan ingin mewakili kampus di kompetisi nasional.'),
(6, 8,  7,  '2026-11-02', 'Diterima',            13,
    '0813-2222-3333', 'Tertarik dengan seni pertunjukan sejak SMA.'),
(7, 9,  9,  '2026-11-05', 'Ditolak',             14,
    '0814-4444-5555', 'Suka hiking, tapi jadwal praktikum bentrok.'),
(8, 10, 6,  '2026-11-10', 'Menunggu Verifikasi', NULL,
    '0815-6666-7777',
    'Baru masuk semester dan ingin ikut olahraga rutin.'),
(9, 11, 9,  '2026-11-15', 'Diterima',            12,
    '0816-8888-9999', 'Ingin belajar navigasi alam dan konservasi.'),
(10, 9, 10, '2026-11-18', 'Ditolak',             NULL,
    '0814-4444-5555', 'Berhalangan karena tugas akhir, pendaftaran dibatalkan.');

-- ---------- 7. Media sosial UKM baru ----------
INSERT INTO media_sosial (ukm_id, platform, username, URL) VALUES
(6,  'Instagram', '@ukmfutsaltel',   'https://instagram.com/ukmfutsaltel'),
(7,  'Instagram', '@ukmteaterkampus','https://instagram.com/ukmteaterkampus'),
(8,  'Twitter/X', '@ukmdebatbahasa','https://twitter.com/ukmdebatbahasa'),
(9,  'Telegram',  'UKM Pencinta Alam','https://t.me/ukmpcatalam'),
(10, 'Line',      'UKM Musik Jazz',  'https://line.me/ti/p/~ukmjazz');

-- ---------- 8. Minat tambahan (minat_id 6 - 8) ----------
INSERT INTO minat (minat_id, nama_minat, deskripsi) VALUES
(6, 'Akademik',      'Debat, bahasa, dan kegiatan ilmiah.'),
(7, 'Pencinta Alam', 'Pendakian, ekspedisi, dan konservasi.'),
(8, 'Kesehatan',     'Olahraga kesehatan dan gaya hidup sehat.');

INSERT INTO minat_mahasiswa (user_id, minat_id) VALUES
(7, 1), (7, 6),
(8, 4), (8, 6),
(9, 5), (9, 7),
(10, 1), (10, 8),
(11, 7), (11, 2);

-- ---------- 9. Notifikasi ----------
INSERT INTO notifikasi (user_id, judul, pesan, tanggal, isRead) VALUES
(7, 'Pendaftaran Diterima',
    'Selamat! Pendaftaran Anda ke UKM Futsal diterima.',
    '2026-10-13 09:00:00', 1),
(7, 'Pendaftaran Diproses',
    'Pendaftaran Anda ke UKM Debat Bahasa menunggu verifikasi.',
    '2026-10-20 10:15:00', 0),
(8, 'Pendaftaran Diterima',
    'Selamat! Pendaftaran Anda ke UKM Teater diterima.',
    '2026-11-03 08:45:00', 0),
(9, 'Pendaftaran Ditolak',
    'Mohon maaf, pendaftaran UKM Pencinta Alam ditolak karena jadwal bentrok. Silakan mendaftar lagi semester depan.',
    '2026-11-06 14:30:00', 0),
(11, 'Pendaftaran Diterima',
    'Selamat! Pendaftaran Anda ke UKM Pencinta Alam diterima.',
    '2026-11-16 11:00:00', 0);

-- ---------- 10. Sertifikat, kehadiran, badge ----------
-- Event 1 (2026-09-19) dan 2 (2026-11-08) sudah lewat.
INSERT INTO sertifikat (user_id, event_id, nama_sertifikat,
                        tanggal_terbit) VALUES
(4, 2, 'Peserta Workshop Fotografi Dasar 2026', '2026-11-09'),
(7, 1, 'Peserta Basket 3v3 Challenge 2026',     '2026-09-21');

INSERT INTO kehadiran (user_id, event_id, confirmed_by) VALUES
(1, 1, 5),
(3, 1, 1),
(4, 2, 4),
(7, 1, 12);

INSERT INTO badge_keaktifan (user_id, ukm_id, tahun_akademik,
                             semester, issued_by) VALUES
(1, 1, 2026, 1, 5),
(7, 6, 2026, 1, 12),
(4, 2, 2026, 1, 4);

-- ---------- 11. Outbox notifikasi ----------
INSERT INTO notification_outbox (recipient_id, dedupe_key, judul, pesan,
                                 delivery_status, attempt_count,
                                 last_error) VALUES
(8,  'pendaftaran:8:7:diterima',
    'Pendaftaran Diterima',
    'Selamat! Pendaftaran Anda ke UKM Teater diterima.',
    'SENT', 1, NULL),
(9,  'pendaftaran:9:9:ditolak',
    'Pendaftaran Ditolak',
    'Mohon maaf, pendaftaran UKM Pencinta Alam ditolak.',
    'PENDING', 2, 'SMTP sementara tidak tersedia'),
(11, 'pendaftaran:11:9:diterima',
    'Pendaftaran Diterima',
    'Selamat! Pendaftaran Anda ke UKM Pencinta Alam diterima.',
    'PENDING', 0, NULL);

-- ---------- 12. Analitik UKM baru ----------
INSERT INTO analytics (ukm_id, jumlah_anggota, jumlah_event, engagement)
VALUES
(6,  38, 4, 72.40),
(7,  24, 3, 69.10),
(8,  19, 2, 85.30),
(9,  31, 3, 77.65),
(10, 16, 1, 58.90);

-- ---------- Selesai ----------
-- Periksa hasilnya:
--   SELECT COUNT(*) FROM users;     -- diharapkan 14
--   SELECT COUNT(*) FROM ukm;       -- diharapkan 10
--   SELECT COUNT(*) FROM `event`;   -- diharapkan 11
