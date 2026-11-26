package tellink.model;

/** Entity: baris tabel media_sosial. */
public class MediaSosial {
    public final int mediaSosialId;
    public final int ukmId;
    public final String platform;
    public final String username;
    public final String url;

    public MediaSosial(int mediaSosialId, int ukmId, String platform, String username, String url) {
        this.mediaSosialId = mediaSosialId;
        this.ukmId = ukmId;
        this.platform = platform;
        this.username = username;
        this.url = url;
    }
}
