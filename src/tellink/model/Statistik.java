package tellink.model;

/** Entity: hasil agregat statistik satu UKM (P015). */
public class Statistik {
    public final int jumlahAnggota;
    public final int jumlahEvent;
    public final int menunggu;
    public final int diterima;
    public final int ditolak;
    public final int totalPendaftar;
    public final Double engagement;       // tabel analytics (boleh null)
    public final Integer snapshotAnggota; // tabel analytics (boleh null)
    public final Integer snapshotEvent;   // tabel analytics (boleh null)

    public Statistik(int jumlahAnggota, int jumlahEvent, int menunggu, int diterima,
                     int ditolak, int totalPendaftar, Double engagement,
                     Integer snapshotAnggota, Integer snapshotEvent) {
        this.jumlahAnggota = jumlahAnggota;
        this.jumlahEvent = jumlahEvent;
        this.menunggu = menunggu;
        this.diterima = diterima;
        this.ditolak = ditolak;
        this.totalPendaftar = totalPendaftar;
        this.engagement = engagement;
        this.snapshotAnggota = snapshotAnggota;
        this.snapshotEvent = snapshotEvent;
    }

    /** Ada tidaknya data untuk menentukan banner "data kosong" P015. */
    public boolean adaData() {
        return totalPendaftar > 0 || jumlahEvent > 0 || engagement != null;
    }
}
