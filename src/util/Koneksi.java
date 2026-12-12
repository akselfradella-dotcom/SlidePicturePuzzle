package util;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import javax.swing.JOptionPane;

public class Koneksi {

    // Nama berkas yang berisi pengaturan database (di folder utama project)
    private static final String BERKAS_KONFIGURASI = "config.properties";
    private static Properties pengaturan;

    // Membaca config.properties satu kali saja, lalu diingat untuk pemanggilan berikutnya
    private static Properties muatPengaturan() throws IOException {
        if (pengaturan == null) {
            Properties p = new Properties();
            try (FileInputStream in = new FileInputStream(BERKAS_KONFIGURASI)) {
                p.load(in);
            }
            pengaturan = p;
        }
        return pengaturan;
    }

    // Method untuk menghubungkan Java ke MySQL
    // Setiap pemanggilan membuat koneksi baru; pemanggil wajib menutupnya
    public static Connection getConnection() throws SQLException {
        try {
            Properties p = muatPengaturan();
            return DriverManager.getConnection(
                    p.getProperty("db.url"),
                    p.getProperty("db.user"),
                    p.getProperty("db.password", "")
            );
        } catch (IOException e) {
            throw new SQLException("Berkas config.properties tidak dapat dibaca", e);
        }
    }

    // Pengujian koneksi
    public static void main(String[] args) {
        try (Connection conn = getConnection()) {
            JOptionPane.showMessageDialog(null, "Koneksi database berhasil!");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                    "Koneksi database gagal!\n" + e.getMessage());
        }
    }
}