package model;

public class UjiPapan {
    public static void main(String[] args) {
        PapanPuzzle p = new PapanPuzzle(3);
        System.out.println("Selesai awal? " + p.sudahSelesai());
        p.acak();
        cetak(p);
        System.out.println("Selesai setelah acak? " + p.sudahSelesai());
        System.out.println("Geser (0,0): " + p.geser(0, 0));
        System.out.println("Langkah: " + p.getJumlahLangkah());
        cetak(p);
    }

    static void cetak(PapanPuzzle p) {
        for (int b = 0; b < p.getUkuran(); b++) {
            for (int k = 0; k < p.getUkuran(); k++) {
                System.out.print(p.getNilai(b, k) + " ");
            }
            System.out.println();
        }
        System.out.println();
    }
}