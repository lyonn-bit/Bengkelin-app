package view;

import model.Kendaraan;
import model.Pelanggan;
import net.miginfocom.swing.MigLayout;
import view.tablemodel.KendaraanTableModel;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import java.util.ArrayList;
import java.util.List;

public class PelangganDetailDialog extends JDialog {
    private static final Color HEADER_BLUE = new Color(23, 62, 103);

    private final KendaraanTableModel kendaraanTableModel = new KendaraanTableModel(new ArrayList<>());
    private final JLabel lblStatusKendaraan = new JLabel("Memuat daftar kendaraan...");

    public PelangganDetailDialog(Window owner, Pelanggan pelanggan) {
        super(owner, "Detail Pelanggan — " + pelanggan.getNama(), ModalityType.APPLICATION_MODAL);
        initComponents(pelanggan);
        setSize(680, 460);
        setMinimumSize(new Dimension(540, 380));
        setLocationRelativeTo(owner);
    }

    private void initComponents(Pelanggan p) {
        JPanel root = new JPanel(new MigLayout("insets 16, fill", "[grow]", "[][][grow][]"));
        root.setBackground(new Color(245, 247, 250));

        JPanel infoCard = new JPanel(new MigLayout("insets 14, fill, wrap 2", "[pref!][grow, fill]", "[]4[]4[]4[]4[]"));
        infoCard.setBackground(Color.WHITE);
        infoCard.setBorder(BorderFactory.createTitledBorder("Informasi Pelanggan"));

        infoCard.add(boldLabel("Nama:"));
        infoCard.add(new JLabel(valueOrDash(p.getNama())));
        infoCard.add(boldLabel("No. Telepon:"));
        infoCard.add(new JLabel(valueOrDash(p.getTelepon())));
        infoCard.add(boldLabel("No. Identitas:"));
        infoCard.add(new JLabel(valueOrDash(p.getNoIdentitas())));
        infoCard.add(boldLabel("Tanggal Daftar:"));
        infoCard.add(new JLabel(valueOrDash(p.getTanggalDaftar())));

        JTextArea txtAlamat = new JTextArea(valueOrDash(p.getAlamat()), 2, 20);
        txtAlamat.setEditable(false);
        txtAlamat.setLineWrap(true);
        txtAlamat.setWrapStyleWord(true);
        txtAlamat.setBackground(Color.WHITE);
        infoCard.add(boldLabel("Alamat:"), "top");
        infoCard.add(txtAlamat, "growx");

        root.add(infoCard, "growx, wrap 10");

        JLabel lblKendaraan = new JLabel("Kendaraan Terdaftar");
        lblKendaraan.setFont(new Font("Segoe UI", Font.BOLD, 14));
        root.add(lblKendaraan, "split 2");
        lblStatusKendaraan.setForeground(new Color(107, 114, 128));
        root.add(lblStatusKendaraan, "gapleft 12, wrap 6");

        JTable tableKendaraan = new JTable(kendaraanTableModel);
        tableKendaraan.setRowHeight(28);
        tableKendaraan.getTableHeader().setBackground(HEADER_BLUE);
        tableKendaraan.getTableHeader().setForeground(Color.WHITE);
        tableKendaraan.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tableKendaraan.getTableHeader().setReorderingAllowed(false);

        root.add(new JScrollPane(tableKendaraan), "grow, wrap 10");

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        footer.setOpaque(false);
        JButton btnTutup = new JButton("Tutup");
        btnTutup.addActionListener(e -> dispose());
        footer.add(btnTutup);
        root.add(footer, "growx");

        setContentPane(root);
    }

    public void setKendaraanList(List<Kendaraan> list) {
        kendaraanTableModel.setListKendaraan(list);
        int count = list == null ? 0 : list.size();
        lblStatusKendaraan.setText("(" + count + " unit)");
    }

    public void setKendaraanError(String message) {
        lblStatusKendaraan.setText("Gagal memuat: " + message);
    }

    private JLabel boldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        return label;
    }

    private String valueOrDash(String value) {
        return value == null || value.isBlank() ? "-" : value;
    }
}
