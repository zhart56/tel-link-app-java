@echo off
rem Tes koneksi basis data + seluruh kueri baca (tanpa membuka GUI).
cd /d "%~dp0"
rem Terapkan migrasi aditif (kolom formulir, kehadiran, badge, outbox).
java -cp "out;lib\mysql-connector-j-8.0.33.jar;lib\zxing-core.jar" tellink.util.MigrasiBasisData
echo.
java -cp "out;lib\mysql-connector-j-8.0.33.jar;lib\zxing-core.jar" tellink.TesKoneksi
echo.
rem Tes alur pendaftaran UKM end-to-end: login -> daftar -> notifikasi -> verifikasi.
java -cp "out;lib\mysql-connector-j-8.0.33.jar;lib\zxing-core.jar" tellink.TesPendaftaran
echo.
rem Regresi perbaikan audit DPPL/SRS: OTP, filter event, otorisasi, survey, verifikasi.
java -cp "out;lib\mysql-connector-j-8.0.33.jar;lib\zxing-core.jar" tellink.TesPerbaikan
echo.
rem Tes render seluruh layar P002-P018, notifikasi, dan otorisasi.
java -cp "out;lib\mysql-connector-j-8.0.33.jar;lib\zxing-core.jar" tellink.TesLayar
echo.
rem Tes bounds/visual layout golden V3 (P001-P004 + P008/P011/P015).
java -cp "out;lib\mysql-connector-j-8.0.33.jar;lib\zxing-core.jar" tellink.TesVisualLayout
echo.
java -cp "out;lib\mysql-connector-j-8.0.33.jar;lib\zxing-core.jar" tellink.TesNotifikasi
echo.
java -cp "out;lib\mysql-connector-j-8.0.33.jar;lib\zxing-core.jar" tellink.TesOtorisasi
