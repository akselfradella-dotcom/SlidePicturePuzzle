package model;

public class GambarPuzzle {

    private final String id;
    private final String namaBudaya;
    private final String berkas;

    public GambarPuzzle(String id, String namaBudaya, String berkas) {
        this.id = id;
        this.namaBudaya = namaBudaya;
        this.berkas = berkas;
    }

    public String getId()         { return id; }
    public String getNamaBudaya() { return namaBudaya; }
    public String getBerkas()     { return berkas; }

    @Override
    public String toString() {
        return namaBudaya; // tampil rapi di dialog pilihan
    }
}