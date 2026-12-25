# UI V2 — Keputusan Design System Tel-Link

Dokumen ini mencatat keputusan UI V2 hasil perbaikan tampilan (boundary) tanpa
mengubah mesin aplikasi (Swing + JDBC + MariaDB, skema, paket, P001–P018).

## 1. Token spasi, radius, ukuran

Skala spasi (konstanta bernama di `Ui`): 4, 8, 12, 16, 20, 24, 32, 40 (px).

| Token | Nilai | Pemakaian |
|---|---|---|
| `Ui.RUANG_4`..`RUANG_40` | 4/8/12/16/20/24/32/40 | spasi seragam |
| Padding kartu | 20 (KartuPanel border 16,18) | standar |
| Padding halaman | 24 | area konten |
| Jarak antar-kartu | 16 | daftar |
| Label→input | 6–8 | field |
| Antar-field | 14–16 | form |
| `Ui.RADIUS_KARTU` | 24 | kartu besar |
| `Ui.RADIUS_INPUT` | 12 | input/tombol |
| `Ui.RADIUS_PANEL` | 16 | panel kecil |
| `Ui.TINGGI_INPUT` | 42 | semua field (kolom, sandi, combo) |

Layar tidak mengetik angka spasi baru; semua memakai konstanta di atas.

## 2. Tipografi & kontras

| Peran | Ukuran | Gaya | Token warna |
|---|---|---|---|
| Judul layar | 22–24 | bold | TEKS |
| Subjudul | 13 | plain | ABU_TEKS |
| Judul kartu | 15–16 | bold | TEKS |
| Isi | 13–14 | plain | TEKS |
| Caption/keterangan | 12 | plain | ABU_TEKS |
| Angka statistik | 28 | bold | MERAH_TELKOM |

### Pasangan kontras terukur (WCAG AA, target ≥4,5:1 teks normal)

| Teks | Latar | Rasio | Status |
|---|---|---|---|
| TEKS #1F2937 | PUTIH #FFFFFF | 14,68:1 | lulus |
| TEKS #1F2937 | ABU_LATAR #FFF5F5 | 13,72:1 | lulus |
| ABU_TEKS #6B7280 | PUTIH #FFFFFF | 4,83:1 | lulus |
| ABU_TEKS #6B7280 | ABU_LATAR #FFF5F5 | 4,52:1 | batas bawah, lulus |
| ABU_LEMBUT #9CA3AF | PUTIH #FFFFFF | 2,54:1 | hanya dekoratif/teks ≥18px tebal |
| PUTIH #FFFFFF | MERAH_TELKOM #DC2626 | 4,83:1 | lulus |
| MERAH_GELAP #B91C1C | PUTIH #FFFFFF | 6,47:1 | lulus |
| HIJAU #2E7D32 | PUTIH #FFFFFF | 5,13:1 | lulus |

Aturan: ABU_LEMBUT hanya untuk teks besar/dekoratif, tidak untuk isi normal.
Status chip selalu warna + teks (dan ikon bila ada), tidak hanya warna.

## 3. Komponen yang disediakan (`Ui` / boundary)

- Tombol: primer (`tombol`), sekunder (`tombolSekunder`), netral
  (`tombolNetral`), bahaya (merah solid via `TombolModern`), ghost/link.
- Input: `kolom`, `sandi`, `area`, `combo` (tinggi 42px), label di atas,
  teks bantuan, teks galat inline via `DialogBertema`.
- Chip kategori & chip status (`chip`, `warnaStatus`, `warnaLatarStatus`).
- Kartu angka statistik (`kartuAngka`), kartu UKM seragam (`KartuPanel`).
- Baris notifikasi dengan titik-belum-dibaca.
- Keadaan kosong: `Ui.keadaanKosong(judul, pesan, labelAksi, aksi)`.
- Keadaan memuat: `Ui.keadaanMemuat(pesan)`.
- Dialog bertema: `DialogBertema` (pesanSukses, pesanGagal, pesanPeringatan,
  konfirmasi, konfirmasiDuaLapis, inputArea, pilihan).
- Toast/flash di `BingkaiUtama` (warna + ikon + teks, hilang ±6 detik).
- Skeleton judul layar (pita) & area konten seragam di 18 layar.
- Fokus keyboard terlihat (border primary saat fokus), urutan Tab mengikuti label.

## 4. Ketahanan ukuran jendela

Uji pada tiga ukuran: minimum 1024×640, default 1240×780, lebar 1600.
- Tidak ada teks terpotong/tertutup scrollbar.
- Grid P002 katalog UKM adaptif: 3 kolom ≥1200px area konten, 2 kolom di
  bawahnya, selalu terbungkus scroll.
- Sidebar tetap 272px, menyempit bila jendela minimum dan menyisakan ≥640px
  konten.
- Kartu daftar tingginya alami (KartuPanel.getMaximumSize membatasi tinggi
  ke preferred).
- Dilarang menumpuk setMaximumSize baru sebagai tambal; bila terpaksa, beri
  komentar alasan.

## 5. Matriks keadaan per layar

Setiap layar P001–P018 menangani: isi, kosong, memuat, galat DB/rendah,
validasi inline, tidak ada clipping pada 3 ukuran, satu aksi primer jelas.

| Layar | Isi | Kosong | Memuat | Galat | Validasi inline |
|---|---|---|---|---|---|
| P001 Login | ✓ | n/a | ✓ (TugasLatar helper) | ✓ (tampilkanGalat) | ✓ (field) |
| P002 Beranda/Katalog | ✓ | ✓ (keadaanKosong + Atur ulang) | ✓ | ✓ | n/a |
| P003 Detail UKM | ✓ | ✓ (404 di aplikasi) | ✓ | ✓ | n/a |
| P004 Formulir 3 langkah | ✓ | n/a | ✓ | ✓ | ✓ (kontak/motivasi) |
| P005 Status Pendaftaran | ✓ | ✓ | ✓ | ✓ | n/a |
| P006/P007 Event | ✓ | ✓ | ✓ | ✓ | n/a |
| P008 Notifikasi | ✓ | ✓ | ✓ | ✓ | n/a |
| P009/P010 Sertifikat & Badge | ✓ | ✓ | ✓ | ✓ | n/a |
| P011 Kelola Profil UKM | ✓ | n/a | ✓ | ✓ | ✓ (URL per platform) |
| P012–P014 Survey & Rekomendasi | ✓ | ✓ | ✓ | ✓ | ✓ |
| P015 Statistik | ✓ | ✓ (keadaanKosong) | ✓ | ✓ | n/a |
| P016 Daftar Pendaftar | ✓ | ✓ | ✓ | ✓ | ✓ (alasan ≥10) |
| P017 Kelola Event & Kehadiran | ✓ | ✓ | ✓ | ✓ | ✓ |
| P018 Admin Aplikasi | ✓ | ✓ | ✓ | ✓ | n/a |

## 6. Komponen baru di boundary

- `boundary.DialogBertema` — dialog bertema (pengganti JOptionPane).
- `boundary.TugasLatar` — helper tugas latar (SwingWorker) untuk DB/platform.
- `Ui.keadaanKosong(...)` dan `Ui.keadaanMemuat(...)` — keadaan seragam.
- Token spasi/radius/tinggi input sebagai konstanta bernama di `Ui`.

## 7. Pemecahan Ui.java (§7.1)

`Ui` tetap façade dengan nama metode lama. Isi mendelegasikan ke kelas kecil
di paket boundary (`DialogBertema`, `TugasLatar`). Pemecahan fisik penuh
ditunda bila berisiko; prioritas hasil visual identik pada layar yang diuji.

Catatan V3: `UiKit.java` (1.063 baris) adalah god-class hasil pemindahan
isi dari `Ui.java` (façade 12 baris) ke kelas top-level terpisah
(`UiRoundBorder`, `UiKartuPanel`, `UiPanelHero`, `UiPanelGradien`,
`UiPanelTransisi`, `UiTombolModern`, `UiScrollbarModern`). Pemecahan
selesai hanya dari nama berkasnya belum benar; UiKit masih menampung
token, factory, dan ikon dalam satu kelas.

## 8. Layar yang sengaja tidak diubah perilakunya (§4.8)

- Sandi plaintext di `users`.
- Brute-force tahap kredensial tanpa batas.
- Notifikasi pendaftaran di luar transaksi.
- Deteksi duplikat via `getErrorCode()==1062`.
- Tiga celah tes (pesan login identik, verifikasi lintas-UKM/IDOR, rollback
  `Database.transaksi`).
- SSO kampus, FCM/email, object storage, PDF belum ada — ditulis jujur.

## 9. File yang diubah (ringkas)

- `src/tellink/boundary/Ui.java` — token spasi/radius/tinggi input publik;
  `keadaanKosong`, `keadaanMemuat`.
- `src/tellink/boundary/Layar.java` — `tangani` memakai DialogBertema;
  helper `pesanSukses/pesanGagal/konfirmasi`.
- `src/tellink/boundary/DialogBertema.java` — baru.
- `src/tellink/boundary/TugasLatar.java` — baru.
- `src/tellink/boundary/FormulirPendaftaran.java`, `HalamanAdmin.java`,
  `HalamanDaftarPendaftar.java`, `HalamanDaftarSertifikat.java`,
  `HalamanKelolaEvent.java`, `HalamanKelolaProfil.java`, `HalamanLogin.java`,
  `HalamanNotifikasi.java` — migrasi JOptionPane → DialogBertema.
## 10. Rollout V3 (ui-v2-presisi)

Seksi ini adalah catatan rollout V3 yang sebenarnya: token final, rasio kontras
yang diukur ulang, tabel cacat D1–D11 + C1–C5/R1–R6/T1–T2 beserta bukti PNG,
disposisi kunci ukuran, dan keputusan UiKit. Laporan lengkap per layar ada di
`docs/LAPORAN_ROLLOUT_V3.md`.

### 10.1 Token final

Shell: sidebar gelap gradien `#1D1114 → #2E171C`, teks sidebar `#E8DDE0`,
muted sidebar `#A89BA0`, pil menu aktif `#DC2626` + teks putih, header tipis
putih dengan garis `#E4E7EC` (P002 tanpa hero; P003 dua kolom). Konten tetap
terang (netral) dengan merah sebagai aksen.

| Token | Nilai final | Pemakaian |
|---|---|---|
| `BG` / `ABU_LATAR` | `#F4F5F7` | latar konten |
| `SURFACE` / `PUTIH` | `#FFFFFF` | kartu, field |
| `BORDER` / `ABU_GARIS` | `#E4E7EC` | garis, border input |
| `TEXT` / `TEKS` | `#101828` | teks utama |
| `LABEL` | `#344054` | label field |
| `MUTED` / `ABU_TEKS` | `#475467` | teks sekunder |
| `ABU_LEMBUT` | `#5B6678` | caption redup (tetap lolos AA) |
| `PRIMARY` / `MERAH_TELKOM` | `#DC2626` | aksi primer, pil aktif |
| `PRIMARY_HOVER` | `#B42318` | hover/tekan |
| `DANGER_SOFT` | `#FEF3F2` | latar galat/bahaya |
| `ERROR` | `#B42318` | teks galat |
| `SUCCESS` | `#027A48` | teks sukses |
| `SUCCESS_SOFT` | `#ECFDF3` | latar sukses |
| `KUNING_TUA` | `#9A5B00` | aksen peringatan |
| `KUNING_MUDA` | `#FFF3E0` | latar peringatan |
| `SIDEBAR_TEKS` | `#E8DDE0` | teks sidebar |
| `SIDEBAR_MUTED` | `#A89BA0` | label grup sidebar |
| `TINGGI_INPUT` | 44 | field standar (toolbar/compact 36) |
| `RADIUS_KARTU` / `RADIUS_INPUT` | 16 / 12 | kartu / input |

### 10.2 Rasio kontras terukur ulang (WCAG 2.1, target ≥4,5:1 teks normal)

Diukur ulang pada 2026-12-25 dari nilai token final di `UiKit.java`.

| Teks | Latar | Rasio | Status |
|---|---|---|---|
| TEXT `#101828` | PUTIH `#FFFFFF` | 17,75:1 | lulus |
| TEXT `#101828` | BG `#F4F5F7` | 16,27:1 | lulus |
| LABEL `#344054` | PUTIH `#FFFFFF` | 10,46:1 | lulus |
| MUTED `#475467` | PUTIH `#FFFFFF` | 7,69:1 | lulus |
| MUTED `#475467` | BG `#F4F5F7` | 7,05:1 | lulus |
| ABU_LEMBUT `#5B6678` | PUTIH `#FFFFFF` | 5,81:1 | lulus (dinaikkan dari `#98A2B3` 2,58:1) |
| ABU_LEMBUT `#5B6678` | BG `#F4F5F7` | 5,32:1 | lulus |
| PUTIH `#FFFFFF` | PRIMARY `#DC2626` | 4,83:1 | lulus |
| ERROR `#B42318` | PUTIH `#FFFFFF` | 6,57:1 | lulus |
| ERROR `#B42318` | DANGER_SOFT `#FEF3F2` | 6,05:1 | lulus |
| SUCCESS `#027A48` | PUTIH `#FFFFFF` | 5,41:1 | lulus |
| SUCCESS `#027A48` | SUCCESS_SOFT `#ECFDF3` | 5,13:1 | lulus |
| KUNING_TUA `#9A5B00` | KUNING_MUDA `#FFF3E0` | 4,95:1 | lulus (dinaikkan dari `#B26A00` 3,86:1) |
| SIDEBAR_TEKS `#E8DDE0` | MERAH_PEKAT `#1D1114` | 13,87:1 | lulus |
| SIDEBAR_TEKS `#E8DDE0` | MERAH_SIDEBAR `#2E171C` | 12,62:1 | lulus |
| SIDEBAR_MUTED `#A89BA0` | MERAH_PEKAT `#1D1114` | 6,88:1 | lulus |
| SIDEBAR_MUTED `#A89BA0` | MERAH_SIDEBAR `#2E171C` | 6,26:1 | lulus |

### 10.3 Tabel cacat D1–D11 → status → bukti PNG

PNG bukti berada di `screenshots-v3-sesudah/{1024x640,1240x780,1600x900}/`
dengan nama `P00X-peran.png` (peran: mahasiswa, pengurus, pengurus2, admin)
kecuali disebut lain. Dialog ada di `screenshots-v3-sesudah/dialog/`.

| ID | Layar | Status | Bukti PNG utama |
|---|---|---|---|
| D1 | P001 | selesai | `P001-tahap1.png`, `P001-tahap2.png` (kartu AKUN KAMPUS menempel, tautan daftar teks-link) |
| D2 | P002 | selesai | `P002-mahasiswa.png`, `P002-pengurus.png` (tanpa hero, chip kategori bertint) |
| D3 | P003 | selesai | `P003-pengurus.png` (dua kolom, status di kartu kepala, URL medsos terbungkus) |
| D4 | P004 | selesai | `P004-mahasiswa.png`, `P004-pengurus.png` (stepper sejajar, bar aksi menempel) |
| D5 | P008 | selesai | `P008-pengurus.png`, `dialog/P008-dialog-hapus-semua.png` |
| D6 | P013 | selesai | `P013-pengurus.png`, `P013-pengurus2.png` (opsi baris penuh ≥36px) |
| D7 | P015 | selesai | `P015-pengurus.png` (celah combo→grid 12px, catatan tunggal di kartu engagement) |
| D8 | P016 | selesai | `P016-pengurus.png`, `P016-pengurus2.png` (toolbar rapi, detail pendaftar pertama otomatis), `dialog/P016-dialog-tolak-alasan.png`; label "Tanggal Daftar" dilebarkan (104px) sebelum merge, bukti `fix-p016/P016-pengurus-1240x780.png` |
| D9 | P017 | selesai | `P017-pengurus.png`, `P017-pengurus2.png`, `dialog/P017-dialog-hapus-event.png` |
| D10 | P011 | selesai | `P011-pengurus.png` (1240×780 utuh), `P011-pengurus2.png`, `P011-pengurus-bawah.png` di folder 1024×640 (gulir ke dasar) |
| D11 | Semua | selesai | tabel rasio §10.2; PNG seluruh layar |
| D12 | Semua | selesai | tabel `TugasLatar` di `docs/LAPORAN_ROLLOUT_V3.md`; asersi memuat P015/P008 di `TesVisualLayout` |

### 10.4 Tabel C1–C5 / R1–R6 / T1–T2 → status → bukti

| ID | Perbaikan | Status | Bukti |
|---|---|---|---|
| C1 | Chip kategori V3 (terpilih `#FEF3F2/#B42318`, tak-terpilih putih+border, hover tint) | selesai | `P002-*.png`; asersi chip `TesVisualLayout` |
| C2 | Navigasi diukur setelah anak ditambah + stepper 50px (Lanjut terlihat) | selesai | `P004-*.png` (1024/1240/1600); asersi gap/lebar `TesVisualLayout` |
| C3 | Handle+URL media sosial membungkus alami, tinggi kartu tidak dikunci | selesai | `P003-*.png`; asersi handle dalam kartu |
| C4 | Kartu keamanan menempel form + tautan daftar teks-link | selesai | `P001-tahap1.png`; asersi jarak ≤20px |
| C5 | Asersi C1–C4 di `TesVisualLayout` | selesai | `TesVisualLayout` (31/31, termasuk F2–F4) |
| R1 | P011 form satu kolom sejajar label-di-atas, aksi di bawah form | selesai | `P011-pengurus.png`, `P011-pengurus-bawah.png`, asersi F2 |
| R2 | P015 catatan tunggal menempel di kartu engagement (gap ≤16) | selesai | `P015-pengurus.png`; asersi celah 12px |
| R3 | P017 label `Tanggal (dd/MM/yyyy)` + konversi ke `yyyy-MM-dd` + galat inline | selesai | `P017-*.png`; `TesLayar`/`TesPerbaikan` |
| R4 | P013 opsi radio/checkbox baris penuh ≥36px + tint | selesai | `P013-*.png` |
| R5 | P008 kelompok bahaya terpisah + titik hanya belum dibaca | selesai | `P008-*.png`, `dialog/P008-dialog-hapus-semua.png` |
| R6 | P001 bungkus ketentuan & tautan daftar di kolom form | selesai | `P001-tahap1.png` (1240×780: dua baris utuh) |
| T1 | P003 media sosial vertikal (chip → handle → URL), label membungkus | selesai | `P003-*.png` |
| T2 | P001 ketentuan terbungkus penuh (maks 440px) | selesai | `P001-tahap1.png` (2 baris, tidak terpotong) |

### 10.5 Disposisi kunci ukuran

| Berkas | Sebelum | Sesudah | Alasan |
|---|---|---|---|
| `HalamanDetailUKM.java` | 2 titik kunci ukuran dari `getPreferredSize()` saat konstruksi | konstanta `44` | menghapus kunci ukuran konstruksi (gerbang V3) |
| `HalamanUtamaUKM.java` | 2 titik kunci ukuran dari `getPreferredSize()` saat konstruksi | `Integer.MAX_VALUE, 34` untuk pil | pil menu bukan kunci dari teks runtime |
| `UiKartuPanel.getMaximumSize` | runtime (bukan konstruksi) | dipertahankan | kartu daftar mengikuti isi saat layout |
| grep `setPreferredSize(new Dimension(...getPreferredSize...))` | — | 0 temuan di boundary | tidak ada kunci ukuran dari preferensi saat konstruksi |
| grep `setMaximumSize` (baris, boundary) | — | 109 baris | pembatasan lebar/tinggi layout yang disengaja (kolom 720/440, input, kartu) |

### 10.6 Keputusan UiKit

`Ui.java` tetap façade 11 baris; seluruh token, factory, dan komponen berada di
`UiKit.java` (1.063 baris) beserta kelas top-level `UiRoundBorder`,
`UiKartuPanel`, `UiPanelHero`, `UiPanelGradien`, `UiPanelTransisi`,
`UiTombolModern`, `UiScrollbarModern`. Pemecahan fisik penuh **ditunda** dan
dicatat jujur: kelas-kelas layar memakai `Ui.*` dan subclass statis di dalam
`UiKit` (`Ui.KartuPanel extends UiKartuPanel`, dst.), sehingga pemindahan parsial
berisiko merusak referensi tanpa nilai visual. Keputusan: pertahankan UiKit
sebagai god-class yang dikendalikan, dengan façade `Ui` tetap menjadi satu-
satunya pintu pemakaian di layar.

Bukti screenshot: `screenshots-v3-sesudah/` (1024×640, 1240×780, 1600×900)
+ `screenshots-v3-sesudah/dialog/`. Dimensi piksel aktual tiap PNG dicatat di
`docs/LAPORAN_ROLLOUT_V3.md`.

### 10.7 Grafik P015 (statistik UKM)

P015 kini bergrafik tanpa library chart (Graphics2D antialias, boundary murni,
tanpa kueri/kolom baru). Komponen adalah kelas panel top-level di
`boundary` mengikuti pola `UiPanelTransisi`, menerima data lewat konstruktor
dan tidak memanggil controller/DB:

| Komponen | Isi | Ukuran |
|---|---|---|
| `PanelDonutStatus` | Donut tiga status, mulai atas searah jarum jam Diterima → Menunggu → Ditolak; total + "Total Pendaftar" di tengah; total 0 → cincin abu kosong | `getPreferredSize` 180×180 |
| `PanelBatangAktivitas` | Bar chart horizontal tiga batang terurut menurun, label nilai di ujung kanan, skala nilai maksimum (guard 0) | tinggi = `n × 46 + 8` |
| `PanelGaugeEngagement` | Gauge busur 270° (celah di dasar), persen di tengah; `null` → "—" tanpa busur | `getPreferredSize` 200×150 |

Tata letak: baris KPI 3 kartu tetap; dua kolom grafik sebaris saat lebar
viewport ≥820px (1240×780) dan bertumpuk di bawahnya (1024×640); kartu
engagement lebar penuh dengan catatan snapshot tetap satu-satunya teks
terbungkus penuh. `adaData()` false memakai `Ui.keadaanKosong`. Setiap makna
warna selalu disertai label teks + angka (legenda/ujung batang).

Palet token di `UiKit.java` (non-teks; kontras diukur vs PUTIH `#FFFFFF`):

| Token | Nilai | Kontras vs putih | Pemakaian |
|---|---|---|---|
| `GRAFIK_DITERIMA` | `#027A48` | 5,41:1 | segmen & titik Diterima |
| `GRAFIK_MENUNGGU` | `#DC6803` | 3,49:1 | segmen & titik Menunggu Verifikasi (≥3:1 non-teks; tidak dipakai sebagai teks) |
| `GRAFIK_DITOLAK` | `#D92D20` | 4,83:1 | segmen & titik Ditolak |
| `GRAFIK_ANGGOTA` | `#175CD3` | 5,99:1 | batang Anggota |
| `GRAFIK_EVENT` | `#DC2626` | 4,83:1 | batang Event terjadwal |
| `GRAFIK_PENDAFTAR` | `#5925DC` | 7,71:1 | batang Total pendaftar |
| `GRAFIK_TRACK` | `#D0D5DD` | 1,47:1 (dekoratif) | cincin/busur latar |

Teks grafik di atas putih: `TEKS` `#101828` 17,75:1; `ABU_TEKS` `#475467`
7,69:1; `ABU_LEMBUT` `#5B6678` 5,81:1; `MERAH_TELKOM` `#DC2626` (busur gauge)
4,83:1. Semua lolos AA untuk teks normal.

Aturan capture P015 terbaik: seed tidak punya UKM dengan ketiga status >0;
UKM terkaya adalah `ukm_id = 6` (UKM Futsal): anggota 1, event 2, total
pendaftar 2 (diterima 1, menunggu 1, ditolak 0), engagement 72,50. Tangkapan
memakai akun `yoga@student.ac.id` lewat mode
`tellink.AmbangScreenshot p015 screenshots-v3-sesudah/grafik-p015`
(1240×780 dan 1024×640). Keadaan kosong `adaData()=false` tidak dapat
ditangkap dari seed tanpa mengubah data karena kesepuluh UKM punya baris
analytics (`engagement != null`).
