package tellink;

import java.awt.GraphicsEnvironment;

import javax.swing.SwingUtilities;

import tellink.boundary.HalamanLogin;
import tellink.boundary.Ui;
import tellink.sesi.Sesi;
import tellink.util.MigrasiBasisData;

/**
 * Tel-Link — Sistem Informasi Unit Kegiatan Mahasiswa (UKM) Telkom University.
 * Implementasi SRS & DPPL Tel-Link (Revisi G), versi Java (Swing + JDBC).
 *
 * Arsitektur MVC (NFR-08), sesuai identifikasi object DPPL Bab 3:
 *   Boundary  -> tellink.boundary.*  (17 layar, P001-P017)
 *   Controller-> tellink.control.*   (logika alur per use case)
 *   Entity    -> tellink.entity.*    (akses basis data, kueri DPPL Bab 3)
 */
public final class TelLinkApp {

    private TelLinkApp() { }

    public static void main(String[] args) {
        try {
            MigrasiBasisData.terapkan();
        } catch (Exception e) {
            javax.swing.JOptionPane.showMessageDialog(null,
                    "Basis data belum siap. Jalankan XAMPP/MySQL lalu impor sql/00-schema.sql dan sql/01-seed.sql (lihat sql/README.md).\n"
                    + e.getMessage(), "Tel-Link", javax.swing.JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (!GraphicsEnvironment.isHeadless()) {
            Ui.pakaiLookAndFeelSistem();
        }
        SwingUtilities.invokeLater(new Runnable() {
            @Override public void run() {
                bukaLogin();
            }
        });
    }

    /** Buka jendela login (P001); setelah berhasil masuk, buka jendela utama. */
    public static void bukaLogin() {
        final Sesi sesi = new Sesi();
        HalamanLogin login = new HalamanLogin(sesi, new Runnable() {
            @Override public void run() {
                bukaUtama(sesi);
            }
        });
        login.setVisible(true);
    }

    /** Buka jendela utama (P002-P017) untuk sesi yang sudah masuk. */
    public static void bukaUtama(Sesi sesi) {
        tellink.bingkai.BingkaiUtama utama = new tellink.bingkai.BingkaiUtama(sesi);
        utama.setVisible(true);
    }
}
