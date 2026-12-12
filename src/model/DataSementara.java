package model;

import java.util.List;

/** Data sementara. Di Pertemuan 9 digantikan DAO yang membaca MySQL. */
public class DataSementara {

    // Samakan nama file dengan yang ada di paket gambar (huruf besar-kecil harus sama)
    private static final List<Tema> DAFTAR_TEMA = List.of(
            new Tema(1, "Rumah Adat", "/gambar/contoh.jpg"),
            new Tema(2, "Wayang", "/gambar/Wayang_golek.jpg"),
            new Tema(3, "Pakaian Adat", "/gambar/bajuadat_sunda.jpg"));

    // id, nama, ukuran papan, jumlah acakan, batas A (detik), batas B (detik)
    private static final List<Level> DAFTAR_LEVEL = List.of(
            new Level(1, "Mudah", 3, 20, 90, 180),
            new Level(2, "Sedang", 3, 180, 180, 360),
            new Level(3, "Sulit", 4, 80, 300, 600));

    public static List<Tema> getDaftarTema()   { return DAFTAR_TEMA; }
    public static List<Level> getDaftarLevel() { return DAFTAR_LEVEL; }
}