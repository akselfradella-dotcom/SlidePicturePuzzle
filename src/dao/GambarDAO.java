package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.GambarPuzzle;
import util.Koneksi;

public class GambarDAO {

    // Gambar yang berstatus aktif
    public List<GambarPuzzle> ambilAktif() throws SQLException {
        String sql = "SELECT id_gambar, nama_budaya, asal_daerah, keterangan, "
                + "berkas_gambar FROM gambar_puzzle WHERE aktif = 1 "
                + "ORDER BY id_gambar";

        List<GambarPuzzle> hasil = new ArrayList<>();
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                hasil.add(new GambarPuzzle(
                        rs.getString("id_gambar"),
                        rs.getString("nama_budaya"),
                        rs.getString("asal_daerah"),
                        rs.getString("keterangan"),
                        rs.getString("berkas_gambar")));
            }
        }
        return hasil;
    }
}