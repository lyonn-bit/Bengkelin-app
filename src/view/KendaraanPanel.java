package view;

import view.tablemodel.KendaraanTableModel;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

public class KendaraanPanel extends JPanel {
    private JTextField txtPencarian;
    private JButton btnCari;
    private JButton btnTambah;
    private JTable tableKendaraan;
    private KendaraanTableModel tableModel;

    public KendaraanPanel() {
        setLayout(new MigLayout("insets 20, fill", "[grow]", "[][10][:getRowCount:,grow]"));
        setBackground(new Color(245, 247, 250));

        // Header Judul
        JLabel lblJudul = new JLabel("Data Kendaraan");
        lblJudul.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblJudul.setForeground(new Color(33, 37, 41));
        add(lblJudul, "wrap");

        // Panel Pencarian dan Tombol Tambah
        JPanel panelAtas = new JPanel(new MigLayout("insets 0, fill", "[grow][pref][pref]", "[]"));
        panelAtas.setOpaque(false);

        txtPencarian = new JTextField();
        txtPencarian.putClientProperty("JComponent.roundRect", true);
        txtPencarian.putClientProperty("JTextField.placeholderText", "Cari nomor polisi...");
        panelAtas.add(txtPencarian, "growx, h 35!");

        btnCari = new JButton("Cari");
        btnCari.setBackground(new Color(255, 255, 255));
        panelAtas.add(btnCari, "h 35!, sg btn");

        btnTambah = new JButton("+ Tambah");
        btnTambah.setBackground(new Color(23, 126, 204));
        btnTambah.setForeground(Color.WHITE);
        panelAtas.add(btnTambah, "h 35!, sg btn");

        add(panelAtas, "growx, wrap 15");

        // Tabel Kendaraan
        tableModel = new KendaraanTableModel(new ArrayList<>());
        tableKendaraan = new JTable(tableModel);
        tableKendaraan.setRowHeight(30);
        tableKendaraan.getTableHeader().setBackground(new Color(23, 62, 103));
        tableKendaraan.getTableHeader().setForeground(Color.WHITE);
        tableKendaraan.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));

        JScrollPane scrollPane = new JScrollPane(tableKendaraan);
        add(scrollPane, "grow");
    }

    // Getter buat dihubungkan ke Controller/Worker nanti
    public JButton getBtnTambah() { return btnTambah; }
    public JButton getBtnCari() { return btnCari; }
    public JTextField getTxtPencarian() { return txtPencarian; }
    public JTable getTableKendaraan() { return tableKendaraan; }
    public KendaraanTableModel getTableModel() { return tableModel; }
}