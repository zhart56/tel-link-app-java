"""Verifikasi menyeluruh berkas SQL Tel-Link.

Menjalankan seluruh skenario pada basis data UJI (tel_link_uji) agar
basis data pengembangan (tel_link) tidak terganggu.

Skenario:
  1. 00-schema.sql -> 01-seed.sql -> 02-seed-lengkap.sql
  2. 03-migrasi.sql dijalankan DUA KALI (idempoten)
  3. 01-seed.sql + 02-seed-lengkap.sql dijalankan DUA KALI (idempoten)
  4. Uji trigger notifikasi pendaftaran baru
  5. Uji procedure sp_verifikasi_pendaftaran (Ditolak tanpa alasan harus gagal)
  6. Uji CHECK constraint penolakan
  7. Rekap jumlah tabel/baris dan simpan ke VERIFIKASI-SQL.txt
"""
from __future__ import annotations

import pathlib
import sys
import traceback

try:
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
except Exception:  # pragma: no cover
    pass

import pymysql

DIREK = pathlib.Path(__file__).resolve().parent
sys.path.insert(0, str(DIREK))

from impor_sql import pecah_pernyataan  # noqa: E402

DB_UJI = "tel_link_uji"
AKAR = DIREK.parent
LAPORAN = DIREK / "VERIFIKASI-SQL.txt"

BARIS_LAPORAN: list[str] = []
GAGAL: list[str] = []


def catat(pesan: str) -> None:
    print(pesan)
    BARIS_LAPORAN.append(pesan)


def uji(nama: str, fn, conn):
    """Jalankan satu skenario uji."""
    try:
        hasil = fn(conn)
        catat(f"[LULUS] {nama}" + (f" -> {hasil}" if hasil else ""))
        return hasil
    except Exception as exc:  # noqa: BLE001
        catat(f"[GAGAL] {nama} -> {type(exc).__name__}: {exc}")
        GAGAL.append(f"{nama}: {exc}")
        traceback.print_exc()
        return None


def jalankan_skrip(nama: str, conn, db: str = DB_UJI) -> int:
    Path = DIREK / nama
    teks = Path.read_text(encoding="utf-8")
    teks = teks.replace(f"CREATE DATABASE IF NOT EXISTS {DB_UJI}",
                        f"CREATE DATABASE IF NOT EXISTS {DB_UJI}")
    if DB_UJI not in teks:
        teks = teks.replace("CREATE DATABASE IF NOT EXISTS tel_link",
                            f"CREATE DATABASE IF NOT EXISTS {DB_UJI}")
    teks = teks.replace("USE tel_link;", f"USE {DB_UJI};")
    stmts = pecah_pernyataan(teks)
    with conn.cursor() as cur:
        for no, stmt in enumerate(stmts, 1):
            try:
                cur.execute(stmt)
                while cur.nextset():
                    pass
            except Exception as exc:
                catat(f"    GAGAL {nama} pernyataan #{no}: {exc}")
                catat(f"    SQL: {stmt[:500]}")
                raise
    catat(f"    {nama}: {len(stmts)} pernyataan dijalankan")
    return len(stmts)


def exc_info(stmt: str) -> str:
    return stmt[:300].replace("\n", " ")


def q(konek, sql, args=None):
    with konek.cursor() as cur:
        cur.execute(sql, args) if args else cur.execute(sql)
        return cur.fetchall()


def satu(konek, sql, args=None):
    with konek.cursor() as cur:
        cur.execute(sql, args) if args else cur.execute(sql)
        baris = cur.fetchone()
        return baris[0] if baris else None


def main() -> int:
    conn = pymysql.connect(host="127.0.0.1", port=3306, user="root", password="",
                           charset="utf8mb4", autocommit=True)
    cur = conn.cursor()
    cur.execute("SELECT VERSION()")
    versi = cur.fetchone()[0]
    catat("=" * 72)
    catat("VERIFIKASI BERKAS SQL TEL-LINK")
    catat(f"Server  : {versi}")
    catat(f"DB uji  : {DB_UJI}  (DB pengembangan tel_link tidak disentuh)")
    catat("=" * 72)

    # ---------- 0. Bersihkan DB uji ----------
    cur.execute(f"DROP DATABASE IF EXISTS {DB_UJI}")
    catat(f"\n[0] Database uji {DB_UJI} dibuat ulang")

    # ---------- 1. Skema + seed ----------
    catat("\n[1] Impor skema dan data")
    uji("impor 00-schema.sql", lambda c: jalankan_skrip("00-schema.sql", c), conn)
    uji("impor 01-seed.sql", lambda c: jalankan_skrip("01-seed.sql", c), conn)
    uji("impor 02-seed-lengkap.sql", lambda c: jalankan_skrip("02-seed-lengkap.sql", c), conn)

    # ---------- 2. Struktur ----------
    catat("\n[2] Struktur basis data")

    def cek_tabel(c):
        tabel = sorted(r[0] for r in q(c, f"SHOW TABLES FROM {DB_UJI}"))
        wajib = {"users", "ukm", "mahasiswa", "pengurus_ukm", "event", "pendaftaran",
                 "media_sosial", "minat", "minat_mahasiswa", "notifikasi", "sertifikat",
                 "kehadiran", "badge_keaktifan", "notification_outbox", "analytics",
                 "survey_jawaban"}
        hilang = wajib - set(tabel)
        if hilang:
            raise AssertionError(f"tabel hilang: {sorted(hilang)}")
        return f"{len(wajib)} tabel wajib present (+view/trigger/procedure)"

    uji("16 tabel wajib ada", cek_tabel, conn)

    def cek_kolom(c):
        kolom = {r[0] for r in q(c, f"SHOW COLUMNS FROM {DB_UJI}.pendaftaran")}
        butuh = {"alasan_penolakan", "riwayat_status", "kontak", "motivasi"}
        if not butuh <= kolom:
            raise AssertionError(f"kolom pendaftaran kurang: {sorted(butuh - kolom)}")
        kat = {r[0] for r in q(c, f"SHOW COLUMNS FROM {DB_UJI}.notifikasi")}
        if "kategori" not in kat:
            raise AssertionError("notifikasi.kategori tidak ada")
        tipe = satu(c, f"SELECT DATA_TYPE FROM information_schema.COLUMNS "
                       f"WHERE TABLE_SCHEMA='{DB_UJI}' AND TABLE_NAME='notification_outbox' "
                       f"AND COLUMN_NAME='next_retry_at'")
        if tipe.lower() != "datetime":
            raise AssertionError(f"next_retry_at bertipe {tipe}, harus datetime")
        return "alasan_penolakan + riwayat_status + kategori + next_retry_at(DATETIME) OK"

    uji("kolom baru & tipe next_retry_at", cek_kolom, conn)

    # ---------- 3. Data ----------
    catat("\n[3] Data seed")

    def cek_jumlah(c):
        ekspektasi = {"users": 14, "ukm": 10, "event": 11, "pendaftaran": 10,
                      "pengurus_ukm": 12, "notifikasi": 8, "survey_jawaban": 6}
        hasil = []
        for tabel, jumlah in ekspektasi.items():
            n = satu(c, f"SELECT COUNT(*) FROM {DB_UJI}.{tabel}")
            if n != jumlah:
                raise AssertionError(f"{tabel}: {n} baris (harapan {jumlah})")
            hasil.append(f"{tabel}={n}")
        return ", ".join(hasil)

    uji("jumlah baris sesuai harapan", cek_jumlah, conn)

    def cek_penolakan(c):
        baris = q(c, f"SELECT pendaftaran_id, user_id, status, alasan_penolakan "
                     f"FROM {DB_UJI}.pendaftaran WHERE status='Ditolak'")
        if not baris:
            raise AssertionError("tidak ada pendaftaran Ditolak")
        for pid, uid, status, alasan in baris:
            if not alasan or len(alasan) < 10:
                raise AssertionError(f"pendaftaran {pid} Ditolak tanpa alasan memadai")
        notif = q(c, f"SELECT COUNT(*) FROM {DB_UJI}.notifikasi "
                     f"WHERE judul='Pendaftaran Ditolak' AND pesan LIKE '%Alasan:%'")
        if notif[0][0] < 1:
            raise AssertionError("tidak ada notifikasi Ditolak yang memuat alasan")
        return f"{len(baris)} pendaftaran Ditolak beralasan; {notif[0][0]} notifikasi Ditolak beralasan"

    uji("pendaftaran Ditolak wajib beralasan", cek_penolakan, conn)

    def cek_view(c):
        n = satu(c, f"SELECT COUNT(*) FROM {DB_UJI}.v_statistik_ukm")
        if n != 10:
            raise AssertionError(f"v_statistik_ukm berisi {n} baris (harapan 10)")
        n2 = satu(c, f"SELECT COUNT(*) FROM {DB_UJI}.v_pendaftaran_menunggu")
        return f"v_statistik_ukm={n} baris, v_pendaftaran_menunggu={n2} baris"

    uji("view pendukung terisi", cek_view, conn)

    # ---------- 4. Trigger ----------
    catat("\n[4] Trigger notifikasi pendaftaran baru")

    def cek_trigger(c):
        with c.cursor() as cur2:
            cur2.execute(f"USE {DB_UJI}")
            cur2.execute("SELECT COUNT(*) FROM notifikasi WHERE judul='Pendaftaran Dicatat'")
            sebelum = cur2.fetchone()[0]
            cur2.execute("INSERT INTO pendaftaran (user_id, ukm_id, tanggal_daftar, "
                         "status, kontak, motivasi) VALUES (2, 2, CURRENT_DATE, "
                         "'Menunggu Verifikasi', '0812-9999-0000', 'Uji trigger otomatis')")
            pid = cur2.lastrowid
            cur2.execute("SELECT COUNT(*) FROM notifikasi WHERE judul='Pendaftaran Dicatat' "
                         "AND user_id=2")
            sesudah = cur2.fetchone()[0]
            cur2.execute("DELETE FROM pendaftaran WHERE pendaftaran_id=%s", (pid,))
            if sesudah <= sebelum:
                raise AssertionError("trigger tidak membuat notifikasi")
            return f"notifikasi 'Pendaftaran Dicatat' bertambah {sesudah - sebelum}"

    uji("trigger membuat notifikasi", cek_trigger, conn)

    # ---------- 5. Procedure ----------
    catat("\n[5] Procedure sp_verifikasi_pendaftaran")

    def cek_procedure_tolak_tanpa_alasan(c):
        with c.cursor() as cur2:
            cur2.execute(f"USE {DB_UJI}")
            cur2.execute("SELECT pendaftaran_id FROM pendaftaran "
                         "WHERE status='Menunggu Verifikasi' LIMIT 1")
            baris = cur2.fetchone()
            if not baris:
                raise AssertionError("tidak ada pendaftaran pending untuk diuji")
            pid = baris[0]
            try:
                cur2.execute(f"CALL sp_verifikasi_pendaftaran(%s, 3, 'Ditolak', '')", (pid,))
            except Exception as exc:  # noqa: BLE001
                if "45000" not in str(exc) and "1644" not in str(exc):
                    raise AssertionError(f"error tak terduga: {exc}")
                cur2.execute("SELECT status FROM pendaftaran WHERE pendaftaran_id=%s", (pid,))
                status = cur2.fetchone()[0]
                if status != "Menunggu Verifikasi":
                    raise AssertionError(f"status berubah menjadi {status}")
                return f"SIGNAL tertangkap (45000); status tetap '{status}'"
            raise AssertionError("procedure menerima Ditolak tanpa alasan")

    uji("Ditolak tanpa alasan DITOLAK database", cek_procedure_tolak_tanpa_alasan, conn)

    def cek_procedure_terima_alasan(c):
        with c.cursor() as cur2:
            cur2.execute(f"USE {DB_UJI}")
            cur2.execute("SELECT pendaftaran_id FROM pendaftaran "
                         "WHERE status='Menunggu Verifikasi' LIMIT 1")
            pid = cur2.fetchone()[0]
            cur2.execute(f"CALL sp_verifikasi_pendaftaran(%s, 3, 'Ditolak', %s)",
                         (pid, "Kuota Viewing belum tersedia semester ini."))
            cur2.execute("SELECT status, alasan_penolakan, verified_by "
                         "FROM pendaftaran WHERE pendaftaran_id=%s", (pid,))
            status, alasan, ver = cur2.fetchone()
            if status != "Ditolak":
                raise AssertionError(f"status {status}")
            if not alasan or len(alasan) < 10:
                raise AssertionError(f"alasan tidak tersimpan: {alasan!r}")
            if ver != 3:
                raise AssertionError(f"verified_by {ver}")
            # Diterima harus mengosongkan alasan
            cur2.execute("INSERT INTO pendaftaran (user_id, ukm_id, tanggal_daftar, "
                         "status, kontak, motivasi) VALUES (2, 5, CURRENT_DATE, "
                         "'Menunggu Verifikasi', '0812-9999-0001', 'Uji procedure terima')")
            pid2 = cur2.lastrowid
            cur2.execute(f"CALL sp_verifikasi_pendaftaran(%s, 3, 'Diterima', NULL)", (pid2,))
            cur2.execute("SELECT status, alasan_penolakan FROM pendaftaran "
                         "WHERE pendaftaran_id=%s", (pid2,))
            status2, alasan2 = cur2.fetchone()
            cur2.execute("DELETE FROM pendaftaran WHERE pendaftaran_id=%s", (pid2,))
            if status2 != "Diterima" or alasan2 is not None:
                raise AssertionError(f"terima: status={status2} alasan={alasan2!r}")
            return f"Ditolak menyimpan alasan & verified_by=3; Diterima mengosongkan alasan"

    uji("procedure menerima alasan & mengosongkan alasan saat Diterima",
        cek_procedure_terima_alasan, conn)

    # ---------- 6. CHECK constraint ----------
    catat("\n[6] CHECK constraint chk_pendaftaran_alasan")

    def cek_check(c):
        with c.cursor() as cur2:
            cur2.execute(f"USE {DB_UJI}")
            cur2.execute("INSERT INTO pendaftaran (user_id, ukm_id, tanggal_daftar, "
                         "status, kontak, motivasi) VALUES (2, 6, CURRENT_DATE, "
                         "'Menunggu Verifikasi', '0812-9999-0002', 'Uji check constraint')")
            pid = cur2.lastrowid
            try:
                cur2.execute("UPDATE pendaftaran SET status='Ditolak' "
                             "WHERE pendaftaran_id=%s", (pid,))
            except Exception as exc:  # noqa: BLE001
                cur2.execute("DELETE FROM pendaftaran WHERE pendaftaran_id=%s", (pid,))
                if "3819" in str(exc) or "CONSTRAINT" in str(exc).upper():
                    return f"UPDATE ditolak database ({str(exc)[:90]})"
                raise AssertionError(f"error tak terduga: {exc}")
            cur2.execute("DELETE FROM pendaftaran WHERE pendaftaran_id=%s", (pid,))
            raise AssertionError("CHECK constraint tidak menolak Ditolak tanpa alasan")

    uji("UPDATE Ditolak tanpa alasan ditolak", cek_check, conn)

    # ---------- 7. Idempotensi ----------
    catat("\n[7] Idempotensi migrasi & seed")

    def cek_migrasi_dua_kali(c):
        jalankan_skrip("03-migrasi.sql", c)
        jalankan_skrip("03-migrasi.sql", c)
        return "03-migrasi.sql dua kali tanpa error"

    uji("03-migrasi.sql dua kali", cek_migrasi_dua_kali, conn)

    def cek_seed_dua_kali(c):
        sebelum = {}
        with c.cursor() as cur2:
            cur2.execute(f"USE {DB_UJI}")
            for t in ("users", "ukm", "`event`", "pendaftaran", "notifikasi",
                      "pengurus_ukm", "sertifikat", "kehadiran", "badge_keaktifan",
                      "analytics", "survey_jawaban"):
                cur2.execute(f"SELECT COUNT(*) FROM {t}")
                sebelum[t] = cur2.fetchone()[0]
        jalankan_skrip("01-seed.sql", c)
        jalankan_skrip("02-seed-lengkap.sql", c)
        selisih = []
        with c.cursor() as cur2:
            cur2.execute(f"USE {DB_UJI}")
            for t, n in sebelum.items():
                cur2.execute(f"SELECT COUNT(*) FROM {t}")
                n2 = cur2.fetchone()[0]
                if n2 != n:
                    selisih.append(f"{t}: {n}->{n2}")
        if selisih:
            raise AssertionError("jumlah baris berubah: " + ", ".join(selisih))
        return ", ".join(f"{k}={v}" for k, v in sorted(sebelum.items()))

    uji("seed diimpor ulang tidak menggandakan data", cek_seed_dua_kali, conn)

    # ---------- 8. Rekap akhir ----------
    catat("\n[8] Rekap isi basis data uji")

    def rekap(c):
        daftar = []
        with c.cursor() as cur2:
            cur2.execute(f"USE {DB_UJI}")
            cur2.execute("SHOW TABLES")
            tabel = [r[0] for r in cur2.fetchall()]
            for t in sorted(tabel):
                if t.startswith("v_"):
                    continue
                cur2.execute(f"SELECT COUNT(*) FROM `{t}`")
                daftar.append(f"{t}={cur2.fetchone()[0]}")
            cur2.execute("SHOW TRIGGERS")
            trig = [r[0] for r in cur2.fetchall()]
            cur2.execute("SHOW PROCEDURE STATUS WHERE Db=%s", (DB_UJI,))
            proc = [r[1] for r in cur2.fetchall()]
        catat("    Tabel : " + ", ".join(daftar))
        catat(f"    Trigger : {trig}")
        catat(f"    Procedure : {proc}")
        return f"{len(daftar)} tabel, {len(trig)} trigger, {len(proc)} procedure"

    uji("rekap objek", rekap, conn)

    catat("\n" + "=" * 72)
    if GAGAL:
        catat(f"HASIL: {len(GAGAL)} skenario GAGAL")
        for g in GAGAL:
            catat(f"  - {g}")
    else:
        catat("HASIL: SEMUA SKENARIO LULUS")
    catat("=" * 72)

    LAPORAN.write_text("\n".join(BARIS_LAPORAN), encoding="utf-8")
    print(f"\nLaporan: {LAPORAN}")
    conn.close()
    return 1 if GAGAL else 0


if __name__ == "__main__":
    raise SystemExit(main())
