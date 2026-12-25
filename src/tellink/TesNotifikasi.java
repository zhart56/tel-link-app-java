package tellink;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import tellink.entity.DataNotifikasi;
import tellink.model.Notifikasi;
import tellink.util.Database;

import static tellink.util.Database.p;

/**
 * TesNotifikasi — regresi FR-09 untuk inbox, unread badge, hapus aman,
 * dedupe outbox, retry tanpa duplikasi, kategori, dan trigger pendaftaran.
 *
 * <p>Jalankan:
 * java -cp "out;lib/mysql-connector-j-8.0.33.jar" tellink.TesNotifikasi</p>
 */
public final class TesNotifikasi {

    private static final String EMAIL_A = "tes.notifikasi.a@student.ac.id";
    private static final String EMAIL_B = "tes.notifikasi.b@student.ac.id";
    private static final String NIM_A = "990000000001";
    private static final String NIM_B = "990000000002";

    private static int total = 0;

    private TesNotifikasi() { }

    public static void main(String[] args) {
        System.out.println("=====================================================");
        System.out.println(" Tes Notifikasi FR-09 (inbox, hapus, retry, kategori)");
        System.out.println(" Basis data: tel_link di 127.0.0.1:3306");
        System.out.println("=====================================================");
        try {
            tellink.util.MigrasiBasisData.terapkan();
            bersihkanSisa();
            jalankan();
            System.out.println();
            System.out.println("HASIL: " + total + "/" + total
                    + " pemeriksaan lulus - notifikasi terhubung basis data.");
        } catch (AssertionError e) {
            System.out.println();
            System.out.println("TES GAGAL: " + e.getMessage());
            throw e;
        } catch (Exception e) {
            e.printStackTrace();
            throw new AssertionError("Tes notifikasi berhenti karena galat: "
                    + e.getMessage(), e);
        } finally {
            try {
                bersihkanSisa();
                System.out.println("(data tes notifikasi dibersihkan)");
            } catch (Exception e) {
                System.err.println("Peringatan: data tes tidak dapat dibersihkan: "
                        + e.getMessage());
            }
        }
        System.exit(0);
    }

    private static void jalankan() throws Exception {
        int userA = buatPengguna(EMAIL_A, NIM_A, "Mahasiswa Uji Notifikasi A");
        int userB = buatPengguna(EMAIL_B, NIM_B, "Mahasiswa Uji Notifikasi B");

        // --- 1. Inbox dan badge belum dibaca ---
        int unreadAwal = DataNotifikasi.belumBaca(userA);
        cek("inbox baru dimulai tanpa notifikasi belum dibaca", unreadAwal == 0);

        DataNotifikasi.simpan(userA, "Tes Inbox", "Pesan inbox uji.", "Sistem");
        Notifikasi inbox = cariNotifikasi(userA, "Tes Inbox");
        cek("notifikasi baru masuk ke inbox user", inbox != null);
        cek("notifikasi baru menambah jumlah belum dibaca",
                DataNotifikasi.belumBaca(userA) == unreadAwal + 1);

        DataNotifikasi.tandaiBaca(userA, inbox.notifikasiId);
        cek("tandai satu notifikasi dibaca menurunkan unread",
                DataNotifikasi.belumBaca(userA) == unreadAwal);

        DataNotifikasi.simpan(userA, "Tes Unread 1", "Pesan 1.", "Sistem");
        DataNotifikasi.simpan(userA, "Tes Unread 2", "Pesan 2.", "Sistem");
        cek("dua notifikasi baru menambah dua unread",
                DataNotifikasi.belumBaca(userA) == unreadAwal + 2);
        DataNotifikasi.tandaiSemuaBaca(userA);
        cek("tandai semua dibaca menurunkan semua unread",
                DataNotifikasi.belumBaca(userA) == unreadAwal);

        // --- 2. Hapus hanya milik user ---
        DataNotifikasi.simpan(userA, "Tes Hapus A", "Milik A.", "Sistem");
        DataNotifikasi.simpan(userB, "Tes Hapus B", "Milik B.", "Sistem");
        Notifikasi hapusA = cariNotifikasi(userA, "Tes Hapus A");
        Notifikasi hapusB = cariNotifikasi(userB, "Tes Hapus B");

        DataNotifikasi.hapus(userA, hapusB.notifikasiId);
        cek("notifikasi milik user lain tidak terhapus",
                cariNotifikasi(userB, "Tes Hapus B") != null);
        DataNotifikasi.hapus(userA, hapusA.notifikasiId);
        cek("notifikasi terpilih milik user terhapus",
                cariNotifikasi(userA, "Tes Hapus A") == null);

        DataNotifikasi.simpan(userA, "Tes Hapus Semua 1", "Milik A.", "Sistem");
        DataNotifikasi.simpan(userA, "Tes Hapus Semua 2", "Milik A.", "Sistem");
        DataNotifikasi.hapusSemua(userA);
        cek("hapus semua menghapus seluruh notifikasi milik user",
                DataNotifikasi.untukUser(userA).isEmpty());
        cek("hapus semua tidak menghapus notifikasi milik user lain",
                cariNotifikasi(userB, "Tes Hapus B") != null);

        // --- 3. Dedupe outbox dengan key yang sama ---
        String dedupeKey = "tes:notifikasi:dedupe:" + System.nanoTime();
        Connection c = Database.koneksi();
        DataNotifikasi.enqueue(c, dedupeKey, userA,
                "Tes Dedupe Outbox", "Dedupe outbox uji.");
        DataNotifikasi.enqueue(c, dedupeKey, userA,
                "Tes Dedupe Outbox", "Dedupe outbox uji.");
        int jumlahOutbox = Database.angka(
                "SELECT COUNT(*) FROM notification_outbox WHERE dedupe_key = :key",
                p("key", dedupeKey));
        cek("enqueue dengan dedupe_key sama hanya menyimpan satu outbox",
                jumlahOutbox == 1);

        boolean fkTerdeteksi = false;
        try {
            DataNotifikasi.enqueue(c,
                    "tes:notifikasi:fk-invalid:" + System.nanoTime(), 999999999,
                    "Tes FK Invalid", "Penerima tidak ada.");
        } catch (SQLException e) {
            fkTerdeteksi = true;
        }
        cek("enqueue tidak menyembunyikan galat FOREIGN KEY", fkTerdeteksi);

        // --- 4. Retry PENDING dan FAILED tidak melempar atau menggandakan ---
        String pendingKey = "tes:notifikasi:pending:" + System.nanoTime();
        DataNotifikasi.enqueue(c, pendingKey, userA,
                "Tes Retry PENDING", "Retry pending uji.");
        final Throwable[] galatParalel = new Throwable[2];
        Thread retrySatu = new Thread(new Runnable() {
            @Override public void run() {
                try { DataNotifikasi.prosesRetry(3); }
                catch (Throwable t) { galatParalel[0] = t; }
            }
        });
        Thread retryDua = new Thread(new Runnable() {
            @Override public void run() {
                try { DataNotifikasi.prosesRetry(3); }
                catch (Throwable t) { galatParalel[1] = t; }
            }
        });
        retrySatu.start();
        retryDua.start();
        retrySatu.join();
        retryDua.join();
        cek("dua pemanggil retry paralel tidak membuat notifikasi ganda",
                galatParalel[0] == null && galatParalel[1] == null
                && jumlahNotifikasi(userA, "Tes Retry PENDING") == 1);
        DataNotifikasi.prosesRetry(3);
        cek("retry berikutnya tidak membuat notifikasi ganda",
                jumlahNotifikasi(userA, "Tes Retry PENDING") == 1);

        String failedKey = "tes:notifikasi:failed:" + System.nanoTime();
        DataNotifikasi.enqueue(c, failedKey, userA,
                "Tes Retry FAILED", "Retry failed uji.");
        Database.eksekusi(
                "UPDATE notification_outbox\n"
              + "   SET delivery_status = 'FAILED', attempt_count = 1,\n"
              + "       next_retry_at = CURRENT_TIMESTAMP\n"
              + " WHERE dedupe_key = :key", p("key", failedKey));
        DataNotifikasi.prosesRetry(3);
        cek("retry FAILED membuat tepat satu notifikasi",
                jumlahNotifikasi(userA, "Tes Retry FAILED") == 1);
        DataNotifikasi.prosesRetry(3);
        cek("retry FAILED berikutnya tidak menggandakan notifikasi",
                jumlahNotifikasi(userA, "Tes Retry FAILED") == 1);
        int statusFailed = Database.angka(
                "SELECT COUNT(*) FROM notification_outbox\n"
              + " WHERE dedupe_key = :key AND delivery_status = 'SENT'",
                p("key", failedKey));
        cek("outbox FAILED yang berhasil dikirim ditandai SENT", statusFailed == 1);

        // --- 5. Empat kategori kontrak tersimpan benar ---
        DataNotifikasi.simpan(userA, "Tes Kategori Pendaftaran", "Kategori 1.", "Pendaftaran");
        DataNotifikasi.simpan(userA, "Tes Kategori Event", "Kategori 2.", "Event");
        DataNotifikasi.simpan(userA, "Tes Kategori Sistem", "Kategori 3.", "Sistem");
        DataNotifikasi.simpan(userA, "Tes Kategori Badge", "Kategori 4.", "Badge");
        cek("kategori Pendaftaran tersimpan benar",
                kategori(userA, "Tes Kategori Pendaftaran").equals("Pendaftaran"));
        cek("kategori Event tersimpan benar",
                kategori(userA, "Tes Kategori Event").equals("Event"));
        cek("kategori Sistem tersimpan benar",
                kategori(userA, "Tes Kategori Sistem").equals("Sistem"));
        cek("kategori Badge tersimpan benar",
                kategori(userA, "Tes Kategori Badge").equals("Badge"));

        // --- 6. Trigger pendaftaran membuat notifikasi kategori Pendaftaran ---
        int jumlahTrigger = Database.angka(
                "SELECT COUNT(*) FROM information_schema.TRIGGERS\n"
              + " WHERE TRIGGER_SCHEMA = DATABASE()\n"
              + "   AND TRIGGER_NAME = 'trg_pendaftaran_baru'", p());
        if (jumlahTrigger > 0) {
            Database.eksekusi(
                    "INSERT INTO pendaftaran\n"
                  + "  (user_id, ukm_id, tanggal_daftar, status, kontak, motivasi)\n"
                  + "VALUES (:user_id, 1, CURRENT_DATE, 'Menunggu Verifikasi',\n"
                  + "        '081000000000', 'Motivasi trigger notifikasi uji.')",
                    p("user_id", Integer.valueOf(userA)));
            int jumlahNotifTrigger = Database.angka(
                    "SELECT COUNT(*) FROM notifikasi\n"
                  + " WHERE user_id = :user_id AND judul = 'Pendaftaran Dicatat'",
                    p("user_id", Integer.valueOf(userA)));
            cek("trigger pendaftaran membuat notifikasi 'Pendaftaran Dicatat'",
                    jumlahNotifTrigger >= 1);
        } else {
            System.out.println("  [LEWATI] trigger pendaftaran tidak tersedia di DB");
        }
    }

    /** Buat user+mahasiswa sementara agar hapusSemua tidak menyentuh data demo. */
    private static int buatPengguna(String email, String nim, String nama) throws Exception {
        int userId = Database.eksekusiKunci(
                "INSERT INTO users (email, password, name, role)\n"
              + "VALUES (:email, :password, :name, 'mahasiswa')",
                p("email", email, "password", "rahasia_tes_notifikasi", "name", nama));
        Database.eksekusi(
                "INSERT INTO mahasiswa (user_id, NIM, fakultas, angkatan)\n"
              + "VALUES (:user_id, :nim, 'Fakultas Teknik Informatika dan Telematika', 2026)",
                p("user_id", Integer.valueOf(userId), "nim", nim));
        return userId;
    }

    private static Notifikasi cariNotifikasi(int userId, String judul) throws Exception {
        List<Notifikasi> daftar = DataNotifikasi.untukUser(userId);
        for (Notifikasi n : daftar) {
            if (judul.equals(n.judul)) return n;
        }
        return null;
    }

    private static int jumlahNotifikasi(int userId, String judul) throws Exception {
        return Database.angka(
                "SELECT COUNT(*) FROM notifikasi WHERE user_id = :user_id AND judul = :judul",
                p("user_id", Integer.valueOf(userId), "judul", judul));
    }

    private static String kategori(int userId, String judul) throws Exception {
        Notifikasi n = cariNotifikasi(userId, judul);
        return n == null ? "" : n.kategori;
    }

    /** Hapus seluruh data tes, termasuk user sementara yang dibuat test. */
    private static void bersihkanSisa() throws Exception {
        Database.eksekusi(
                "DELETE FROM users WHERE email IN (:email_a, :email_b)",
                p("email_a", EMAIL_A, "email_b", EMAIL_B));
    }

    private static void cek(String nama, boolean ok) {
        total++;
        if (ok) {
            System.out.printf("  [OK] %s%n", nama);
        } else {
            System.out.printf("  [GAGAL] %s%n", nama);
            throw new AssertionError(nama);
        }
    }
}
