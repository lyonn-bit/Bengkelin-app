package view;

import model.Pelanggan;
import net.miginfocom.swing.MigLayout;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;

public class PelangganFormDialog extends JDialog {
    private static final Color PRIMARY_BLUE = new Color(24, 72, 108);

    private final JTextField txtNama = new JTextField();
    private final JTextField txtTelepon = new JTextField();
    private final JTextField txtNoIdentitas = new JTextField();
    private final JTextArea txtAlamat = new JTextArea(4, 24);

    private final Pelanggan existing;
    private Pelanggan result;
    private boolean saved;

    public PelangganFormDialog(Window owner, Pelanggan existing) {
        super(owner, existing == null ? "Tambah Data Pelanggan" : "Edit Data Pelanggan", ModalityType.APPLICATION_MODAL);
        this.existing = existing;

        initComponents();
        if (existing != null) {
            fillForm(existing);
        }

        pack();
        setMinimumSize(new Dimension(460, 340));
        setLocationRelativeTo(owner);
    }

    private void initComponents() {
        JPanel content = new JPanel(new MigLayout("insets 18, fill, wrap 2", "[pref!][grow, fill]", "[][][][grow][]"));
        content.setBackground(Color.WHITE);

        JLabel lblNama = new JLabel("Nama Lengkap *");
        JLabel lblTelepon = new JLabel("No. Telepon *");
        JLabel lblIdentitas = new JLabel("No. Identitas (KTP/SIM)");
        JLabel lblAlamat = new JLabel("Alamat");

        txtNama.putClientProperty("JTextField.placeholderText", "Contoh: Budi Santoso");
        txtTelepon.putClientProperty("JTextField.placeholderText", "Contoh: 0812-3456-7890");
        txtNoIdentitas.putClientProperty("JTextField.placeholderText", "Opsional, maksimal 30 karakter");

        txtAlamat.setLineWrap(true);
        txtAlamat.setWrapStyleWord(true);
        JScrollPane scrollAlamat = new JScrollPane(txtAlamat);

        content.add(lblNama);
        content.add(txtNama, "h 32!");
        content.add(lblTelepon);
        content.add(txtTelepon, "h 32!");
        content.add(lblIdentitas);
        content.add(txtNoIdentitas, "h 32!");
        content.add(lblAlamat, "top");
        content.add(scrollAlamat, "grow, hmin 80");

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionPanel.setOpaque(false);

        JButton btnBatal = new JButton("Batal");
        btnBatal.addActionListener(e -> dispose());

        JButton btnSimpan = new JButton(existing == null ? "Simpan" : "Perbarui");
        btnSimpan.setBackground(PRIMARY_BLUE);
        btnSimpan.setForeground(Color.WHITE);
        btnSimpan.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnSimpan.addActionListener(e -> onSubmit());

        actionPanel.add(btnBatal);
        actionPanel.add(btnSimpan);
        content.add(actionPanel, "span 2, growx, gaptop 10");

        setContentPane(content);
        getRootPane().setDefaultButton(btnSimpan);
    }

    private void fillForm(Pelanggan p) {
        txtNama.setText(p.getNama() != null ? p.getNama() : "");
        txtTelepon.setText(p.getTelepon() != null ? p.getTelepon() : "");
        txtNoIdentitas.setText(p.getNoIdentitas() != null ? p.getNoIdentitas() : "");
        txtAlamat.setText(p.getAlamat() != null ? p.getAlamat() : "");
    }

    private void onSubmit() {
        String nama = txtNama.getText().trim();
        String telepon = txtTelepon.getText().trim();
        String noIdentitas = txtNoIdentitas.getText().trim();
        String alamat = txtAlamat.getText().trim();

        if (nama.isEmpty() || telepon.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Nama lengkap dan nomor telepon wajib diisi.",
                    "Validasi",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }
        if (noIdentitas.length() > 30) {
            JOptionPane.showMessageDialog(
                    this,
                    "No. identitas maksimal 30 karakter.",
                    "Validasi",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (existing == null) {
            result = new Pelanggan(nama, telepon, alamat, noIdentitas.isEmpty() ? null : noIdentitas);
        } else {
            result = new Pelanggan(
                    existing.getId(),
                    nama,
                    telepon,
                    alamat,
                    noIdentitas.isEmpty() ? null : noIdentitas,
                    existing.getTanggalDaftar()
            );
        }
        saved = true;
        dispose();
    }

    public boolean isSaved() {
        return saved;
    }

    public Pelanggan getPelanggan() {
        return result;
    }
}
