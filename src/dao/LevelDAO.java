package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.Level;
import util.Koneksi;

public class LevelDAO {

    public List<Level> ambilSemua() throws SQLException {
        String sql = "SELECT id_level, nama_level, ukuran_kisi, "
                + "batas_waktu_a, batas_waktu_b FROM `level` ORDER BY id_level";

        List<Level> hasil = new ArrayList<>();
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int ukuran = rs.getInt("ukuran_kisi");
                hasil.add(new Level(
                        rs.getInt("id_level"),
                        rs.getString("nama_level"),
                        ukuran,
                        ukuran * ukuran * 10, // jumlah acakan: tidak ada di database, nilai bawaan
                        rs.getInt("batas_waktu_a"),
                        rs.getInt("batas_waktu_b")));
            }
        }
        return hasil;
    }
}