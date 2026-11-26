# Code Review — Tel-Link App Java

**Tanggal:** 26 November 2026
**Ruang lingkup:** 3 kelas paling menarik untuk dibahas —
`tellink.control.AuthController`, `tellink.control.PendaftaranController`
+ `tellink.control.VerifikasiController`, dan `tellink.util.Database`
(pendonong seluruh lapisan entity).

**Aspek yang dinilai:** fungsionalitas, logika bisnis, keterbacaan &
pemeliharaan, keamanan, performa & efisiensi, dan pengujian.

**Ringkasan penilaian:**

| Kelas | Fungsi | Logika Bisnis | Keterbacaan | Keamanan | Performa | Pengujian |
|---|---|---|---|---|---|---|
| `AuthController` | ★★★★★ | ★★★★★ | ★★★★☆ | ★★★☆☆ | ★★★★☆ | ★★★★☆ |
| `PendaftaranController` | ★★★★★ | ★★★★☆ | ★★★★★ | ★★★★☆ | ★★★☆☆ | ★★★★☆ |
| `VerifikasiController` | ★★★★★ | ★★★★★ | ★★★★☆ | ★★★★★ | ★★★★☆ | ★★★★★ |
| `Database` | ★★★★★ | ★★★★☆ | ★★★★★ | ★★★★☆ | ★★★★☆ | ★★★☆☆ |

---

## 1. `tellink.control.AuthController` — login dua tahap (UC #10, #12)

### 1.1 Fungsionalitas — sangat baik

- Dua tahap sesuai SRS: `tahapKredensial` (kredensial → buat OTP) lalu
  `tahapVerifikasi` (OTP → sesi login). Kode dikembalikan ke UI untuk
  ditampilkan — dokumentasi jujur menyebutnya simulasi SSO prototipe.
- Identitas fleksibel: email kampus **atau** NIM (`DataUser.loginByIdentitas`
  memakai `LEFT JOIN` sehingga pengurus tanpa baris `mahasiswa` tetap bisa
  login) — ini detail bagus yang sering terlewat.
- Pesan galat spesifik per kegagalan (kedaluwarsa, salah kode, sisa
  percobaan, akun tidak ditemukan) membuat UX jelas tanpa membocorkan
  informasi sensitif.

### 1.2 Logika bisnis — sangat baik

- Tantangan baru **menggantikan** tantangan lama saat kredensial dikirim
  ulang (baris 45) — mencegah penumpukan challenge basi.
- Tantangan baru **dibuang hanya setelah seluruh profil sesi berhasil
  dimuat** (komentar baris 111-112): bila koneksi gagal saat muat profil,
  pengguna masih bisa mengulang kode. Urutan ini benar dan jarang
  dipikirkan orang.
- Verifikasi terikat akun: `identitas` yang diketik dibandingkan dengan
  `t.identitas`/`t.email` challenge, jadi OTP akun A tidak bisa dipakai
  untuk masuk ke akun B (baris 90-93).
- Batas 5 percobaan men-trigger pencabutan challenge; sisa percobaan
  dilaporkan ke pengguna — sesuai hasil audit P1.

### 1.3 Keterbacaan & pemeliharaan — baik

- Konstanta bernama (`TTL_OTP_MILLIS`, `MAKS_PERCOBAAN_OTP`), javadoc
  tiap metode, kelas `final` + konstruktor privat (utility class benar).
- Dua overload `tahapVerifikasi` (dengan/tanpa identitas) dipertahankan
  untuk kompatibilitas — dikomentari, tapi **overload yang menerima
  `email` kini sebagian besar dipakai tes**; pertimbangkan menandai yang
  lama `@Deprecated` agar generasi berikutnya tahu arah tujuannya.
- `Sesi.Tantangan` sebagai nested class immutable (`final` fields) —
  pola value object yang tepat.

### 1.4 Keamanan — poin terlemah di kelas ini

1. **Sandi disimpan plaintext di tabel `users`** (terlihat dari seed
   `rahasia_budi` dan `DataUser` yang membawa kolom `password` apa adanya).
   `samaSecret` memakai `MessageDigest.isEqual` (perbandingan waktu-tetap —
   praktik benar), tetapi ini hanya melindungi *pembandingan*, bukan
   *kerahasiaan*: satu dump DB = seluruh sandi terbuka. **Rekomendasi:
   hash bcrypt/scrypt saat pendaftaran, bandingkan hash.** Ini satu-satunya
   temuan severity tinggi di seluruh review.
2. **Percobaan kredensial tidak dibatasi** — OTP dibatasi 5 percobaan,
   tetapi tahap 1 bisa dibrute-force tanpa jeda (apalagi pesan error yang
   sama untuk "user tidak ada" dan "sandi salah" sudah benar — jangan
   ubah itu).
3. Kode OTP ditampilkan di layar — bisa diterima untuk mode demo
   (sudah dideklarasikan di javadoc), tetapi jangan pernah dipindah ke
   produksi tanpa menghapus ini.
4. `SecureRandom` untuk OTP — benar (bukan `Random`).

### 1.5 Performa & efisiensi — baik

- Satu query kredensial + satu query profil per login — minimal.
- `samaSecret` menyalin string ke `byte[]` — murah untuk rahasia pendek.
- Catatan kecil: `loginByIdentitas` memakai `LOWER(u.email) = :email`,
  yang membuat index pada `email` tidak terpakai (fungsi di sisi kolom).
  Untuk skala puluhan baris tak terasa; bila tumbuh, normalisasi email
  saat tulis (sudah lowercase di seed) lalu pakai `u.email = :email`.

### 1.6 Pengujian — baik, dengan celah

- `TesPerbaikan` menutup alur penting: login NIM + OTP, OTP kedaluwarsa
  ditolak, 5 percobaan salah mencabut challenge, dsb. (20/20 lulus).
- **Celah:** tidak ada kasus "sandi salah pada tahap 1" yang memastikan
  pesan galat identik dengan "akun tidak ada" (anti user-enumeration
  belum terkunci oleh tes — kalau ada yang mengubah pesan jadi spesifik,
  tes tetap hijau).

---

## 2. `PendaftaranController` & `VerifikasiController` — alur bisnis inti

### 2.1 Fungsionalitas — sangat baik

- `PendaftaranController.bukaFormulir` mereproduksi alur alternatif UC #2
  dengan tepur: sudah terdaftar → galat berstatus; rekrutmen tutup → galat
  berstatus; UKM hilang → galat.
- Validasi `kontak`/`motivasi` (wajib, batas 100/2000 karakter) di
  **controller**, bukan di boundary — komentar "boundary hanya
  memfasilitasi" menunjukkan pemisahan tanggung jawab yang disengaja dan
  konsisten dengan arsitektur MVC.
- `VerifikasiController.daftarPendaftar` menggabungkan filter status +
  pencarian nama/NIM + jabatan pemohon dalam satu objek hasil
  (`HasilPendaftar`) — boundary menerima satu payload, bukan tiga parameter
  lepas.

### 2.2 Logika bisnis — sangat baik (catatan satu temuan)

**`VerifikasiController.verifikasi` adalah bagian terbaik di proyek ini:**

- Transaksi tunggal berisi: baca baris (ter-scope UKM) → cek status
  `Menunggu Verifikasi` → update dengan **predicate status pada WHERE**
  → cek `berubah != 1` → enqueue notifikasi. Verifikasi ganda ditolak
  oleh **dua** lapis (predicate + jumlah baris) — idempoten dan aman dari
  race antar-jendela.
- Enqueue notifikasi memakai `dedupe_key`
  `pendaftaran:<id>:<keputusan>:mahasiswa:<userId>` di dalam transaksi
  yang sama — notifikasi tidak pernah hilang ataupun ganda walau crash
  di tengah.
- Delivery outbox dipanggil **setelah commit** dan bersifat best-effort
  (`prosesRetry(5)`) — kegagalan kirim tidak membatalkan keputusan
  verifikasi. Komentarnya menjelaskan *mengapa*, bukan hanya *apa*.

**`PendaftaranController.simpanPendaftaran` — satu temuan:**

- Cek duplikat ganda: pre-check `punyaPendaftaran` di `bukaFormulir`,
  lalu **fallback race-safe** via kode unik 1062 (baris 74-77). Ini pola
  check-then-act yang benar: pre-check untuk pesan ramah, constraint
  DB untuk kebenaran.
- **Temuan:** INSERT pendaftaran ter-commit (auto-commit), lalu loop
  notifikasi ke pengurus dijalankan **di luar transaksi**. Bila notifikasi
  gagal di tengah loop, `SQLException` terlempar ke UI *setelah* data
  pendaftaran tersimpan — pengguna melihat "gagal" padahal pendaftaran
  berhasil. **Rekomendasi:** bungkus `simpan` + loop notifikasi dalam
  `Database.transaksi`, atau tangkap galat notifikasi dan lanjut (pola
  best-effort seperti `VerifikasiController`).
- Deteksi duplikat memakai `e.getErrorCode() == 1062` — benar untuk
  MySQL/MariaDB, tetapi `getErrorCode()` bersifat vendor-specific dan
  usang; `e.getSQLState().startsWith("23")` lebih portabel.

### 2.3 Keterbacaan & pemeliharaan — sangat baik

- Setiap metode punya javadoc yang memetakan ke use case/FR/layar
  (`UC #2`, `FR-03`, `P004/P005`) — reviewer bisa menelusuri kode ↔
  SRS tanpa peta terpisah. Ini kualitas dokumentasi di atas rata-rata
  tugas mahasiswa.
- Pesan galat dalam bahasa Indonesia konsisten dan dapat ditindak
  pengguna ("Lihat Status Pendaftaran.").
- Gaya penulisan seragam (`static final`, konstruktor privat, helper
  `p(...)`).

### 2.4 Keamanan — sangat baik

- **Otorisasi di dua lapis:** `DashboardController.ukmAktif(sesi)`
  memastikan pemohon adalah pengurus UKM aktif, lalu
  `detailVerifikasi(c, pendaftaranId, aktif.ukmId)` men-scope kueri
  dengan `ukm_id` — pengurus UKM A tidak bisa memanipulasi pendaftaran
  UKM B walau menebak `pendaftaran_id` (IDOR tertutup).
- Semua kueri lewat `PreparedStatement` bertyped — tidak ada celah SQL
  injection di lapisan ini.
- Input pendaftaran divalidasi panjang + di-trim sebelum disimpan.

### 2.5 Performa & efisiensi — baik, dua catatan

1. **N+1 notifikasi:** loop `pengurusByUKM` → satu INSERT per pengurus.
   Untuk UKM dengan 5-10 pengurus masih wajar; bila ingin lebih baik,
   kumpulkan dulu jadi satu batch `INSERT ... VALUES (...), (...)`
   dalam transaksi yang sama (sekaligus memperbaiki temuan 2.2).
2. `VerifikasiController.verifikasi` memanggil `prosesRetry(5)` yang
   berjalan sinkron di thread pemanggil — bila dipanggil dari EDT,
   latensi retry bisa membekukan UI sejenak. Untuk skala demo tidak
   terasa; untuk produksi, jalankan di background thread.

### 2.6 Pengujian — sangat baik

- `TesPendaftaran` (13/13) menguji end-to-end: daftar → status Menunggu
  → verifikasi → Diterima + tercatat verifikator, dan membersihkan data
  tesnya ("basis data kembali seperti semula") — tes bisa diulang.
- `TesPerbaikan` (20/20) menutup verifikasi ganda ("verifikasi kedua
  ditolak"), kontak/motivasi tersimpan, dan notifikasi FR-03/FR-13.
- **Celah:** kasus "verifikasi lintas UKM ditolak" (pengurus UKM A
  mengirim `pendaftaran_id` milik UKM B) belum ada sebagai assertion —
  keamanan IDOR di 2.4 terbukti dari kode, tetapi belum dikunci tes.

---

## 3. `tellink.util.Database` — lapisan JDBC dengan placeholder bernama

### 3.1 Fungsionalitas — sangat baik

- Placeholder `:nama` ala DPPL diubah menjadi `?` + binding berurutan
  (`gantiPlaceholder` + `urutanPlaceholder` memakai regex yang sama —
  urutan dijamin konsisten). Kueri DPPL tetap bisa dikutip verbatim di
  entity, sesuai kebutuhan tugas.
- API ringkas dan lengkap: `daftar`/`satu`/`angka`/`eksekusi`/
  `eksekusiKunci`/`transaksi` + interface `Pemeta<T>` untuk pemetaan
  baris → model. Seluruh resource memakai try-with-resources.
- `transaksi` menyimpan dan memulihkan `autoCommit` asli, rollback pada
  `SQLException` **dan** `RuntimeException` — cakupan penanganan galatnya
  benar (banyak implementasi lupa `RuntimeException`).

### 3.2 Logika bisnis — baik, satu jebakan desain

- **Placeholder yang tidak ada di `params` dibiarkan apa adanya**
  (dikomentari: "perilaku sama dengan versi Node.js"). Jebakannya:
  typo nama parameter (mis. `:ukm_id` vs `:ukmid`) tidak error saat
  binding — SQL jadi `WHERE ukm_id = :ukm_id` literal dan baru gagal
  (atau lebih buruk: mengembalikan baris kosong) di runtime. Untuk
  aplikasi dengan 10 kueri terkurasi ini dapat diterima, tetapi
  pertimbangkan mode ketat (throw saat param tak dikenal) untuk kode baru.
- Koneksi "self-healing": `isValid(2)` lalu buat ulang — logika reconnect
  benar dan menangani putusnya MySQL `wait_timeout`.

### 3.3 Keterbacaan & pemeliharaan — sangat baik

- Javadoc kelas menjelaskan arsitektur (lapisan entity, sintaks DPPL,
  lokasi `db.properties`) — pembaca baru paham konteks tanpa membuka
  file lain.
- Helper `p("kolom", nilai, ...)` membuat pemanggilan entity padat dan
  terbaca; `LinkedHashMap` menjaga urutan binding.
- Konstanta default XAMPP terpusat di atas kelas.

### 3.4 Keamanan — baik, dua catatan

1. **`PreparedStatement` untuk semua kueri** — arsitektur anti SQL
   injection yang konsisten (placeholder tidak pernah diganti string
   user).
2. Default `root` tanpa sandi + `useSSL=false` — dapat diterima untuk
   XAMPP lokal, dan `db.properties` memang tidak berisi rahasia. Untuk
   publikasi GitHub, pastikan `db.properties` tetap hanya berisi default
   (saat ini sudah benar).
3. Koneksi tunggal `static` + `synchronized` pada `koneksi()` saja —
   **`transaksi` memodifikasi `autoCommit` pada koneksi yang sama tanpa
   lock**; dua thread yang bertransaksi bersamaan bisa saling mengganggu.
   Aman selama semua akses dari EDT (yang benar di aplikasi ini), tetapi
   ini asumsi implicit yang layak dikomentari di kelas.

### 3.5 Performa & efisiensi — baik

- Satu koneksi di-reuse, tidak ada pembukaan per kueri — tepat untuk
  desktop.
- `isValid(2)` dipanggil di **setiap** akses `koneksi()` — 1 round-trip
  tambahan per kueri. Dampaknya kecil (localhost), tetapi bisa ditekan
  dengan mis. pengecekan tiap N detik.
- `teksOpsional` memindai `ResultSetMetaData` tiap pemanggilan — O(kolom)
  per baris; tidak masalah untuk SELECT berkolom belasan.

### 3.6 Pengujian — paling lemah dari ketiganya

- `TesKoneksi` menguji koneksi + kueri baca dan `TesPendaftaran`
  menguji tulis — cukup sebagai smoke test.
- **Celah:** `transaksi()` (rollback saat galat, pemulihan autoCommit)
  tidak diuji langsung; padahal `VerifikasiController` bergantung
  penuh padanya. Satu tes yang memaksa `GalatBisnis` di tengah
  `Database.transaksi` lalu memastikan baris tidak berubah akan
  mengunci jaminan terpenting lapisan ini.

---

## 4. Rekomendasi prioritas

| # | Prioritas | Temuan | Kelas | Usulan perbaikan |
|---|---|---|---|---|
| 1 | **Tinggi** | Sandi plaintext di `users` | `AuthController`, `DataUser` | Hash bcrypt saat simpan sandi, bandingkan hash saat login (seed disesuaikan) |
| 2 | **Sedang** | Notifikasi pengurus di luar transaksi → pesan "gagal" padahal pendaftaran tersimpan | `PendaftaranController` | Bungkus INSERT + loop notifikasi dalam `Database.transaksi`, atau best-effort ala `VerifikasiController` |
| 3 | **Sedang** | Brute-force tahap 1 tanpa batas | `AuthController` | Tambah hitung gagal + jeda/lockout sederhana (setara OTP 5 percobaan) |
| 4 | **Rendah** | `e.getErrorCode() == 1062` vendor-specific | `PendaftaranController` | Gunakan `getSQLState()` (`23xxx`) |
| 5 | **Rendah** | N+1 notifikasi pengurus | `PendaftaranController` | Batch INSERT dalam satu transaksi |
| 6 | **Rendah** | Asumsi akses satu thread tidak dikomentari | `Database` | Dokumentasikan asumsi EDT, atau kunci `transaksi` |
| 7 | **Rendah** | Celah tes: pesan login identik, verifikasi lintas UKM, rollback transaksi | `TesPerbaikan`, `TesPendaftaran` | Tambah 3 assertion tersebut |

## 5. Penutup

Ketiga kelas menunjukkan kualitas di atas rata-rata: pemisahan
boundary/control/entity dijalankan konsisten, aturan bisnis dipetakan
eksplisit ke SRS/DPPL, galat bisnis (`GalatBisnis`) terpisah dari
`SQLException`, dan lapisan data seluruhnya bertyped. Kekuatan terbesar
ada pada `VerifikasiController` (transaksi idempoten + outbox dedupe);
kelemahan terbesar adalah penyimpanan sandi plaintext pada
`AuthController` — satu-satunya temuan yang wajib diperbaiki sebelum
aplikasi dipakai di luar lingkungan demo.

**Berkas terkait:** hasil regresi terakhir `17/17 + 13/13 + 20/20 +
39/39 lulus` (`README.md` bagian *Riwayat perbaikan*).
