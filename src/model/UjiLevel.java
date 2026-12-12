package model;

import java.awt.image.BufferedImage;
import java.io.IOException;
import util.PemotongGambar;

public class UjiLevel {

    public static void main(String[] args) {
        System.out.println("== LEVEL ==");
        for (Level lv : DataSementara.getDaftarLevel()) {
            PapanPuzzle p = new PapanPuzzle(lv.getUkuranPapan());
            p.acak(lv.getJumlahAcakan());
            System.out.printf("%s: papan %dx%d, acakan %d, A<=%d dtk, B<=%d dtk, selesai setelah acak? %b%n",
                    lv.getNama(), lv.getUkuranPapan(), lv.getUkuranPapan(),
                    lv.getJumlahAcakan(), lv.getBatasA(), lv.getBatasB(), p.sudahSelesai());
            System.out.println("   60 dtk -> " + lv.predikat(60)
                    + ", 200 dtk -> " + lv.predikat(200)
                    + ", 700 dtk -> " + lv.predikat(700));
        }

        System.out.println("== TEMA ==");
        for (Tema t : DataSementara.getDaftarTema()) {
            try {
                BufferedImage g = PemotongGambar.muat(t.getLokasiGambar());
                if (g == null) {
                    System.out.println(t.getNama() + ": format gambar tidak didukung");
                    continue;
                }
                int w = g.getWidth(), h = g.getHeight();
                int sisi = Math.min(w, h);
                long terpotong = Math.round((1.0 - (double) sisi * sisi / (w * h)) * 100);
                System.out.printf("%s: %dx%d px, terpotong saat dijadikan persegi: %d%%%n",
                        t.getNama(), w, h, terpotong);
            } catch (IOException e) {
                System.out.println(t.getNama() + ": GAGAL - " + e.getMessage());
            }
        }
    }
}