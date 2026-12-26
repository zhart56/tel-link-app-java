package tellink.control;

import java.sql.SQLException;
import java.util.List;

import tellink.entity.DataEvent;
import tellink.entity.DataPendaftaran;
import tellink.entity.DataUKM;
import tellink.model.Event;
import tellink.model.MediaSosial;
import tellink.model.Pendaftaran;
import tellink.model.UKM;

/**
 * Controller: UKMController — katalog & detail UKM (UC #1, #11; FR-02, FR-11).
 * Layar: P002 (daftar + pencarian) dan P003 (detail).
 *
 * Nama metode mengikuti pesan pada Sequence Diagram #1 (DPPL 3.1.1.4):
 * requestDaftarUKM() dan getDetailUKM(ukm_id).
 */
public final class UKMController {

    private UKMController() { }

    /** Hasil pesan requestDaftarUKM() untuk P002. */
    public static class HasilDaftarUKM {
        public final List<UKM> daftarUkm;
        public final List<String> bidangList;
        public final String kataKunci;
        public final String bidang;
        public final boolean cariAktif;

        public HasilDaftarUKM(List<UKM> daftarUkm, List<String> bidangList,
                              String kataKunci, String bidang, boolean cariAktif) {
            this.daftarUkm = daftarUkm;
            this.bidangList = bidangList;
            this.kataKunci = kataKunci;
            this.bidang = bidang;
            this.cariAktif = cariAktif;
        }
    }

    /** Hasil pesan getDetailUKM(ukm_id) untuk P003. */
    public static class DetailUKM {
        public final UKM ukm;
        public final List<MediaSosial> medsos;
        public final List<Event> agenda;
        public final Pendaftaran pendaftaranSaya; // bisa null

        public DetailUKM(UKM ukm, List<MediaSosial> medsos, List<Event> agenda,
                         Pendaftaran pendaftaranSaya) {
            this.ukm = ukm;
            this.medsos = medsos;
            this.agenda = agenda;
            this.pendaftaranSaya = pendaftaranSaya;
        }
    }

    /** Pesan "requestDaftarUKM()" — mengisi P002 (daftar + tab kategori). */
    public static HasilDaftarUKM requestDaftarUKM(String kataKunci, String bidang)
            throws SQLException {
        String q = kataKunci == null ? "" : kataKunci.trim();
        String kategori = bidang == null || bidang.isEmpty() ? "Semua" : bidang;
        List<UKM> daftarUkm = DataUKM.cariUKM(q.isEmpty() ? null : q, kategori);
        List<String> bidangList = DataUKM.daftarBidang();
        boolean cariAktif = !q.isEmpty() || !"Semua".equals(kategori);
        return new HasilDaftarUKM(daftarUkm, bidangList, q, kategori, cariAktif);
    }

    /** Pesan "getDetailUKM(ukm_id)" — mengisi P003; null bila UKM tidak ada. */
    public static DetailUKM getDetailUKM(int ukmId, Integer userId) throws SQLException {
        UKM ukm = DataUKM.detailUKM(ukmId);
        if (ukm == null) return null;
        List<MediaSosial> medsos = DataUKM.mediaSosial(ukm.ukmId);
        List<Event> agenda = DataEvent.eventUKM(ukm.ukmId);
        Pendaftaran pendaftaranSaya = userId == null ? null
                : DataPendaftaran.punyaPendaftaran(userId.intValue(), ukm.ukmId);
        return new DetailUKM(ukm, medsos, agenda, pendaftaranSaya);
    }
}
