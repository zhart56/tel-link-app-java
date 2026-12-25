package tellink.boundary;

import java.awt.Component;
import java.awt.Cursor;
import java.util.concurrent.Callable;

import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;

/**
 * Helper tugas latar: menjalankan Callable di background thread (bukan EDT),
 * mengunci komponen pemicu, dan menangani sukses / GalatBisnis / galat umum
 * pada EDT. Menggantikan panggilan DB langsung di EDT.
 */
public final class TugasLatar {

    public interface Hasil<T> {
        void sukses(T nilai);
        void galat(Exception e);
    }

    private TugasLatar() { }

    public static <T> void jalankan(final Component pemicu, final String pesanMemuat,
            final Callable<T> kerja, final Hasil<T> hasil) {
        if (pemicu != null) pemicu.setEnabled(false);
        final java.awt.Container root = (pemicu == null) ? null
                : (pemicu instanceof javax.swing.JComponent
                        ? ((javax.swing.JComponent) pemicu).getTopLevelAncestor()
                        : pemicu.getParent());
        if (root != null) root.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

        SwingWorker<T, Void> worker = new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return kerja.call();
            }

            @Override
            protected void done() {
                if (pemicu != null) pemicu.setEnabled(true);
                if (root != null) root.setCursor(Cursor.getDefaultCursor());
                try {
                    T nilai = get();
                    if (hasil != null) hasil.sukses(nilai);
                } catch (Exception e) {
                    Throwable c = e;
                    if (c instanceof java.util.concurrent.ExecutionException && c.getCause() != null) {
                        c = c.getCause();
                    }
                    final Exception ex = (c instanceof Exception) ? (Exception) c : new Exception(c);
                    if (hasil != null) hasil.galat(ex);
                }
            }
        };
        worker.execute();
    }
}
