package model;

public class Pengguna {

    private final String idPengguna;
    private final String username;
    private final String peran;

    public Pengguna(String idPengguna, String username, String peran) {
        this.idPengguna = idPengguna;
        this.username = username;
        this.peran = peran;
    }

    public String getIdPengguna() { return idPengguna; }
    public String getUsername() { return username; }
    public String getPeran() { return peran; }
}