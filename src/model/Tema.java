package model;

public class Tema {

    private final int id;
    private final String nama;
    private final String lokasiGambar;

    public Tema(int id, String nama, String lokasiGambar) {
        this.id = id;
        this.nama = nama;
        this.lokasiGambar = lokasiGambar;
    }

    public int getId()              { return id; }
    public String getNama()         { return nama; }
    public String getLokasiGambar() { return lokasiGambar; }

    @Override
    public String toString() {
        return nama;
    }
}