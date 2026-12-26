package tellink.model;

/** Entity: satu hasil rekomendasi UKM (P014) — UKM + alasan kecocokan. */
public class Rekomendasi {
    public final UKM ukm;
    public final String alasan;

    public Rekomendasi(UKM ukm, String alasan) {
        this.ukm = ukm;
        this.alasan = alasan;
    }
}
