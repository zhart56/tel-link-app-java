#!/usr/bin/env bash
# Kompilasi seluruh sumber Tel-Link (butuh JDK 8+; javac harus ada di PATH).
set -e
cd "$(dirname "$0")"
mkdir -p out
javac -encoding UTF-8 -cp "lib/mysql-connector-j-8.0.33.jar" -d out \
  $(find src -name "*.java")
echo "Kompilasi selesai. Jalankan dengan: ./run.sh"
