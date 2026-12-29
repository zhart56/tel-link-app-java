package tellink.model;

/** Entity: baris tabel event. */
public class Event {
    public final int eventId;
    public final int ukmId;
    public final String namaEvent;
    public final String tanggal; // 'YYYY-MM-DD HH:mm:ss' (kolom DATETIME)
    public final String lokasi;
    public final int kapasitas;

    public Event(int eventId, int ukmId, String namaEvent, String tanggal,
                 String lokasi, int kapasitas) {
        this.eventId = eventId;
        this.ukmId = ukmId;
        this.namaEvent = namaEvent;
        this.tanggal = tanggal;
        this.lokasi = lokasi;
        this.kapasitas = kapasitas;
    }
}
