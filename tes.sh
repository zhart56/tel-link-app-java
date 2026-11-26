#!/usr/bin/env bash
# Tes koneksi basis data + seluruh kueri baca (tanpa membuka GUI),
# lalu tes alur pendaftaran UKM end-to-end (UC #2 + verifikasi FR-13),
# lalu tes render seluruh layar P001-P017 (lapisan boundary Swing).
cd "$(dirname "$0")"
java -cp "out:lib/mysql-connector-j-8.0.33.jar" tellink.util.MigrasiBasisData
echo
java -cp "out:lib/mysql-connector-j-8.0.33.jar" tellink.TesKoneksi
echo
java -cp "out:lib/mysql-connector-j-8.0.33.jar" tellink.TesPendaftaran
echo
java -cp "out:lib/mysql-connector-j-8.0.33.jar" tellink.TesPerbaikan
echo
java -cp "out:lib/mysql-connector-j-8.0.33.jar" tellink.TesLayar
