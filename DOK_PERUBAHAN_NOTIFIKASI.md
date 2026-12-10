# Dokumen Perubahan Notifikasi, Rekomendasi, dan Migrasi

**Tanggal verifikasi:** 10 Desember 2026  
**Basis data verifikasi:** MariaDB 10.4 (XAMPP), `tel_link`, `root` tanpa sandi

Dokumen ini merangkum implementasi berdasarkan Bagian 1, 2.1, dan 2.3 `SPESIFIKASI-ROMBAK.md`.

## 1. Berkas yang Diubah

| Berkas | Perubahan |
|---|---|
| `src/tellink/entity/DataNotifikasi.java` | Outbox memakai `ON DUPLICATE KEY UPDATE`; retry memakai transaksi + `SELECT ... FOR UPDATE`; dead-letter memakai `9999-12-31 23:59:59`; galat retry tidak meneruskan exception; inbox memuat `kategori`; API hapus satu/semua; helper simpan berkategori. |
| `src/tellink/model/Notifikasi.java` | Menambahkan field `public final String kategori`; constructor lama dipertahankan dan constructor baru berkategori ditambahkan. |
| `src/tellink/control/NotifikasiController.java` | Retry saat membuka P008 menjadi best-effort; ditambah controller hapus satu dan hapus semua. |
| `src/tellink/boundary/HalamanNotifikasi.java` | Chip kategori; tombol `Hapus Notifikasi` dan `Hapus Semua`; konfirmasi `JOptionPane`; flash sukses; tata letak aksi dirapikan. |
| `src/tellink/control/EventKelolaController.java` | Notifikasi event disimpan dengan kategori `Event`. Kategori outbox badge diturunkan dari awalan dedupe key `badge:` menjadi `Badge`. |
| `src/tellink/boundary/HalamanHasilRekomendasi.java` | Tombol eksplisit `Lihat Detail` per rekomendasi; navigasi P003 dengan guard `ukmId > 0`; event tombol tidak memicu klik kartu ganda. |
| `src/tellink/util/MigrasiBasisData.java` | Outbox lama dipaksa ke `next_retry_at DATETIME`; trigger pendaftaran dibuat bila belum ada; tiga view dibuat/diterapkan ulang; seluruh operasi CREATE TRIGGER/VIEW aman dan idempoten. |
| `src/tellink/TesNotifikasi.java` | Tes regresi baru tanpa GUI untuk inbox/unread, hapus milik user, dedupe, retry paralel, kategori, dan trigger pendaftaran. |
| `DOK_PERUBAHAN_NOTIFIKASI.md` | Catatan perubahan dan bukti verifikasi ini. |

Tidak ada berkas pada `sql/` atau daftar file terlarang yang diubah.

## 2. API Baru dan API yang Dipertahankan

### API hapus entity (signature persis)

```java
public static void hapus(int userId, int notifId) throws SQLException
public static void hapusSemua(int userId) throws SQLException
```

`hapus` memakai predicate `notifikasi_id` **dan** `user_id`; `hapusSemua` hanya menghapus baris milik `user_id` tersebut.

### API outbox (signature lama dipertahankan)

```java
public static void enqueue(Connection c, String dedupeKey, int userId,
                           String judul, String pesan) throws SQLException
```

Implementasi SQL outbox berubah dari `INSERT IGNORE` menjadi:

```sql
ON DUPLICATE KEY UPDATE outbox_id = outbox_id
```

Dengan demikian duplikasi `dedupe_key` tetap idempoten, tetapi galat FK/data terpotong tidak lagi disembunyikan.

### API controller hapus

```java
public static void hapusNotifikasi(Sesi sesi, int notifId) throws SQLException
public static void hapusSemuaNotifikasi(Sesi sesi) throws SQLException
```

### API simpan berkategori

```java
public static void simpan(int userId, String judul, String pesan,
                          String kategori) throws SQLException
public static void simpan(Connection c, int userId, String judul, String pesan,
                          String kategori) throws SQLException
```

### Model `Notifikasi`

```java
public final String kategori;

public Notifikasi(int notifikasiId, String judul, String pesan, String tanggal,
                   boolean dibaca) // constructor lama, default kategori Sistem

public Notifikasi(int notifikasiId, String judul, String pesan, String tanggal,
                   boolean dibaca, String kategori) // constructor baru
```

## 3. Bug yang Ditutup

1. `INSERT IGNORE` tidak lagi dipakai pada outbox; error domain lain tetap propagasi.
2. Retry memakai `SELECT ... FOR UPDATE` di dalam transaksi dan method-nya `synchronized`, sehingga pemanggil paralel tidak mengirim notifikasi yang sama dua kali.
3. Kegagalan delivery tidak lagi membuat P008 gagal; galat dicatat sebagai log ringkas.
4. Retry maksimum mengeset `delivery_status='FAILED'` dan `next_retry_at='9999-12-31 23:59:59'`.
5. Instalasi lama dengan outbox `TIMESTAMP` dimigrasikan ke `DATETIME`, sehingga batas dead-letter legal.
6. Inbox kini mengambil dan memetakan kolom `kategori`; model lama tetap kompatibel.
7. Penghapusan notifikasi dibatasi oleh pemilik (`user_id`), baik satu maupun semua.
8. P008 menampilkan klasifikasi Pendaftaran/Event/Sistem/Badge dan memiliki aksi hapus dengan konfirmasi.
9. P014 memiliki tombol `Lihat Detail`, tetap dapat diklik melalui kartu, dan tidak melakukan navigasi ganda dari tombol.
10. Migrasi trigger/view bersifat idempoten. Galat karena hak `CREATE TRIGGER`/`CREATE VIEW` dicatat tanpa menghentikan startup.
11. View `v_statistik_ukm`, `v_pendaftaran_menunggu`, dan `v_pendaftaran_antrean` dapat dipakai instalasi lama yang belum mengimpor `00-schema.sql`.

## 4. Hasil Verifikasi

| Verifikasi | Hasil |
|---|---|
| `build.bat` | **Hijau** — 71 berkas Java berhasil dikompilasi. |
| `tellink.TesKoneksi` | **17/17 lulus**. |
| `tellink.TesPendaftaran` | **31/31 lulus**. |
| `tellink.TesPerbaikan` | **19/20 lulus**; 1 kegagalan lama tidak terkait. |
| `tellink.TesLayar` | **39/39 lulus**. |
| `tellink.TesNotifikasi` | **22/22 lulus**. |
| Migrasi dijalankan dua kali berurutan | **Hijau** — kedua eksekusi selesai tanpa galat. |
| `tellink.AmbangScreenshot` | **Berhasil** — GUI dibuka dan P008/P014 dirender tanpa galat. |
| Uji dead-letter terisolasi | **Berhasil** — `status=FAILED`, `attempt=1`, `next_retry_at=9999-12-31 23:59:59`. |

### Kegagalan lama `TesPerbaikan`

Pemeriksaan yang gagal:

```text
[event belum selesai tidak dapat dikonfirmasi (tidak ada galat)]
```

Penyebabnya fixture event seed `event_id=4` (`Lomba Line Follower`) bertanggal **2026-11-28**, sedangkan tanggal DB saat verifikasi adalah **2026-12-10**. Test mengasumsikan event tersebut masih akan datang, sehingga tidak lagi menghasilkan galat `event belum selesai`. Fixture berada di `sql/01-seed.sql` dan sengaja **tidak diubah** karena berada di luar daftar berkas yang boleh disentuh.

## 5. Catatan Pekerjaan Manual

- Jika `TesPerbaikan` harus kembali 20/20 tanpa mengubah test, seed event 4 perlu dipindahkan ke tanggal masa depan secara manual atau fixture test harus memakai tanggal dinamis. Berkas `sql/01-seed.sql` tidak diubah dalam pekerjaan ini.
- Trigger `trg_pendaftaran_baru` yang sudah ada tidak didrop/recreate oleh migrasi Java; pemeriksaan `information_schema.TRIGGERS` memastikan instalasi yang sudah memilikinya tetap aman. Trigger yang dibuat oleh migrasi baru menggunakan kategori `Pendaftaran` dan memiliki fallback tanpa `kategori` bila kolom tersebut belum tersedia (error 1054).
