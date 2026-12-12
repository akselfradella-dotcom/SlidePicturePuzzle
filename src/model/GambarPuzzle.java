package model;

public class GambarPuzzle {

    private final String id;
    private final String namaBudaya;
    private final String asalDaerah;
    private final String keterangan;
    private final String berkas;

    public GambarPuzzle(String id, String namaBudaya, String asalDaerah,
                        String keterangan, String berkas) {
        this.id = id;
        this.namaBudaya = namaBudaya;
        this.asalDaerah = asalDaerah;
        this.keterangan = keterangan;
        this.berkas = berkas;
    }

    public String getId()         { return id; }
    public String getNamaBudaya() { return namaBudaya; }
    public String getAsalDaerah() { return asalDaerah; }
    public String getKeterangan() { return keterangan; }
    public String getBerkas()     { return berkas; }

    @Override
    public String toString() {
        return namaBudaya; // tampil rapi di dialog pilihan
    }
}