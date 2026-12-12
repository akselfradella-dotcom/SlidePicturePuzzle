package view;

import dao.TemaDAO;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public class FrmTema extends JFrame {

    private final TemaDAO dao = new TemaDAO();

    private final JTextField txtId = new JTextField(8);
    private final JTextField txtNama = new JTextField(25);
    private final JTextField txtKeterangan = new JTextField(25);
    private final JTextField txtCari = new JTextField(20);
    private final JTable tabel = new JTable();

    private final JButton btnTambah = new JButton("Tambah");
    private final JButton btnUbah = new JButton("Ubah");
    private final JButton btnHapus = new JButton("Hapus");
    private final JButton btnBersih = new JButton("Bersihkan");

    public FrmTema() {
        setTitle("Data Master Tema Budaya");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        susunTampilan();
        pasangAksi();
        segarkan();
        pack();
        setLocationRelativeTo(null);
    }

    // ===== Tampilan =====
    private void susunTampilan() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Data Tema"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6);
        g.anchor = GridBagConstraints.WEST;

        g.gridx = 0; g.gridy = 0; form.add(new JLabel("ID Tema"), g);
        g.gridx = 1;              form.add(txtId, g);
        g.gridx = 0; g.gridy = 1; form.add(new JLabel("Nama Tema"), g);
        g.gridx = 1;              form.add(txtNama, g);
        g.gridx = 0; g.gridy = 2; form.add(new JLabel("Keterangan"), g);
        g.gridx = 1;              form.add(txtKeterangan, g);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tombol.add(btnTambah);
        tombol.add(btnUbah);
        tombol.add(btnHapus);
        tombol.add(btnBersih);

        JPanel atas = new JPanel(new BorderLayout());
        atas.add(form, BorderLayout.CENTER);
        atas.add(tombol, BorderLayout.SOUTH);

        JPanel pencarian = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pencarian.add(new JLabel("Cari:"));
        pencarian.add(txtCari);

        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.setPreferredScrollableViewportSize(new java.awt.Dimension(520, 160));

        JPanel tengah = new JPanel(new BorderLayout());
        tengah.add(pencarian, BorderLayout.NORTH);
        tengah.add(new JScrollPane(tabel), BorderLayout.CENTER);

        setLayout(new BorderLayout(8, 8));
        add(atas, BorderLayout.NORTH);
        add(tengah, BorderLayout.CENTER);
        ((JComponent) getContentPane()).setBorder(
                BorderFactory.createEmptyBorder(8, 8, 8, 8));
    }

    // ===== Menghubungkan tombol dan tabel dengan aksinya =====
    private void pasangAksi() {
        btnTambah.addActionListener(e -> tambah());
        btnUbah.addActionListener(e -> ubah());
        btnHapus.addActionListener(e -> hapus());
        btnBersih.addActionListener(e -> bersihkan());

        // Pencarian langsung berjalan saat pengguna mengetik
        txtCari.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { segarkan(); }
            public void removeUpdate(DocumentEvent e) { segarkan(); }
            public void changedUpdate(DocumentEvent e) { segarkan(); }
        });

        // Klik baris pada tabel -> isi kolom input
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiDariBaris();
            }
        });
    }

    // ===== Memuat data (sekaligus menerapkan kata pencarian bila ada) =====
    private void segarkan() {
        try {
            tabel.setModel(dao.cari(txtCari.getText().trim()));
        } catch (SQLException ex) {
            tampilkanError("Gagal memuat data", ex);
        }
    }

    private void isiDariBaris() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            return;
        }
        txtId.setText(String.valueOf(tabel.getValueAt(baris, 0)));
        txtNama.setText(String.valueOf(tabel.getValueAt(baris, 1)));
        Object ket = tabel.getValueAt(baris, 2);
        txtKeterangan.setText(ket == null ? "" : ket.toString());
        txtId.setEnabled(false); // ID adalah kunci utama, tidak boleh diubah
    }

    private void bersihkan() {
        txtId.setText("");
        txtNama.setText("");
        txtKeterangan.setText("");
        txtId.setEnabled(true);
        tabel.clearSelection();
        txtId.requestFocus();
    }

    // ===== Validasi masukan =====
    private boolean valid(boolean periksaId) {
        String id = txtId.getText().trim();
        String nama = txtNama.getText().trim();
        String ket = txtKeterangan.getText().trim();

        if (periksaId) {
            if (id.isEmpty())    return salah("ID tema wajib diisi.", txtId);
            if (id.length() > 5) return salah("ID tema maksimal 5 karakter.", txtId);
        }
        if (nama.isEmpty())      return salah("Nama tema wajib diisi.", txtNama);
        if (nama.length() > 40)  return salah("Nama tema maksimal 40 karakter.", txtNama);
        if (ket.length() > 150)  return salah("Keterangan maksimal 150 karakter.", txtKeterangan);
        return true;
    }

    private boolean salah(String pesan, JComponent komponen) {
        JOptionPane.showMessageDialog(this, pesan, "Validasi Masukan",
                JOptionPane.WARNING_MESSAGE);
        komponen.requestFocus();
        return false;
    }

    // Keterangan boleh kosong: disimpan sebagai NULL
    private String keterangan() {
        String k = txtKeterangan.getText().trim();
        return k.isEmpty() ? null : k;
    }

    // ===== CREATE =====
    private void tambah() {
        if (!valid(true)) {
            return;
        }
        try {
            dao.tambah(txtId.getText().trim(), txtNama.getText().trim(), keterangan());
            JOptionPane.showMessageDialog(this, "Data tema berhasil ditambahkan.");
            bersihkan();
            segarkan();
        } catch (SQLIntegrityConstraintViolationException ex) {
            JOptionPane.showMessageDialog(this,
                    "ID atau nama tema sudah dipakai. Gunakan yang lain.",
                    "Data Ganda", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            tampilkanError("Gagal menambah data", ex);
        }
    }

    // ===== UPDATE =====
    private void ubah() {
        if (tabel.getSelectedRow() < 0) {
            JOptionPane.showMessageDialog(this,
                    "Pilih data pada tabel terlebih dahulu.",
                    "Validasi Masukan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!valid(false)) {
            return;
        }
        try {
            dao.ubah(txtId.getText().trim(), txtNama.getText().trim(), keterangan());
            JOptionPane.showMessageDialog(this, "Data tema berhasil diubah.");
            bersihkan();
            segarkan();
        } catch (SQLIntegrityConstraintViolationException ex) {
            JOptionPane.showMessageDialog(this,
                    "Nama tema sudah dipakai tema lain.",
                    "Data Ganda", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            tampilkanError("Gagal mengubah data", ex);
        }
    }

    // ===== DELETE =====
    private void hapus() {
        if (tabel.getSelectedRow() < 0) {
            JOptionPane.showMessageDialog(this,
                    "Pilih data pada tabel terlebih dahulu.",
                    "Validasi Masukan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int pilihan = JOptionPane.showConfirmDialog(this,
                "Hapus tema \"" + txtNama.getText() + "\"?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (pilihan != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            dao.hapus(txtId.getText().trim());
            JOptionPane.showMessageDialog(this, "Data tema berhasil dihapus.");
            bersihkan();
            segarkan();
        } catch (SQLIntegrityConstraintViolationException ex) {
            JOptionPane.showMessageDialog(this,
                    "Tema ini masih dipakai oleh gambar puzzle,\n"
                    + "sehingga tidak dapat dihapus.",
                    "Tidak Dapat Dihapus", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            tampilkanError("Gagal menghapus data", ex);
        }
    }

    private void tampilkanError(String judul, SQLException ex) {
        JOptionPane.showMessageDialog(this, judul + ":\n" + ex.getMessage(),
                "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
    }

    // Untuk uji mandiri (nanti form ini dibuka dari menu utama)
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FrmTema().setVisible(true));
    }
}