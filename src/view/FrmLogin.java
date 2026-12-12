package view;

import dao.PenggunaDAO;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.util.Arrays;
import javax.swing.*;
import model.Pengguna;
import util.SesiLogin;

public class FrmLogin extends JFrame {

    private final PenggunaDAO dao = new PenggunaDAO();
    private final JTextField txtUsername = new JTextField(16);
    private final JPasswordField txtSandi = new JPasswordField(16);
    private final JButton btnMasuk = new JButton("Masuk");

    public FrmLogin() {
        setTitle("Login - Slide Picture Puzzle");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 5, 5, 5);
        g.anchor = GridBagConstraints.WEST;

        g.gridx = 0; g.gridy = 0; p.add(new JLabel("Username"), g);
        g.gridx = 1;              p.add(txtUsername, g);
        g.gridx = 0; g.gridy = 1; p.add(new JLabel("Kata sandi"), g);
        g.gridx = 1;              p.add(txtSandi, g);
        g.gridx = 1; g.gridy = 2; p.add(btnMasuk, g);

        add(p);
        getRootPane().setDefaultButton(btnMasuk); // tombol Enter = Masuk
        btnMasuk.addActionListener(e -> proses());

        pack();
        setLocationRelativeTo(null);
    }

    private void proses() {
        String username = txtUsername.getText().trim();
        char[] sandi = txtSandi.getPassword();

        if (username.isEmpty() || sandi.length == 0) {
            JOptionPane.showMessageDialog(this,
                    "Username dan kata sandi wajib diisi.",
                    "Validasi Masukan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            Pengguna p = dao.login(username, new String(sandi));
            if (p == null) {
                // Pesan sengaja tidak menyebut mana yang salah
                JOptionPane.showMessageDialog(this,
                        "Username atau kata sandi salah.",
                        "Login Gagal", JOptionPane.ERROR_MESSAGE);
                txtSandi.setText("");
                return;
            }
            SesiLogin.masuk(p);
            dispose();
            new FrmMenu().setVisible(true);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal terhubung ke database:\n" + ex.getMessage(),
                    "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
        } finally {
            Arrays.fill(sandi, '0'); // hapus kata sandi dari memori
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FrmLogin().setVisible(true));
    }
}