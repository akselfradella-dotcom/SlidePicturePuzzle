package dao;

import java.sql.SQLException;
import model.Level;
import model.SesiPermainan;

public class UjiSesiDAO {

    public static void main(String[] args) {
        SesiDAO dao = new SesiDAO();
        Level level = new Level(1, "Level 1 - Mudah", 3, 90, 30, 45);
        SesiPermainan s = new SesiPermainan(SesiPermainan.Status.SELESAI, 25, 25, level);

        // Uji 1: data valid -> COMMIT
        try {
            System.out.println("COMMIT berhasil, id_sesi = "
                    + dao.simpan("PG02", "GB01", s));
        } catch (SQLException e) {
            System.out.println("Uji 1 gagal: " + e.getMessage());
        }

        // Uji 2: akun Guru (bukan siswa) -> ROLLBACK
        try {
            dao.simpan("PG01", "GB01", s);
        } catch (SQLException e) {
            System.out.println("ROLLBACK (siswa): " + e.getMessage());
        }

        // Uji 3: gambar tidak ada -> database menolak -> ROLLBACK
        try {
            dao.simpan("PG02", "GB99", s);
        } catch (SQLException e) {
            System.out.println("ROLLBACK (gambar): " + e.getMessage());
        }
    }
}