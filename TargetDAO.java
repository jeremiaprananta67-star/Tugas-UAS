import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Model / DAO (Data Access Object) Layer
 * Bertugas menjembatani aplikasi Java dengan database MySQL,
 * khusus untuk entitas Target (tabel bounty_list).
 */
public class TargetDAO {

    // ================= Konfigurasi Koneksi Database =================
    // Sesuaikan host, port, nama database, user, dan password sesuai environment Anda.
    private static final String URL = "jdbc:mysql://localhost:3306/bounty_db?useSSL=false&serverTimezone=Asia/Jakarta";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    // Membuka koneksi baru ke MySQL
    private Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver MySQL JDBC tidak ditemukan. Pastikan mysql-connector-j ada di classpath.", e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /**
     * Menyimpan satu data Target baru ke tabel bounty_list.
     * Menggunakan PreparedStatement untuk mencegah SQL Injection.
     * Setelah proses simpan berhasil, dicatat ke SecurityLogger (Singleton).
     */
    public boolean simpanTarget(Target t) {
        // [UAS] - Bukti Pemahaman
        // Query menggunakan PreparedStatement (placeholder "?") -> aman dari SQL Injection
        String sql = "INSERT INTO bounty_list (nama_target, harga_bounty) VALUES (?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, t.getNamaTarget());
            ps.setInt(2, t.getHargaBounty());

            int baris = ps.executeUpdate();

            if (baris > 0) {
                // Setelah data berhasil disimpan, catat aktivitas ke Security Logger (Singleton)
                SecurityLogger.getInstance().catatLog(
                        "INSERT target baru -> Nama: " + t.getNamaTarget()
                                + ", Bounty: " + t.getHargaBounty()
                );
                return true;
            }
            return false;

        } catch (SQLException e) {
            SecurityLogger.getInstance().catatLog(
                    "GAGAL INSERT target -> " + t.getNamaTarget() + " | Error: " + e.getMessage()
            );
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Mengambil seluruh data Target dari tabel bounty_list,
     * digunakan untuk me-refresh isi JTable pada MainGUI.
     */
    public List<Target> ambilSemuaTarget() {
        List<Target> daftarTarget = new ArrayList<>();
        String sql = "SELECT id, nama_target, harga_bounty FROM bounty_list ORDER BY id ASC";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Target t = new Target(
                        rs.getInt("id"),
                        rs.getString("nama_target"),
                        rs.getInt("harga_bounty")
                );
                daftarTarget.add(t);
            }

        } catch (SQLException e) {
            SecurityLogger.getInstance().catatLog("GAGAL mengambil data target | Error: " + e.getMessage());
            e.printStackTrace();
        }

        return daftarTarget;
    }
}