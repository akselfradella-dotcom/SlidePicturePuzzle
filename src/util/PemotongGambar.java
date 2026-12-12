package util;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import javax.imageio.ImageIO;

public class PemotongGambar {

    /** Muat gambar dari resource di dalam project (ikut terkemas ke JAR). */
    public static BufferedImage muat(String lokasiResource) throws IOException {
        try (InputStream in = PemotongGambar.class.getResourceAsStream(lokasiResource)) {
            if (in == null) {
                throw new IOException("Gambar tidak ditemukan: " + lokasiResource);
            }
            return ImageIO.read(in);
        }
    }

    /**
     * Ambil persegi di tengah gambar, perkecil, lalu potong menjadi
     * ukuranPapan x ukuranPapan bagian. Hasil: potongan[baris][kolom].
     */
    public static BufferedImage[][] potong(BufferedImage asli, int ukuranPapan, int sisiPotongan) {
        int sisiAsli = Math.min(asli.getWidth(), asli.getHeight());
        int x = (asli.getWidth() - sisiAsli) / 2;
        int y = (asli.getHeight() - sisiAsli) / 2;
        BufferedImage persegi = asli.getSubimage(x, y, sisiAsli, sisiAsli);

        int total = ukuranPapan * sisiPotongan;
        BufferedImage kecil = new BufferedImage(total, total, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = kecil.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(persegi, 0, 0, total, total, null);
        g.dispose();

        BufferedImage[][] potongan = new BufferedImage[ukuranPapan][ukuranPapan];
        for (int b = 0; b < ukuranPapan; b++) {
            for (int k = 0; k < ukuranPapan; k++) {
                potongan[b][k] = kecil.getSubimage(
                        k * sisiPotongan, b * sisiPotongan, sisiPotongan, sisiPotongan);
            }
        }
        return potongan;
    }
}