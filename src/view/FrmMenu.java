package view;

import dao.GambarDAO;
import dao.LevelDAO;
import dao.SesiDAO;
import java.awt.GridLayout;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import javax.swing.*;
import model.GambarPuzzle;
import model.Level;
import util.SesiLogin;

public class FrmMenu extends JFrame {

    private final JButton btnMain = new JButton("Main Puzzle");
    private final JButton btnTema = new JButton("Data Tema");
    private final JButton btnRiwayat = new JButton("Riwayat Permainan");
    private final JButton btnKeluar = new JButton("Keluar (Logout)");

    public FrmMenu() {
        setTitle("Menu Utama - Slide Picture Puzzle");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel p = new JPanel(new GridLayout(0, 1, 8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));
        p.add(new JLabel("Masuk sebagai: " + SesiLogin.get().getUsername()
                + " (" + SesiLogin.get().getPeran() + ")", SwingConstants.CENTER));
        p.add(btnMain);
        p.add(btnTema);
        p.add(btnRiwayat);
        p.add(btnKeluar);
        add(p);

        aturHakAkses();

        btnMain.addActionListener(e -> bukaPermainan());
        btnTema.addActionListener(e -> new FrmTema().setVisible(true));
        btnRiwayat.addActionListener(e -> new FrmRiwayat().setVisible(true));
        btnKeluar.addActionListener(e -> {
            SesiLogin.keluar();
            dispose();
            new FrmLogin().setVisible(true);
        });

        pack();
        setLocationRelativeTo(null);
    }

    // Menu yang bukan hak peran tersebut dinonaktifkan
    private void aturHakAkses() {
        boolean guru = SesiLogin.isGuru();
        btnTema.setEnabled(guru);
        btnRiwayat.setEnabled(guru);
        if (!guru) {
            btnTema.setToolTipText("Hanya untuk Guru");
            btnRiwayat.setToolTipText("Hanya untuk Guru");
        }
    }

    // Pilih gambar dan level, lalu mulai; hasil permainan disimpan dengan transaksi
    private void bukaPermainan() {
        try {
            List<GambarPuzzle> daftarGambar = new GambarDAO().ambilAktif();
            List<Level> daftarLevel = new LevelDAO().ambilSemua();

            if (daftarGambar.isEmpty() || daftarLevel.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Data gambar atau level belum tersedia.",
                        "Data Kosong", JOptionPane.WARNING_MESSAGE);
                return;
            }

            GambarPuzzle gambar = (GambarPuzzle) JOptionPane.showInputDialog(this,
                    "Pilih gambar:", "Pilih Gambar", JOptionPane.QUESTION_MESSAGE,
                    null, daftarGambar.toArray(), null);
            if (gambar == null) {
                return;
            }

            Level level = (Level) JOptionPane.showInputDialog(this,
                    "Pilih level:", "Pilih Level", JOptionPane.QUESTION_MESSAGE,
                    null, daftarLevel.toArray(), null);
            if (level == null) {
                return;
            }

            final String idPengguna = SesiLogin.get().getIdPengguna();
            FrmPermainan form = new FrmPermainan("/" + gambar.getBerkas(), level);

            form.setSaatSelesai(s -> {
                try {
                    new SesiDAO().simpan(idPengguna, gambar.getId(), s);
                    JOptionPane.showMessageDialog(form,
                            "Riwayat permainan berhasil disimpan!");
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(form,
                            "Gagal menyimpan riwayat!\n" + ex.getMessage(),
                            "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
                }
            });

            form.setVisible(true);

        } catch (SQLException | IOException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Galat", JOptionPane.ERROR_MESSAGE);
        }
    }
}