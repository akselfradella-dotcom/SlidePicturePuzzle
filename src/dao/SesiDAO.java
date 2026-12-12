package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.swing.table.DefaultTableModel;

import model.SesiPermainan;
import util.Koneksi;

public class SesiDAO {

    // Menyimpan satu sesi permainan sebagai SATU transaksi.
    // Mengembalikan id_sesi yang tersimpan.
    public String simpan(String idPengguna, String idGambar,
                         SesiPermainan sesi) throws SQLException {

        String sqlSiswa = "SELECT id_siswa FROM siswa WHERE id_pengguna = ?";
        String sqlSesi = "INSERT INTO sesi_permainan "
                + "(id_sesi, id_siswa, id_gambar, id_level, waktu_mulai, "
                + "durasi_detik, jumlah_langkah, predikat, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = Koneksi.getConnection()) {

            conn.setAutoCommit(false); // transaksi dimulai
            try {
                // Langkah 1: cari siswa dari akun yang login
                String idSiswa;
                try (PreparedStatement ps = conn.prepareStatement(sqlSiswa)) {
                    ps.setString(1, idPengguna);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException(
                                    "Akun ini tidak terdaftar sebagai siswa.");
                        }
                        idSiswa = rs.getString("id_siswa");
                    }
                }

                // Langkah 2: simpan sesi permainan
                String idSesi = "S" + LocalDateTime.now()
                        .format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"));
                LocalDateTime mulai =
                        sesi.getWaktuSelesai().minusSeconds(sesi.getDetik());
                String kode = kodePredikat(sesi.getPredikat());

                try (PreparedStatement ps = conn.prepareStatement(sqlSesi)) {
                    ps.setString(1, idSesi);
                    ps.setString(2, idSiswa);
                    ps.setString(3, idGambar);
                    ps.setInt(4, sesi.getLevel().getId());
                    ps.setTimestamp(5, Timestamp.valueOf(mulai));
                    ps.setInt(6, sesi.getDetik());
                    ps.setInt(7, sesi.getLangkah());
                    if (kode == null) {
                        ps.setNull(8, Types.VARCHAR);
                    } else {
                        ps.setString(8, kode);
                    }
                    ps.setString(9, sesi.getStatus() == SesiPermainan.Status.SELESAI
                            ? "Selesai" : "Menyerah");
                    ps.executeUpdate();
                }

                conn.commit(); // semua langkah berhasil -> simpan permanen
                return idSesi;

            } catch (SQLException | RuntimeException ex) {
                conn.rollback(); // ada langkah gagal -> batalkan semuanya
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    // Riwayat SEMUA siswa (untuk Guru)
    public DefaultTableModel tampilkan() throws SQLException {
        return ambilRiwayat(null);
    }

    // Riwayat milik satu akun saja (untuk Siswa)
    public DefaultTableModel tampilkanMilik(String idPengguna) throws SQLException {
        return ambilRiwayat(idPengguna);
    }

    // Menggabungkan 4 tabel dengan JOIN; bila idPengguna diisi, disaring miliknya saja
    private DefaultTableModel ambilRiwayat(String idPengguna) throws SQLException {

        // Sel tabel tidak bisa diedit langsung
        DefaultTableModel model = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int baris, int kolom) {
                return false;
            }
        };

        model.addColumn("ID Sesi");
        model.addColumn("Nama Siswa");
        model.addColumn("Gambar");
        model.addColumn("Level");
        model.addColumn("Status");
        model.addColumn("Waktu (Detik)");
        model.addColumn("Langkah");
        model.addColumn("Predikat");
        model.addColumn("Waktu Mulai");

        String sql = "SELECT s.id_sesi, si.nama_siswa, g.nama_budaya, "
                + "l.nama_level, s.status, s.durasi_detik, s.jumlah_langkah, "
                + "s.predikat, s.waktu_mulai "
                + "FROM sesi_permainan s "
                + "JOIN siswa si ON s.id_siswa = si.id_siswa "
                + "JOIN gambar_puzzle g ON s.id_gambar = g.id_gambar "
                + "JOIN `level` l ON s.id_level = l.id_level "
                + (idPengguna == null ? "" : "WHERE si.id_pengguna = ? ")
                + "ORDER BY s.waktu_mulai DESC";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (idPengguna != null) {
                ps.setString(1, idPengguna);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String predikat = rs.getString("predikat");
                    model.addRow(new Object[]{
                        rs.getString("id_sesi"),
                        rs.getString("nama_siswa"),
                        rs.getString("nama_budaya"),
                        rs.getString("nama_level"),
                        rs.getString("status"),
                        rs.getInt("durasi_detik"),
                        rs.getInt("jumlah_langkah"),
                        predikat == null ? "-" : predikat,
                        rs.getTimestamp("waktu_mulai")
                    });
                }
            }
        }
        return model;
    }

    // Predikat A/B/C disimpan apa adanya; "-" (menyerah) menjadi NULL
    private String kodePredikat(String predikat) {
        switch (predikat) {
            case "A":
            case "B":
            case "C":
                return predikat;
            default:
                return null;
        }
    }
}