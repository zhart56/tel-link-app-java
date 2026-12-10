# Basis Data Tel-Link — Panduan Lengkap

Folder ini berisi skema dan data awal aplikasi Tel-Link (Java Swing + JDBC).
Seluruh berkas mengikuti urutan nomor agar mudah dipandu.

| Berkas | Isi | Wajib? |
|---|---|---|
| `00-schema.sql` | Bootstrap bersih: `CREATE DATABASE`, 16 tabel, index, 3 view, 1 trigger, 1 procedure | Ya |
| `01-seed.sql` | Data awal: 6 user, 5 UKM, 4 event, 3 pendaftaran, notifikasi, sertifikat, badge, survey | Ya |
| `02-seed-lengkap.sql` | Data tambahan: user 7–14, UKM 6–10, event 5–11, pendaftaran 4–10 (opsional) | Tidak |
| `03-migrasi.sql` | Migrasi idempoten untuk instalasi lama (tambah kolom/tabel/view/trigger/procedure) | Saat upgrade |
| `impor_sql.py` | Skrip impor (dibutuhkan bila tidak ada MySQL CLI di komputer) | Bantu |
| `verifikasi_sql.py` | Uji otomatis seluruh skenario pada DB uji `tel_link_uji` | Bantu |
| `VERIFIKASI-SQL.txt` | Bukti hasil uji terakhir | Bukti |

---

## 1. Cara mengimpor

### Opsi A — MySQL CLI (XAMPP)

```bash
# Reset total (menghapus data lama)
mysql -u root < sql/00-schema.sql
mysql -u root < sql/01-seed.sql

# Data tambahan (opsional)
mysql -u root < sql/02-seed-lengkap.sql
```

### Opsi B — lewat skrip Python (tanpa MySQL CLI)

```bash
pip install pymysql
python sql/impor_sql.py --reset                       # 00 + 01
python sql/impor_sql.py sql/02-seed-lengkap.sql       # data tambahan
python sql/impor_sql.py sql/03-migrasi.sql            # migrasi lama
```

Kredensial dibaca otomatis dari `db.properties` di root repository.

### Opsi C — phpMyAdmin

Import **berurutan** `00-schema.sql` → `01-seed.sql` (→ `02-seed-lengkap.sql`).
Berkas `00-schema.sql` dan `03-migrasi.sql` memakai blok `DELIMITER`;
phpMyAdmin/CLIBSA understands them, namun bila PHPMyAdmin menolak,
gunakan MySQL CLI (Opsi A) atau skrip Python (Opsi B).

### Reset cepat

```bash
python sql/impor_sql.py --reset
```

Perintah ini menghapus seluruh tabel Tel-Link lalu membangun ulang skema
dan data awal. **Tidak** menyentuh basis data lain.

---

## 2. Daftar user demo

Semua akun memakai pola password `rahasia_<nama-depan>` (plaintext).
> ⚠️ **Catatan keamanan:** password plaintext hanya untuk prototipe
> akademik. Pada penggunaan nyata wajib di-hash (bcrypt/Argon2).

### Mahasiswa

| user_id | Email | NIM | Password | Nama | Kemampuan |
|---|---|---|---|---|---|
| 1 | `budi@student.ac.id` | 2310512001 | `rahasia_budi` | Budi Santoso | Mahasiswa, **juga** pengurus UKM Robotik (Pengurus) |
| 2 | `siti@student.ac.id` | 2410512002 | `rahasia_siti` | Siti Rahma | Mahasiswa, **juga** pengurus UKM Tari Saman (Pengurus) |
| 3 | `andi@student.ac.id` | 2310512003 | `rahasia_andi` | Andi Wijaya | Mahasiswa + pengurus UKM Basket (Ketua) & Paduan Suara (Pengurus) |
| 7 | `nina@student.ac.id` | 2410512004 | `rahasia_nina` | Nina Kurnia | Mahasiswa |
| 8 | `doni@student.ac.id` | 2410512005 | `rahasia_doni` | Doni Saputra | Mahasiswa |
| 9 | `maya@student.ac.id` | 2310512006 | `rahasia_maya` | Maya Anggraini | Mahasiswa |
| 10 | `rudi@student.ac.id` | 2510512007 | `rahasia_rudi` | Rudi Hartono | Mahasiswa |
| 11 | `lisa@student.ac.id` | 2510512008 | `rahasia_lisa` | Lisa Puspita | Mahasiswa |

### Pengurus UKM dan Ketua UKM

| user_id | Email | Password | Nama | UKM yang dikelola | admin_level | Jabatan |
|---|---|---|---|---|---|---|
| 3 | `andi@student.ac.id` | `rahasia_andi` | Andi Wijaya | UKM Basket | **Ketua** | Ketua Umum |
| 3 | `andi@student.ac.id` | `rahasia_andi` | Andi Wijaya | UKM Paduan Suara | Pengurus | Ketua Divisi Dokumentasi |
| 4 | `dewi@student.ac.id` | `rahasia_dewi` | Dewi Lestari | UKM Fotografi | **Ketua** | Ketua Umum |
| 5 | `rizky@student.ac.id` | `rahasia_rizky` | Rizky Pratama | UKM Basket | Pengurus | Sekretaris |
| 6 | `farah@student.ac.id` | `rahasia_farah` | Farah Amalia | UKM Paduan Suara | **Ketua** | Dirigen |
| 1 | `budi@student.ac.id` | `rahasia_budi` | Budi Santoso | UKM Robotik | Pengurus | Kepala Divisi Humas |
| 2 | `siti@student.ac.id` | `rahasia_siti` | Siti Rahma | UKM Tari Saman | Pengurus | Kepala Divisi Acara |
| 12 | `yoga@student.ac.id` | `rahasia_yoga` | Yoga Pratama | UKM Futsal (Ketua), UKM Pencinta Alam (Pengurus) | Ketua / Pengurus | Ketua Umum / Kepala Divisi Peralatan |
| 13 | `tari@student.ac.id` | `rahasia_tari` | Tari Wulandari | UKM Teater (Ketua), UKM Musik Jazz (Anggota) | Ketua / Anggota | Ketua Umum / Sekretaris |
| 14 | `hendra@student.ac.id` | `rahasia_hendra` | Hendra Gunawan | UKM Debat Bahasa | **Ketua** | Ketua Umum |

> Login memakai email **atau** NIM. Contoh: `siti@student.ac.id` atau `2410512002`.

### Akun uji khusus berlevel Anggota

| user_id | Email | Password | Nama | UKM | admin_level |
|---|---|---|---|---|---|
| 13 | `tari@student.ac.id` | `rahasia_tari` | Tari Wulandari | UKM Musik Jazz | **Anggota** |

Akun ini dipakai untuk menguji bahwa tingkat **Anggota** tidak dapat
memverifikasi pendaftaran maupun mengelola event.

---

## 3. Matriks aktor dan hak akses

| Aktor | Role DB | Layar | Hak |
|---|---|---|---|
| **Mahasiswa** | `users.role='mahasiswa'` + baris `mahasiswa`; anggota UKM = mahasiswa yang tergabung | P002–P010, P012–P014 (+P015/P017 sebagai anggota) | Katalog & detail UKM, daftar UKM, pantau status pendaftaran (termasuk alasan penolakan & daftar ulang), daftar event, survey minat, notifikasi, sertifikat & badge, rekomendasi; sebagai anggota: statistik & konfirmasi kehadiran |
| **Pengurus UKM** | baris `pengurus_ukm` dengan `admin_level='Pengurus'` | P011, P015–P017 (+P002–P010) | Kelola UKM yang diampu: verifikasi pendaftaran, kelola event, konfirmasi kehadiran, terbitkan badge, statistik (tanpa edit profil) |
| **Ketua UKM** | baris `pengurus_ukm` dengan `admin_level='Ketua'` (admin utama) | P011, P015–P017 (+P002–P010) | Seluruh hak pengurus + edit profil UKM & media sosial |

### 3.1 Otorisasi bertingkat (`pengurus_ukm.admin_level`)

| admin_level | Edit profil UKM | Verifikasi pendaftaran | Kelola event | Konfirmasi kehadiran | Terbitkan badge |
|---|---|---|---|---|---|
| `Ketua` | ✅ | ✅ | ✅ | ✅ | ✅ |
| `Pengurus` | ❌ | ✅ | ✅ | ✅ | ✅ |
| `Anggota` | ❌ | ❌ | ❌ | ✅ | ❌ |

Tidak ada peran **Super Admin** atau **Administrator Sistem** dalam sistem ini.
Setiap pengurus hanya boleh bertindak atas UKM yang tercatat pada baris
`pengurus_ukm` miliknya. Level `Anggota` adalah mahasiswa anggota UKM,
sehingga tidak digambarkan sebagai aktor terpisah; pengguna yang belum login
hanya membuka P001 dan juga tidak digambarkan sebagai aktor.

---

## 4. Daftar tabel

| Tabel | Isi | Relasi penting |
|---|---|---|
| `users` | Akun login (email, password, nama, role) | induk seluruh tabel |
| `ukm` | Profil unit kegiatan mahasiswa | induk `pengurus_ukm`, `event`, `pendaftaran` |
| `mahasiswa` | Profil mahasiswa (NIM, fakultas, angkatan) | 1:1 `users` |
| `pengurus_ukm` | Relasi pengurus–UKM + `admin_level` + jabatan | komposit (user_id, ukm_id) |
| `event` | Agenda kegiatan tiap UKM | → `ukm` |
| `pendaftaran` | Pendaftaran mahasiswa ke UKM + status + alasan penolakan | → `users`, `ukm` |
| `media_sosial` | Akun media sosial tiap UKM | → `ukm` |
| `minat` | 8 kategori minat | — |
| `minat_mahasiswa` | Relasi mahasiswa–minat | → `mahasiswa`, `minat` |
| `notifikasi` | Kotak masuk notifikasi pengguna (+ `kategori`) | → `users` |
| `sertifikat` | Sertifikat kegiatan mahasiswa | → `users`, `event` |
| `kehadiran` | Kehadiran mahasiswa pada event | → `users`, `event` |
| `badge_keaktifan` | Badge keaktifan per periode akademik | → `users`, `ukm` |
| `notification_outbox` | Antrean pengiriman notifikasi (anti duplikat) | → `users` |
| `analytics` | Statistik ringkas per UKM | → `ukm` |
| `survey_jawaban` | Jawaban survey minat mahasiswa | → `users` |

### Objek turunan

| Objek | Fungsi |
|---|---|
| `v_statistik_ukm` | Rekap jumlah anggota & event per UKM (P015) |
| `v_pendaftaran_menunggu` | Antrean pendaftaran yang menunggu verifikasi |
| `v_pendaftaran_antrean` | Antrean lengkap dengan alasan & nama verifikator |
| `trg_pendaftaran_baru` | Membuat notifikasi "Pendaftaran Dicatat" otomatis |
| `sp_verifikasi_pendaftaran` | Verifikasi pendaftaran; menolak Ditolak tanpa alasan (SIGNAL 45000) |

---

## 5. Aturan penting

1. **Penolakan wajib beralasan.** Status `Ditolak` harus memiliki
   `alasan_penolakan` minimal 10 karakter. Dijaga tiga lapis:
   validasi Java (`GalatBisnis`), `CHECK` constraint
   `chk_pendaftaran_alasan`, dan `sp_verifikasi_pendaftaran` (SIGNAL 45000).
2. **Anti duplikat notifikasi.** `notification_outbox.dedupe_key` UNIQUE
   memastikan satu event domain hanya menghasilkan satu notifikasi.
3. **Anti duplikat pendaftaran.** `UNIQUE (user_id, ukm_id)` pada
   `pendaftaran`; daftar ulang memakai baris yang sama dan menyimpan
   keputusan lama pada `riwayat_status`.
4. **`next_retry_at` bertipe `DATETIME`.** Nilai dead-letter `9999-12-31`
   berada di luar rentang `TIMESTAMP` (maks 2038-01-19) sehingga kolom
   ini sengaja tidak memakai TIMESTAMP.
5. **Idempotensi.** `01-seed.sql`, `02-seed-lengkap.sql`, dan
   `03-migrasi.sql` aman dijalankan berulang kali.

---

## 6. Menjalankan verifikasi

```bash
python sql/verifikasi_sql.py
```

Skrip membuat basis data uji `tel_link_uji` (basis data `tel_link`
tidak disentuh), lalu menguji: impor skema, seed, trigger, procedure,
constraint, serta idempotensi migrasi & seed. Hasil tersimpan di
`VERIFIKASI-SQL.txt`.
