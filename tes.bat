@echo off
rem Tes koneksi basis data + seluruh kueri baca (tanpa membuka GUI).
cd /d "%~dp0"
rem Terapkan migrasi aditif (kolom formulir, kehadiran, badge, outbox).
java -cp "out;lib\mysql-connector-j-8.0.33.jar" tellink.util.MigrasiBasisData
echo.
java -cp "out;lib\mysql-connector-j-8.0.33.jar" tellink.TesKoneksi
echo.
rem Tes alur pendaftaran UKM end-to-end: login -> daftar -> notifikasi -> verifikasi.
java -cp "out;lib\mysql-connector-j-8.0.33.jar" tellink.TesPendaftaran
echo.
rem Regresi blocker P0/P1: OTP, filter event, otorisasi, survey, verifikasi.
java -cp "out;lib\mysql-connector-j-8.0.33.jar" tellink.TesPerbaikan
echo.
rem Tes render seluruh layar P001-P017 (lapisan boundary Swing).
java -cp "out;lib\mysql-connector-j-8.0.33.jar" tellink.TesLayar
