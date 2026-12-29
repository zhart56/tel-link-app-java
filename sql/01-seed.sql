-- ============================================================
-- Tel-Link 01 - Data Awal / Seed Dasar
-- Jalankan setelah 00-schema.sql.
-- Data dibuat idempoten agar aman diimpor ulang pada skema yang sama.
-- ============================================================

USE tel_link;

-- ---------- 1. Pengguna 1-6 + Admin Aplikasi (15) ----------
-- Sandi demo plaintext untuk prototipe akademik (lihat README.md).
-- totp_secret: rahasia TOTP demo agar login simulasi dapat
-- langsung memakai kode authenticator (Google/Microsoft Authenticator).
INSERT INTO users (user_id, email, password, name, role, totp_secret) VALUES
(1, 'budi@student.ac.id',  'rahasia_budi',  'Budi Santoso',  'mahasiswa', 'JBSWY3DPEHPK3PXP'),
(2, 'siti@student.ac.id',  'rahasia_siti',  'Siti Rahma',    'mahasiswa', 'JBSWY3DPEHPK3PXQ'),
(3, 'andi@student.ac.id',  'rahasia_andi',  'Andi Wijaya',   'pengurus_ukm', 'JBSWY3DPEHPK3PXR'),
(4, 'dewi@student.ac.id',  'rahasia_dewi',  'Dewi Lestari',  'pengurus_ukm', 'JBSWY3DPEHPK3PXS'),
(5, 'rizky@student.ac.id', 'rahasia_rizky', 'Rizky Pratama', 'pengurus_ukm', 'JBSWY3DPEHPK3PXT'),
(6, 'farah@student.ac.id', 'rahasia_farah', 'Farah Amalia',  'pengurus_ukm', 'JBSWY3DPEHPK3PXU'),
(15, 'admin@telkom.ac.id', 'rahasia_admin', 'Admin Aplikasi', 'admin', 'JBSWY3DPEHPK3PX5')
ON DUPLICATE KEY UPDATE
    email = VALUES(email), password = VALUES(password),
    name = VALUES(name), role = VALUES(role),
    totp_secret = VALUES(totp_secret);

-- ---------- 2. Profil mahasiswa 1-3 ----------
INSERT INTO mahasiswa (user_id, NIM, fakultas, angkatan) VALUES
(1, '2310512001', 'Fakultas Informatika', 2023),
(2, '2410512002', 'Fakultas Ekonomi dan Bisnis', 2024),
(3, '2310512003', 'Fakultas Teknik', 2023)
ON DUPLICATE KEY UPDATE
    NIM = VALUES(NIM), fakultas = VALUES(fakultas), angkatan = VALUES(angkatan);

-- ---------- 3. UKM 1-5 ----------
INSERT INTO ukm (ukm_id, nama_UKM, deskripsi, bidang_kegiatan,
                 kontak_pengurus, status) VALUES
(1, 'UKM Basket', 'Unit kegiatan olahraga bola basket.',
   'Olahraga', '0812-3456-7890', 'Aktif'),
(2, 'UKM Fotografi', 'Wadah bagi mahasiswa yang menyukai fotografi.',
   'Seni dan Media', '0813-2222-1111', 'Aktif'),
(3, 'UKM Paduan Suara', 'Paduan suara mahasiswa kampus.',
   'Musik', '0815-8888-7777', 'Aktif'),
(4, 'UKM Robotik', 'Tim riset dan kompetisi robotika.',
   'Teknologi', '0817-9999-0000', 'Aktif'),
(5, 'UKM Tari Saman', 'Pelestari tarian tradisional Saman.',
   'Seni dan Budaya', '0819-4444-3333', 'Nonaktif')
ON DUPLICATE KEY UPDATE
    nama_UKM = VALUES(nama_UKM), deskripsi = VALUES(deskripsi),
    bidang_kegiatan = VALUES(bidang_kegiatan),
    kontak_pengurus = VALUES(kontak_pengurus), status = VALUES(status);

-- ---------- 4. Kepengurusan (7 baris) ----------
-- Budi & Siti berperan ganda: mahasiswa sekaligus pengurus UKM.
-- Andi mengelola dua UKM (Ketua Basket, Pengurus Paduan Suara).
INSERT INTO pengurus_ukm (user_id, ukm_id, admin_level, jabatan) VALUES
(3, 1, 'Ketua',    'Ketua Umum'),
(4, 2, 'Ketua',    'Ketua Umum'),
(3, 3, 'Pengurus', 'Ketua Divisi Dokumentasi'),
(5, 1, 'Pengurus', 'Sekretaris'),
(6, 3, 'Ketua',    'Dirigen'),
(1, 4, 'Pengurus', 'Kepala Divisi Humas'),
(2, 5, 'Pengurus', 'Kepala Divisi Acara')
ON DUPLICATE KEY UPDATE
    admin_level = VALUES(admin_level), jabatan = VALUES(jabatan);

-- ---------- 5. Event 1-4 ----------
INSERT INTO `event` (event_id, ukm_id, nama_event, tanggal, lokasi,
                     kapasitas) VALUES
(1, 1, 'Basket 3v3 Challenge', '2026-09-19 08:00:00', 'GOR Kampus', 48),
(2, 2, 'Workshop Fotografi Dasar', '2026-11-08 09:00:00', 'Lab Multimedia', 30),
(3, 3, 'Konser Amal Akhir Tahun', '2026-12-05 19:00:00', 'Auditorium', 200),
(4, 4, 'Lomba Line Follower', '2026-11-28 08:30:00', 'Lab Robotika', 24)
ON DUPLICATE KEY UPDATE
    ukm_id = VALUES(ukm_id), nama_event = VALUES(nama_event),
    tanggal = VALUES(tanggal), lokasi = VALUES(lokasi),
    kapasitas = VALUES(kapasitas);

-- ---------- 6. Pendaftaran 1-3 ----------
-- Seed mode mencegah trigger membuat notifikasi tambahan yang tidak
-- termasuk dalam tiga notifikasi awal yang telah ditentukan.
SET @tel_link_seed_mode = 1;
INSERT INTO pendaftaran (pendaftaran_id, user_id, ukm_id, tanggal_daftar,
                         status, verified_by, kontak, motivasi,
                         alasan_penolakan) VALUES
(1, 1, 1, '2026-09-02', 'Diterima', 5,
    '0812-1111-2222',
    'Ingin menambah pengalaman basket.', NULL),
(2, 2, 3, '2026-10-01', 'Menunggu Verifikasi', NULL,
    '0813-2222-3333',
    'Ingin berkembang dalam musik paduan suara.', NULL),
(3, 3, 4, '2026-09-25', 'Ditolak', 5,
    '0814-3333-4444',
    'Tertarik dengan teknologi dan ingin mencoba line follower.',
    'Jadwal praktikum bertabrakan dengan jadwal perlombaan.')
ON DUPLICATE KEY UPDATE
    user_id = VALUES(user_id), ukm_id = VALUES(ukm_id),
    tanggal_daftar = VALUES(tanggal_daftar), status = VALUES(status),
    verified_by = VALUES(verified_by), kontak = VALUES(kontak),
    motivasi = VALUES(motivasi),
    alasan_penolakan = VALUES(alasan_penolakan);
SET @tel_link_seed_mode = 0;

-- ---------- 7. Media sosial 1-3 ----------
INSERT INTO media_sosial (media_sosial_id, ukm_id, platform, username, URL) VALUES
(1, 1, 'Instagram', '@ukmbasket', 'https://instagram.com/ukmbasket'),
(2, 2, 'Instagram', '@ukmfotografi', 'https://instagram.com/ukmfotografi'),
(3, 4, 'Telegram', 'UKM Robotik', 'https://t.me/ukmrobotik')
ON DUPLICATE KEY UPDATE
    ukm_id = VALUES(ukm_id), platform = VALUES(platform),
    username = VALUES(username), URL = VALUES(URL);

-- ---------- 8. Minat: 8 kategori ----------
INSERT INTO minat (minat_id, nama_minat, deskripsi) VALUES
(1, 'Olahraga', 'Cabang olahraga kompetitif dan rekreasi.'),
(2, 'Musik', 'Vokal, instrumental, dan paduan suara.'),
(3, 'Teknologi', 'Robotika, pemrograman, dan inovasi digital.'),
(4, 'Seni dan Media', 'Fotografi, videografi, dan desain.'),
(5, 'Seni dan Budaya', 'Tarian tradisional dan seni pertunjukan.'),
(6, 'Akademik', 'Debat, bahasa, dan kegiatan ilmiah.'),
(7, 'Pencinta Alam', 'Pendakian, ekspedisi, dan konservasi.'),
(8, 'Kesehatan', 'Olahraga kesehatan dan gaya hidup sehat.')
ON DUPLICATE KEY UPDATE
    nama_minat = VALUES(nama_minat), deskripsi = VALUES(deskripsi);

INSERT INTO minat_mahasiswa (user_id, minat_id) VALUES
(1, 1), (1, 3),
(2, 2), (2, 5),
(3, 3)
ON DUPLICATE KEY UPDATE
    minat_id = VALUES(minat_id);

-- ---------- 9. Notifikasi 1-3 ----------
-- Notifikasi penolakan memuat alasan yang sama dengan pendaftaran.
INSERT INTO notifikasi (notifikasi_id, user_id, judul, pesan, tanggal,
                        isRead, kategori) VALUES
(1, 1, 'Pendaftaran Diterima',
    'Selamat! Pendaftaran Anda ke UKM Basket diterima.',
    '2026-09-03 10:00:00', 1, 'Pendaftaran'),
(2, 1, 'Event Baru',
    'UKM Basket mengadakan Basket 3v3 Challenge.',
    '2026-09-10 08:30:00', 1, 'Event'),
(3, 3, 'Pendaftaran Ditolak',
    'Pendaftaran Anda ke UKM Robotik ditolak. Alasan: Jadwal praktikum bertabrakan dengan jadwal perlombaan.',
    '2026-09-26 09:00:00', 0, 'Pendaftaran')
ON DUPLICATE KEY UPDATE
    user_id = VALUES(user_id), judul = VALUES(judul), pesan = VALUES(pesan),
    tanggal = VALUES(tanggal), isRead = VALUES(isRead),
    kategori = VALUES(kategori);

-- ---------- 10. Sertifikat ----------
INSERT INTO sertifikat (sertifikat_id, user_id, event_id, nama_sertifikat,
                        tanggal_terbit) VALUES
(1, 1, 1, 'Peserta Basket 3v3 Challenge 2026', '2026-09-21'),
(2, 3, 1, 'Juara 2 Basket 3v3 Challenge 2026', '2026-09-21')
ON DUPLICATE KEY UPDATE
    user_id = VALUES(user_id), event_id = VALUES(event_id),
    nama_sertifikat = VALUES(nama_sertifikat),
    tanggal_terbit = VALUES(tanggal_terbit);

-- ---------- 11. Kehadiran ----------
INSERT INTO kehadiran (kehadiran_id, user_id, event_id, confirmed_by) VALUES
(1, 1, 1, 5),
(2, 3, 1, 5),
(3, 4, 2, 4)
ON DUPLICATE KEY UPDATE
    user_id = VALUES(user_id), event_id = VALUES(event_id),
    confirmed_by = VALUES(confirmed_by);

-- ---------- 12. Badge keaktifan ----------
INSERT INTO badge_keaktifan (badge_id, user_id, ukm_id, tahun_akademik,
                             semester, issued_by) VALUES
(1, 1, 1, 2026, 1, 5),
(2, 3, 1, 2026, 1, 5),
(3, 4, 2, 2026, 1, 4)
ON DUPLICATE KEY UPDATE
    user_id = VALUES(user_id), ukm_id = VALUES(ukm_id),
    tahun_akademik = VALUES(tahun_akademik), semester = VALUES(semester),
    issued_by = VALUES(issued_by);

-- ---------- 13. Outbox notifikasi ----------
INSERT INTO notification_outbox (outbox_id, recipient_id, dedupe_key, judul,
                                  pesan, delivery_status, attempt_count,
                                  next_retry_at, last_error, created_at, sent_at) VALUES
(1, 1, 'pendaftaran:1:1:diterima', 'Pendaftaran Diterima',
    'Selamat! Pendaftaran Anda ke UKM Basket diterima.',
    'SENT', 1, '2026-09-03 10:00:00', NULL,
    '2026-09-03 10:00:00', '2026-09-03 10:00:01')
ON DUPLICATE KEY UPDATE
    recipient_id = VALUES(recipient_id), judul = VALUES(judul),
    pesan = VALUES(pesan), delivery_status = VALUES(delivery_status),
    attempt_count = VALUES(attempt_count), next_retry_at = VALUES(next_retry_at),
    last_error = VALUES(last_error), created_at = VALUES(created_at),
    sent_at = VALUES(sent_at);

-- ---------- 14. Analitik UKM ----------
INSERT INTO analytics (analytics_id, ukm_id, jumlah_anggota, jumlah_event,
                       engagement) VALUES
(1, 1, 45, 8, 78.50),
(2, 2, 27, 6, 81.00),
(3, 3, 18, 4, 73.25),
(4, 4, 32, 5, 64.20),
(5, 5, 12, 2, 55.80)
ON DUPLICATE KEY UPDATE
    ukm_id = VALUES(ukm_id), jumlah_anggota = VALUES(jumlah_anggota),
    jumlah_event = VALUES(jumlah_event), engagement = VALUES(engagement);

-- ---------- 15. Jawaban survey minat ----------
INSERT INTO survey_jawaban (user_id, semester, tujuan, jenis_kegiatan,
                             komitmen_waktu, waktu_latihan, kesediaan_lomba,
                             diperbarui) VALUES
(1, 1, 'Belajar dan berkarya',
    'Olahraga, teknologi, dan proyek kampus',
    '3-5 jam per minggu', '2-3 kali per minggu', 'Ya', '2026-09-10 09:00:00'),
(2, 1, 'Menemukan teman dan berkarya',
    'Musik, tari tradisional, dan paduan suara',
    '2-4 jam per minggu', '1-2 kali per minggu', 'Ya', '2026-10-05 10:00:00'),
(3, 1, 'Mengembangkan minat teknologi',
    'Robotika, programming, dan workshop',
    '3-5 jam per minggu', '2 kali per minggu', 'Ya', '2026-09-28 11:00:00')
ON DUPLICATE KEY UPDATE
    semester = VALUES(semester), tujuan = VALUES(tujuan),
    jenis_kegiatan = VALUES(jenis_kegiatan),
    komitmen_waktu = VALUES(komitmen_waktu),
    waktu_latihan = VALUES(waktu_latihan),
    kesediaan_lomba = VALUES(kesediaan_lomba),
    diperbarui = VALUES(diperbarui);
