package tellink.boundary;

/**
 * Façade tipis: seluruh token dan komponen desain diwarisi dari UiKit.
 * Dipertahankan agar seluruh kode lama yang memakai Ui.* tetap berfungsi.
 */
public final class Ui extends UiKit {

    private Ui() {
        super();
    }
}