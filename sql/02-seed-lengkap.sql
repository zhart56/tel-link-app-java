-- ============================================================
-- Tel-Link 02 - Data Tambahan (opsional)
-- Jalankan SETELAH 00-schema.sql dan 01-seed.sql.
-- Aman dijalankan berulang kali (idempoten):
-- memakai INSERT ... ON DUPLICATE KEY UPDATE.
--
-- Isi: pengguna 7-14, UKM 6-10, event 5-11, pendaftaran 4-10,
--       media sosial, minat, notifikasi, sertifikat, kehadiran,
--       badge, outbox, dan analitik.
-- ============================================================

USE tel_link;

-- ---------- 1. Pengguna tambahan (user_id 7 - 14) ----------
-- 7-11  : mahasiswa baru (login memakai NIM maupun email)
-- 12-14 : pengurus baru untuk UKM 6-10
INSERT INTO users (user_id, email, password, name, role, totp_secret) VALUES
(7,  'nina@student.ac.id',  'rahasia_nina',  'Nina Kurnia',    'mahasiswa', 'JBSWY3DPEHPK3PXV'),
(8,  'doni@student.ac.id',  'rahasia_doni',  'Doni Saputra',   'mahasiswa', 'JBSWY3DPEHPK3PXW'),
(9,  'maya@student.ac.id',  'rahasia_maya',  'Maya Anggraini', 'mahasiswa', 'JBSWY3DPEHPK3PXX'),
(10, 'rudi@student.ac.id',  'rahasia_rudi',  'Rudi Hartono',   'mahasiswa', 'JBSWY3DPEHPK3PXY'),
(11, 'lisa@student.ac.id',  'rahasia_lisa',  'Lisa Puspita',   'mahasiswa', 'JBSWY3DPEHPK3PXZ'),
(12, 'yoga@student.ac.id',  'rahasia_yoga',  'Yoga Pratama',   'pengurus_ukm', 'JBSWY3DPEHPK3PX2'),
(13, 'tari@student.ac.id',  'rahasia_tari',  'Tari Wulandari', 'pengurus_ukm', 'JBSWY3DPEHPK3PX3'),
(14, 'hendra@student.ac.id','rahasia_hendra','Hendra Gunawan', 'pengurus_ukm', 'JBSWY3DPEHPK3PX4')
ON DUPLICATE KEY UPDATE
    email = VALUES(email), password = VALUES(password),
    name = VALUES(name), role = VALUES(role),
    totp_secret = VALUES(totp_secret);

-- ---------- 2. Profil mahasiswa tambahan ----------
INSERT INTO mahasiswa (user_id, NIM, fakultas, angkatan) VALUES
(7,  '2410512004', 'Fakultas Informatika',              2024),
(8,  '2410512005', 'Fakultas Ekonomi dan Bisnis',       2024),
(9,  '2310512006', 'Fakultas Komunikasi dan Bahasa',    2023),
(10, '2510512007', 'Fakultas Teknik',                   2025),
(11, '2510512008', 'Fakultas Ilmu Sosial dan Politik', 2025)
ON DUPLICATE KEY UPDATE
    NIM = VALUES(NIM), fakultas = VALUES(fakultas), angkatan = VALUES(angkatan);

-- ---------- 3. UKM tambahan (ukm_id 6 - 10) ----------
INSERT INTO ukm (ukm_id, nama_UKM, deskripsi, bidang_kegiatan,
                 kontak_pengurus, status) VALUES
(6,  'UKM Futsal', 'Liga futsal antar-fakultas dan latihan rutin.',
    'Olahraga', '0811-1111-2222', 'Aktif'),
(7,  'UKM Teater', 'Kelompok seni pertunjukan dan sandiwara kampus.',
    'Seni dan Budaya', '0812-3333-4444', 'Aktif'),
(8,  'UKM Debat Bahasa', 'Latihan debat Inggris dan kompetisi nasional.',
    'Akademik', '0813-5555-6666', 'Aktif'),
(9,  'UKM Pencinta Alam', 'Ekspedisi, pendakian, dan konservasi alam.',
    'Pencinta Alam', '0814-7777-8888', 'Aktif'),
(10, 'UKM Musik Jazz', 'Kolektif jazz kampus dan sesi jamming mingguan.',
    'Musik', '0815-9999-0001', 'Nonaktif')
ON DUPLICATE KEY UPDATE
    nama_UKM = VALUES(nama_UKM), deskripsi = VALUES(deskripsi),
    bidang_kegiatan = VALUES(bidang_kegiatan),
    kontak_pengurus = VALUES(kontak_pengurus), status = VALUES(status);

-- ---------- 4. Kepengurusan UKM baru ----------
INSERT INTO pengurus_ukm (user_id, ukm_id, admin_level, jabatan) VALUES
(12, 6,  'Ketua',    'Ketua Umum'),
(13, 7,  'Ketua',    'Ketua Umum'),
(14, 8,  'Ketua',    'Ketua Umum'),
(12, 9,  'Pengurus', 'Kepala Divisi Peralatan'),
(13, 10, 'Anggota',  'Sekretaris')
ON DUPLICATE KEY UPDATE
    admin_level = VALUES(admin_level), jabatan = VALUES(jabatan);

-- ---------- 5. Event tambahan (event_id 5 - 11) ----------
-- Tanggal sebagian di masa depan agar P006/P007 bisa dicoba; event 5-6
-- sudah lewat sehingga data kehadiran/badge punya bahan.
INSERT INTO `event` (event_id, ukm_id, nama_event, tanggal, lokasi,
                     kapasitas) VALUES
(5,  6,  'Liga Futsal Antar-Fakultas', '2026-11-14 08:00:00',
     'GOR Futsal Kampus', 64),
(6,  7,  'Pentas Teater "Suara Senja"', '2026-11-21 19:00:00',
     'Teater Terbuka', 120),
(7,  8,  'Turnamen Debat Bahasa Inggris', '2026-12-12 09:00:00',
     'Gedung Kuliah Bersama', 48),
(8,  9,  'Ekspedisi Gunung Api Weekend', '2026-12-19 06:00:00',
     'Basecamp Pendakian', 30),
(9,  6,  'Turnamen Futsal Semester Genap', '2027-02-06 08:00:00',
     'GOR Futsal Kampus', 96),
(10, 10, 'Jakarta Jazz Night Kampus', '2027-02-13 19:30:00',
     'Auditorium Utama', 250),
(11, 7,  'Workshop Akting Dasar', '2027-03-03 13:00:00',
     'Ruang Seni Lantai 2', 40)
ON DUPLICATE KEY UPDATE
    ukm_id = VALUES(ukm_id), nama_event = VALUES(nama_event),
    tanggal = VALUES(tanggal), lokasi = VALUES(lokasi),
    kapasitas = VALUES(kapasitas);

-- ---------- 6. Pendaftaran tambahan (pendaftaran_id 4 - 10) ----------
-- Setiap baris berstatus Ditolak WAJIB memiliki alasan_penolakan
-- (divalidasi CHECK constraint chk_pendaftaran_alasan).
SET @tel_link_seed_mode = 1;
INSERT INTO pendaftaran (pendaftaran_id, user_id, ukm_id, tanggal_daftar,
                         status, verified_by, kontak, motivasi,
                         alasan_penolakan) VALUES
(4,  7,  6,  '2026-10-12', 'Diterima',            12,
     '0812-0000-1111',
     'Ingin mengasah kemampuan futsal sekaligus membangun pertemanan antar fakultas.',
     NULL),
(5,  7,  8,  '2026-10-20', 'Menunggu Verifikasi', NULL,
     '0812-0000-1111',
     'Suka berdebat dan ingin mewakili kampus di kompetisi nasional.',
     NULL),
(6,  8,  7,  '2026-11-02', 'Diterima',            13,
     '0813-2222-3333', 'Tertarik dengan seni pertunjukan sejak SMA.', NULL),
(7,  9,  9,  '2026-11-05', 'Ditolak',             14,
     '0814-4444-5555', 'Suka hiking, tapi jadwal praktikum bentrok.',
     'Jadwal praktikum bertabrakan dengan jadwal ekspedisi akhir pekan.'),
(8,  10, 6,  '2026-11-10', 'Menunggu Verifikasi', NULL,
     '0815-6666-7777',
     'Baru masuk semester dan ingin ikut olahraga rutin.', NULL),
(9,  11, 9,  '2026-11-15', 'Diterima',            12,
     '0816-8888-9999',
     'Ingin belajar navigasi alam dan konservasi.', NULL),
(10, 9,  10, '2026-11-18', 'Ditolak',             14,
     '0814-4444-5555', 'Berhalangan karena tugas akhir, pendaftaran dibatalkan.',
     'Tugas akhir berlangsung pada periode rekrutmen ini.')
ON DUPLICATE KEY UPDATE
    user_id = VALUES(user_id), ukm_id = VALUES(ukm_id),
    tanggal_daftar = VALUES(tanggal_daftar), status = VALUES(status),
    verified_by = VALUES(verified_by), kontak = VALUES(kontak),
    motivasi = VALUES(motivasi),
    alasan_penolakan = VALUES(alasan_penolakan);
SET @tel_link_seed_mode = 0;

-- ---------- 7. Media sosial UKM baru ----------
INSERT INTO media_sosial (ukm_id, platform, username, URL) VALUES
(6,  'Instagram', '@ukmfutsaltel',   'https://instagram.com/ukmfutsaltel'),
(7,  'Instagram', '@ukmteaterkampus','https://instagram.com/ukmteaterkampus'),
(8,  'Twitter/X', '@ukmdebatbahasa','https://twitter.com/ukmdebatbahasa'),
(9,  'Telegram',  'UKM Pencinta Alam','https://t.me/ukmpcatalam'),
(10, 'Line',      'UKM Musik Jazz',  'https://line.me/ti/p/~ukmjazz')
ON DUPLICATE KEY UPDATE
    username = VALUES(username), URL = VALUES(URL);

-- ---------- 8. Minat tambahan ----------
-- Kategori 6-8 (Akademik, Pencinta Alam, Kesehatan) sudah dibuat oleh
-- 01-seed.sql, sehingga di sini tidak di-insert ulang.
INSERT INTO minat_mahasiswa (user_id, minat_id) VALUES
(7, 1), (7, 6),
(8, 4), (8, 6),
(9, 5), (9, 7),
(10, 1), (10, 8),
(11, 7), (11, 2)
ON DUPLICATE KEY UPDATE minat_id = VALUES(minat_id);

-- ---------- 9. Notifikasi ----------
INSERT INTO notifikasi (notifikasi_id, user_id, judul, pesan, tanggal,
                        isRead, kategori) VALUES
(4,  7, 'Pendaftaran Diterima',
     'Selamat! Pendaftaran Anda ke UKM Futsal diterima.',
     '2026-10-13 09:00:00', 1, 'Pendaftaran'),
(5,  7, 'Pendaftaran Diproses',
     'Pendaftaran Anda ke UKM Debat Bahasa menunggu verifikasi.',
     '2026-10-20 10:15:00', 0, 'Pendaftaran'),
(6,  8, 'Pendaftaran Diterima',
     'Selamat! Pendaftaran Anda ke UKM Teater diterima.',
     '2026-11-03 08:45:00', 0, 'Pendaftaran'),
(7,  9, 'Pendaftaran Ditolak',
     'Pendaftaran Anda ke UKM Pencinta Alam ditolak. Alasan: Jadwal praktikum bertabrakan dengan jadwal ekspedisi akhir pekan.',
     '2026-11-06 14:30:00', 0, 'Pendaftaran'),
(8,  11, 'Pendaftaran Diterima',
     'Selamat! Pendaftaran Anda ke UKM Pencinta Alam diterima.',
     '2026-11-16 11:00:00', 0, 'Pendaftaran')
ON DUPLICATE KEY UPDATE
    user_id = VALUES(user_id), judul = VALUES(judul), pesan = VALUES(pesan),
    tanggal = VALUES(tanggal), isRead = VALUES(isRead),
    kategori = VALUES(kategori);

-- ---------- 10. Sertifikat, kehadiran, badge ----------
INSERT INTO sertifikat (sertifikat_id, user_id, event_id, nama_sertifikat,
                        tanggal_terbit) VALUES
(3, 4, 2, 'Peserta Workshop Fotografi Dasar 2026', '2026-11-09'),
(4, 7, 1, 'Peserta Basket 3v3 Challenge 2026',     '2026-09-21'),
(5, 5, 1, 'Peserta Basket 3v3 Challenge 2026',     '2026-09-21')
ON DUPLICATE KEY UPDATE
    user_id = VALUES(user_id), event_id = VALUES(event_id),
    nama_sertifikat = VALUES(nama_sertifikat),
    tanggal_terbit = VALUES(tanggal_terbit);

INSERT INTO kehadiran (kehadiran_id, user_id, event_id, confirmed_by) VALUES
(4, 1, 1, 5),
(5, 3, 1, 1),
(6, 4, 2, 4),
(7, 7, 1, 12)
ON DUPLICATE KEY UPDATE
    user_id = VALUES(user_id), event_id = VALUES(event_id),
    confirmed_by = VALUES(confirmed_by);

INSERT INTO badge_keaktifan (badge_id, user_id, ukm_id, tahun_akademik,
                             semester, issued_by) VALUES
(4, 1, 1, 2026, 1, 5),
(5, 7, 6, 2026, 1, 12),
(6, 4, 2, 2026, 1, 4)
ON DUPLICATE KEY UPDATE
    user_id = VALUES(user_id), ukm_id = VALUES(ukm_id),
    tahun_akademik = VALUES(tahun_akademik), semester = VALUES(semester),
    issued_by = VALUES(issued_by);

-- ---------- 11. Outbox notifikasi ----------
INSERT INTO notification_outbox (outbox_id, recipient_id, dedupe_key, judul,
                                  pesan, delivery_status, attempt_count,
                                  last_error) VALUES
(2, 8,  'pendaftaran:8:7:diterima',
    'Pendaftaran Diterima',
    'Selamat! Pendaftaran Anda ke UKM Teater diterima.',
    'SENT', 1, NULL),
(3, 9,  'pendaftaran:9:9:ditolak',
    'Pendaftaran Ditolak',
    'Pendaftaran Anda ke UKM Pencinta Alam ditolak.',
    'PENDING', 2, 'SMTP sementara tidak tersedia'),
(4, 11, 'pendaftaran:11:9:diterima',
    'Pendaftaran Diterima',
    'Selamat! Pendaftaran Anda ke UKM Pencinta Alam diterima.',
    'PENDING', 0, NULL)
ON DUPLICATE KEY UPDATE
    recipient_id = VALUES(recipient_id), judul = VALUES(judul),
    pesan = VALUES(pesan), delivery_status = VALUES(delivery_status),
    attempt_count = VALUES(attempt_count), last_error = VALUES(last_error);

-- ---------- 12. Analitik UKM baru ----------
INSERT INTO analytics (analytics_id, ukm_id, jumlah_anggota, jumlah_event,
                       engagement) VALUES
(6,  6,  38, 4, 72.40),
(7,  7,  24, 3, 69.10),
(8,  8,  19, 2, 85.30),
(9,  9,  31, 3, 77.65),
(10, 10, 16, 1, 58.90)
ON DUPLICATE KEY UPDATE
    ukm_id = VALUES(ukm_id), jumlah_anggota = VALUES(jumlah_anggota),
    jumlah_event = VALUES(jumlah_event), engagement = VALUES(engagement);

-- ---------- 13. Survey minat mahasiswa tambahan ----------
INSERT INTO survey_jawaban (user_id, semester, tujuan, jenis_kegiatan,
                             komitmen_waktu, waktu_latihan, kesediaan_lomba,
                             diperbarui) VALUES
(7, 1, 'Berlatih rutin dan berprestasi', 'Futsal dan debat bahasa',
    '3-5 jam per minggu', '2-3 kali per minggu', 'Ya', '2026-11-20 10:00:00'),
(8, 1, 'Menyukai pertunjukan', 'Teater dan seni pertunjukan',
    '2-4 jam per minggu', '1-2 kali per minggu', 'Ya', '2026-11-20 10:05:00'),
(9, 1, 'Menjelajah alam', 'Pendakian dan konservasi',
    '3-5 jam per minggu', '2 kali per minggu', 'Ya', '2026-11-20 10:10:00')
ON DUPLICATE KEY UPDATE
    semester = VALUES(semester), tujuan = VALUES(tujuan),
    jenis_kegiatan = VALUES(jenis_kegiatan),
    komitmen_waktu = VALUES(komitmen_waktu),
    waktu_latihan = VALUES(waktu_latihan),
    kesediaan_lomba = VALUES(kesediaan_lomba),
    diperbarui = VALUES(diperbarui);

-- ---------- Selesai ----------
-- Jumlah akhir setelah 01+02:
--   users = 14, ukm = 10, `event` = 11, pendaftaran = 10.
-- Uji ulang: python sql/verifikasi_sql.py
