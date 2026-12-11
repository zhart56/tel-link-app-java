@echo off
rem ============================================================
rem Kompilasi seluruh sumber Tel-Link (butuh JDK 8+; javac di PATH).
rem
rem Catatan: daftar berkas sumber diserahkan ke PowerShell agar
rem path yang memuat spasi (mis. "C:\Program Files\...") tetap
rem aman. javac membaca argfile dengan garis miring terbalik
rem sebagai karakter escape, sehingga file langsung Artifact
rem lebih aman daripada argfile.
rem ============================================================
cd /d "%~dp0"
if not exist out mkdir out
powershell -NoProfile -ExecutionPolicy Bypass -Command ^
  "$files = Get-ChildItem -Path 'src' -Recurse -Filter '*.java' | ForEach-Object { $_.FullName }; " ^
  "if (-not $files) { Write-Host 'Tidak ada sumber .java'; exit 1 }; " ^
  "& javac -encoding UTF-8 -cp 'lib\mysql-connector-j-8.0.33.jar;lib\zxing-core.jar' -d 'out' @files; " ^
  "if ($LASTEXITCODE -ne 0) { Write-Host ''; Write-Host 'KOMPILASI GAGAL.'; exit 1 }; " ^
  "Write-Host ('Kompilasi selesai: ' + $files.Count + ' berkas. Jalankan dengan: run.bat')"
if errorlevel 1 exit /b 1
