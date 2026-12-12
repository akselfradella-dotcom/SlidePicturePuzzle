package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javax.swing.table.DefaultTableModel;

import util.Koneksi;

public class TemaDAO {

    // Mengubah hasil query menjadi model tabel untuk JTable
    private DefaultTableModel isiModel(ResultSet rs) throws SQLException {

        // Sel dibuat tidak bisa diedit langsung di tabel
        DefaultTableModel model = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int baris, int kolom) {
                return false;
            }
        };

        model.addColumn("ID Tema");
        model.addColumn("Nama Tema");
        model.addColumn("Keterangan");

        while (rs.next()) {
            model.addRow(new Object[]{
                rs.getString("id_tema"),
                rs.getString("nama_tema"),
                rs.getString("keterangan")
            });
        }
        return model;
    }

    // READ: ambil semua tema
    public DefaultTableModel tampilkan() throws SQLException {
        String sql = "SELECT id_tema, nama_tema, keterangan "
                + "FROM tema_budaya ORDER BY id_tema";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            return isiModel(rs);
        }
    }

    // SEARCH: cari berdasarkan nama atau keterangan
    public DefaultTableModel cari(String kata) throws SQLException {
        String sql = "SELECT id_tema, nama_tema, keterangan "
                + "FROM tema_budaya "
                + "WHERE nama_tema LIKE ? OR keterangan LIKE ? "
                + "ORDER BY id_tema";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String pola = "%" + kata + "%";
            ps.setString(1, pola);
            ps.setString(2, pola);

            try (ResultSet rs = ps.executeQuery()) {
                return isiModel(rs);
            }
        }
    }

    // CREATE: tambah tema baru
    public void tambah(String idTema, String namaTema, String keterangan)
            throws SQLException {
        String sql = "INSERT INTO tema_budaya "
                + "(id_tema, nama_tema, keterangan) VALUES (?, ?, ?)";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, idTema);
            ps.setString(2, namaTema);
            ps.setString(3, keterangan);
            ps.executeUpdate();
        }
    }

    // UPDATE: ubah nama dan keterangan tema
    public void ubah(String idTema, String namaTema, String keterangan)
            throws SQLException {
        String sql = "UPDATE tema_budaya "
                + "SET nama_tema = ?, keterangan = ? WHERE id_tema = ?";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, namaTema);
            ps.setString(2, keterangan);
            ps.setString(3, idTema);
            ps.executeUpdate();
        }
    }

    // DELETE: hapus tema berdasarkan ID
    public void hapus(String idTema) throws SQLException {
        String sql = "DELETE FROM tema_budaya WHERE id_tema = ?";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, idTema);
            ps.executeUpdate();
        }
    }
}