package tellink.boundary;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;

import tellink.control.EventKelolaController;
import tellink.model.Event;
import tellink.model.Pendaftar;
import tellink.util.Format;

/**
 * Boundary: HalamanKelolaEvent (P017) — kelola event UKM (UC #14; FR-14):
 * tambah/edit/hapus event (Query #10), konfirmasi kehadiran anggota,
 * dan terbitkan Badge Keaktifan (FR-10).
 */
public class HalamanKelolaEvent extends Layar {

    private static final long serialVersionUID = 1L;

    private final JPanel daftarEventPanel = new JPanel();
    private final java.util.List<Event> barisData = new java.util.ArrayList<Event>();

    private final JTextField kolomNama = Ui.kolom(18);
    private final JTextField kolomTanggal = Ui.kolom(10);
    private final JLabel labelGalatTanggal = new JLabel(" ");
    private final JTextField kolomLokasi = Ui.kolom(16);
    private final JTextField kolomKapasitas = Ui.kolom(6);
    private final JLabel labelEdit = Ui.teks("Mode: tambah event baru");
    // FR-14: buat/ubah/hapus event hanya untuk Ketua & Pengurus UKM aktif.
    private final JButton tombolHapusEvent = Ui.tombolSekunder("Hapus Terpilih");
    private final JButton tombolSimpanEvent = Ui.tombol("Simpan Event");
    private final JButton tombolBaruEvent = Ui.tombolSekunder("Baru");
    private final JButton tombolBadge = Ui.tombolSekunder("Terbitkan Badge Keaktifan");
    private final JLabel labelHak = new javax.swing.JLabel(" ");
    private boolean bolehKelola;

    private final JComboBox<EventPilihan> comboKehadiran = Ui.<EventPilihan>combo();
    private final JPanel panelAnggota = new JPanel();

    /** Pilihan combo event kehadiran. */
    private static class EventPilihan {
        final int eventId;
        final String nama;

        EventPilihan(int eventId, String nama) {
            this.eventId = eventId;
            this.nama = nama;
        }

        @Override public String toString() {
            return nama;
        }
    }

    public HalamanKelolaEvent(Aplikasi app) {
        super(app, "P017", "Kelola Event UKM");

        kolomTanggal.setToolTipText("Format DD/MM/YYYY, contoh 25/12/2026");
        kolomKapasitas.setToolTipText("Jumlah peserta");
        comboKehadiran.setPreferredSize(new Dimension(220, 36));

        // ----- kiri: daftar event -----
        daftarEventPanel.setOpaque(false);
        daftarEventPanel.setLayout(new BoxLayout(daftarEventPanel, BoxLayout.Y_AXIS));

        final JPanel kiri = Ui.kartu();
        kiri.setLayout(new BoxLayout(kiri, BoxLayout.Y_AXIS));

        final JButton hapus = tombolHapusEvent;
        hapus.setFont(Ui.font(11.5f, Font.BOLD));
        hapus.setPreferredSize(new Dimension(132, 34));
        JPanel kepalaDaftar = new JPanel();
        kepalaDaftar.setOpaque(false);
        kepalaDaftar.setLayout(new BoxLayout(kepalaDaftar, BoxLayout.X_AXIS));
        kepalaDaftar.add(Ui.judul("Daftar Event UKM", 14f));
        kepalaDaftar.add(Ui.glueHorizontal());
        kepalaDaftar.add(hapus);
        kiri.add(kepalaDaftar);
        kiri.add(Box.createVerticalStrut(8));
        JScrollPane gulungDaftar = Ui.gulungBebas(daftarEventPanel);
        gulungDaftar.setAlignmentX(Component.LEFT_ALIGNMENT);
        gulungDaftar.setMinimumSize(new Dimension(120, 80));
        kiri.add(gulungDaftar);
        rataKiri(kiri);

        // ----- kanan atas: formulir event -----
        JPanel form = Ui.kartu();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.add(Ui.judul("Formulir Event", 14f));
        labelHak.setFont(Ui.font(11.5f));
        labelHak.setForeground(Ui.ABU_TEKS);
        form.add(labelHak);
        form.add(Box.createVerticalStrut(10));
        form.add(Ui.labelKecil("Nama Event *"));
        form.add(Box.createVerticalStrut(3));
        form.add(kolomNama);
        form.add(Box.createVerticalStrut(8));

        JPanel barisTanggal = new JPanel(new java.awt.GridLayout(1, 2, 10, 0));
        barisTanggal.setOpaque(false);
        barisTanggal.setAlignmentX(Component.LEFT_ALIGNMENT);
        barisTanggal.add(kolomForm("Tanggal (dd/MM/yyyy) *", kolomTanggal));
        barisTanggal.add(kolomForm("Kapasitas *", kolomKapasitas));
        form.add(barisTanggal);
        labelGalatTanggal.setFont(Ui.font(11f));
        labelGalatTanggal.setForeground(Ui.MERAH_GELAP);
        labelGalatTanggal.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(labelGalatTanggal);
        form.add(Box.createVerticalStrut(8));

        form.add(Ui.labelKecil("Lokasi *"));
        form.add(Box.createVerticalStrut(3));
        form.add(kolomLokasi);
        form.add(Box.createVerticalStrut(8));

        labelEdit.setFont(Ui.font(11.5f, Font.BOLD));
        labelEdit.setForeground(Ui.ABU_TEKS);
        form.add(labelEdit);
        form.add(Box.createVerticalStrut(10));

        JButton simpan = tombolSimpanEvent;
        JButton baru = tombolBaruEvent;
        simpan.setPreferredSize(new Dimension(150, 40));
        baru.setPreferredSize(new Dimension(96, 40));
        JPanel barisTombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        barisTombol.setOpaque(false);
        barisTombol.add(simpan);
        barisTombol.add(baru);
        form.add(barisTombol);

        // ----- kanan bawah: kehadiran + badge -----
        JPanel hadir = Ui.kartu();
        hadir.setLayout(new BoxLayout(hadir, BoxLayout.Y_AXIS));
        hadir.add(Ui.judul("Konfirmasi Kehadiran", 14f));
        hadir.add(Box.createVerticalStrut(8));
        JPanel barHadir = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        barHadir.setOpaque(false);
        barHadir.add(Ui.labelKecil("Event"));
        comboKehadiran.setMinimumSize(new Dimension(0, 36));
        barHadir.add(comboKehadiran);
        hadir.add(barHadir);
        hadir.add(Box.createVerticalStrut(8));

        panelAnggota.setOpaque(false);
        panelAnggota.setLayout(new BoxLayout(panelAnggota, BoxLayout.Y_AXIS));
        JScrollPane gulungAnggota = Ui.gulungBebas(panelAnggota);
        gulungAnggota.setAlignmentX(Component.LEFT_ALIGNMENT);
        gulungAnggota.setMinimumSize(new Dimension(120, 44));
        gulungAnggota.setMaximumSize(new Dimension(Integer.MAX_VALUE, 132));
        hadir.add(gulungAnggota);
        hadir.add(Box.createVerticalStrut(10));

        JButton tombolHadir = Ui.tombol("Konfirmasi Kehadiran");
        JButton tombolBadge = this.tombolBadge;
        tombolHadir.setAlignmentX(Component.LEFT_ALIGNMENT);
        tombolHadir.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        tombolBadge.setAlignmentX(Component.LEFT_ALIGNMENT);
        tombolBadge.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        hadir.add(tombolHadir);
        hadir.add(Box.createVerticalStrut(6));
        hadir.add(tombolBadge);

        rataKiri(form);
        rataKiri(hadir);

        // Kartu kehadiran dibungkus agar tingginya mengikuti isi (tidak
        // menyisakan ruang kosong di atas daftar anggota).
        JPanel bungkusHadir = new JPanel(new BorderLayout());
        bungkusHadir.setOpaque(false);
        bungkusHadir.add(hadir, BorderLayout.NORTH);
        JPanel kanan = new JPanel(new BorderLayout(0, 12));
        kanan.setOpaque(false);
        kanan.setPreferredSize(new Dimension(400, 10));
        kanan.add(form, BorderLayout.NORTH);
        kanan.add(bungkusHadir, BorderLayout.CENTER);

        JPanel tengah = new JPanel(new BorderLayout(12, 0));
        tengah.setBackground(Ui.ABU_LATAR);
        tengah.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        tengah.add(kiri, BorderLayout.CENTER);
        tengah.add(kanan, BorderLayout.EAST);
        add(tengah, BorderLayout.CENTER);

        // ----- aksi -----
        baru.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                resetForm();
            }
        });
        hapus.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                hapusTerpilih();
            }
        });
        simpan.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                simpanEvent();
            }
        });
        tombolHadir.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                konfirmasiKehadiran();
            }
        });
        tombolBadge.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                terbitkanBadge();
            }
        });
    }

    @Override
    public void refresh(Object arg) throws java.sql.SQLException {
        muat();
    }

    private Integer editId = null;

    /** Aktifkan/matikan tombol kelola event menurut hak sesi (FR-14). */
    private void aturHakAkses() {
        tombolSimpanEvent.setEnabled(bolehKelola);
        tombolBaruEvent.setEnabled(bolehKelola);
        tombolHapusEvent.setEnabled(bolehKelola);
        tombolBadge.setEnabled(bolehKelola);
        labelHak.setText(bolehKelola ? " "
                : "Membuat/mengubah/menghapus event hanya untuk Ketua dan "
                  + "Pengurus UKM. Anggota dapat melihat event, mengonfirmasi "
                  + "kehadiran, dan melihat statistik.");
    }

    private void muat() {
        if (!app.sesi().bolehPengurus()) {
            labelEdit.setText("Halaman ini hanya untuk Pengurus UKM.");
            bolehKelola = false;
            aturHakAkses();
            return;
        }
        bolehKelola = app.sesi().bolehKelolaEvent();
        aturHakAkses();
        daftarEventPanel.removeAll();
        daftarEventPanel.add(Ui.keadaanMemuat("Memuat kelola event..."));
        daftarEventPanel.revalidate();
        daftarEventPanel.repaint();
        TugasLatar.jalankan(null, "memuat kelola event",
                new java.util.concurrent.Callable<EventKelolaController.HasilKelola>() {
                    @Override public EventKelolaController.HasilKelola call() throws Exception {
                        return EventKelolaController.bukaKelola(app.sesi());
                    }
                },
                new TugasLatar.Hasil<EventKelolaController.HasilKelola>() {
                    @Override public void sukses(EventKelolaController.HasilKelola hasil) {
                        barisData.clear();
                        barisData.addAll(hasil.daftar);

                        daftarEventPanel.removeAll();
                        kartuTerpilih = null;
                        terpilihEvent = null;
                        if (hasil.daftar.isEmpty()) {
                            daftarEventPanel.add(Ui.keadaanKosong("Belum ada event",
                                    "Tambahkan event pertama Anda.", null, null));
                        } else {
                            for (Event e : hasil.daftar) {
                                daftarEventPanel.add(kartuEvent(e));
                                daftarEventPanel.add(Box.createVerticalStrut(8));
                            }
                        }
                        rataKiri(daftarEventPanel);

                        comboKehadiran.removeAllItems();
                        for (Event e : hasil.daftar) {
                            comboKehadiran.addItem(new EventPilihan(e.eventId, e.namaEvent));
                        }

                        panelAnggota.removeAll();
                        if (hasil.anggota.isEmpty()) {
                            JLabel l = Ui.teks("Belum ada anggota diterima pada UKM ini.");
                            l.setForeground(Ui.ABU_TEKS);
                            l.setFont(Ui.font(11.5f));
                            panelAnggota.add(l);
                        } else {
                            for (Pendaftar p : hasil.anggota) {
                                JCheckBox c = new JCheckBox(p.namaPendaftar
                                        + (p.nim == null ? "" : " (" + p.nim + ")"));
                                c.setOpaque(false);
                                c.setFont(Ui.font(12f));
                                c.setName(String.valueOf(p.userId));
                                panelAnggota.add(c);
                            }
                        }
                        daftarEventPanel.revalidate();
                        daftarEventPanel.repaint();
                        rataKiri(panelAnggota);
                        panelAnggota.revalidate();
                        panelAnggota.repaint();
                    }
                    @Override public void galat(Exception e) {
                        tangani("memuat kelola event", e);
                    }
                });
    }

    /** Kolom formulir: label kecil + input di dalam panel vertikal. */
    private static JPanel kolomForm(String teks, JTextField field) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel l = Ui.labelKecil(teks);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(l);
        p.add(Box.createVerticalStrut(3));
        p.add(field);
        return p;
    }

    /** Samakan alignment agar BoxLayout tidak menggeser isi ke kanan. */
    private static void rataKiri(java.awt.Container induk) {
        for (Component c : induk.getComponents()) {
            if (c instanceof javax.swing.JComponent) {
                ((javax.swing.JComponent) c)
                        .setAlignmentX(Component.LEFT_ALIGNMENT);
            }
            if (c instanceof java.awt.Container) {
                rataKiri((java.awt.Container) c);
            }
        }
    }

    /** Kartu satu event pada daftar. */
    private JPanel kartuEvent(final Event evt) {
        final JPanel kartu = Ui.kartu();
        kartu.setLayout(new BoxLayout(kartu, BoxLayout.Y_AXIS));
        kartu.setAlignmentX(Component.LEFT_ALIGNMENT);
        kartu.setCursor(java.awt.Cursor.getPredefinedCursor(
                java.awt.Cursor.HAND_CURSOR));
        kartu.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        JLabel nama = Ui.teks(evt.namaEvent);
        nama.setFont(Ui.font(13f, Font.BOLD));
        nama.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 4));
        kartu.add(nama);
        JLabel meta = Ui.teks(Format.tanggal(evt.tanggal) + "  ·  "
                + (evt.lokasi == null ? "-" : evt.lokasi));
        meta.setFont(Ui.font(11.5f));
        meta.setForeground(Ui.ABU_TEKS);
        meta.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 4));
        kartu.add(meta);
        JLabel kapasitas = Ui.teks("Kapasitas: " + evt.kapasitas + " peserta");
        kapasitas.setFont(Ui.font(11f));
        kapasitas.setForeground(Ui.ABU_LEMBUT);
        kapasitas.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 4));
        kartu.add(kapasitas);

        JPanel baris = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 4));
        baris.setOpaque(false);
        String status = evt.tanggal.compareTo(Format.hariIni()) < 0 ? "Selesai" : "Terjadwal";
        baris.add(Ui.chip(status, Ui.warnaStatus(status)));
        JButton edit = Ui.tombolSekunder("Edit");
        edit.setEnabled(bolehKelola);
        edit.setFont(Ui.font(11f, Font.BOLD));
        edit.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                pilih(evt, kartu);
            }
        });
        baris.add(edit);
        kartu.add(baris);

        kartu.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                pilih(evt, kartu);
            }
        });

        Dimension alami = kartu.getPreferredSize();
        kartu.setMaximumSize(new Dimension(Integer.MAX_VALUE, alami.height));
        return kartu;
    }

    /** Tandai kartu event terpilih dan isi formulirnya. */
    private void pilih(Event evt, JPanel kartu) {
        if (kartuTerpilih != null && kartuTerpilih != kartu) {
            kartuTerpilih.setBackground(Ui.PUTIH);
            kartuTerpilih.repaint();
        }
        kartuTerpilih = kartu;
        terpilihEvent = evt;
        kartu.setBackground(Ui.MERAH_LATAR);
        kartu.repaint();
        isiForm(evt);
    }

    /** Isi formulir dari event terpilih. */
    private void isiForm(Event e) {
        editId = Integer.valueOf(e.eventId);
        kolomNama.setText(e.namaEvent);
        kolomTanggal.setText(keTampilanTanggal(e.tanggal));
        kolomLokasi.setText(e.lokasi);
        kolomKapasitas.setText(String.valueOf(e.kapasitas));
        labelEdit.setText("Mode: ubah event #" + e.eventId);
    }

    /** Konversi tanggal basis data (YYYY-MM-DD) ke tampilan DD/MM/YYYY. */
    private static String keTampilanTanggal(String iso) {
        if (iso == null || iso.trim().isEmpty()) return "";
        String s = iso.trim();
        if (s.length() == 10 && s.charAt(4) == '-' && s.charAt(7) == '-') {
            return s.substring(8, 10) + "/" + s.substring(5, 7) + "/" + s.substring(0, 4);
        }
        return s;
    }

    /** Konversi input DD/MM/YYYY ke format basis data YYYY-MM-DD; null bila tidak valid. */
    private static String keFormatBasisData(String tampil) {
        if (tampil == null || tampil.trim().isEmpty()) return null;
        String s = tampil.trim();
        if (s.length() != 10 || s.charAt(2) != '/' || s.charAt(5) != '/') return null;
        String dd = s.substring(0, 2);
        String mm = s.substring(3, 5);
        String yyyy = s.substring(6, 10);
        for (int i = 0; i < dd.length(); i++) if (!Character.isDigit(dd.charAt(i))) return null;
        for (int i = 0; i < mm.length(); i++) if (!Character.isDigit(mm.charAt(i))) return null;
        for (int i = 0; i < yyyy.length(); i++) if (!Character.isDigit(yyyy.charAt(i))) return null;
        int d = Integer.parseInt(dd);
        int m = Integer.parseInt(mm);
        if (d < 1 || d > 31 || m < 1 || m > 12) return null;
        return yyyy + "-" + mm + "-" + dd;
    }

    private void resetForm() {
        editId = null;
        kolomNama.setText("");
        kolomTanggal.setText("");
        labelGalatTanggal.setText(" ");
        kolomLokasi.setText("");
        kolomKapasitas.setText("");
        labelEdit.setText("Mode: tambah event baru");
    }

    private void simpanEvent() {
        labelGalatTanggal.setText(" ");
        String tanggalSimpan = keFormatBasisData(kolomTanggal.getText().trim());
        if (tanggalSimpan == null) {
            labelGalatTanggal.setText("Tanggal harus DD/MM/YYYY yang valid.");
            return;
        }
        jalankan("menyimpan event", new Tugas() {
            @Override public void jalankan() throws Exception {
                int kapasitas = 0;
                try {
                    kapasitas = Integer.parseInt(kolomKapasitas.getText().trim());
                } catch (NumberFormatException diabaikan) { }
                String pesan = EventKelolaController.simpanEvent(app.sesi(), editId,
                        kolomNama.getText(), tanggalSimpan, kolomLokasi.getText(),
                        kapasitas);
                app.setFlash("sukses", pesan);
                resetForm();
                muat();
            }
        });
    }

    private void hapusTerpilih() {
        final Event e = terpilihEvent;
        if (e == null) {
            DialogBertema.pesanPeringatan(this, "Pilih event terlebih dahulu.");
            return;
        }
        boolean yakin = DialogBertema.konfirmasi(this,
                "Konfirmasi Hapus",
                "Hapus event \"" + e.namaEvent + "\"?",
                "Hapus", true);
        if (!yakin) return;
        jalankan("menghapus event", new Tugas() {
            @Override public void jalankan() throws Exception {
                EventKelolaController.hapusEvent(app.sesi(), e.eventId);
                app.setFlash("sukses", "Event dihapus.");
                terpilihEvent = null;
                kartuTerpilih = null;
                resetForm();
                muat();
            }
        });
    }

    /** Event yang diklik terakhir pada kartu. */
    private Event terpilihEvent;
    private JPanel kartuTerpilih;

    private void konfirmasiKehadiran() {
        if (!(comboKehadiran.getSelectedItem() instanceof EventPilihan)) return;
        final int eventId = ((EventPilihan) comboKehadiran.getSelectedItem()).eventId;
        java.util.List<Integer> hadir = new java.util.ArrayList<Integer>();
        for (java.awt.Component c : panelAnggota.getComponents()) {
            if (c instanceof JCheckBox && ((JCheckBox) c).isSelected()) {
                hadir.add(Integer.valueOf(c.getName()));
            }
        }
        if (hadir.isEmpty()) {
            DialogBertema.pesanPeringatan(this,
                    "Centang minimal satu anggota yang hadir.");
            return;
        }
        final int[] ids = new int[hadir.size()];
        for (int i = 0; i < ids.length; i++) ids[i] = hadir.get(i).intValue();
        jalankan("mengonfirmasi kehadiran", new Tugas() {
            @Override public void jalankan() throws Exception {
                String pesan = EventKelolaController.konfirmasiKehadiran(
                        app.sesi(), eventId, ids);
                app.setFlash("sukses", pesan);
                muat();
            }
        });
    }

    private void terbitkanBadge() {
        jalankan("menerbitkan badge", new Tugas() {
            @Override public void jalankan() throws Exception {
                String pesan = EventKelolaController.terbitkanBadge(app.sesi());
                app.setFlash("sukses", pesan);
            }
        });
    }
}
