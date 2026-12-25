package tellink.model;

/** Entity: baris event + penyelenggara (P006/P007). */
public class EventDetail extends Event {
    public final String namaUKM;
    public final String bidangKegiatan;

    public EventDetail(int eventId, int ukmId, String namaEvent, String tanggal,
                       String lokasi, int kapasitas, String namaUKM, String bidangKegiatan) {
        super(eventId, ukmId, namaEvent, tanggal, lokasi, kapasitas);
        this.namaUKM = namaUKM;
        this.bidangKegiatan = bidangKegiatan;
    }
}
