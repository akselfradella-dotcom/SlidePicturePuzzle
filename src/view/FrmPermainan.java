package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import model.GambarPuzzle;
import model.Level;
import model.PapanPuzzle;
import model.SesiPermainan;
import util.PemotongGambar;

public class FrmPermainan extends JFrame {

    private static final int LEBAR_PAPAN = 480; // lebar papan dalam piksel
    private static final int UKURAN_HURUF = 16; // KNF-02: minimal 16 pt

    private final Level level;
    private final int ukuran;
    private final int sisiPotongan;
    private final PapanPuzzle papan;
    private final JButton[][] tombol;
    private final ImageIcon[] ikon;

    private final JLabel lblWaktu = new JLabel("Waktu: 00:00", SwingConstants.CENTER);
    private final JLabel lblLangkah = new JLabel("Langkah: 0", SwingConstants.CENTER);
    private final JButton btnMenyerah = new JButton("Menyerah");

    private Timer timerDetik;
    private int detikBerjalan;
    private boolean berakhir;
    private Consumer<SesiPermainan> saatSelesai;

    private GambarPuzzle infoBudaya; // data untuk Kartu Budaya
    private ImageIcon ikonKartu;     // gambar kecil untuk Kartu Budaya

    public FrmPermainan(String lokasiGambar, Level level) throws IOException {
        super("Slide Picture Puzzle - " + level.getNama());
        this.level = level;
        this.ukuran = level.getUkuranPapan();
        this.sisiPotongan = LEBAR_PAPAN / ukuran;
        this.papan = new PapanPuzzle(ukuran);
        this.tombol = new JButton[ukuran][ukuran];
        this.ikon = new ImageIcon[ukuran * ukuran];

        siapkanGambar(lokasiGambar);
        susunTampilan();
        buatTimer();
        mulaiPermainan();
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
    }

    /** Form lain (penyimpan ke database) mendaftar di sini. */
    public void setSaatSelesai(Consumer<SesiPermainan> saatSelesai) {
        this.saatSelesai = saatSelesai;
    }

    /** Data gambar untuk Kartu Budaya yang tampil saat puzzle selesai. */
    public void setInfoBudaya(GambarPuzzle infoBudaya) {
        this.infoBudaya = infoBudaya;
    }

    private void siapkanGambar(String lokasiGambar) throws IOException {
        BufferedImage asli = PemotongGambar.muat(lokasiGambar);

        // Gambar kecil untuk Kartu Budaya (tinggi mengikuti perbandingan asli)
        ikonKartu = new ImageIcon(asli.getScaledInstance(220, -1, Image.SCALE_SMOOTH));

        BufferedImage[][] potongan = PemotongGambar.potong(asli, ukuran, sisiPotongan);
        for (int b = 0; b < ukuran; b++) {
            for (int k = 0; k < ukuran; k++) {
                int nilai = b * ukuran + k + 1;
                if (nilai < ukuran * ukuran) {
                    ikon[nilai] = new ImageIcon(potongan[b][k]);
                }
            }
        }
    }

    private void susunTampilan() {
        Font fontBesar = new Font(Font.SANS_SERIF, Font.BOLD, UKURAN_HURUF);

        JPanel panelPapan = new JPanel(new GridLayout(ukuran, ukuran, 2, 2));
        panelPapan.setBackground(new Color(60, 60, 60));
        for (int b = 0; b < ukuran; b++) {
            for (int k = 0; k < ukuran; k++) {
                JButton t = new JButton();
                t.setPreferredSize(new Dimension(sisiPotongan, sisiPotongan));
                t.setBorder(BorderFactory.createEmptyBorder());
                t.setContentAreaFilled(false);
                t.setFocusPainted(false);
                final int baris = b, kolom = k;
                t.addActionListener(e -> klik(baris, kolom));
                tombol[b][k] = t;
                panelPapan.add(t);
            }
        }

        lblWaktu.setFont(fontBesar);
        lblLangkah.setFont(fontBesar);

        JPanel panelAtas = new JPanel(new GridLayout(1, 2));
        panelAtas.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));
        panelAtas.add(lblWaktu);
        panelAtas.add(lblLangkah);

        JButton btnAcak = new JButton("Acak Ulang");
        btnAcak.setFont(fontBesar);
        btnMenyerah.setFont(fontBesar);
        btnAcak.addActionListener(e -> mulaiPermainan());
        btnMenyerah.addActionListener(e -> konfirmasiMenyerah());

        JPanel panelBawah = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panelBawah.add(btnAcak);
        panelBawah.add(btnMenyerah);

        add(panelAtas, BorderLayout.NORTH);
        add(panelPapan, BorderLayout.CENTER);
        add(panelBawah, BorderLayout.SOUTH);
    }

    private void buatTimer() {
        timerDetik = new Timer(1000, e -> {
            detikBerjalan++;
            lblWaktu.setText("Waktu: " + formatWaktu(detikBerjalan));
        });
    }

    private void mulaiPermainan() {
        papan.acak();
        berakhir = false;
        detikBerjalan = 0;
        btnMenyerah.setEnabled(true);
        segarkan();
        timerDetik.restart();
    }

    private void klik(int baris, int kolom) {
        if (berakhir) return;
        if (papan.geser(baris, kolom)) {
            segarkan();
            if (papan.sudahSelesai()) {
                akhiri(SesiPermainan.Status.SELESAI);
            }
        }
    }

    private void konfirmasiMenyerah() {
        if (berakhir) return;
        timerDetik.stop(); // jeda selama dialog terbuka
        int pilihan = JOptionPane.showConfirmDialog(this,
                "Yakin ingin menyerah?", "Menyerah", JOptionPane.YES_NO_OPTION);
        if (pilihan == JOptionPane.YES_OPTION) {
            akhiri(SesiPermainan.Status.MENYERAH);
        } else {
            timerDetik.start(); // lanjut main
        }
    }

    private void akhiri(SesiPermainan.Status status) {
        berakhir = true;
        timerDetik.stop();
        btnMenyerah.setEnabled(false);

        // catat dulu sebelum papan diubah (ikut mencatat level)
        SesiPermainan sesi = new SesiPermainan(
                status, detikBerjalan, papan.getJumlahLangkah(), level);

        if (status == SesiPermainan.Status.MENYERAH) {
            papan.reset(); // tampilkan susunan yang benar
            segarkan();
            lblLangkah.setText("Langkah: " + sesi.getLangkah());
        }

        JOptionPane.showMessageDialog(this, buatPesan(sesi));

        // KF-10: Kartu Budaya hanya tampil bila puzzle benar-benar selesai
        if (status == SesiPermainan.Status.SELESAI) {
            tampilkanKartuBudaya();
        }

        if (saatSelesai != null) {
            saatSelesai.accept(sesi);
        }
    }

    private void tampilkanKartuBudaya() {
        if (infoBudaya == null) {
            return;
        }
        StringBuilder teks = new StringBuilder();
        teks.append("Tahukah kamu?\n\n");
        teks.append(infoBudaya.getNamaBudaya()).append("\n");
        teks.append("Asal daerah: ").append(infoBudaya.getAsalDaerah());

        String ket = infoBudaya.getKeterangan();
        if (ket != null && !ket.isEmpty()) {
            teks.append("\n\n").append(ket);
        }

        JOptionPane.showMessageDialog(this, teks.toString(), "Kartu Budaya",
                JOptionPane.INFORMATION_MESSAGE, ikonKartu);
    }

    private String buatPesan(SesiPermainan sesi) {
        if (sesi.getStatus() == SesiPermainan.Status.SELESAI) {
            return "Hebat! Puzzle selesai.\n"
                    + "Waktu: " + formatWaktu(sesi.getDetik()) + "\n"
                    + "Langkah: " + sesi.getLangkah() + "\n"
                    + "Predikat: " + sesi.getPredikat();
        }
        return "Tidak apa-apa, ayo coba lagi!\nIni susunan gambar yang benar.";
    }

    /** Gambar ulang tampilan dari data di Model. */
    private void segarkan() {
        for (int b = 0; b < ukuran; b++) {
            for (int k = 0; k < ukuran; k++) {
                tombol[b][k].setIcon(ikon[papan.getNilai(b, k)]);
            }
        }
        lblLangkah.setText("Langkah: " + papan.getJumlahLangkah());
        lblWaktu.setText("Waktu: " + formatWaktu(detikBerjalan));
    }

    private static String formatWaktu(int detik) {
        return String.format("%02d:%02d", detik / 60, detik % 60);
    }

    @Override
    public void dispose() {
        timerDetik.stop(); // hentikan Timer saat form ditutup
        super.dispose();
    }
}