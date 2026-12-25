# Panduan Demo Dosen — Tel-Link (UI V3)

## Persiapan

1. Nyalakan XAMPP (MySQL), impor `sql/00-schema.sql` + `sql/01-seed.sql`
   (+ opsional `sql/02-seed-lengkap.sql`).
2. `build.bat` lalu `run.bat`.
3. Akun demo: lihat tabel di `README.md` (sandi `rahasia_<nama-depan>`).

## Tampilan final yang akan terlihat

- Shell memakai **sidebar gelap** (gradien `#1D1114 → #2E171C`) dengan pil menu
  aktif merah dan header tipis putih; konten netral terang dengan merah sebagai
  aksen.
- **P002** memakai **toolbar pencarian/filter** di atas grid kartu UKM adaptif
  (3 kolom pada lebar, 2 kolom pada 1024), tanpa hero gradasi.
- **P003** dua kolom: identitas dan media sosial di kiri, aksi di kanan;
  handle/URL media sosial tersusun vertikal dan terbungkus penuh.
- **P011** memakai **form rata** satu kolom label-di-atas (maks 720px), Kontak
  dan Status rekrutmen sejajar dua kolom, tombol **Simpan Perubahan** utuh di
  bawah form pada 1240×780 dan dapat dicapai dengan gulir pada 1024×640.
- **P016** memakai toolbar filter rapi dan **detail pendaftar pertama otomatis
  terpilih** (prioritas status "Menunggu Verifikasi"); panel kanan langsung
  terisi tanpa klik kartu.
- **P017** memakai tanggal tampilan `dd/MM/yyyy` dengan konversi ke
  `yyyy-MM-dd` dan galat inline; **P015** menempelkan catatan snapshot di kartu
  engagement.
- Dialog konfirmasi/input memakai `DialogBertema` (bukan JOptionPane), dengan
  fokus aman pada tombol Batal untuk aksi bahaya.

## Skenario demo ±10 menit

(a) **Mahasiswa (budi)** — login P001 tahap 1 (kredensial) lalu tahap 2 (kode
    authenticator) → P002 cari/filter UKM lewat toolbar → P003 detail UKM
    (dua kolom, media sosial terbaca) → P004 daftar 3 langkah (stepper sejajar,
    bar aksi menempel) → P005 status pendaftaran.
(b) **Pengurus (rizky/dewi)** — login → P016 terima/tolak beralasan (detail
    pendaftar pertama otomatis, dialog alasan penolakan bertema) → notifikasi
    mahasiswa di P008 (kelompok bahaya terpisah di kanan toolbar).
(c) **Ketua (andi)** — login → P011 dashboard pengurus (form rata, Simpan
    Perubahan) → P017 kelola event (tanggal dd/MM/yyyy, konfirmasi kehadiran,
    hapus event) → badge di P009.
(d) **Survey P012–P014** — pilih minat, jawab pertanyaan (opsi baris penuh
    ≥36px), lihat alasan rekomendasi lalu Lihat Detail ke P003.
(e) **P015 statistik** — combo UKM rapat ke grid (≤16px), catatan snapshot di
    kartu engagement.
(f) **Admin (admin)** — P018 panel admin: migrasi skema dan reset data demo
    (konfirmasi dua lapis).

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
- **Bagaimana data berat dihindari di EDT?** Semua layar data memakai
  `TugasLatar` (SwingWorker): fetch di latar, render di EDT, keadaan memuat
  terpasang, dan galat lewat `DialogBertema`/toast.
- **Pengakuan jujur keterbatasan:** sandi plaintext, brute-force tanpa batas,
  notifikasi di luar transaksi, deteksi duplikat via error code, satu koneksi
  DB, SSO/email/PDF belum ada (lihat `CODE_REVIEW.md` dan README).

Bukti tampilan final: `screenshots-v3-sesudah/` (1024×640, 1240×780,
1600×900 + `dialog/`), rincian di `docs/LAPORAN_ROLLOUT_V3.md`.
