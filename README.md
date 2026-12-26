# Tel-Link — Aplikasi Java Sistem Informasi UKM

Prototipe desktop **Java SE + Swing + JDBC + MariaDB/MySQL (XAMPP)** untuk
sistem informasi UKM: 15 use case, 18 layar (P001–P018), arsitektur MVC
(Boundary / Controller / Entity), login dua tahap dengan TOTP authenticator,
dan basis data `tel_link`. Entry point: `tellink.TelLinkApp`.
Tanpa Maven/Gradle; pustaka hanya `lib/mysql-connector-j-8.0.33.jar` dan
`lib/zxing-core.jar`.

## Struktur repo

| Berkas/folder | Isi | Status git |
|---|---|---|
| `src/`, `src_capture/`, `sql/`, `lib/`, `nbproject/`, skrip `build`/`run`/`tes`, `db.properties`, `manifest.mf`, `build.xml`, `README.md` | Kode program Java, skema basis data, pustaka, skrip build/run/tes | Dilacak git |
| `dokumen/` | Dokumentasi kerja lokal: `README.md` lama, `docs/`, `screenshots-*`, `bukti/`, `skrip/` | Lokal, non-git |
| `dokumen resmi/` | Dokumen resmi: 5 `.docx` (Panduan, DUPL, UAT, SRS, DPPL) + 1 `.pptx` presentasi | Lokal, non-git |

## Status final (26 Desember 2026)

- **Build:** `build.bat` → `Kompilasi selesai: 96 berkas.` (EXIT=0).
- **Tes:** `tes.bat` → **208/208** pemeriksaan lulus, EXIT=0, selesai sendiri
  dalam ±30 detik. Tujuh suite: TesKoneksi 17/17, TesPendaftaran 31/31,
  TesPerbaikan 20/20, TesLayar 41/41, TesVisualLayout 35/35, TesNotifikasi
  22/22, TesOtorisasi 42/42.
- **UI V3 + grafik:** sidebar gelap `#1D1114→#2E171C` dengan pil aktif merah,
  header tipis, konten netral `#F4F5F7`; P002 toolbar kartu dengan pil
  kategori yang berfungsi; P003 dua kolom; P011 form satu kolom; P015
  menampilkan KPI, donut Status Pendaftaran, bar Aktivitas UKM, dan gauge
  engagement 270°; dialog bertema; fetch/render split lewat `TugasLatar`.
- **Batasan jujur:** sandi seed demo masih plaintext, JDBC lokal tanpa TLS
  produksi, belum ada SSO kampus/FCM/email/object storage/PDF, notifikasi
  berupa inbox + transactional outbox lokal. Ini prototipe akademik.

## Cara menjalankan (XAMPP)

1. Nyalakan XAMPP (MySQL), siapkan basis data `tel_link` dari folder `sql/`
   (rincian di [`sql/README.md`](sql/README.md)).
2. Pasang JDK 8+ (`javac` ada di PATH).
3. Jalankan dari root repo:

   ```bat
   build.bat
   run.bat
   ```

   Di macOS/Linux: `./build.sh` dan `./run.sh`.
   Semua skrip memakai `%~dp0` / `dirname "$0"`, jadi aman dipanggil dari
   mana pun.
4. Bila MySQL memakai sandi, edit `db.properties` (`db.password`).
5. Impor SQL dari root repo:
   `mysql -u root < sql/00-schema.sql` lalu `sql/01-seed.sql` (opsional
   `sql/02-seed-lengkap.sql`), atau lewat `python sql/impor_sql.py --reset`.

Akun demo: lihat [`sql/README.md`](sql/README.md) (contoh `budi` /
`rahasia_budi`, `yoga` / `rahasia_yoga`, `admin@telkom.ac.id` /
`rahasia_admin`). Login meminta kode 6 digit dari authenticator (TOTP).

## Tes

Dari root repo:

```bat
tes.bat
```

Peringatan: `tes.bat` menjalankan migrasi dan menulis data uji ke basis data
`tel_link`, lalu membersihkannya. **Jangan jalankan pada basis data berisi
data nyata.** Di macOS/Linux gunakan `./tes.sh`.

## Tautan lokal (non-git)

- [Dokumentasi kerja (`dokumen/README.md`)](dokumen/README.md) — lokal, non-git
- [Panduan demo dosen](dokumen/docs/PANDUAN_DEMO_DOSEN.md) — lokal, non-git
- [Laporan rollout V3](dokumen/docs/LAPORAN_ROLLOUT_V3.md) — lokal, non-git
- [Catatan UI V2](dokumen/docs/UI_V2.md) — lokal, non-git
- [Dokumen resmi (`dokumen resmi/`)](dokumen%20resmi/) — lokal, non-git
- [Bukti run build dan tes 26 Desember 2026](dokumen/bukti/) — lokal, non-git

Catatan: folder `dokumen/` dan `dokumen resmi/` disimpan lokal di luar git dan tidak ikut ter-push.
