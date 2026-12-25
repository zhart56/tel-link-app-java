# Tel-Link - Aplikasi Java Sistem Informasi UKM

Implementasi **prototipe desktop** dari SRS & DPPL Tel-Link (Revisi H) - 15 use case, 18 layar
(P001-P018), arsitektur **MVC** (Boundary / Controller / Entity) dengan
**Java SE + Swing + JDBC**, basis data **MariaDB/MySQL** (XAMPP) `tel_link`.

> **Scope aktual:** artefak ini adalah prototipe desktop Java Swing + JDBC +
> MariaDB/MySQL. Login memakai kredensial lokal dan TOTP authenticator; kode
> tidak ditampilkan di layar. Batasan produksi seperti SSO kampus, object
> storage, FCM/email, dan PDF dicatat di audit pendamping dan tidak diklaim
> sudah tersedia.

Paket ini mempertahankan penamaan layar P001-P018 dan lifeline sequence DPPL
sebagai kelas Java - misalnya "boundary" P002 adalah
`tellink.boundary.HalamanUtamaUKM`.

## Cara menjalankan (XAMPP)

1. **Nyalakan XAMPP** (MySQL). Basis data `tel_link` dibangun dari berkas
   SQL terorganisasi di folder `sql/`:

   | Urutan | Berkas | Isi |
   |---|---|---|
   | 1 | `sql/00-schema.sql` | 16 tabel, 3 view, trigger notifikasi pendaftaran, procedure verifikasi beralasan |
   | 2 | `sql/01-seed.sql` | data awal: 6 user, 5 UKM, 4 event, 3 pendaftaran, notifikasi, sertifikat, badge, survey |
   | 3 | `sql/02-seed-lengkap.sql` | *(opsional)* data tambahan: user 7-14, UKM 6-10, event 5-11, pendaftaran 4-10 |

   ```bash
   # Windows (MySQL CLI XAMPP)
   mysql -u root < sql/00-schema.sql
   mysql -u root < sql/01-seed.sql
   mysql -u root < sql/02-seed-lengkap.sql   # opsional

   # Tanpa MySQL CLI (butuh pip install pymysql)
   python sql/impor_sql.py --reset
   python sql/impor_sql.py sql/02-seed-lengkap.sql
   ```

   Untuk **basis data lama**, jalankan `sql/03-migrasi.sql` (idempoten, aman
   dijalankan berulang kali) atau biarkan aplikasi menjalankan migrasi
   aditif otomatis saat pertama kali dibuka. Panduan lengkap, matriks
   aktor, dan daftar seluruh akun demo tersedia di `sql/README.md`.
2. **Pasang JDK 8 atau lebih baru** - cukup JDK standar (OpenJDK/Temurin/
   Oracle). Periksa dengan `javac -version` di terminal/CMD.
3. **Kompilasi**, lalu **jalankan**:

   ```bash
   # Windows
   build.bat
   run.bat

   # macOS / Linux
   ./build.sh
   ./run.sh
   ```

   Jendela **Halaman Login (P001)** akan muncul; setelah masuk, aplikasi
   membuka layar P002-P018 lewat menu sisi kiri sesuai kedudukan.

4. (Opsional) Bila MySQL Anda memakai sandi, edit `db.properties`
   bagian `db.password`. Berkas ini dibaca dari folder kerja aplikasi.

> Pustaka JDBC `lib/mysql-connector-j-8.0.33.jar` sudah disertakan
> (MySQL Connector/J, GPL-2.0 dengan FOSS Exception - boleh didistribusikan
> untuk tugas/latihan). Tidak perlu Maven/Gradle.

### Dokumentasi class diagram

Laporan evaluasi kelengkapan/kenormalan class diagram, diagram aktual, skeleton
C01-C22, dan verifikasi login tersedia di `../../01-dokumen/pendamping/docs/`:

- `../../01-dokumen/pendamping/docs/LAPORAN_EVALUASI_CLASS_DIAGRAM.pdf`
- `../../01-dokumen/pendamping/docs/LAPORAN_EVALUASI_CLASS_DIAGRAM.docx`
- `../../01-dokumen/pendamping/docs/class-diagram-actual.png`
- `../../01-dokumen/pendamping/docs/class-diagram-login.png`
- `../../01-dokumen/pendamping/docs/skeleton/SkeletonKelasTubes.java`
- `../../01-dokumen/pendamping/docs/verifikasi-login.txt`

Artefak dokumentasi (audit, panduan pengguna, bukti screenshot) berada di
`../../01-dokumen/pendamping/` di luar folder repo ini.

### Code review

`CODE_REVIEW.md` (dan versi cetaknya `CODE_REVIEW.pdf`) berisi tinjauan
kode terhadap 3 kelas paling menarik (`AuthController`,
`PendaftaranController` + `VerifikasiController`, dan `Database`) pada
enam aspek: fungsionalitas, logika bisnis, keterbacaan & pemeliharaan,
keamanan, performa & efisiensi, serta pengujian — termasuk tabel
rekomendasi berprioritas.

### Dokumentasi pengguna

Panduan penggunaan versi desktop tersedia pada berkas
`../../01-dokumen/pendamping/DOKUMEN_PANDUAN_PENGGUNA_DESKTOP.md` (juga tersedia versi `.html`, `.docx`,
dan `.pdf`). Panduan memuat alur login, penjelasan setiap layar P001-P018,
panduan mahasiswa dan pengurus, status/aturan, serta pemecahan masalah.

### Menjalankan lewat IDE (NetBeans / IntelliJ / Eclipse)

- **NetBeans**: File - New Project - *Java Project with Existing Sources* -
  pilih folder ini - tambah `lib/mysql-connector-j-8.0.33.jar` ke
  *Libraries* - set *Main Class* `tellink.TelLinkApp`.
- **IntelliJ IDEA**: open folder ini, tandai `src` sebagai *Sources Root*,
  `lib/*.jar` sebagai *Library*, lalu jalankan `tellink.TelLinkApp`.
- **Eclipse**: import *Existing Projects*, atau buat project Java, copy
  folder `src/tellink`, tambah jar konektor ke *Build Path*.

## Akun demo (data contoh `sql/01-seed.sql` + `sql/02-seed-lengkap.sql`)

Seluruh akun demo memakai pola sandi `rahasia_<nama-depan>` (plaintext,
hanya untuk prototipe). Login menerima **email maupun NIM**.

### Mahasiswa

| user_id | Email | NIM | Sandi | Nama | Catatan |
|---|---|---|---|---|---|
| 1 | `budi@student.ac.id` | 2310512001 | `rahasia_budi` | Budi Santoso | Mahasiswa, sekaligus Pengurus UKM Robotik (Pengurus) |
| 2 | `siti@student.ac.id` | 2410512002 | `rahasia_siti` | Siti Rahma | Mahasiswa, sekaligus Pengurus UKM Tari Saman (Pengurus) |
| 3 | `andi@student.ac.id` | 2310512003 | `rahasia_andi` | Andi Wijaya | Mahasiswa + Ketua UKM Basket, Pengurus UKM Paduan Suara |
| 7 | `nina@student.ac.id` | 2410512004 | `rahasia_nina` | Nina Kurnia | Mahasiswa |
| 8 | `doni@student.ac.id` | 2410512005 | `rahasia_doni` | Doni Saputra | Mahasiswa |
| 9 | `maya@student.ac.id` | 2310512006 | `rahasia_maya` | Maya Anggraini | Mahasiswa |
| 10 | `rudi@student.ac.id` | 2510512007 | `rahasia_rudi` | Rudi Hartono | Mahasiswa |
| 11 | `lisa@student.ac.id` | 2510512008 | `rahasia_lisa` | Lisa Puspita | Mahasiswa |

### Pengurus UKM dan Ketua UKM

| user_id | Email | Sandi | Nama | UKM yang dikelola | admin_level |
|---|---|---|---|---|---|
| 3 | `andi@student.ac.id` | `rahasia_andi` | Andi Wijaya | UKM Basket | **Ketua** |
| 3 | `andi@student.ac.id` | `rahasia_andi` | Andi Wijaya | UKM Paduan Suara | Pengurus |
| 4 | `dewi@student.ac.id` | `rahasia_dewi` | Dewi Lestari | UKM Fotografi | **Ketua** |
| 5 | `rizky@student.ac.id` | `rahasia_rizky` | Rizky Pratama | UKM Basket | Pengurus |
| 6 | `farah@student.ac.id` | `rahasia_farah` | Farah Amalia | UKM Paduan Suara | **Ketua** |
| 1 | `budi@student.ac.id` | `rahasia_budi` | Budi Santoso | UKM Robotik | Pengurus |
| 2 | `siti@student.ac.id` | `rahasia_siti` | Siti Rahma | UKM Tari Saman | Pengurus |
| 12 | `yoga@student.ac.id` | `rahasia_yoga` | Yoga Pratama | UKM Futsal / Pencinta Alam | Ketua / Pengurus |
| 13 | `tari@student.ac.id` | `rahasia_tari` | Tari Wulandari | UKM Teater / Musik Jazz | Ketua / **Anggota** |
| 14 | `hendra@student.ac.id` | `rahasia_hendra` | Hendra Gunawan | UKM Debat Bahasa | **Ketua** |

### Matriks hak akses

| Aktor | Role DB | Layar | Hak |
|---|---|---|---|
| **Mahasiswa** | `users.role='mahasiswa'` + baris `mahasiswa`; anggota UKM = mahasiswa yang tergabung | P002-P010, P012-P014 (+P015/P017 sebagai anggota) | Katalog & detail UKM, daftar UKM, pantau status pendaftaran (termasuk alasan penolakan & daftar ulang), daftar event, survey minat, notifikasi, sertifikat & badge, rekomendasi; sebagai anggota: statistik & konfirmasi kehadiran |
| **Pengurus UKM** | baris `pengurus_ukm` dengan `admin_level='Pengurus'` | P011, P015-P017 (+P002-P010) | Kelola UKM yang diampu: verifikasi pendaftaran, kelola event, konfirmasi kehadiran, terbitkan badge, statistik (tanpa edit profil) |
| **Ketua UKM** | baris `pengurus_ukm` dengan `admin_level='Ketua'` (admin utama) | P011, P015-P017 (+P002-P010) | Seluruh hak pengurus + edit profil UKM & media sosial |

Tingkat kewenangan pengurus ditentukan `pengurus_ukm.admin_level`:
`Ketua` (edit profil UKM + verifikasi + event + kehadiran + badge),
`Pengurus` (kecuali edit profil UKM), `Anggota` (mahasiswa anggota
UKM: konfirmasi kehadiran dan lihat area pengurus). Pengguna yang
belum login hanya membuka P001 dan tidak digambarkan sebagai aktor.
Admin Aplikasi adalah satu akun pemeliharaan P018, bukan aktor bisnis;
aktor bisnis tetap Mahasiswa, Pengurus UKM, dan Ketua UKM.

Login dua tahap (P001): NIM/email + kata sandi diverifikasi terhadap basis data,
lalu pengguna memasukkan kode TOTP dari authenticator; kode tidak ditampilkan.

## Pemetaan arsitektur (pertanyaan tugas: MVC)

| Lapisan UML (DPPL) | Kode Java | Isi |
|---|---|---|
| **"boundary"** | `src/tellink/boundary/` | 18 layar P001-P018, **satu kelas per layar**: `HalamanLogin` (P001), `HalamanUtamaUKM` (P002), `HalamanDetailUKM` (P003), `FormulirPendaftaran` (P004), …, `HalamanKelolaEvent` (P017), `HalamanAdmin` (P018). Nama kelas mengikuti *tabel object perancangan* DPPL Bab 3. |
| **"controller"** | `src/tellink/control/` | `AuthController`, `UKMController`, `PendaftaranController`, `EventController`, `SurveyController`, `NotifikasiController`, `SertifikatController`, `DashboardController`, `VerifikasiController`, `EventKelolaController` - metode mengikuti pesan sequence diagram (`requestDaftarUKM()`, `getDetailUKM(ukm_id)`). |
| **"entity"** | `src/tellink/entity/` | `DataUKM`, `DataUser`, `DataPendaftaran`, `DataEvent`, `DataNotifikasi`, `DataSertifikat`, `DataStatistik`, `DataMinat` - memuat **10 kueri DPPL Bab 3** apa adanya (placeholder `:param` diterjemahkan `Database.siapkan()` menjadi `PreparedStatement`). |
| (penunjang) | `src/tellink/{model,sesi,util,bingkai}` | Kelas data (POJO), sesi login (pengganti `express-session`), utilitas koneksi/format, dan jendela utama + navigasi. |

### Design system (lapisan "boundary")

`boundary/Ui.java` adalah pusat gaya tampilan agar konsisten di 18 layar.
Seluruh komponen digambar sendiri sehingga hasil sama di semua OS dan
look and feel.

**Palet warna** diambil langsung dari token CSS referensi
`RuangUKM Dashboard` (`index.css`):

| Token | Nilai | Pemakaian |
|---|---|---|
| `--bg` | `#FFF5F5` | Latar aplikasi |
| `--surface` | `#FFFFFF` | Kartu |
| `--line` | `#FECACA` | Garis kartu & input |
| `--primary` | `#DC2626` | Tombol & aksen utama |
| `--primary-dark` | `#B91C1C` | Teks aksen di atas latar terang |
| `--text` | `#1F2937` | Teks utama |
| `--muted` | `#6B7280` | Teks sekunder |

Sidebar memakai gradasi `linear-gradient(180deg,#991B1B,#DC2626 55%,#F43F5E)`
dengan menu aktif berbentuk **pil putih** + titik merah. Header putih
bergaris pink `#FECACA`. Kartu radius 24px dengan bayangan merah halus
`rgba(220,38,38,.06)`.

**Shell aplikasi (P002-P018).** Bilah sisi 272px disusun rapi: logo,
kelompok menu berikon (ikon garis digambar sendiri, bukan emoji), pil
aktif putih dengan titik merah di kanan, lalu kartu profil *frosted* +
tombol **Keluar** di dasar. Header putih berisi judul ringkas layar,
tanggal berbahasa Indonesia, dan tombol lonceng dengan badge jumlah
notifikasi. Semua baris sidebar memakai lebar tetap `LEBAR_MENU` dan
`alignmentX` seragam agar tidak terpotong oleh `BoxLayout`.

**Beranda (P002).** Hero gradien membulat berisi judul, pencarian, dan
pil kategori; di bawahnya grid tiga kolom kartu UKM yang seragam
(header gradien + monogram, kategori, status rekrutmen, deskripsi,
kontak, lalu tombol Detail/Daftar).

| Helper | Fungsi |
|---|---|
| `Ui.tombol()` / `tombolSekunder()` / `tombolNetral()` | Tombol rounded + hover |
| `Ui.tombolNavigasi()` | Tombol menu bilah sisi (tanpa border) |
| `Ui.kartu()` | Kartu putih membulat + bayangan lembut |
| `Ui.kartuAngka()` | Kartu metrik statistik |
| `Ui.chip()` / `warnaStatus()` | Chip status berwarna |
| `Ui.kolom()` / `sandi()` / `area()` / `combo()` | Input & combo bergaya modern (tinggi input dikunci 42px) |
| `Ui.tabel()` / `gulung()` | Tabel tanpa garis kasar + scrollbar tipis |
| `Ui.pita()` / `PanelGradien` | Kepala layar bergradasi |
| `Ui.kotakIkon()` | Kotak pink + ikon merah (gaya referensi) |
| `Ui.panelHero()` | Banner hero gradien + pola titik |
| `Ui.PanelPil` (P001) | Pil tahap login dengan indikator merah |
| `Ui.ikonCentang()` / `ikonBintang()` / `ikonKilau()` / `ikonLonceng()` | Ikon gambar sendiri (tidak bergantung font) |
| `Ui.gambarIkon()` | Ikon garis 24-24 untuk menu sidebar (`rumah`, `kalender`, `clipboard`, `lonceng`, `medali`, `daftar`, `grid`, `orang`, `kelola`, `grafik`, `keluar`) |
| `Ui.panelKaca(radius)` | Panel frosted putih transparan untuk sidebar |
| `Ui.TombolModern`, `Ui.KartuPanel`, `Ui.RoundBorder`, `Ui.ScrollbarModern` | Kelas gambar kustom; `TombolModern` mendukung `setRataKiri`, `setIkon`, `setPil`, `setTitikAktif` |

**Catatan font:** referensi memakai *Plus Jakarta Sans*; font tersebut
tidak terpasang di sistem sehingga aplikasi memakai **Segoe UI** sebagai
pengganti (humanist sans yang mirip). Jika nanti font dipasang, cukup
tambahkan namanya ke `Ui.FONT_CANDIDATE`.

### Halaman login (P001)

Mengikuti pola `authScreen` pada referensi: satu kartu besar membulat
(`rounded-[1.75rem]`) berisi dua panel.

- **Panel kiri** - gradasi `160deg,#991B1B,#DC2626 52%,#F43F5E` dengan
  pola titik + cincin dekoratif: logo, judul "Satu Ruang untuk Semua UKM
  Kampusmu", tiga manfaat dengan ikon centang, tiga kartu mini UKM, dan
  figur testimoni.
- **Panel kanan** - putih: **pil tahap** (trek pink + indikator merah
  yang bergeser) "1 - Kredensial" - "2 - Verifikasi", judul, formulir,
  tombol merah, dan catatan ketentuan.

Tahap 2 meminta kode authenticator TOTP dari aplikasi Google/Microsoft Authenticator.
Kode tidak ditampilkan di layar; kotak QR hanya dipakai saat enrolmen akun baru.

> **Catatan glif Unicode:** Segoe UI tidak memiliki glyph `-` (U+2713),
> `-` (U+2605), dan `-` (U+2726) sehingga ter-render sebagai kotak
> kosong. Karena itu ikon-ikon tersebut digambar manual lewat
> `Ui.ikon*()`, bukan memakai karakter Unicode.

Kueri DPPL dipertahankan kata-per-kata di kelas entity (komentar `Query #N`);
penulisan tabel `event` memakai backtick seperti `sql/00-schema.sql`.

## Struktur

```
tel-link-app-java/
--- build.bat / build.sh        # kompilasi (javac) -> out/
--- run.bat / run.sh            # jalankan tellink.TelLinkApp
--- tes.bat / tes.sh            # TesKoneksi + TesPendaftaran (uji DB tanpa GUI)
--- db.properties               # konfigurasi koneksi (bawaan XAMPP)
--- CODE_REVIEW.md              # tinjauan kode 6 aspek (3 kelas utama)
--- CODE_REVIEW.pdf             # versi cetak CODE_REVIEW.md (monokrom)
--- lib/mysql-connector-j-8.0.33.jar
--- sql/00-schema.sql           # skema bersih (16 tabel + view + trigger + procedure)
--- sql/01-seed.sql             # data awal (6 user, 5 UKM, 4 event, 3 pendaftaran)
--- sql/02-seed-lengkap.sql     # data tambahan opsional (user 7-14, UKM 6-10, event 5-11)
--- sql/03-migrasi.sql          # migrasi idempoten untuk basis data lama
--- sql/impor_sql.py            # skrip impor (tanpa MySQL CLI)
--- sql/verifikasi_sql.py       # uji otomatis seluruh skenario SQL
--- src/tellink/
    --- TelLinkApp.java         # main
    --- TesKoneksi.java         # uji mandiri koneksi + kueri baca
    --- TesPendaftaran.java     # uji alur pendaftaran UKM end-to-end (UC #2 + FR-13)
    --- TesOtorisasi.java       # kasus UAT revisi 1.1: matriks 3 aktor + notifikasi + wizard
    --- boundary/               # "boundary" - 18 layar Swing P001-P018
    --- control/                # "control"  - logika use case
    --- entity/                 # "entity"   - akses basis data + Query #1-#10
    --- model/                  # kelas data (UKM, Event, Pendaftar, -)
    --- sesi/                   # Sesi login (user, peran, UKM aktif, flash)
    --- bingkai/                # BingkaiUtama: navigasi + area konten
    --- util/                   # Database (JDBC + :param), Format, GalatBisnis
```

## Ruang lingkup (FR-01 - FR-14) - implementasi desktop aktual

- **Mahasiswa:** login/logout (P001), katalog + pencarian UKM (P002/P003,
  FR-02/FR-11), pendaftaran 3 langkah (P004/P005, FR-03), daftar & detail
  event (P006/P007, FR-05), survey minat + rekomendasi rule-based
  (P012-P014, FR-06), notifikasi (P008, FR-09), portofolio sertifikat +
  badge keaktifan (P009/P010, FR-10).
- **Pengurus:** kelola profil & rekrutmen (P011, FR-04), media sosial
  (FR-07, validasi URL per platform), statistik (P015, FR-08, view
  `v_statistik_ukm` + `analytics`), verifikasi pendaftar (P016, FR-13),
  kelola event + konfirmasi kehadiran + terbitkan badge (P017, FR-14/FR-10).
- **Kontrol akses peran** (NFR-01): menu *Area Pengurus UKM* hanya muncul
  untuk akun yang mengurus UKM; setiap controller pengurus memvalidasi ulang.

## Keputusan implementasi (dokumentasi dosen)

1. `ukm.status` dipetakan ke **Status Rekrutmen** P011 (Aktif=Buka,
   Nonaktif=Tutup); saat Tutup, tombol Daftar tidak muncul dan controller
   menolak penyimpanan (alur alternatif UC #2).
2. Kehadiran terverifikasi (UC #14) dicatat pada tabel `sertifikat`
   ("Kehadiran Terverifikasi - <event>"); **Badge Keaktifan** (FR-10,
   min. 3 kegiatan dalam satu tahun) dihitung turunan (derived), tidak
   disimpan ganda. Constraint `UNIQUE uq_sertifikat_user_event` membuat
   pencatatan kehadiran idempoten (peserta yang sudah tercatat dilewati).
3. Kolom formulir P004 (kontak, motivasi) mengikuti mockup; yang
   dipersistenkan mengikuti skema `pendaftaran` (FR-03/Query #3).
4. Placeholder DPPL `:param` diterjemahkan kelas `Database` menjadi
   `PreparedStatement` bertanda tanya - kueri tetap tertulis gaya DPPL,
   nilai tidak pernah digabung ke string SQL (aman SQL injection).
5. Pengujian di sandbox: kompilasi bersih (Java 8 compatible), uji koneksi
   & kueri baca **17/17 lolos**, uji alur tulis lengkap **23/23 lolos**
   (profil, medsos valid/galat, pendaftaran + trigger, verifikasi +
   notifikasi, event + notifikasi, kehadiran ganda, badge, survey transaksi),
   uji pembangunan 16 layar dengan data nyata **16/16 lolos** - seluruhnya
   pada MariaDB 11.8 dengan skema identik `sql/00-schema.sql` (tervalidasi pula
   pada MariaDB 10.4.32 versi XAMPP).

## Uji mandiri tanpa GUI

Setelah `build` dan MySQL menyala:

```bash
./tes.sh     # atau tes.bat
```

Enam tes utama dijalankan berurutan oleh `tes.bat`/`tes.sh` (diawali migrasi basis data); suite tambahan dijalankan terpisah:

1. `tellink.TesKoneksi` - memeriksa koneksi, jumlah tabel, login, dan
   seluruh kueri baca lapisan entity (17 pemeriksaan).
2. `tellink.TesPendaftaran` - alur pendaftaran UKM **end-to-end** (UC #2 +
   verifikasi FR-13, 31 pemeriksaan): login mahasiswa (siti) - buka
   formulir P004 - simpan pendaftaran (Query #3, trigger notifikasi) -
   status P005 "Menunggu Verifikasi" - penolakan daftar ulang & UKM
   Nonaktif (alternative flow) - notifikasi pengurus - login pengurus
   (dewi) - verifikasi TERIMA (Query #9) - status "Diterima" - penolakan
   wajib beralasan (minimal 10 karakter) - daftar ulang memakai baris yang
   sama + `riwayat_status`. Data buatan tes **otomatis dibersihkan
   sebelum maupun sesudah** sehingga tes aman dijalankan berulang kali.
3. `tellink.TesPerbaikan` - regresi perbaikan audit DPPL/SRS (20 pemeriksaan): OTP
   kedaluwarsa/percobaan/pakai ulang, login NIM, filter event ID, edit dan
   kehadiran lintas UKM, event belum selesai, survey multi-minat, status
   rekrutmen/platform invalid, kontak+motivasi tersimpan, dan verifikasi
   ganda ditolak.
4. `tellink.TesLayar` - membangun jendela utama lalu me-render seluruh
    17 layar P002-P018 (41 pemeriksaan): memastikan tiap layar dapat
   ditampilkan tanpa galat, jumlah komponen wajar, judul & ukuran
   jendela benar, bilah sisi memuat tombol navigasi, dan simulasi klik
   10 tombol navigasi berpindah layar tanpa galat.
5. `tellink.TesNotifikasi` - notifikasi terpadu FR-09 (22 pemeriksaan):
   inbox belum dibaca, tandai terbaca, hapus satu/hapus semua, kategori
   notifikasi, anti-duplikat outbox (`ON DUPLICATE KEY UPDATE`), retry
   dengan `SELECT ... FOR UPDATE`, dead-letter tanpa galat, serta trigger
   notifikasi pendaftaran.
6. `tellink.TesOtorisasi` - kasus UAT revisi 1.1 (42 pemeriksaan): matriks
   otorisasi 3 aktor (Ketua penuh, Pengurus tanpa edit profil, Anggota
   tanpa verifikasi/kelola event), penolakan wajib beralasan, notifikasi
   diterima/ditolak, tandai terbaca + badge, wizard survey 3 bagian, dan
   rekomendasi P014 -> detail P003. Memerlukan seed lengkap
   (`sql/02-seed-lengkap.sql`).

Bila semua `[OK]`, aplikasi pasti siap dijalankan.

Hasil uji terakhir (23 Desember 2026): **17/17 + 31/31 + 20/20 + 41/41 +
22/22 + 42/42 = 173 pemeriksaan lulus** pada suite utama. Suite tambahan:
`TesKlikSertifikat` 16/16, `TesKlikNotifikasi` 12/12, `TesAdmin` 19/19,
`TesSimulasiAkun` 54/54, dan `TelLinkDuplEvidence` 14/14.
Laporan lengkap: `99-output/verifikasi-aplikasi/INTEGRASI-AKHIR.txt` dan
`sql/VERIFIKASI-SQL.txt`.

> Suite `TesPerbaikan` memakai fixture event yang tanggalnya digeser
> sementara ke masa depan saat menguji skenario "event belum selesai",
> lalu dikembalikan seperti semula.

### Tangkapan layar (untuk pemeriksaan visual)

```bash
java -cp "out;lib/mysql-connector-j-8.0.33.jar" tellink.AmbangScreenshot screenshots
java -cp "out;lib/mysql-connector-j-8.0.33.jar" tellink.AmbangLogin screenshots
```

Perintah pertama menyimpan PNG tiap layar P002-P018 untuk beberapa kedudukan
(pengurus & mahasiswa); perintah kedua menyimpan halaman login (P001).
Semua tersimpan di folder `screenshots/` (arsip bukti lama:
`../../01-dokumen/pendamping/screenshots/`). Berguna untuk menyertakan
bukti tampilan pada laporan tugas.

## Perbandingan singkat dengan versi Node.js

| Aspek | tel-link-app.zip (Node.js) | tel-link-app-java.zip (Java) |
|---|---|---|
| Framework UI | Express + EJS (web, browser) | Java Swing (desktop, jendela) |
| Boundary | Template EJS per layar | **Kelas** `Halaman*` per layar |
| Controller | Modul JS per use case | Kelas `*Controller` per use case |
| Entity | Modul `Data*.js` | Kelas `Data*` (JDBC) |
| Sesi | `express-session` (cookie) | Kelas `Sesi` (memori aplikasi) |
| Kueri DPPL | Sama (10 kueri verbatim) | Sama (10 kueri verbatim) |
| Basis data | `tel_link` di XAMPP | `tel_link` di XAMPP (berkas sama) |

## Riwayat perbaikan

- **2026-12-26 - Perbaikan label P016 (branch `ui-v2-presisi`, sebelum merge).** Label "Tanggal Daftar" pada panel detail P016 yang terpotong ("Tanggal Daft...") diperbaiki dengan memperlebar kolom label dari 78px menjadi 104px dan menyesuaikan lebar bungkus nilai panjang (230px menjadi 200px) di `HalamanDaftarPendaftar.java`. Build: 96 berkas bersih. Bukti: `screenshots-v3-sesudah/fix-p016/P016-pengurus-1240x780.png`. Docs: adendum `docs/LAPORAN_ROLLOUT_V3.md` §7, `docs/UI_V2.md` D8.

- **2026-12-26 - Grafik P015 Statistik UKM (branch `ui-v2-presisi`, sebelum merge).** P015 diubah menjadi tampilan bergrafik tanpa library chart: `PanelDonutStatus` (donut Diterima/Menunggu/Ditolak), `PanelBatangAktivitas` (bar horizontal tiga metrik terurut menurun), `PanelGaugeEngagement` (busur 270°) dengan Graphics2D dan token `GRAFIK_*` di `UiKit`; data tetap dari model `Statistik` tanpa kueri/kolom baru; dua kolom grafik sebaris ≥1240 dan bertumpuk 1024; keadaan kosong memakai `Ui.keadaanKosong`. Build: 96 berkas bersih (+3 komponen). Tes: `tes.bat` selesai sendiri 28,6 detik (EXIT=0): TesKoneksi 17/17 + TesPendaftaran 31/31 + TesPerbaikan 20/20 + TesLayar 41/41 + TesVisualLayout 35/35 + TesNotifikasi 22/22 + TesOtorisasi 42/42 = 208/208. Bukti: `screenshots-v3-sesudah/grafik-p015/`. Docs: `docs/UI_V2.md` §10.7, adendum `docs/LAPORAN_ROLLOUT_V3.md` §6.

- **2026-12-26 - Rollout V3 final (branch `ui-v2-presisi`).** Retrofit fetch/render split (TugasLatar) pada 16 layar data (P012 layar statis); keadaan kosong/memuat seragam; perbaikan D5-D11, C1-C5, R1-R6, T1-T2; F1 test berakhir eksplisit, F2 form P011 ringkas + gulir 1024, F3 celah P015 12px + penjaga loop combo, F4 ketentuan P001 dua baris utuh, F5 dialog terbuka + capture P016/P017 setelah transisi selesai, F6 docs final. Token `ABU_LEMBUT` #5B6678 dan `KUNING_TUA` #9A5B00 dinaikkan agar seluruh pasangan teks lolos AA. Matriks screenshot `screenshots-v3-sesudah/` (1024/1240/1600 + `dialog/`). Build: 93 berkas bersih. Tes: tes.bat selesai sendiri 26,9 detik (EXIT=0): TesKoneksi 17/17 + TesPendaftaran 31/31 + TesPerbaikan 20/20 + TesLayar 41/41 + TesVisualLayout 31/31 + TesNotifikasi 22/22 + TesOtorisasi 42/42 = 204/204. Docs: docs/UI_V2.md §10, docs/LAPORAN_ROLLOUT_V3.md, docs/PANDUAN_DEMO_DOSEN.md.

- **2026-12-25 - UI V2 presisi (branch `ui-v2-presisi`).** Redesign boundary tanpa mengganti mesin: token spasi/radius/tinggi input terpusat di `Ui`; dialog bertema `DialogBertema` (pengganti JOptionPane, 0 `show*` tersisa di boundary); helper tugas latar `TugasLatar` (SwingWorker); keadaan kosong/memuat seragam (`Ui.keadaanKosong`, `Ui.keadaanMemuat`); migrasi JOptionPane pada 8 layar; dokumentasi `docs/UI_V2.md` dan `docs/PANDUAN_DEMO_DOSEN.md`. Build: kompilasi bersih (82 berkas). Tes DB: dijalankan bila MySQL tersedia. Screenshot: `screenshots-v2/`. Utang §4.8 tetap ditunda.

- **2026-12-10 - Revisi G: SQL, notifikasi, rekomendasi, status pendaftaran.**
  Basis data ditata ulang dari nol menjadi berkas terpisah di `sql/`:
  `00-schema.sql` (16 tabel + 3 view + trigger + procedure verifikasi
  beralasan), `01-seed.sql`, `02-seed-lengkap.sql` (opsional),
  `03-migrasi.sql` (idempoten), plus `impor_sql.py` dan
  `verifikasi_sql.py`. Kolom baru `pendaftaran.alasan_penolakan`
  (wajib minimal 10 karakter saat status Ditolak) dan
  `pendaftaran.riwayat_status`.
  **Notifikasi (FR-09):** outbox memakai `ON DUPLICATE KEY UPDATE` agar
  tidak dobel-kirim, retry memakai transaksi + `SELECT ... FOR UPDATE`,
  dead-letter memakai `9999-12-31` tanpa galat, notifikasi memiliki
  kategori (Pendaftaran/Event/Sistem/Badge), dan P008 menyediakan
  tandai terbaca serta hapus satu/hapus semua.
  **Rekomendasi (FR-06):** P014 kini menyediakan tombol **Lihat Detail**
  yang membuka P003 untuk UKM yang sama.
  **Status pendaftaran (FR-03/FR-13):** P005 menampilkan alasan
  penolakan dan tombol **Daftar Ulang**; penolakan wajib menyertakan
  alasan; daftar ulang memakai baris pendaftaran yang sama dan mencatat
  `riwayat_status`.
  **Otorisasi:** `admin_level` (Ketua/Pengurus/Anggota) membatasi edit
  profil UKM, verifikasi pendaftaran, dan pengelolaan event.
  Pengujian: **17/17 + 31/31 + 20/20 + 39/39 + 22/22 lulus**.
  Catatan perubahan rinci: `DOK_PERUBAHAN_NOTIFIKASI.md` dan
  `DOK_PERUBAHAN_PENDAFTARAN.md`.

- **2026-11-26 - Presisi form login, lencana dihapus, dan data contoh tambahan.**
  P001: lencana "20.000+ Mahasiswa" dihapus dari panel logo; tata letak
  kolom isian diperpresisi - kolom **Password** kini selebar persis kolom
  **NIM / Email Kampus** (layout khusus `LayoutKolomMata`, tombol mata
  menumpuk di dalam ujung kanan kolom dengan margin teks 46px), dan
  jarak antar-elemen form dirapatkan (18/14px -> 10/8px). Tangkapan layar
  P001/P001b diperbarui. Berkas baru **`sql/02-seed-lengkap.sql`**: data
  contoh tambahan opsional (users 7-14, UKM 6-10, event 5-11, pendaftaran
  4-10, minat 6-8, notifikasi, sertifikat, kehadiran, badge, outbox, dan
  analitik) yang melengkapi `sql/01-seed.sql` tanpa menggantikannya.
  Pengujian: **17/17 + 13/13 + 20/20 + 39/39 lulus**.

- **2026-11-26 (lanjutan) - Code review + versi PDF.**
  `CODE_REVIEW.md` (+ `CODE_REVIEW.pdf`, cetak monokrom) berisi tinjauan
  kode terhadap 3 kelas paling menarik (`AuthController`,
  `PendaftaranController` + `VerifikasiController`, dan `Database`) pada
  enam aspek: fungsionalitas, logika bisnis, keterbacaan & pemeliharaan,
  keamanan, performa & efisiensi, serta pengujian — termasuk tabel
  rekomendasi berprioritas. Temuan utama: sandi plaintext di `users`
  (severity tinggi), notifikasi pengurus di luar transaksi, dan
  brute-force tahap kredensial tanpa batas.

- **2026-11-25 - Audit UI/fungsional terhadap DPPL/SRS dan perbaikan P0/P1.**
  Login P001 dirapikan (subjudul, tombol demo, tombol mata password, strip
  keamanan, transisi pil, hero bergerak, fokus input, dan kartu hover).
  Diperbaiki: OTP 5 menit + maksimum 5 percobaan + SecureRandom + login
  NIM/email; survey checkbox ID dan validasi minat; filter event berbasis ID;
  otorisasi edit/hapus/kehadiran per UKM; kehadiran hanya setelah event
  selesai, peserta Diterima, dan kapasitas; verifikasi atomik + idempoten;
  kontak/motivasi P004 tersimpan dan tampil di P016; bidang kegiatan dan
  whitelist status P011; platform media sosial SRS + upsert; pencarian UKM
  mencakup deskripsi; badge per semester dari tabel `kehadiran`; outbox
  notifikasi + retry. Migrasi aditif tersedia di `sql/03-migrasi.sql`
  dan dijalankan otomatis. Hasil tes: **17/17 + 13/13 + 20/20 + 39/39**.
  Lihat `../../01-dokumen/pendamping/AUDIT_UI_FUNGSIONAL.md` untuk matriks kesesuaian dan deviasi.

- **2026-11-19 - Perapian kartu P003/P005/P009/P014 dan alur P017.**
  Kartu pada P003 (detail UKM), P005 (status pendaftaran), P009
  (portofolio), dan P014 (rekomendasi) kini dibatasi pada **tinggi alami**
  (`maximumSize` = tinggi preferred) sehingga tidak meregang/terlihat
  kurus saat viewport tinggi; istilah alignment kiri dan padding kanan
  label dibereskan agar teks tidak menempel tepi. P017 (Kelola Event)
  dirombak: daftar event tampil sebagai kartu sungguhan (sebelumnya
  `maximumSize 10px`), field **tanggal & kapasitas** sejajar dua kolom,
  tombol **Konfirmasi Kehadiran** dan **Terbitkan Badge** ditumpuk penuh
  selebar panel, kolom kanan diperlebar 400px, tombol **Hapus** dipindah ke
  header daftar, dan kartu terpilih disorot latar merah muda.
  Latar P005 memakai `#FFF5F5` (konsisten dengan halaman lain).
  Pengujian tetap **17/17 + 13/13 + 20/20 + 39/39 lulus**.

- **2026-11-19 - Perapian akhir seluruh layar (P003-P017).**
  Latar halaman kini konsisten memakai merah sangat muda `#FFF5F5`
  (sebelumnya sebagian layar putih), sedangkan kartu tetap putih
  membulat. Perbaikan tata letak: (1) **P004** kolom isian kini mengisi
  penuh lebar baris (GridBag `weightx=1` + `fill=HORIZONTAL`) sehingga
  label dan kotak tidak lagi bergeser/terpotong; (2) **P008** teks ringkasan
  notifikasi tidak terpotong (pemisah `-` menggantikan tanda kurung yang
  ter-clip); (3) **P011** `JTabbedPane` bawaan (bingkai biru) diganti
  **segmented control** pil merah/putih dengan `CardLayout`, latar tab
  transparan; (4) **P012** ikon kilau digambar ulang sebagai bintang
  empat-sisi (sebelumnya berupa belah ketupat); (5) **P015** baris kartu
  angka memakai `GridBagLayout` agar selebar konten dan tinggi kartu ringkas
  (90px), tidak meregang/ter-align aneh; (6) **P017** kartu kehadiran tidak
  lagi menyisakan ruang kosong besar (tinggi daftar anggota dibatasi 132px);
  (7) `TombolModern` mendukung `setWarnaHover()` untuk tab nonaktif.
  Pengujian tetap **17/17 + 13/13 + 20/20 + 39/39 lulus**; tangkapan layar
  diperbarui.

- **2026-11-19 - Perapian shell (sidebar + header) dan beranda.**
  Bilah sisi kini tersusun rapi: label menu pendek rata kiri dengan
  ikon garis, pil aktif putih + titik merah, kartu profil *frosted*
  (nama, peran, NIM), tombol **Keluar** putih di dasar (dipindah dari
  header), dan label versi. Header memakai judul ringkas, tanggal
  Indonesia, serta tombol lonceng berbadge yang membuka P008. Beranda
  P002 dibangun ulang: hero gradien dengan pencarian + pil kategori,
  lalu grid tiga kolom kartu UKM. Gradien sidebar diperbaiki (sebelumnya
  tertimpa latar opaque) dan seluruh baris sidebar dikunci selebar
  `LEBAR_MENU` dengan alignment seragam agar teks tidak terpotong.
  Pengujian tetap **17/17 + 13/13 + 20/20 + 39/39 lulus**; tangkapan layar
  diperbarui.
- **2026-11-19 - Perombakan tampilan (UI modern) + perbaikan build.**
  **Tampilan:** seluruh 18 layar P001-P018 kini memakai design system
  baru di `boundary/Ui.java` - palet merah Telkom yang konsisten, kartu
  putih membulat ber-bayangan, pita judul bergradasi, tombol rounded
  dengan efek hover, input & combo bergaya modern, scrollbar tipis, dan
  tabel tanpa garis kasar. Katalog UKM (P002), daftar event (P006),
  notifikasi (P008), sertifikat (P009), rekomendasi (P014), dan
  pendaftar (P016) kini memakai **kartu** alih-alih tabel sehingga jauh
  lebih mudah dipindai. Bilah sisi didesain ulang (logo monogram,
  pengelompokan menu, sorotan menu aktif, kartu profil pengguna dengan
  avatar inisial). Halaman login P001 memakai tata letak dua panel:
  gradien merah identitas aplikasi + kartu putih formulir.
      **Perbaikan teknis:** (1) `build.bat`/`build.sh` sebelumnya gagal
  bila path proyek memuat spasi - kini daftar sumber diserahkan ke
  PowerShell sehingga aman (java 8+); (2) `Format.hariIni()` dan
  `Format.tahunSekarang()` ditambahkan untuk status event "Selesai /
  Terjadwal"; (3) `perbaruiNav()` kini dipanggil saat jendela dibangun
  agar nama & peran pengguna langsung tampil di sidebar; (4) ComboBox
  memakai panah segitiga buatan sendiri; (5) **glif Unicode yang tidak
  ada di Segoe UI** (- U+2713 pada poin manfaat P001, - U+2605 pada
  portofolio P009, - U+2726 pada P012) diganti **ikon gambar sendiri**
  (`Ui.ikonCentang`, `Ui.ikonBintang`, `Ui.ikonKilau`) karena
  sebelumnya ter-render sebagai kotak kosong (tofu); (6) panel gradien
  pada P001 memanggil `setOpaque(false)` agar gradien tidak tertimpa
  latar putih.
  **Pengujian:** `tellink.TesLayar` (41 pemeriksaan) membangun seluruh jendela
  dan me-render 17 layar fitur P002-P018 tanpa galat,
  termasuk simulasi klik 10 tombol navigasi - menutup celah pengujian
  lapisan "boundary" yang sebelumnya hanya menguji basis data/controller.
  `TesPendaftaran` kini self-healing (otomatis membersihkan sisa tes
  sebelumnya) sehingga dapat dijalankan berulang. Hasil: **17/17 +
  13/13 + 39/39 pemeriksaan lulus.**
  Tangkapan layar tiap layar tersimpan di folder `screenshots/`
  (arsip: `../../01-dokumen/pendamping/screenshots/`)
  (2 peran: pengurus & mahasiswa) - dapat dibuat ulang dengan
  `java -cp "out;lib/mysql-connector-j-8.0.33.jar" tellink.AmbangScreenshot screenshots`.

- **2026-11-12 - Perbaikan tata letak Formulir Pendaftaran (P004).** Nilai
  data diri (Nama/NIM/Fakultas) dulu tidak pernah terisi - pengisi nilai
  mencari JLabel di anak panel yang salah level, sehingga tiga baris pertama
  tampak kosong tanpa kotak. Kini: (1) nilai diisi langsung dari akun yang
  login (`app.sesi()`) dan ditampilkan sebagai **kotak baca-saja** abu muda
  bergaris berukuran seragam dengan kolom kontak; (2) kartu langkah dibungkus
  wadah sehingga lebarnya mengikuti kartu terlebar dan seluruh baris rata
  kiri - termasuk area motivasi (kini bergaris) dan blok ringkasan langkah 3;
  (3) baris "Mendaftar ke: <nama UKM>" ditambahkan di atas kartu; (4) tombol
  navigasi kini mengikuti langkah - "**Kirim Pendaftaran**" muncul di langkah
  3 (dulu tidak pernah muncul sehingga pendaftaran tidak bisa dikirim dari
  GUI), "Sebelumnya" hanya muncul setelah langkah 1; (5) validasi isian:
  kontak wajib sebelum lanjut ke langkah 2, motivasi wajib sebelum langkah 3.
  Diverifikasi otomatis `TesLayoutP004` (14 pemeriksaan piksel + alur, tanpa
  GUI) - semuanya lulus. Tidak ada perubahan pada controller/entity/kueri.

- **2026-11-12 - Perbaikan warna tombol.** Di Windows/macOS, look and feel
  sistem mengabaikan `setBackground` pada `JButton`, sehingga teks putih
  bertemu tombol putih dan tidak terbaca. Kini semua tombol (utama,
  sekunder, navigasi bilah sisi, dan "Keluar") memakai `BasicButtonUI`
  lewat `Ui.paksaWarnaTombol(...)` - warna latar dan teks pasti tampil
  sama di semua look and feel. Tidak ada perubahan logika bisnis.

- **2026-11-12 - Tes pendaftaran end-to-end.** Ditambahkan
  `tellink.TesPendaftaran` (dijalankan `tes.bat`/`tes.sh` setelah
  `TesKoneksi`): membuktikan alur pendaftaran UKM UC #2 + verifikasi FR-13
  berjalan utuh sampai basis data - INSERT Query #3 (trigger notifikasi
  otomatis), UPDATE Query #9, alternative flow, dan notifikasi pengurus.
  Data buatan tes dibersihkan otomatis sehingga aman diulang.


