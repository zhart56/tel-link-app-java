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

Token final, shell gelap, dan keputusan UiKit god-class: UiKit.java tetap
god-class karena pemindahan parsial berisiko merusak referensi; façade Ui.java
hanya 12 baris. Kunci ukuran tersisa: HalamanDetailUKM (2 titik → konstanta 44),
HalamanUtamaUKM (2 titik → Integer.MAX_VALUE,34 untuk pil). Disposisi:
sebelum → sesudah tercatat di laporan §9.5.

Bukti screenshot: screenshots-v3-sesudah/ (1024×640, 1240×780, 1600×900 golden).
