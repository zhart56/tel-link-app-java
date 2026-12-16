# Basis Data Tel-Link

Skema dan data awal aplikasi **Tel-Link** (Java Swing + JDBC, MySQL/MariaDB).
Folder ini adalah satu-satunya sumber kebenaran basis data aplikasi.

## Isi folder

| Berkas | Fungsi | Wajib |
|---|---|---|
| `00-schema.sql` | Membuat database `tel_link`, 16 tabel, 3 view, 1 trigger, 1 procedure. Menghapus isi lama bila dijalankan. | Ya |
| `01-seed.sql` | Data awal inti: 6 pengguna, 5 UKM, 4 event, 3 pendaftaran, 8 minat, notifikasi, sertifikat, badge, jawaban survey. | Ya |
| `02-seed-lengkap.sql` | Data tambahan opsional: pengguna 7–14, UKM 6–10, event 5–11, pendaftaran 4–10. | Tidak |
| `03-migrasi.sql` | Menyesuaikan instalasi lama ke skema saat ini tanpa menghapus data. Idempoten (aman diulang). | Saat upgrade |
| `impor_sql.py` | Mengimpor berkas `.sql` lewat Python (untuk komputer tanpa MySQL CLI). | Bantu |
| `verifikasi_sql.py` | Uji otomatis skema, seed, trigger, procedure, constraint, dan idempotensi pada database uji `tel_link_uji`. | Bantu |
| `VERIFIKASI-SQL.txt` | Hasil uji terakhir dari `verifikasi_sql.py`. | Bukti |

## Cara memasang (fresh)

### Opsi A — lewat skrip Python (paling mudah, tanpa MySQL CLI)

Dari folder root repo aplikasi (`02-aplikasi/tel-link-app-java`):

```powershell
pip install pymysql
python sql/impor_sql.py --reset
python sql/impor_sql.py sql/02-seed-lengkap.sql
```

- `--reset` menjalankan `00-schema.sql` lalu `01-seed.sql`.
- Baris kedua menambah data lengkap (total 15 pengguna termasuk Admin Aplikasi, 10 UKM).
- Kredensial diambil dari `db.properties` di root repo; bila tidak ada, dipakai bawaan XAMPP (`127.0.0.1:3306`, user `root`, tanpa sandi).

### Opsi B — MySQL CLI (XAMPP)

```bash
mysql -u root < sql/00-schema.sql
mysql -u root < sql/01-seed.sql
mysql -u root < sql/02-seed-lengkap.sql
```

### Opsi C — phpMyAdmin

Impor berurutan `00-schema.sql` → `01-seed.sql` → `02-seed-lengkap.sql`.
`00-schema.sql` dan `03-migrasi.sql` memakai blok `DELIMITER` untuk trigger/procedure; phpMyAdmin umumnya mendukungnya, tetapi bila ditolak gunakan Opsi A atau B.

### Mengulang dari nol

Jalankan lagi `--reset` (Opsi A). Isi database dibangun ulang persis seperti seed — bersih, tanpa sisa perubahan sesi sebelumnya.

### Instalasi lama (upgrade)

```powershell
python sql/impor_sql.py sql/03-migrasi.sql
```

Migrasi menambah kolom/tabel/view/trigger/procedure yang kurang (termasuk `users.totp_secret`, `pendaftaran.alasan_penolakan`, `pendaftaran.riwayat_status`, `notifikasi.kategori`) tanpa menghapus data. Aman dijalankan berulang kali.

## Akun demo

Semua akun memakai sandi berpola `rahasia_<nama-depan>` (plaintext, khusus prototipe akademik — lihat catatan keamanan di bawah).

| Email / NIM | Sandi | Nama | Kedudukan |
|---|---|---|---|
| `budi@student.ac.id` / `2310512001` | `rahasia_budi` | Budi Santoso | Mahasiswa; juga Pengurus UKM Robotik |
| `siti@student.ac.id` / `2410512002` | `rahasia_siti` | Siti Rahma | Mahasiswa; juga Pengurus UKM Tari Saman |
| `andi@student.ac.id` / `2310512003` | `rahasia_andi` | Andi Wijaya | Ketua UKM Basket; Pengurus UKM Paduan Suara |
| `dewi@student.ac.id` | `rahasia_dewi` | Dewi Lestari | Ketua UKM Fotografi |
| `rizky@student.ac.id` | `rahasia_rizky` | Rizky Pratama | Pengurus UKM Basket |
| `farah@student.ac.id` | `rahasia_farah` | Farah Amalia | Ketua UKM Paduan Suara |
| `nina@student.ac.id` / `2410512004` | `rahasia_nina` | Nina Kurnia | Mahasiswa |
| `doni@student.ac.id` / `2410512005` | `rahasia_doni` | Doni Saputra | Mahasiswa |
| `maya@student.ac.id` / `2310512006` | `rahasia_maya` | Maya Anggraini | Mahasiswa |
| `rudi@student.ac.id` / `2510512007` | `rahasia_rudi` | Rudi Hartono | Mahasiswa |
| `lisa@student.ac.id` / `2510512008` | `rahasia_lisa` | Lisa Puspita | Mahasiswa |
| `yoga@student.ac.id` | `rahasia_yoga` | Yoga Pratama | Ketua UKM Futsal; Pengurus UKM Pencinta Alam |
| `tari@student.ac.id` | `rahasia_tari` | Tari Wulandari | Ketua UKM Teater; Anggota UKM Musik Jazz |
| `hendra@student.ac.id` | `rahasia_hendra` | Hendra Gunawan | Ketua UKM Debat Bahasa |
| `admin@telkom.ac.id` | `rahasia_admin` | Admin Aplikasi | **Admin Aplikasi** (pemeliharaan; semua UKM) |

Login menerima **email atau NIM** (khusus Admin Aplikasi: email).

### Admin Aplikasi (pemeliharaan)

Satu akun khusus (`admin@telkom.ac.id`, role `admin`) untuk pemeliharaan aplikasi — bukan aktor bisnis UKM. Akun ini membuka **Panel Admin Aplikasi (P018)**: status aplikasi (jumlah pengguna/UKM/event, pendaftaran menunggu, outbox pending/gagal), daftar outbox gagal terbaru, tombol **Jalankan Migrasi Skema**, dan **Reset Data Demo** (konfirmasi dua kali; mengembalikan data persis seperti seed). Admin juga dapat bertindak pada seluruh UKM (profil, media sosial, verifikasi, event, statistik) lewat pemilih UKM yang berlaku untuk semua UKM.

### Simulasi login + authenticator (TOTP)

1. Semua 15 akun demo (termasuk Admin Aplikasi) sudah memiliki `totp_secret` sejak seed, jadi login pertama langsung meminta kode 6 digit — tidak ada tahap enrolmen ulang.
2. Scan QR pada tahap verifikasi login dengan Google/Microsoft Authenticator, atau masukkan rahasia Base32 berikut secara manual per akun:

| Email | Rahasia Base32 (manual entry) |
|---|---|
| budi@student.ac.id | `JBSWY3DPEHPK3PXP` |
| siti@student.ac.id | `JBSWY3DPEHPK3PXQ` |
| andi@student.ac.id | `JBSWY3DPEHPK3PXR` |
| dewi@student.ac.id | `JBSWY3DPEHPK3PXS` |
| rizky@student.ac.id | `JBSWY3DPEHPK3PXT` |
| farah@student.ac.id | `JBSWY3DPEHPK3PXU` |
| nina@student.ac.id | `JBSWY3DPEHPK3PXV` |
| doni@student.ac.id | `JBSWY3DPEHPK3PXW` |
| maya@student.ac.id | `JBSWY3DPEHPK3PXX` |
| rudi@student.ac.id | `JBSWY3DPEHPK3PXY` |
| lisa@student.ac.id | `JBSWY3DPEHPK3PXZ` |
| yoga@student.ac.id | `JBSWY3DPEHPK3PX2` |
| tari@student.ac.id | `JBSWY3DPEHPK3PX3` |
| hendra@student.ac.id | `JBSWY3DPEHPK3PX4` |
| admin@telkom.ac.id | `JBSWY3DPEHPK3PX5` |

3. Kode verifikasi tidak pernah ditampilkan di layar; pengguna selalu memasukkannya dari aplikasi authenticator. Tombol “Gunakan akun demo” hanya mengisi email/sandi Budi untuk mempercepat simulasi.
4. Akun baru dari menu **Daftar Akun** dibuat tanpa rahasia; saat login pertama aplikasi menampilkan QR enrolmen (scan, lalu kode disimpan setelah cocok).

## Struktur tabel (16)

| Tabel | Isi ringkas |
|---|---|
| `users` | Akun login: email, sandi, nama, role, `totp_secret` |
| `mahasiswa` | Profil mahasiswa (NIM, fakultas, angkatan), terikat 1:1 ke `users` |
| `ukm` | Profil unit kegiatan mahasiswa |
| `pengurus_ukm` | Relasi pengguna–UKM + `admin_level` (Ketua/Pengurus/Anggota) + jabatan |
| `event` | Agenda kegiatan tiap UKM |
| `pendaftaran` | Pendaftaran mahasiswa ke UKM + status, kontak, motivasi, `alasan_penolakan`, `riwayat_status`, `verified_by` |
| `media_sosial` | Akun media sosial tiap UKM (unik per UKM+platform) |
| `minat` | 8 kategori minat survey |
| `minat_mahasiswa` | Minat terpilih mahasiswa |
| `survey_jawaban` | Jawaban survey lanjutan per mahasiswa |
| `notifikasi` | Kotak masuk pengguna (+ `kategori`, `isRead`) |
| `notification_outbox` | Antrean pengiriman notifikasi anti-duplikat (`dedupe_key` unik) |
| `sertifikat` | Sertifikat peserta per event |
| `kehadiran` | Konfirmasi kehadiran mahasiswa pada event |
| `badge_keaktifan` | Badge keaktifan per UKM/periode |
| `analytics` | Snapshot statistik publik per UKM (P015) |

### Objek turunan

| Objek | Fungsi |
|---|---|
| `v_statistik_ukm` | Rekap anggota diterima & jumlah event per UKM |
| `v_pendaftaran_menunggu` | Pendaftaran berstatus *Menunggu Verifikasi* |
| `v_pendaftaran_antrean` | Seluruh pendaftaran + alasan + nama verifikator |
| `trg_pendaftaran_baru` | Membuat notifikasi “Pendaftaran Dicatat” untuk pendaftaran baru |
| `sp_verifikasi_pendaftaran` | Verifikasi terpusat; menolak *Ditolak* tanpa alasan minimal 10 karakter (SIGNAL 45000) |

## Hak akses bertingkat

Otorisasi ditentukan baris `pengurus_ukm.admin_level` per UKM (bukan dari `users.role` semata):

| Level | Edit profil UKM | Media sosial | Verifikasi pendaftaran | Kelola event | Konfirmasi kehadiran | Terbitkan badge |
|---|---|---|---|---|---|---|
| **Ketua** | Ya | Ya | Ya | Ya | Ya | Ya |
| **Pengurus** | Tidak | Ya | Ya | Ya | Ya | Ya |
| **Anggota** | Tidak | Tidak | Tidak | Tidak | Ya | Tidak |
| **Mahasiswa** (bukan pengurus) | — | — | — | — | — | — |

Mahasiswa yang menjadi anggota UKM adalah bagian dari data yang sama (bukan aktor terpisah). Setiap pengurus hanya dapat bertindak atas UKM pada baris miliknya sendiri.

## Aturan bisnis yang dijaga database

1. **Penolakan wajib beralasan** minimal 10 karakter — dijaga `CHECK chk_pendaftaran_alasan`, procedure `sp_verifikasi_pendaftaran`, dan validasi aplikasi.
2. **Anti-duplikat pendaftaran** — unik `(user_id, ukm_id)`; daftar ulang memakai baris yang sama dan menyimpan keputusan lama di `riwayat_status`.
3. **Anti-duplikat notifikasi** — `notification_outbox.dedupe_key` unik.
4. **`next_retry_at` bertipe `DATETIME`** (bukan `TIMESTAMP`) agar nilai dead-letter `9999-12-31` tidak melampaui batas TIMESTAMP 2038.

## Catatan keamanan

Sandi demo disimpan plaintext dan rahasia TOTP demo bersifat publik. Ini hanya untuk prototipe akademik/simulasi. Untuk pemakaian nyata wajib: hash sandi (bcrypt/Argon2), rahasia TOTP acak per pengguna, dan koneksi basis data berhak istimewa minimal.

## Verifikasi

```powershell
python sql/verifikasi_sql.py
```

Menguji pada database `tel_link_uji` (database `tel_link` tidak disentuh): impor skema+seed, struktur 16 tabel & kolom kunci, jumlah baris seed, trigger, procedure (tolak tanpa alasan harus gagal), CHECK constraint, serta idempotensi migrasi dan seed (dijalankan dua kali). Hasil ditulis ke `VERIFIKASI-SQL.txt`.
