# Laporan Rollout V3 — Tel-Link (branch `ui-v2-presisi`)

Tanggal: 2026-12-25/26. Mesin tidak berubah: Java SE + Swing + JDBC + MariaDB
`tel_link`, build `javac` manual, tanpa library baru, paket dan P001–P018 tetap.
Retensi V1: 0 `JOptionPane.show*` di boundary; `DialogBertema` dan `TugasLatar`
dipakai. Dokumen ini adalah laporan akhir §9.5 dan pasangan dari
`docs/UI_V2.md` §10.

## 1. Tabel 18 layar

Nama PNG bukti relatif terhadap `screenshots-v3-sesudah/` dan tersedia di
`1024x640/`, `1240x780/`, serta `1600x900/` (kecuali disebut lain). Peran:
`mahasiswa` (budi), `pengurus` (andi, Ketua Basket), `pengurus2` (rizky,
Pengurus Basket), `admin` (admin@telkom.ac.id).

| Layar | Perubahan V3 | Cacat ditutup | Berkas utama | PNG bukti | Tes |
|---|---|---|---|---|---|
| P001 Login | Shell gelap kiri, form maks 440px, kartu keamanan menempel, tautan daftar teks-link, ketentuan dua baris terbungkus penuh | D1, D11, R6, T2 | `HalamanLogin.java` | `P001-tahap1.png`, `P001-tahap2.png` | `TesVisualLayout` 6 asersi P001 (termasuk lebar 440 & dua baris) |
| P002 Beranda | Tanpa hero, header tipis, toolbar cari/filter (V3), grid adaptif 3→2 kolom, chip kategori bertint | D2, D11, C1 | `HalamanUtamaUKM.java`, `BingkaiUtama.java` | `P002-{mahasiswa,pengurus,pengurus2,admin}.png` | `TesVisualLayout` hero=0, chip ≥8, chip non-putih |
| P003 Detail UKM | Dua kolom, status di kartu kepala, media sosial vertikal (chip→handle→URL) membungkus, aksi menempel | D3, D11, T1, C3 | `HalamanDetailUKM.java` | `P003-*.png` | `TesVisualLayout` kartu aksi, handle 2/2 dalam kartu |
| P004 Formulir | Stepper pil sejajar, bar aksi menempel, read-only abu, viewport 1024/1240 | D4, D11, C2 | `FormulirPendaftaran.java` | `P004-*.png` | `TesVisualLayout` gap 8px, lebar bar=kolom, Lanjut terlihat 2 ukuran |
| P005 Status | Token V3, fetch/render split + keadaan kosong/memuat seragam | D11, D12 | `HalamanStatusPendaftaran.java` | `P005-*.png` | `TesLayar` render; grep `TugasLatar` |
| P006 Daftar Event | Token V3, fetch/render split + keadaan | D11, D12 | `HalamanDaftarEvent.java` | `P006-*.png` | `TesLayar` render |
| P007 Detail Event | Token V3, fetch/render split | D11, D12 | `HalamanDetailEvent.java` | `P007-*.png` | `TesLayar` render |
| P008 Notifikasi | Muat Ulang sekunder, kelompok bahaya terpisah + pemisah, dot hanya belum dibaca, ikon per kategori, keadaan memuat + pemicu nonaktif | D5, D11, R5, D12 | `HalamanNotifikasi.java` | `P008-*.png`, `dialog/P008-dialog-hapus-semua.png` | `TesVisualLayout` 4 asersi memuat/pemicu P008 |
| P009 Sertifikat | Token V3, fetch/render split + keadaan | D11, D12 | `HalamanDaftarSertifikat.java` | `P009-*.png` | `TesLayar` render |
| P010 Detail Sertifikat | Token V3, fetch/render split | D11, D12 | `HalamanDetailSertifikat.java` | `P010-*.png` | `TesLayar` render |
| P011 Dashboard UKM | Form satu kolom label-di-atas rata kiri maks 720px; Kontak & Status dua kolom; Deskripsi 88px; Simpan Perubahan utuh 1240×780 dan tercapai lewat gulir 1024×640 | D10, D11, R1, F2 | `HalamanKelolaProfil.java` | `P011-{pengurus,pengurus2,admin}.png` (1240/1600), `1024x640/P011-{pengurus,pengurus2,admin}.png` + `1024x640/P011-pengurus-bawah.png` | `TesVisualLayout` 2 asersi P011 (utuh 1240, gulir 1024) |
| P012 Mulai Survey | Token V3; layar statis tanpa data (tidak memakai `TugasLatar`) | D11 | `HalamanMulaiSurvey.java` | `P012-*.png` | `TesLayar` render |
| P013 Pertanyaan Survey | Opsi radio/checkbox baris penuh ≥36px + tint, satu hierarki judul, fetch/render split | D6, D11, R4 | `HalamanPertanyaanSurvey.java` | `P013-*.png` | `TesLayar` render |
| P014 Rekomendasi | Alasan rekomendasi terbungkus dan terbaca, fetch/render split + keadaan | D11, D12 | `HalamanHasilRekomendasi.java` | `P014-*.png` | `TesLayar` render |
| P015 Statistik | Grid tidak lagi dipusatkan (celah combo→grid 12px), catatan snapshot tunggal di kartu engagement, penjaga loop combo, keadaan memuat | D7, D11, R2, F3 | `HalamanStatistik.java` | `P015-{pengurus,pengurus2,admin}.png` | `TesVisualLayout` celah 0..16 (12), memuat terpasang |
| P016 Pendaftar | Toolbar rapi, detail pendaftar pertama otomatis terisi (prioritas Menunggu Verifikasi), dialog alasan bertema | D8, D11, F5 | `HalamanDaftarPendaftar.java`, `AmbangScreenshot.java` | `P016-*.png`, `dialog/P016-dialog-tolak-alasan.png` | `TesLayar` render; bukti PNG auto-select |
| P017 Kelola Event | Tanggal tampilan dd/MM/yyyy + konversi yyyy-MM-dd + galat inline, panel menyusut, aksi satu primer per kartu, fetch/render split | D9, D11, R3 | `HalamanKelolaEvent.java` | `P017-*.png`, `dialog/P017-dialog-hapus-event.png` | `TesLayar` render; `TesPerbaikan` regresi tanggal |
| P018 Panel Admin | Token V3, fetch/render split + keadaan, dialog reset dua lapis bertema | D11, D12 | `HalamanAdmin.java` | `P018-admin.png`, `dialog/P018-dialog-reset-1.png`, `dialog/P018-dialog-reset-2.png` | `TesLayar` render |

Catatan tambahan: temuan saat verifikasi F3 — pengisian ulang `comboUkm` P015
memicu `muat()` berulang tanpa henti (worker menumpuk). Diperbaiki dengan
penjaga `mengisiCombo` + guard `ukmAktif` sama di `HalamanStatistik.java`.
Setelah perbaikan, `tes.bat` turun dari 55 detik menjadi 26,9 detik (run
final) dan capture matriks selesai normal.

## 2. Metrik grep final

Metode: jumlah baris yang cocok (`grep -c`/`grep -rn | wc -l`), kecuali
disebut lain. Dihitung dari worktree final.

### 2.1 `TugasLatar` per berkas boundary (baris cocok)

| Berkas | Baris |
|---|---|
| `FormulirPendaftaran.java` | 2 |
| `HalamanAdmin.java` | 2 |
| `HalamanDaftarEvent.java` | 2 |
| `HalamanDaftarPendaftar.java` | 2 |
| `HalamanDaftarSertifikat.java` | 2 |
| `HalamanDetailEvent.java` | 2 |
| `HalamanDetailSertifikat.java` | 2 |
| `HalamanDetailUKM.java` | 2 |
| `HalamanHasilRekomendasi.java` | 2 |
| `HalamanKelolaEvent.java` | 2 |
| `HalamanKelolaProfil.java` | 4 |
| `HalamanNotifikasi.java` | 2 |
| `HalamanPertanyaanSurvey.java` | 2 |
| `HalamanStatistik.java` | 2 |
| `HalamanStatusPendaftaran.java` | 2 |
| `HalamanUtamaUKM.java` | 2 |
| `TugasLatar.java` (definisi) | 2 |
| **Total temuan** | **36** |

`HalamanMulaiSurvey.java` (P012) 0 karena layar statis tanpa operasi data.

### 2.2 `keadaanKosong` / `keadaanMemuat` per berkas boundary (baris cocok)

| Berkas | Baris |
|---|---|
| `HalamanAdmin.java` | 2 |
| `HalamanDaftarEvent.java` | 2 |
| `HalamanDaftarPendaftar.java` | 2 |
| `HalamanDaftarSertifikat.java` | 2 |
| `HalamanDetailEvent.java` | 1 |
| `HalamanDetailSertifikat.java` | 1 |
| `HalamanDetailUKM.java` | 2 |
| `HalamanHasilRekomendasi.java` | 2 |
| `HalamanKelolaEvent.java` | 2 |
| `HalamanKelolaProfil.java` | 1 |
| `HalamanNotifikasi.java` | 2 |
| `HalamanPertanyaanSurvey.java` | 1 |
| `HalamanStatistik.java` | 2 |
| `HalamanStatusPendaftaran.java` | 2 |
| `HalamanUtamaUKM.java` | 2 |
| `UiKit.java` (definisi) | 2 |
| **Total temuan** | **28** |

### 2.3 Gerbang lain

| Pemeriksaan | Hasil |
|---|---|
| `grep -rn "invokeAndWait" src/tellink/boundary/*.java \| wc -l` | **0** |
| `grep -rn "JOptionPane.show" src/tellink/boundary/*.java \| wc -l` | **0** |
| `setPreferredSize(new Dimension(...getPreferredSize...))` di boundary | **0** |
| `setMaximumSize` (baris) di boundary | **109** (pembatasan layout yang disengaja) |
| Sumber `.java` di `src/` (terkompilasi) | **93** |
| Berkas `.java` terlacak Git (termasuk `src_capture/` 2) | **95** |
| `Ui.java` / `UiKit.java` / `TugasLatar.java` / `DialogBertema.java` | 11 / 1063 / 58 / 283 baris |

## 3. Build dan tes

- Build: `build.bat` → **Kompilasi selesai: 93 berkas** (exit 0).
- Tes penuh: `tes.bat` dijalankan dari PowerShell dengan penjaga
  `Measure-Command`/stopwatch — **selesai sendiri tanpa intervensi**, `EXIT=0`,
  **durasi 26,9 detik** (run final setelah asersi F4). Semua suite GUI memanggil `System.exit(0)` eksplisit
  pada jalur sukses (TesLayar, TesVisualLayout, dan suite non-GUI diseragamkan).

| Suite | Hasil |
|---|---|
| TesKoneksi | 17/17 |
| TesPendaftaran | 31/31 |
| TesPerbaikan | 20/20 |
| TesLayar | 41/41 |
| TesVisualLayout | 31/31 |
| TesNotifikasi | 22/22 |
| TesOtorisasi | 42/42 |
| **Total** | **204/204** |

## 4. Tangkapan layar, dimensi aktual, dan aturan capture

- Folder: `screenshots-v3-sesudah/1024x640/` (64 PNG),
  `1240x780/` (63 PNG), `1600x900/` (63 PNG), `dialog/` (5 PNG).
- Dimensi piksel aktual (contentPane, bukan ukuran nominal frame):
  - `1024x640`: layar utama **1010×603**; P001 **1046×723** (HalamanLogin
    memiliki `setMinimumSize(1060,760)` sehingga tidak bisa mengecil ke
    1024×640).
  - `1240x780`: **1226×743** untuk semua (P001–P018).
  - `1600x900`: **1540×845** untuk semua (P001–P018).
- Harness `AmbangScreenshot` memberi jeda tunggu sampai transisi pudar selesai
  (`alpha = 1`, `geser = 0`) dan tidak ada label "Memuat" sebelum menyimpan,
  sehingga P016/P017 tidak lagi tertangkap pudar.
- **Aturan capture P016**: filter Status diatur ke **"Semua"** oleh harness
  (bukan "Menunggu Verifikasi") agar daftar terisi; detail pendaftar pertama
  terpilih otomatis tanpa klik kartu. Untuk `dialog/P016-dialog-tolak-alasan.png`
  dipakai akun **farah** (Ketua UKM Paduan Suara) karena UKM Basket milik andi
  hanya punya pendaftar berstatus Diterima; UKM Paduan Suara punya pendaftar #2
  berstatus Menunggu Verifikasi sehingga tombol Tolak aktif.
- Dialog terbuka (5 PNG): `P008-dialog-hapus-semua.png` (541×133),
  `P016-dialog-tolak-alasan.png` (478×304),
  `P017-dialog-hapus-event.png` (541×133),
  `P018-dialog-reset-1.png` (541×151), `P018-dialog-reset-2.png` (541×133).
  Penangkapan memakai `javax.swing.Timer` di dalam modal loop: dialog dilukis
  ke PNG lalu ditutup tanpa menyetujui aksi (P018 lapis 1 ditutup dengan tombol
  "Lanjutkan" untuk memunculkan lapis 2, lalu lapis 2 dibatalkan).
- P011 1024×640: `1024x640/P011-pengurus-bawah.png` menunjukkan posisi gulir
  di dasar dengan tombol "Simpan Perubahan" utuh.
- P001 tahap 1 (1240×780): ketentuan tampil dua baris
  ("Dengan masuk, kamu menyetujui Ketentuan Layanan" / "Tel-Link · Kampus
  Aktif") dan tautan "Belum punya akun? Daftar di sini" utuh; kartu keamanan
  menempel dan field NIM tetap fokus.

## 5. Hal yang belum terverifikasi / catatan jujur

1. **Dialog** dibuktikan lewat PNG contentPane dialog (tanpa title bar OS) yang
   dilukis otomatis di dalam modal loop; bukan screenshot desktop penuh. Aksi
   destruktif tidak dijalankan (semua dialog ditutup/batal, P018 lapis 2
   dibatalkan).
2. **Keadaan memuat** tidak ditangkap sebagai PNG karena fetch selesai sangat
   cepat dan jeda tidak dipalsukan. Bukti berupa asersi komponen di
   `TesVisualLayout`: P015 "Memuat statistik..." terpasang tepat setelah
   `refresh()`; P008 panel "Memuat notifikasi..." + tombol Muat Ulang nonaktif
   selama fetch lalu aktif kembali. Pemicu nonaktif hanya diuji pada P008
   karena pemuatan berbasis navigasi memakai `TugasLatar.jalankan(null, ...)`.
3. **Ukuran P001 1024×640** secara teknis tersimpan 1046×723 karena batas
   minimum jendela login (1060×760) dan dekorasi OS; bukan 1024×640 piksel.
4. **Montase golden** belum dibuat ulang pada putaran ini; bukti disajikan
   sebagai PNG per layar di tiga ukuran.
5. Pada putaran ini pemeriksaan visual manual difokuskan ke PNG yang terdampak
   F2–F5 (P001 tahap 1/2, P011 1240 & 1024-bawah, P015, P016, P017, kelima
   dialog); layar lain diperiksa lewat capture ulang otomatis dan tes, tidak
   dibaca ulang gambarnya satu per satu.
6. **Cacat kecil yang terlihat tetapi di luar F1–F6**: label "Tanggal Daftar"
   pada panel detail P016 terpotong menjadi "Tanggal Daft..." karena kolom
   label 78px (terlihat di `P016-pengurus.png` 1024/1240). Tidak diubah pada
   putaran rollout V3; diperbaiki sebelum merge (lihat adendum §7).
7. `TesKoneksi` tidak mencetak baris "HASIL: x/y" (memakai `[OK]` per
   pemeriksaan dan "SEMUA TES LOLOS"); angkanya 17/17 dari 17 baris `[OK]`
   pada output suite tersebut.

## 6. Adendum 2026-12-26 — grafik P015

Di atas rollout V3 (branch `ui-v2-presisi`, sebelum merge) P015 Statistik UKM
diubah menjadi tampilan bergrafik tanpa library chart: tiga komponen panel
kustom boundary (`PanelDonutStatus`, `PanelBatangAktivitas`,
`PanelGaugeEngagement`, Graphics2D antialias, data hanya dari model `Statistik`)
plus token palet `GRAFIK_*` di `UiKit`. Isi laporan di atas tetap berlaku apa
adanya; yang berubah hanya P015, `UiKit` (token), `TesVisualLayout` (+4 asersi
grafik: komponen, legenda tiga status, viewport 1240 utuh, viewport 1024 tidak
terpotong), `AmbangScreenshot` (mode `p015`), dan dokumentasi. Build kini
**96 berkas** (+3 komponen grafik). Tes penuh `tes.bat` selesai sendiri:
`EXIT=0`, **28,6 detik**, **208/208** (TesVisualLayout 35/35; suite lain tetap:
17 + 31 + 20 + 41 + 35 + 22 + 42). Bukti PNG di
`screenshots-v3-sesudah/grafik-p015/` (`P015-futsal-1240x780.png`,
`P015-futsal-1024x640.png`). Seed tidak punya UKM dengan ketiga status >0; UKM
terkaya `ukm_id = 6` UKM Futsal (anggota 1, event 2, total pendaftar 2: diterima
1, menunggu 1, ditolak 0; engagement 72,50) ditangkap via akun yoga tanpa
mengubah seed. Keadaan kosong `adaData()=false` tidak dapat ditangkap dari seed
tanpa mengubah data (semua 10 UKM punya baris analytics); yang diverifikasi
lewat tes hanya keberadaan komponen, legenda, viewport, celah combo→konten
(12px), dan keadaan memuat. Main belum disentuh; merge tetap menunggu
persetujuan checkpoint grafik.

## 7. Adendum — perbaikan label P016 (pra-merge)

Cacat kecil butir 6 di atas diperbaiki dalam satu commit tersendiri di
`HalamanDaftarPendaftar.java`: kolom label panel detail dilebarkan dari 78px
menjadi 104px (`LEBAR_LABEL_DETAIL`) dan lebar bungkus nilai panjang
(`Alasan Penolakan`, `Motivasi`) disesuaikan dari 230px menjadi 200px agar
tetap muat di kartu detail 360px. Label "Tanggal Daftar" kini tampil penuh.
Bukti tangkapan ulang satu kali: `screenshots-v3-sesudah/fix-p016/`
(`P016-pengurus-1240x780.png`, 1226×743). Matriks screenshot lama di
`screenshots-v3-sesudah/{1024x640,1240x780,1600x900}/` tidak ditangkap ulang
(aturan satu tangkapan); gambar P016 di matriks itu masih memperlihatkan cacat
sebelum perbaikan.
