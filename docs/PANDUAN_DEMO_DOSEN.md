# Panduan Demo Dosen — Tel-Link (UI V2)

## Persiapan

1. Nyalakan XAMPP (MySQL), impor `sql/00-schema.sql` + `sql/01-seed.sql`
   (+ opsional `sql/02-seed-lengkap.sql`).
2. `build.bat` lalu `run.bat`.
3. Akun demo: lihat tabel di `README.md` (sandi `rahasia_<nama-depan>`).

## Skenario demo ±10 menit

(a) Mahasiswa: login (budi) → cari/filter UKM (P002) → detail (P003) →
    daftar 3 langkah (P004) → status P005.
(b) Pengurus: login (dewi) → P016 terima/tolak beralasan → notifikasi mahasiswa.
(c) Ketua: login (andi) → P011 edit profil + P017 event → konfirmasi kehadiran
    → badge di P009.
(d) Survey P012–P014 dengan alasan rekomendasi → Lihat Detail ke P003.
(e) P015 statistik.
(f) Admin P018 outbox.

## Lembar Tanya-Jawab Dosen

- **Mengapa Swing bukan web?** Implementasi desktop Java SE + Swing + JDBC
  sesuai DPPL Bab 3 (boundary = kelas `Halaman*`); tidak perlu server/browser.
  Lihat `README.md` pemetaan arsitektur.
- **Bagaimana MVC dipetakan ke kode?** `tellink.boundary` (18 layar),
  `tellink.control` (use case), `tellink.entity` (akses DB, 10 kueri DPPL).
- **Mengapa verifikasi memakai satu transaksi + dedupe notifikasi?**
  `VerifikasiController` + outbox `ON DUPLICATE KEY UPDATE`, retry dengan
  `SELECT ... FOR UPDATE`, dead-letter memakai `9999-12-31`.
- **Bagaimana trigger membuat notifikasi pendaftaran?** Trigger di
  `sql/00-schema.sql` pada tabel `pendaftaran`.
- **Mengapa TOTP?** Login dua tahap; kode dari authenticator, tidak ditampilkan
  di layar; enrolmen memakai QR (zxing).
- **Pengakuan jujur keterbatasan:** sandi plaintext, brute-force tanpa batas,
  notifikasi di luar transaksi, deteksi duplikat via error code, satu koneksi
  DB, SSO/email/PDF belum ada (lihat `CODE_REVIEW.md` dan README).
## Catatan V3 (rollout)
Sidebar gelap, toolbar P002, dua kolom P003, form P011 rata. Screenshot: screenshots-v3-sesudah/.
