package dao;

import java.sql.SQLException;

public class UjiTemaDAO {
    public static void main(String[] args) {
        TemaDAO dao = new TemaDAO();
        try {
            System.out.println("Jumlah awal     : " + dao.tampilkan().getRowCount());

            dao.tambah("T99", "Tema Uji", "Data percobaan");
            System.out.println("Setelah tambah  : " + dao.tampilkan().getRowCount());

            System.out.println("Hasil cari 'uji': " + dao.cari("uji").getRowCount());

            dao.hapus("T99");
            System.out.println("Setelah hapus   : " + dao.tampilkan().getRowCount());
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}