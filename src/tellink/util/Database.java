package tellink.util;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Lapisan ENTITY (utilitas) — koneksi basis data via JDBC.
 *
 * Mendukung placeholder bernama ":param" persis seperti sintaks kueri
 * pada DPPL Tel-Link Bab 3 (contoh: WHERE ukm_id = :ukm_id).
 * Nilai dikirim melalui PreparedStatement (aman dari SQL injection).
 *
 * Konfigurasi dibaca dari berkas db.properties di folder kerja
 * (nilai bawaan mengikuti XAMPP: root tanpa sandi, port 3306).
 */
public final class Database {

    private static final String HOST_BAWAAN = "127.0.0.1";
    private static final String PORT_BAWAAN = "3306";
    private static final String USER_BAWAAN = "root";
    private static final String SANDI_BAWAAN = "";
    private static final String DB_BAWAAN = "tel_link";

    /** Pola placeholder bernama: huruf/underscore lalu huruf/angka/underscore. */
    private static final Pattern POLA_PARAM = Pattern.compile(":([A-Za-z_][A-Za-z0-9_]*)");

    private static Connection koneksi;

    private Database() { }

    /** Antarmuka pemeta baris ResultSet -> objek model (dipakai lewat lambda). */
    public interface Pemeta<T> {
        T dari(ResultSet rs) throws SQLException;
    }

    /** Antarmuka isi transaksi (dipakai Database.transaksi). */
    public interface TugasTransaksi {
        void jalankan(Connection c) throws SQLException;
    }

    /** Koneksi tunggal; dibuat ulang otomatis bila terputus. */
    public static synchronized Connection koneksi() throws SQLException {
        if (koneksi != null) {
            try {
                if (!koneksi.isClosed() && koneksi.isValid(2)) return koneksi;
            } catch (SQLException terputus) {
                cobaTutup();
            }
        }
        Properties cfg = muatKonfigurasi();
        String url = "jdbc:mysql://" + cfg.getProperty("db.host") + ":" + cfg.getProperty("db.port")
                + "/" + cfg.getProperty("db.name")
                + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta&characterEncoding=UTF-8";
        koneksi = DriverManager.getConnection(url, cfg.getProperty("db.user"), cfg.getProperty("db.password"));
        return koneksi;
    }

    private static Properties muatKonfigurasi() {
        Properties cfg = new Properties();
        cfg.setProperty("db.host", HOST_BAWAAN);
        cfg.setProperty("db.port", PORT_BAWAAN);
        cfg.setProperty("db.user", USER_BAWAAN);
        cfg.setProperty("db.password", SANDI_BAWAAN);
        cfg.setProperty("db.name", DB_BAWAAN);
        try (InputStream masuk = new FileInputStream("db.properties")) {
            cfg.load(masuk); // nilai di db.properties menimpa nilai bawaan
        } catch (IOException tidakAdaBerkas) {
            // tidak wajib: nilai bawaan sudah sesuai XAMPP
        }
        return cfg;
    }

    /**
     * Ubah ":nama" menjadi "?" dan kumpulkan nilainya sesuai urutan,
     * lalu ikat ke PreparedStatement. Placeholder yang tidak ada di
     * params dibiarkan apa adanya (perilaku sama dengan versi Node.js).
     */
    public static PreparedStatement siapkan(Connection c, String sql, Map<String, Object> params)
            throws SQLException {
        return ikat(c.prepareStatement(gantiPlaceholder(sql, params)), sql, params);
    }

    /** Sama seperti siapkan, tetapi meminta kunci otomatis (auto increment). */
    public static PreparedStatement siapkanKunci(Connection c, String sql, Map<String, Object> params)
            throws SQLException {
        return ikat(c.prepareStatement(gantiPlaceholder(sql, params), Statement.RETURN_GENERATED_KEYS),
                sql, params);
    }

    private static String gantiPlaceholder(String sql, Map<String, Object> params) {
        Matcher m = POLA_PARAM.matcher(sql);
        StringBuffer keluar = new StringBuffer();
        while (m.find()) {
            String nama = m.group(1);
            if (params != null && params.containsKey(nama)) {
                m.appendReplacement(keluar, "?");
            } else {
                m.appendReplacement(keluar, Matcher.quoteReplacement(m.group(0)));
            }
        }
        m.appendTail(keluar);
        return keluar.toString();
    }

    private static List<Object> urutanPlaceholder(String sql, Map<String, Object> params) {
        List<Object> urutan = new ArrayList<Object>();
        if (params == null) return urutan;
        Matcher m = POLA_PARAM.matcher(sql);
        while (m.find()) {
            String nama = m.group(1);
            if (params.containsKey(nama)) urutan.add(params.get(nama));
        }
        return urutan;
    }

    private static PreparedStatement ikat(PreparedStatement ps, String sql, Map<String, Object> params)
            throws SQLException {
        List<Object> urutan = urutanPlaceholder(sql, params);
        for (int i = 0; i < urutan.size(); i++) {
            Object nilai = urutan.get(i);
            if (nilai == null) ps.setNull(i + 1, Types.NULL);
            else ps.setObject(i + 1, nilai);
        }
        return ps;
    }

    /** Bantu bangun peta parameter ringkas: Database.p("ukm_id", 1, "status", "Aktif"). */
    public static Map<String, Object> p(Object... pasangan) {
        Map<String, Object> m = new LinkedHashMap<String, Object>();
        for (int i = 0; i + 1 < pasangan.length; i += 2) {
            m.put(String.valueOf(pasangan[i]), pasangan[i + 1]);
        }
        return m;
    }

    /** Kueri SELECT yang mengembalikan banyak baris -> List model. */
    public static <T> List<T> daftar(String sql, Map<String, Object> params, Pemeta<T> pemeta)
            throws SQLException {
        List<T> hasil = new ArrayList<T>();
        try (PreparedStatement ps = siapkan(koneksi(), sql, params); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) hasil.add(pemeta.dari(rs));
        }
        return hasil;
    }

    /** Kueri SELECT satu baris -> model, atau null bila kosong. */
    public static <T> T satu(String sql, Map<String, Object> params, Pemeta<T> pemeta)
            throws SQLException {
        try (PreparedStatement ps = siapkan(koneksi(), sql, params); ResultSet rs = ps.executeQuery()) {
            return rs.next() ? pemeta.dari(rs) : null;
        }
    }

    /** Kueri scalar agregat (COUNT/SUM) -> int. */
    public static int angka(String sql, Map<String, Object> params) throws SQLException {
        try (PreparedStatement ps = siapkan(koneksi(), sql, params); ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                Object v = rs.getObject(1);
                return v == null ? 0 : ((Number) v).intValue();
            }
        }
        return 0;
    }

    /** INSERT/UPDATE/DELETE -> jumlah baris terpengaruh. */
    public static int eksekusi(String sql, Map<String, Object> params) throws SQLException {
        try (PreparedStatement ps = siapkan(koneksi(), sql, params)) {
            return ps.executeUpdate();
        }
    }

    /** INSERT/UPDATE/DELETE pada connection transaksi tertentu. */
    public static int eksekusi(Connection c, String sql, Map<String, Object> params)
            throws SQLException {
        try (PreparedStatement ps = siapkan(c, sql, params)) {
            return ps.executeUpdate();
        }
    }

    /** INSERT yang mengembalikan kunci otomatis (auto increment), atau -1. */
    public static int eksekusiKunci(String sql, Map<String, Object> params) throws SQLException {
        Connection c = koneksi();
        PreparedStatement ps = siapkanKunci(c, sql, params);
        try {
            ps.executeUpdate();
            try (ResultSet kunci = ps.getGeneratedKeys()) {
                if (kunci.next()) return kunci.getInt(1);
            }
        } finally {
            ps.close();
        }
        return -1;
    }

    /** Transaksi sederhana: setAutoCommit(false) -> jalankan -> commit/rollback. */
    public static void transaksi(TugasTransaksi tugas) throws SQLException {
        Connection c = koneksi();
        boolean lama = c.getAutoCommit();
        c.setAutoCommit(false);
        try {
            tugas.jalankan(c);
            c.commit();
        } catch (SQLException e) {
            c.rollback();
            throw e;
        } catch (RuntimeException e) {
            c.rollback();
            throw e;
        } finally {
            c.setAutoCommit(lama);
        }
    }

    /** Ubah nilai kolom agregat (Long/BigDecimal/Integer) menjadi int. */
    public static int keInt(Object v) {
        return v == null ? 0 : ((Number) v).intValue();
    }

    /**
     * Baca kolom teks yang mungkin tidak ada pada hasil kueri (mis. Query #1
     * tidak memuat deskripsi/kontak). Mengembalikan null bila kolom absen —
     * mengikuti perilaku baris longgar pada versi Node.js.
     */
    public static String teksOpsional(ResultSet rs, String kolom) throws SQLException {
        ResultSetMetaData md = rs.getMetaData();
        for (int i = 1; i <= md.getColumnCount(); i++) {
            if (kolom.equalsIgnoreCase(md.getColumnLabel(i))) {
                return rs.getString(kolom);
            }
        }
        return null;
    }

    private static void cobaTutup() {
        try { if (koneksi != null) koneksi.close(); } catch (SQLException diabaikan) { }
        koneksi = null;
    }
}
