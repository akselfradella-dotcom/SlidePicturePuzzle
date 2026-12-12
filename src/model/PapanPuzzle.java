package model;

import java.util.Random;

public class PapanPuzzle {

    private final int ukuran;
    private final int[][] petak;
    private int barisKosong, kolomKosong;
    private int jumlahLangkah;
    private final Random pengacak = new Random();

    public PapanPuzzle(int ukuran) {
        if (ukuran < 2) {
            throw new IllegalArgumentException("Ukuran minimal 2");
        }
        this.ukuran = ukuran;
        this.petak = new int[ukuran][ukuran];
        reset();
    }

    /** Kembalikan ke susunan selesai: 1, 2, 3 ... dan 0 di pojok kanan bawah. */
    public void reset() {
        int nilai = 1;
        for (int b = 0; b < ukuran; b++) {
            for (int k = 0; k < ukuran; k++) {
                petak[b][k] = nilai++;
            }
        }
        barisKosong = ukuran - 1;
        kolomKosong = ukuran - 1;
        petak[barisKosong][kolomKosong] = 0;
        jumlahLangkah = 0;
    }

    /** Acak dengan geseran sah, sehingga pasti bisa diselesaikan. */
        /** Acak penuh (seperti sebelumnya). */
    public void acak() {
        acak(ukuran * ukuran * 20);
    }

    /** Acak dengan jumlah geseran sah tertentu; pasti bisa diselesaikan. */
    public void acak(int jumlahGeseran) {
        int[] db = {-1, 1, 0, 0};
        int[] dk = {0, 0, -1, 1};
        do {
            reset();
            int lamaB = -1, lamaK = -1; // cegah langsung menggeser balik
            int dilakukan = 0;
            while (dilakukan < jumlahGeseran) {
                int arah = pengacak.nextInt(4);
                int b = barisKosong + db[arah];
                int k = kolomKosong + dk[arah];
                if (!dalamPapan(b, k)) continue;
                if (b == lamaB && k == lamaK) continue;
                lamaB = barisKosong;
                lamaK = kolomKosong;
                tukarDenganKosong(b, k);
                dilakukan++;
            }
        } while (sudahSelesai()); // jangan sampai hasil acak = sudah selesai
        jumlahLangkah = 0;
    }

    /** Geser petak di (b, k) ke ruang kosong. true bila berhasil. */
    public boolean geser(int b, int k) {
        if (!dalamPapan(b, k)) return false;
        boolean bersebelahan =
                Math.abs(b - barisKosong) + Math.abs(k - kolomKosong) == 1;
        if (!bersebelahan) return false;
        tukarDenganKosong(b, k);
        jumlahLangkah++;
        return true;
    }

    public boolean sudahSelesai() {
        int nilai = 1;
        for (int b = 0; b < ukuran; b++) {
            for (int k = 0; k < ukuran; k++) {
                if (b == ukuran - 1 && k == ukuran - 1) {
                    return petak[b][k] == 0;
                }
                if (petak[b][k] != nilai++) return false;
            }
        }
        return true;
    }

    private void tukarDenganKosong(int b, int k) {
        petak[barisKosong][kolomKosong] = petak[b][k];
        petak[b][k] = 0;
        barisKosong = b;
        kolomKosong = k;
    }

    private boolean dalamPapan(int b, int k) {
        return b >= 0 && b < ukuran && k >= 0 && k < ukuran;
    }

    public int getUkuran()        { return ukuran; }
    public int getNilai(int b, int k) { return petak[b][k]; }
    public int getJumlahLangkah() { return jumlahLangkah; }
}