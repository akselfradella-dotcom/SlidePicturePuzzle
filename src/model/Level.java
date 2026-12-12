package model;

public class Level {

    private final int id;
    private final String nama;
    private final int ukuranPapan;
    private final int jumlahAcakan;
    private final int batasA; // detik
    private final int batasB; // detik

    public Level(int id, String nama, int ukuranPapan, int jumlahAcakan,
                 int batasA, int batasB) {
        this.id = id;
        this.nama = nama;
        this.ukuranPapan = ukuranPapan;
        this.jumlahAcakan = jumlahAcakan;
        this.batasA = batasA;
        this.batasB = batasB;
    }

    public String predikat(int detik) {
        if (detik <= batasA) return "A";
        if (detik <= batasB) return "B";
        return "C";
    }

    public int getId()           { return id; }
    public String getNama()      { return nama; }
    public int getUkuranPapan()  { return ukuranPapan; }
    public int getJumlahAcakan() { return jumlahAcakan; }
    public int getBatasA()       { return batasA; }
    public int getBatasB()       { return batasB; }

    @Override
    public String toString() {
        return nama; // supaya tampil rapi di JComboBox nanti
    }
}