#!/usr/bin/env bash
# Tes koneksi basis data + seluruh kueri baca (tanpa membuka GUI),
# lalu tes alur pendaftaran UKM end-to-end (UC #2 + verifikasi FR-13),
# lalu tes render seluruh layar P002-P018, notifikasi, dan otorisasi.
cd "$(dirname "$0")"
CP="out:lib/mysql-connector-j-8.0.33.jar:lib/zxing-core.jar"
java -cp "$CP" tellink.util.MigrasiBasisData
echo
java -cp "$CP" tellink.TesKoneksi
echo
java -cp "$CP" tellink.TesPendaftaran
echo
java -cp "$CP" tellink.TesPerbaikan
echo
java -cp "$CP" tellink.TesLayar
echo
java -cp "$CP" tellink.TesNotifikasi
echo
java -cp "$CP" tellink.TesOtorisasi
