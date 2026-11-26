package tellink.util;

/**
 * Galat alur bisnis aplikasi (runtime): kredensial salah, pendaftaran
 * ganda, URL media sosial tidak valid, dsb. Pesannya dirancang untuk
 * langsung ditampilkan kepada pengguna — sama seperti versi Node.js.
 */
public class GalatBisnis extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public GalatBisnis(String pesan) {
        super(pesan);
    }
}
