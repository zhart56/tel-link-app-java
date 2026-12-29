package tellink.control;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import tellink.entity.DataEvent;
import tellink.entity.DataKehadiran;
import tellink.entity.DataNotifikasi;
import tellink.entity.DataPendaftaran;
import tellink.model.Event;
import tellink.model.EventDetail;
import tellink.model.Pendaftar;
import tellink.model.PengurusUKM;
import tellink.sesi.Sesi;
import tellink.util.Database;
import tellink.util.GalatBisnis;

import static tellink.util.Database.p;

/**
 * Controller: EventKelolaController — kelola event UKM (UC #14; FR-14; P017).
 */
public final class EventKelolaController {

    private EventKelolaController() { }

    /** Data untuk P017: daftar event UKM aktif + anggota diterima (kandidat peserta). */
    public static class HasilKelola {
        public final PengurusUKM aktif;
        public final List<Event> daftar;
        public final List<Pendaftar> anggota;

        public HasilKelola(PengurusUKM aktif, List<Event> daftar, List<Pendaftar> anggota) {
            this.aktif = aktif;
            this.daftar = daftar;
            this.anggota = anggota;
        }
    }

    public static HasilKelola bukaKelola(Sesi sesi) throws SQLException {
        PengurusUKM aktif = DashboardController.ukmAktif(sesi);
        List<Event> daftar = DataEvent.eventUKM(aktif.ukmId);
        List<Pendaftar> anggota = DataPendaftaran.antrean(aktif.ukmId, "Diterima", "");
        return new HasilKelola(aktif, daftar, anggota);
    }

    /**
     * Simpan event baru (Query #10) atau perbarui yang lama.
     * FR-14: event baru diberi notifikasi ke Mahasiswa yang mengikuti UKM.
     */
    public static String simpanEvent(Sesi sesi, Integer editId, String nama, String tanggal,
                                     String lokasi, int kapasitas) throws SQLException {
        // FR-14: kelola event hanya untuk Ketua dan Pengurus UKM aktif.
        if (!sesi.bolehKelolaEvent()) {
            throw new GalatBisnis(
                    "Hanya Ketua atau Pengurus UKM aktif yang dapat mengelola event.");
        }
        PengurusUKM aktif = DashboardController.ukmAktif(sesi);
        String tanggalSimpan = tellink.util.Format.normalisasiDateTime(tanggal);
        if (nama == null || nama.trim().isEmpty() || tanggalSimpan == null
                || lokasi == null || lokasi.trim().isEmpty() || kapasitas <= 0) {
            throw new GalatBisnis("Nama, tanggal/jam, lokasi, dan kapasitas wajib diisi.");
        }
        final java.time.LocalDateTime waktuAcara = tellink.util.Format.keDateTime(tanggalSimpan);
        final java.time.LocalDateTime sekarang = tellink.util.Format.sekarang();
        if (editId != null) {
            EventDetail lama = DataEvent.detailUntukUKM(editId.intValue(), aktif.ukmId);
            if (lama == null) {
                throw new GalatBisnis("Event tidak ditemukan pada UKM Anda.");
            }
            java.time.LocalDateTime waktuLama = tellink.util.Format.keDateTime(lama.tanggal);
            if (waktuLama != null && !waktuLama.isAfter(sekarang)) {
                throw new GalatBisnis("Event yang sudah berlangsung tidak dapat diubah.");
            }
            int berubah = DataEvent.perbarui(editId.intValue(), aktif.ukmId,
                    nama.trim(), tanggalSimpan, lokasi.trim(), kapasitas);
            if (berubah != 1) {
                throw new GalatBisnis("Event tidak ditemukan pada UKM Anda.");
            }
            return "Event berhasil diperbarui.";
        }
        if (waktuAcara == null || !waktuAcara.isAfter(sekarang)) {
            throw new GalatBisnis("Tanggal dan jam event tidak boleh berada di masa lalu.");
        }
        DataEvent.simpan(aktif.ukmId, nama.trim(), tanggalSimpan, lokasi.trim(), kapasitas);
        List<Pendaftar> anggota = DataPendaftaran.antrean(aktif.ukmId, "Diterima", "");
        for (Pendaftar peserta : anggota) {
            DataNotifikasi.simpan(peserta.userId, "Event Baru",
                    aktif.namaUKM + " mengadakan " + nama.trim() + " pada "
                    + tellink.util.Format.waktu(tanggalSimpan)
                    + " di " + lokasi.trim() + ".", "Event");
        }
        return "Event \"" + nama.trim() + "\" tersimpan"
                + (anggota.isEmpty() ? "" : " + notifikasi terkirim ke " + anggota.size()
                + " anggota") + ".";
    }

    public static void hapusEvent(Sesi sesi, int eventId) throws SQLException {
        // FR-14: hapus event hanya untuk Ketua dan Pengurus UKM aktif.
        if (!sesi.bolehKelolaEvent()) {
            throw new GalatBisnis(
                    "Hanya Ketua atau Pengurus UKM aktif yang dapat mengelola event.");
        }
        PengurusUKM aktif = DashboardController.ukmAktif(sesi);
        EventDetail event = DataEvent.detailUntukUKM(eventId, aktif.ukmId);
        if (event == null) {
            throw new GalatBisnis("Event tidak ditemukan pada UKM Anda.");
        }
        java.time.LocalDateTime waktuEvent = tellink.util.Format.keDateTime(event.tanggal);
        if (waktuEvent != null && !waktuEvent.isAfter(tellink.util.Format.sekarang())) {
            throw new GalatBisnis("Event yang sudah berlangsung tidak dapat dihapus.");
        }
        int terhapus = DataEvent.hapus(eventId, aktif.ukmId);
        if (terhapus != 1) {
            throw new GalatBisnis("Event tidak ditemukan pada UKM Anda.");
        }
    }

    /**
     * UC #14: konfirmasi kehadiran setelah event selesai. Event, peserta,
     * kapasitas, dan seluruh pencatatan berada pada UKM aktif serta satu transaksi.
     */
    public static String konfirmasiKehadiran(Sesi sesi, int eventId, int[] userIds)
            throws SQLException {
        final PengurusUKM aktif = DashboardController.ukmAktif(sesi);
        final Set<Integer> peserta = new LinkedHashSet<Integer>();
        if (userIds != null) {
            for (int uid : userIds) {
                if (uid > 0) peserta.add(Integer.valueOf(uid));
            }
        }
        if (peserta.isEmpty()) {
            throw new GalatBisnis("Pilih minimal satu peserta yang hadir.");
        }

        // Hanya anggota dengan status Diterima pada UKM aktif yang valid.
        Set<Integer> anggotaDiterima = new LinkedHashSet<Integer>();
        for (Pendaftar p : DataPendaftaran.antrean(aktif.ukmId, "Diterima", "")) {
            anggotaDiterima.add(Integer.valueOf(p.userId));
        }
        for (Integer uid : peserta) {
            if (!anggotaDiterima.contains(uid)) {
                throw new GalatBisnis("Pengguna ini bukan anggota yang diterima pada UKM Anda.");
            }
        }

        final int[] hasil = new int[] {0, 0}; // baru, sudah
        Database.transaksi(new Database.TugasTransaksi() {
            @Override public void jalankan(Connection c) throws SQLException {
                EventDetail ev = DataEvent.detailUntukUKM(c, eventId, aktif.ukmId);
                if (ev == null) {
                    throw new GalatBisnis("Event tidak ditemukan pada UKM Anda.");
                }
                java.time.LocalDateTime waktuEvent =
                        tellink.util.Format.keDateTime(ev.tanggal);
                if (waktuEvent == null || waktuEvent.isAfter(
                        tellink.util.Format.sekarang())) {
                    throw new GalatBisnis("Event belum selesai; konfirmasi kehadiran belum dapat dilakukan.");
                }
                int kapasitas = ev.kapasitas;
                if (kapasitas <= 0) {
                    throw new GalatBisnis("Kapasitas event belum ditetapkan.");
                }
                int pesertaSekarang = DataKehadiran.jumlahPeserta(c, eventId);
                int slotBaru = 0;
                for (Integer uid : peserta) {
                    if (!DataKehadiran.sudahEfektif(c, uid.intValue(), eventId)) {
                        slotBaru++;
                    }
                }
                if (pesertaSekarang + slotBaru > kapasitas) {
                    throw new GalatBisnis("Kapasitas event tercapai. Maksimal " + kapasitas + " peserta.");
                }
                for (Integer uid : peserta) {
                    boolean baru = catatKehadiran(c, uid.intValue(), ev,
                            sesi.user().userId);
                    if (baru) hasil[0]++;
                    else hasil[1]++;
                }
            }
        });
        return "Kehadiran: " + hasil[0] + " peserta dikonfirmasi"
                + (hasil[1] > 0 ? ", " + hasil[1] + " sudah tercatat sebelumnya" : "")
                + " (kegiatan terverifikasi).";
    }

    /**
     * Catat kehadiran pada tabel kehadiran dan cerminkan sebagai sertifikat
     * portofolio. Keduanya idempoten dan dilakukan dalam transaksi yang sama.
     */
    private static boolean catatKehadiran(Connection c, int userId, EventDetail ev,
                                          int confirmedBy) throws SQLException {
        if (DataKehadiran.sudah(c, userId, ev.eventId)) return false;
        boolean baru = DataKehadiran.catat(c, userId, ev.eventId, confirmedBy);
        if (!baru) return false;
        try (PreparedStatement ps = Database.siapkan(c,
                  "INSERT INTO sertifikat (user_id, event_id, nama_sertifikat, tanggal_terbit)\n"
                + "VALUES (:u, :e, :nama, CURRENT_DATE)",
                p("u", Integer.valueOf(userId), "e", Integer.valueOf(ev.eventId),
                  "nama", "Kehadiran Terverifikasi - " + ev.namaEvent))) {
            ps.executeUpdate();
        } catch (SQLException e) {
            // Sertifikat lama mungkin sudah ada meskipun kehadiran belum
            // tercatat. Kehadiran yang baru tetap valid dan tidak duplikat.
            if (e.getErrorCode() != 1062) throw e;
        }
        return true;
    }

    /**
     * Terbitkan badge keaktifan (FR-10): minimal tiga kehadiran terverifikasi
     * dalam satu semester akademik. Penerbitan dan notifikasi bersifat
     * idempoten melalui unique key {@code badge_keaktifan}.
     */
    public static String terbitkanBadge(Sesi sesi) throws SQLException {
        // FR-10: menerbitkan badge hanya untuk Ketua dan Pengurus UKM aktif.
        if (!sesi.bolehKelolaEvent()) {
            throw new GalatBisnis(
                    "Hanya Ketua atau Pengurus UKM aktif yang dapat menerbitkan badge.");
        }
        PengurusUKM aktif = DashboardController.ukmAktif(sesi);
        java.time.LocalDate hari = java.time.LocalDate.now();
        final int tahun = hari.getMonthValue() >= 8
                ? hari.getYear() : hari.getYear() - 1;
        final int semester = hari.getMonthValue() >= 8 ? 1 : 2;
        final String mulai = tahun + "-08-01";
        final String selesai = semester == 1
                ? tahun + "-12-31" : (tahun + 1) + "-07-31";

        final List<String> namaBaru = new java.util.ArrayList<String>();
        Database.transaksi(new Database.TugasTransaksi() {
            @Override public void jalankan(Connection c) throws SQLException {
                List<DataKehadiran.PenerimaBadge> penerima =
                        DataKehadiran.penerimaBadge(c, aktif.ukmId, mulai, selesai);
                for (DataKehadiran.PenerimaBadge p : penerima) {
                    if (!DataKehadiran.terbitkan(c, p.userId, aktif.ukmId,
                            tahun, semester, sesi.user().userId)) {
                        continue;
                    }
                    DataNotifikasi.enqueue(c,
                            "badge:" + aktif.ukmId + ":" + p.userId + ":" + tahun
                                    + ":" + semester,
                            p.userId, "Badge Keaktifan Tersedia",
                            "Selamat! Anda telah mengikuti " + p.jumlah
                            + " kegiatan terverifikasi pada Semester " + semester
                            + " " + tahun + "/" + (tahun + 1)
                            + ". Badge Keaktifan dapat dilihat pada menu Sertifikat & Badge (P009).");
                    namaBaru.add(p.nama);
                }
            }
        });
        DataNotifikasi.prosesRetry(5);
        if (namaBaru.isEmpty()) {
            return "Tidak ada badge baru. Pastikan anggota memiliki minimal 3 kehadiran "
                    + "terverifikasi pada Semester " + semester + " " + tahun + "/" + (tahun + 1) + ".";
        }
        StringBuilder nama = new StringBuilder();
        for (String n : namaBaru) {
            if (nama.length() > 0) nama.append(", ");
            nama.append(n);
        }
        return "Badge Semester " + semester + " " + tahun + "/" + (tahun + 1)
                + " diterbitkan: " + nama + " (" + namaBaru.size()
                + " mahasiswa) - notifikasi terkirim.";
    }
}
