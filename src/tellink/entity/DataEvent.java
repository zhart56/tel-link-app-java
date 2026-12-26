package tellink.entity;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import tellink.model.Event;
import tellink.model.EventDetail;
import tellink.util.Database;

import static tellink.util.Database.p;

/**
 * Entity: DataEvent — kegiatan/event UKM (UC #4, #14; FR-05, FR-14).
 * Memuat Query #5 dan #10 dari DPPL Bab 3.
 */
public final class DataEvent {

    private DataEvent() { }

    // Query #5 — Menampilkan daftar event berdasarkan UKM (DPPL Bab 3, P006)
    private static final String SQL_EVENT_UKM =
          "SELECT *\n"
        + "FROM `event`\n"
        + "WHERE ukm_id = :ukm_id\n"
        + "ORDER BY tanggal ASC;";

    // Query #10 — Menyimpan data event UKM baru (DPPL Bab 3, FR-14, P017)
    private static final String SQL_SIMPAN =
          "INSERT INTO `event` (event_id, ukm_id, nama_event,\n"
        + "                     tanggal, lokasi, kapasitas)\n"
        + "VALUES (:event_id, :ukm_id, :nama_event,\n"
        + "        :tanggal, :lokasi, :kapasitas);";

    private static final Database.Pemeta<Event> PEMETA_EVENT = new Database.Pemeta<Event>() {
        @Override public Event dari(ResultSet rs) throws SQLException {
            return new Event(rs.getInt("event_id"), rs.getInt("ukm_id"),
                    rs.getString("nama_event"), rs.getString("tanggal"),
                    rs.getString("lokasi"), rs.getInt("kapasitas"));
        }
    };

    private static final Database.Pemeta<EventDetail> PEMETA_DETAIL =
            new Database.Pemeta<EventDetail>() {
        @Override public EventDetail dari(ResultSet rs) throws SQLException {
            return new EventDetail(rs.getInt("event_id"), rs.getInt("ukm_id"),
                    rs.getString("nama_event"), rs.getString("tanggal"), rs.getString("lokasi"),
                    rs.getInt("kapasitas"), rs.getString("nama_UKM"), rs.getString("bidang_kegiatan"));
        }
    };

    /** Query #5. */
    public static List<Event> eventUKM(int ukmId) throws SQLException {
        return Database.daftar(SQL_EVENT_UKM, p("ukm_id", ukmId), PEMETA_EVENT);
    }

    /**
     * Daftar seluruh event (P006) + penyelenggara. {@code filterUkmId}
     * bernilai null/0 berarti menampilkan semua event; selain itu event
     * difilter berdasarkan ID UKM (bukan nama, sehingga tidak ambigu).
     */
    public static List<EventDetail> semuaEvent(Integer filterUkmId) throws SQLException {
        StringBuilder sql = new StringBuilder(
              "SELECT e.*, u.nama_UKM, u.bidang_kegiatan\n"
            + "  FROM `event` e JOIN ukm u ON u.ukm_id = e.ukm_id");
        java.util.Map<String, Object> params = p();
        if (filterUkmId != null && filterUkmId.intValue() > 0) {
            sql.append(" WHERE e.ukm_id = :ukm_id");
            params.put("ukm_id", filterUkmId);
        }
        sql.append(" ORDER BY e.tanggal ASC, e.event_id ASC;");
        return Database.daftar(sql.toString(), params, PEMETA_DETAIL);
    }

    public static EventDetail detail(int eventId) throws SQLException {
        return Database.satu(
              "SELECT e.*, u.nama_UKM, u.bidang_kegiatan\n"
            + "  FROM `event` e JOIN ukm u ON u.ukm_id = e.ukm_id\n"
            + " WHERE e.event_id = :id",
            p("id", eventId), PEMETA_DETAIL);
    }

    /** Detail event yang dipastikan berada pada UKM tertentu. */
    public static EventDetail detailUntukUKM(int eventId, int ukmId) throws SQLException {
        return Database.satu(
              "SELECT e.*, u.nama_UKM, u.bidang_kegiatan\n"
            + "  FROM `event` e JOIN ukm u ON u.ukm_id = e.ukm_id\n"
            + " WHERE e.event_id = :id AND e.ukm_id = :ukm",
            p("id", eventId, "ukm", ukmId), PEMETA_DETAIL);
    }

    /** Detail event dengan lock baris untuk transaksi kapasitas/kehadiran. */
    public static EventDetail detailUntukUKM(Connection c, int eventId, int ukmId)
            throws SQLException {
        try (PreparedStatement ps = Database.siapkan(c,
                "SELECT e.*, u.nama_UKM, u.bidang_kegiatan\n"
              + "  FROM `event` e JOIN ukm u ON u.ukm_id = e.ukm_id\n"
              + " WHERE e.event_id = :id AND e.ukm_id = :ukm\n"
              + " FOR UPDATE", p("id", eventId, "ukm", ukmId));
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? PEMETA_DETAIL.dari(rs) : null;
        }
    }

    /** Query #10 — mengembalikan event_id yang baru dibuat. */
    public static int simpan(int ukmId, String nama, String tanggal, String lokasi, int kapasitas)
            throws SQLException {
        return Database.eksekusiKunci(SQL_SIMPAN,
                p("event_id", null, "ukm_id", ukmId, "nama_event", nama,
                  "tanggal", tanggal, "lokasi", lokasi, "kapasitas", Integer.valueOf(kapasitas)));
    }

    /**
     * Perbarui event hanya jika event tersebut milik UKM aktif.
     * @return jumlah baris yang berubah (0 berarti event di luar UKM).
     */
    public static int perbarui(int eventId, int ukmId, String nama, String tanggal,
                               String lokasi, int kapasitas) throws SQLException {
        return Database.eksekusi(
              "UPDATE `event`\n"
            + "   SET nama_event = :nama, tanggal = :tanggal,\n"
            + "       lokasi = :lokasi, kapasitas = :kapasitas\n"
            + " WHERE event_id = :id AND ukm_id = :ukm",
            p("id", eventId, "ukm", ukmId, "nama", nama, "tanggal", tanggal,
              "lokasi", lokasi, "kapasitas", Integer.valueOf(kapasitas)));
    }

    /** Hapus event yang scoping-nya dibatasi ke UKM aktif. */
    public static int hapus(int eventId, int ukmId) throws SQLException {
        return Database.eksekusi(
            "DELETE FROM `event` WHERE event_id = :id AND ukm_id = :ukm",
            p("id", eventId, "ukm", ukmId));
    }
}
