package tellink.entity;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;

import tellink.model.Statistik;
import tellink.util.Database;

import static tellink.util.Database.p;

/**
 * Entity: DataStatistik — statistik aktivitas UKM (UC #7; FR-08, P015).
 * Sumber: view v_statistik_ukm (realisasi keanggotaan & event)
 *         + tabel analytics (snapshot engagement publik).
 */
public final class DataStatistik {

    private DataStatistik() { }

    public static Statistik statistikUKM(int ukmId) throws SQLException {
        // realisasi dari view v_statistik_ukm
        int jumlahAnggota = 0;
        int jumlahEvent = 0;
        try (java.sql.PreparedStatement ps = Database.siapkan(Database.koneksi(),
                "SELECT * FROM v_statistik_ukm WHERE ukm_id = :id", p("id", ukmId));
                ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                jumlahAnggota = rs.getInt("jumlah_anggota");
                jumlahEvent = rs.getInt("jumlah_event");
            }
        }

        // sebaran status pendaftaran
        int menunggu = 0, diterima = 0, ditolak = 0, total = 0;
        try (java.sql.PreparedStatement ps = Database.siapkan(Database.koneksi(),
                "SELECT\n"
              + "   SUM(status = 'Menunggu Verifikasi') AS menunggu,\n"
              + "   SUM(status = 'Diterima')             AS diterima,\n"
              + "   SUM(status = 'Ditolak')              AS ditolak,\n"
              + "   COUNT(*)                             AS total\n"
              + "   FROM pendaftaran WHERE ukm_id = :id", p("id", ukmId));
                ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                menunggu = Database.keInt(rs.getObject("menunggu"));
                diterima = Database.keInt(rs.getObject("diterima"));
                ditolak = Database.keInt(rs.getObject("ditolak"));
                total = Database.keInt(rs.getObject("total"));
            }
        }

        // snapshot engagement publik (tabel analytics)
        Double engagement = null;
        Integer snapshotAnggota = null;
        Integer snapshotEvent = null;
        try (java.sql.PreparedStatement ps = Database.siapkan(Database.koneksi(),
                "SELECT jumlah_anggota, jumlah_event, engagement FROM analytics WHERE ukm_id = :id",
                p("id", ukmId));
                ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                snapshotAnggota = Integer.valueOf(rs.getInt("jumlah_anggota"));
                snapshotEvent = Integer.valueOf(rs.getInt("jumlah_event"));
                BigDecimal e = rs.getBigDecimal("engagement");
                engagement = e == null ? null : Double.valueOf(e.doubleValue());
            }
        }

        return new Statistik(jumlahAnggota, jumlahEvent, menunggu, diterima, ditolak, total,
                engagement, snapshotAnggota, snapshotEvent);
    }
}
