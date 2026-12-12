package util;

import model.Pengguna;

public class SesiLogin {

    private static Pengguna pengguna;

    public static void masuk(Pengguna p) { pengguna = p; }
    public static void keluar() { pengguna = null; }
    public static Pengguna get() { return pengguna; }

    public static boolean isGuru() {
        return pengguna != null && "Guru".equals(pengguna.getPeran());
    }
}