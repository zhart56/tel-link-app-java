package tellink.control;

import java.sql.SQLException;
import java.util.List;

import tellink.entity.DataEvent;
import tellink.entity.DataUKM;
import tellink.model.EventDetail;
import tellink.model.UKM;

/**
 * Controller: EventController — daftar & detail event (UC #4; FR-05).
 * Layar: P006 (daftar event) dan P007 (detail event).
 */
public final class EventController {

    private EventController() { }

    /** Hasil untuk P006: daftar event + daftar UKM untuk filter. */
    public static class HasilDaftarEvent {
        public final List<EventDetail> daftarEvent;
        public final List<UKM> daftarUkm;

        public HasilDaftarEvent(List<EventDetail> daftarEvent, List<UKM> daftarUkm) {
            this.daftarEvent = daftarEvent;
            this.daftarUkm = daftarUkm;
        }
    }

    /**
     * Minta daftar event P006. {@code filterUkmId} null/0 berarti semua
     * UKM; nilai lain adalah ID UKM yang valid.
     */
    public static HasilDaftarEvent requestDaftarEvent(Integer filterUkmId) throws SQLException {
        return new HasilDaftarEvent(DataEvent.semuaEvent(filterUkmId), DataUKM.semuaUKM());
    }

    /** Detail satu event (P007); null bila tidak ditemukan. */
    public static EventDetail getDetailEvent(int eventId) throws SQLException {
        return DataEvent.detail(eventId);
    }
}
