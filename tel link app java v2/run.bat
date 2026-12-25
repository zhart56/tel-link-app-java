@echo off
rem Jalankan aplikasi Tel-Link (setelah build.bat).
cd /d "%~dp0"
java -cp "out;lib\mysql-connector-j-8.0.33.jar;lib\zxing-core.jar" tellink.TelLinkApp
