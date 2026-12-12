package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import model.Pengguna;
import util.Hash;
import util.Koneksi;

public class PenggunaDAO {

    // Mengembalikan Pengguna bila cocok, atau null bila username/kata sandi salah
    public Pengguna login(String username, String kataSandi) throws SQLException {

        String sql = "SELECT id_pengguna, username, peran FROM pengguna "
                + "WHERE username = ? AND kata_sandi = ? AND aktif = 1";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, Hash.sha256(kataSandi));

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Pengguna(
                            rs.getString("id_pengguna"),
                            rs.getString("username"),
                            rs.getString("peran"));
                }
            }
        }
        return null;
    }
}