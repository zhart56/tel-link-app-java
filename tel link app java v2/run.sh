#!/usr/bin/env bash
# Jalankan aplikasi Tel-Link (setelah build.sh).
cd "$(dirname "$0")"
java -cp "out:lib/mysql-connector-j-8.0.33.jar" tellink.TelLinkApp
