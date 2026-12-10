# Dokumen Perubahan Pendaftaran

## Ringkasan

Implementasi penolakan pendaftaran wajib disertai alasan, otorisasi bertingkat
berdasarkan `pengurus_ukm.admin_level`, notifikasi verifikasi yang atomik dan
idempoten, serta daftar ulang setelah penolakan tanpa menghapus histori.

### File yang diubah

- `src/tellink/model/Pendaftaran.java` — menambah `alasanPenolakan` dan
  `riwayatStatus`.
- `src/tellink/model/Pendaftar.java` — menambah `alasanPenolakan` dan
  `riwayatStatus`.
- `src/tellink/entity/DataPendaftaran.java` — membaca kolom baru, memperbaiki
  pemetaan `verified_by` NULL, validasi/verifikasi status, serta reset baris
  ditolak saat daftar ulang.
- `src/tellink/control/PendaftaranController.java` — mengizinkan formulir
  setelah status Ditolak dan mengarahkan penyimpanan ke reset baris lama.
- `src/tellink/control/VerifikasiController.java` — validasi alasan dan hak
  verifikasi, update + inbox/outbox dalam satu transaksi.
- `src/tellink/boundary/HalamanDaftarPendaftar.java` — dialog alasan saat
  menolak dan tampilan alasan pada detail P016.
- `src/tellink/boundary/HalamanStatusPendaftaran.java` — tampilan alasan serta
  tombol daftar ulang pada P005.
- `src/tellink/sesi/Sesi.java` — helper hak `Ketua`/`Pengurus`.
- `src/tellink/util/MigrasiBasisData.java` — migrasi idempoten kolom
  `alasan_penolakan`, `riwayat_status`, dan `notifikasi.kategori`.
- `src/tellink/TesPendaftaran.java` — skenolario penolakan, otorisasi,
  idempotensi notifikasi, dan daftar ulang.
- `sql/CATATAN-SKEMA.txt` — permintaan penambahan
  `pendaftaran.riwayat_status VARCHAR(255) NULL` oleh pemilik perubahan skema.

`src/tellink/entity/DataNotifikasi.java` tidak diubah sesuai pembaruan scope.

## API baru

```java
public static void DataPendaftaran.verifikasiStatus(
        int pendaftaranId, int verifikatorId, String statusBaru, String alasan)
        throws SQLException
```

```java
public static void VerifikasiController.verifikasi(
        Sesi sesi, int pendaftaranId, boolean terima, String alasan)
        throws SQLException
```

```java
public static int DataPendaftaran.simpanUlang(
        Pendaftaran sebelumnya, String kontak, String motivasi)
        throws SQLException
```

Helper sesi:

```java
public boolean bolehUbahProfil()
public boolean bolehVerifikasiPendaftaran()
public boolean bolehKelolaEvent()
```

## Perubahan basis data

- `pendaftaran.alasan_penolakan VARCHAR(255) NULL`
- `pendaftaran.riwayat_status VARCHAR(255) NULL`
- `notifikasi.kategori ENUM('Pendaftaran','Event','Sistem','Badge') NOT NULL DEFAULT 'Sistem'`

## Hasil verifikasi

- `build.bat` — kompilasi hijau, 71 berkas.
- `java -cp "out;lib/mysql-connector-j-8.0.33.jar" tellink.util.MigrasiBasisData` —
  migrasi idempoten berhasil.
- `java -cp "out;lib/mysql-connector-j-8.0.33.jar" tellink.TesPendaftaran` —
  **31/31 pemeriksaan lulus**, tanpa GAGAL; tes diulang dua kali dan data uji
  cleans up.
- `java -cp "out;lib/mysql-connector-j-8.0.33.jar" tellink.TesKoneksi` —
  **17/17 pemeriksaan lulus**.
- `java -cp "out;lib/mysql-connector-j-8.0.33.jar" tellink.TesPerbaikan` —
  **20/20 pemeriksaan lulus**. Fixture event yang "belum selesai" kini digeser
  sementara ke masa depan saat pengujian (lalu dikembalikan seperti semula),
  sehingga skenario tidak lagi bergantung pada tanggal seed.

Hasil integrasi akhir (10 Desember 2026): **17/17 + 31/31 + 20/20 + 39/39 +
22/22** pemeriksaan lulus (termasuk `TesNotifikasi`). Laporan:
`99-output/verifikasi-aplikasi/INTEGRASI-AKHIR.txt`.
