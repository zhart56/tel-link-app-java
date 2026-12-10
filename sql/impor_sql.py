"""Importer SQL Tel-Link.

Menjalankan file .sql ke MySQL/MariaDB dengan dukungan:
  - blok DELIMITER // ... DELIMITER ;
  - komentar -- dan /* */
  - banyak pernyataan dalam satu file

Pakai:
  python sql/impor_sql.py sql/00-schema.sql sql/01-seed.sql
  python sql/impor_sql.py --reset           # 00-schema.sql + 01-seed.sql
"""
from __future__ import annotations

import pathlib
import sys

import pymysql

BASE = pathlib.Path(__file__).resolve().parent
AKAR = BASE.parent


def baca_koneksi() -> dict:
    """Baca db.properties di root repo (fallback ke bawaan XAMPP)."""
    bawaan = dict(host="127.0.0.1", port=3306, user="root", password="",
                  database="tel_link")
    berkas = AKAR / "db.properties"
    if not berkas.exists():
        return bawaan
    for baris in berkas.read_text(encoding="utf-8").splitlines():
        baris = baris.strip()
        if not baris or baris.startswith("#") or "=" not in baris:
            continue
        kunci, nilai = baris.split("=", 1)
        kunci = kunci.strip().replace("db.", "", 1)
        if kunci == "port":
            bawaan["port"] = int(nilai.strip())
        elif kunci in bawaan:
            bawaan[kunci] = nilai.strip()
    return bawaan


KONEKSI = baca_koneksi()


def pecah_pernyataan(teks: str):
    """Pecah teks SQL menjadi daftar pernyataan, honour DELIMITER."""
    hasil = []
    delimiter = ";"
    buf = []
    i = 0
    n = len(teks)
    while i < n:
        baris_akhir = False
        # cek awal baris untuk delimiter directives
        if i == 0 or teks[i - 1] == "\n":
            j = teks.find("\n", i)
            baris = teks[i:j if j != -1 else n].strip()
            atas = baris.upper()
            if atas.startswith("DELIMITER "):
                delimiter = baris.split(None, 1)[1].strip()
                i = (j + 1) if j != -1 else n
                continue
        c = teks[i]
        if c == "-" and i + 1 < n and teks[i + 1] == "-":
            j = teks.find("\n", i)
            i = (j + 1) if j != -1 else n
            continue
        if c == "#":
            j = teks.find("\n", i)
            i = (j + 1) if j != -1 else n
            continue
        if c == "/" and i + 1 < n and teks[i + 1] == "*":
            j = teks.find("*/", i + 2)
            i = (j + 2) if j != -1 else n
            continue
        if c in ("'", '"', "`"):
            kutip = c
            buf.append(c)
            i += 1
            while i < n:
                buf.append(teks[i])
                if teks[i] == "\\" and i + 1 < n:
                    i += 1
                    buf.append(teks[i])
                    i += 1
                    continue
                if teks[i] == kutip:
                    if i + 1 < n and teks[i + 1] == kutip:
                        buf.append(teks[i + 1])
                        i += 2
                        continue
                    i += 1
                    break
                i += 1
            continue
        if teks.startswith(delimiter, i):
            stmt = "".join(buf).strip()
            if stmt:
                hasil.append(stmt)
            buf = []
            i += len(delimiter)
            continue
        buf.append(c)
        i += 1
        baris_akhir = c == "\n"
    sisa = "".join(buf).strip()
    if sisa:
        hasil.append(sisa)
    return hasil


def jalankan(path: pathlib.Path, conn):
    teks = path.read_text(encoding="utf-8")
    stmts = pecah_pernyataan(teks)
    print(f"  {path.name}: {len(stmts)} pernyataan")
    with conn.cursor() as cur:
        for no, stmt in enumerate(stmts, 1):
            try:
                cur.execute(stmt)
                while cur.nextset():
                    pass
            except Exception as exc:  # noqa: BLE001
                print(f"  GAGAL pada pernyataan #{no}: {exc}")
                print("  SQL:", stmt[:400].replace("\n", " "))
                raise
    print(f"  {path.name}: OK")


def main(argv):
    conn = pymysql.connect(
        host=KONEKSI["host"], port=KONEKSI["port"], user=KONEKSI["user"],
        password=KONEKSI["password"], charset="utf8mb4", autocommit=True,
    )
    with conn.cursor() as cur:
        cur.execute("SELECT VERSION()")
        print("Server:", cur.fetchone()[0])
    files = []
    for arg in argv:
        if arg == "--reset":
            files += [BASE / "00-schema.sql", BASE / "01-seed.sql"]
        else:
            files.append(pathlib.Path(arg))
    for f in files:
        if not f.exists():
            print(f"Tidak ditemukan: {f}")
            return 2
    for f in files:
        print(f"Mengimpor {f} ...")
        jalankan(f, conn)
    print("Selesai.")
    conn.close()
    return 0


if __name__ == "__main__":
    raise SystemExit(main(sys.argv[1:]))
