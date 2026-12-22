package view;

import model.Kendaraan;
import model.Pelanggan;
import net.miginfocom.swing.MigLayout;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import java.util.List;

public class KendaraanFormDialog extends JDialog {
    private static final Color PRIMARY_BLUE = new Color(24, 72, 108);

    private final JComboBox<Pelanggan> cmbPemilik = new JComboBox<>();
    private final JLabel lblPemilikStatus = new JLabel("Memuat daftar pelanggan...");
    private final JTextField txtNoPolisi = new JTextField();
    private final JTextField txtMerek = new JTextField();
    private final JTextField txtTipe = new JTextField();
    private final JButton btnSimpan;

    private final Kendaraan existing;
    private Kendaraan result;
    private boolean saved;

    public KendaraanFormDialog(Window owner, Kendaraan existing) {
        super(owner, existing == null ? "Tambah Data Kendaraan" : "Edit Data Kendaraan", ModalityType.APPLICATION_MODAL);
        this.existing = existing;
        this.btnSimpan = new JButton(existing == null ? "Simpan" : "Perbarui");

        initComponents();
        if (existing != null) {
            fillForm(existing);
        }

        pack();
        setMinimumSize(new Dimension(470, 300));
        setLocationRelativeTo(owner);
    }

    private void initComponents() {
        JPanel content = new JPanel(new MigLayout("insets 18, fill, wrap 2", "[pref!][grow, fill]", "[][][][][][]"));
        content.setBackground(Color.WHITE);

        txtNoPolisi.putClientProperty("JTextField.placeholderText", "Contoh: B 1234 ABC");
        txtMerek.putClientProperty("JTextField.placeholderText", "Contoh: Honda");
        txtTipe.putClientProperty("JTextField.placeholderText", "Contoh: Beat / Vario 125");

        cmbPemilik.setEnabled(false);
        lblPemilikStatus.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        lblPemilikStatus.setForeground(new Color(107, 114, 128));

        content.add(new JLabel("Pemilik (Pelanggan) *"));
        content.add(cmbPemilik, "h 32!");
        content.add(new JLabel(""));
        content.add(lblPemilikStatus, "gapy 0 4");

        content.add(new JLabel("No. Polisi *"));
        content.add(txtNoPolisi, "h 32!");
        content.add(new JLabel("Merek Motor *"));
        content.add(txtMerek, "h 32!");
        content.add(new JLabel("Tipe Motor *"));
        content.add(txtTipe, "h 32!");

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionPanel.setOpaque(false);

        JButton btnBatal = new JButton("Batal");
        btnBatal.addActionListener(e -> dispose());

        btnSimpan.setBackground(PRIMARY_BLUE);
        btnSimpan.setForeground(Color.WHITE);
        btnSimpan.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnSimpan.setEnabled(false);
        btnSimpan.addActionListener(e -> onSubmit());

        actionPanel.add(btnBatal);
        actionPanel.add(btnSimpan);
        content.add(actionPanel, "span 2, growx, gaptop 12");

        setContentPane(content);
        getRootPane().setDefaultButton(btnSimpan);
    }

    private void fillForm(Kendaraan k) {
        txtNoPolisi.setText(k.getNoPolisi() != null ? k.getNoPolisi() : "");
        txtMerek.setText(k.getMerek() != null ? k.getMerek() : "");
        txtTipe.setText(k.getTipe() != null ? k.getTipe() : "");
    }

    public void setPelangganOptions(List<Pelanggan> list) {
        cmbPemilik.removeAllItems();
        if (list == null || list.isEmpty()) {
            lblPemilikStatus.setText("Belum ada data pelanggan. Tambah pelanggan terlebih dahulu.");
            cmbPemilik.setEnabled(false);
            btnSimpan.setEnabled(false);
            return;
        }

        int selectedIndex = 0;
        for (int i = 0; i < list.size(); i++) {
            Pelanggan p = list.get(i);
            cmbPemilik.addItem(p);
            if (existing != null && p.getId() == existing.getPelangganId()) {
                selectedIndex = i;
            }
        }
        cmbPemilik.setSelectedIndex(selectedIndex);
        cmbPemilik.setEnabled(true);
        btnSimpan.setEnabled(true);
        lblPemilikStatus.setText(list.size() + " pelanggan tersedia");
    }

    public void setPelangganError(String message) {
        lblPemilikStatus.setText("Gagal memuat pelanggan: " + message);
        lblPemilikStatus.setForeground(new Color(185, 28, 28));
        cmbPemilik.setEnabled(false);
        btnSimpan.setEnabled(false);
    }

    private void onSubmit() {
        Pelanggan pemilik = (Pelanggan) cmbPemilik.getSelectedItem();
        String noPolisi = txtNoPolisi.getText().trim().toUpperCase();
        String merek = txtMerek.getText().trim();
        String tipe = txtTipe.getText().trim();

        if (pemilik == null) {
            JOptionPane.showMessageDialog(this, "Pemilik kendaraan wajib dipilih.",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (noPolisi.isEmpty() || merek.isEmpty() || tipe.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No. polisi, merek, dan tipe motor wajib diisi.",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (existing == null) {
            result = new Kendaraan(pemilik.getId(), noPolisi, merek, tipe);
            result.setNamaPemilik(pemilik.getNama());
        } else {
            result = new Kendaraan(existing.getId(), pemilik.getId(), noPolisi, merek, tipe, pemilik.getNama());
        }
        saved = true;
        dispose();
    }

    public boolean isSaved() {
        return saved;
    }

    public Kendaraan getKendaraan() {
        return result;
    }
}
