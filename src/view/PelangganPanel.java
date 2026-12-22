package view;

import controller.PelangganController;
import net.miginfocom.swing.MigLayout;
import view.tablemodel.PelangganTableModel;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;

public class PelangganPanel extends JPanel {
    private static final Color BG_LIGHT = new Color(245, 247, 250);
    private static final Color PRIMARY_BLUE = new Color(23, 126, 204);
    private static final Color HEADER_BLUE = new Color(23, 62, 103);
    private static final Color DANGER_RED = new Color(185, 28, 28);

    private final JTextField txtPencarian = new JTextField();
    private final JButton btnCari = new JButton("Cari");
    private final JButton btnTambah = new JButton("+ Tambah");
    private final JButton btnDetail = new JButton("Detail");
    private final JButton btnEdit = new JButton("Edit");
    private final JButton btnHapus = new JButton("Hapus");
    private final JButton btnRefresh = new JButton("Muat Ulang");
    private final JLabel lblStatus = new JLabel("Siap");

    private final PelangganTableModel tableModel = new PelangganTableModel(new ArrayList<>());
    private final JTable tablePelanggan = new JTable(tableModel);
    private final PelangganController controller;

    public PelangganPanel() {
        setLayout(new MigLayout("insets 20, fill", "[grow]", "[][][grow][]"));
        setBackground(BG_LIGHT);

        // Header Judul
        JLabel lblJudul = new JLabel("Data Pelanggan");
        lblJudul.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblJudul.setForeground(new Color(33, 37, 41));
        add(lblJudul, "wrap 10");

        // Panel Pencarian dan Tombol Tambah
        JPanel panelAtas = new JPanel(new MigLayout("insets 0, fill", "[grow][pref][pref]", "[]"));
        panelAtas.setOpaque(false);

        txtPencarian.putClientProperty("JComponent.roundRect", true);
        txtPencarian.putClientProperty("JTextField.placeholderText", "Cari nama atau nomor telepon...");
        panelAtas.add(txtPencarian, "growx, h 35!");

        btnCari.setBackground(Color.WHITE);
        panelAtas.add(btnCari, "h 35!, sg btn");

        btnTambah.setBackground(PRIMARY_BLUE);
        btnTambah.setForeground(Color.WHITE);
        btnTambah.setFont(new Font("Segoe UI", Font.BOLD, 12));
        panelAtas.add(btnTambah, "h 35!, sg btn");

        add(panelAtas, "growx, wrap 12");

        // Tabel Pelanggan
        tablePelanggan.setRowHeight(32);
        tablePelanggan.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablePelanggan.getTableHeader().setBackground(HEADER_BLUE);
        tablePelanggan.getTableHeader().setForeground(Color.WHITE);
        tablePelanggan.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tablePelanggan.getTableHeader().setReorderingAllowed(false);

        add(new JScrollPane(tablePelanggan), "grow, wrap 10");

        // Bar Bawah: Status + Aksi Baris Terpilih
        JPanel panelBawah = new JPanel(new MigLayout("insets 0, fill", "[grow][pref]", "[]"));
        panelBawah.setOpaque(false);

        lblStatus.setForeground(new Color(107, 114, 128));
        lblStatus.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        panelBawah.add(lblStatus, "left");

        JPanel panelAksi = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        panelAksi.setOpaque(false);
        btnHapus.setBackground(DANGER_RED);
        btnHapus.setForeground(Color.WHITE);

        panelAksi.add(btnRefresh);
        panelAksi.add(btnDetail);
        panelAksi.add(btnEdit);
        panelAksi.add(btnHapus);
        panelBawah.add(panelAksi, "right");

        add(panelBawah, "growx");

        this.controller = new PelangganController(this);
        this.controller.loadData();
    }

    public void refreshData() {
        controller.loadData();
    }

    public void setLoading(boolean loading, String message) {
        btnCari.setEnabled(!loading);
        btnRefresh.setEnabled(!loading);
        txtPencarian.setEnabled(!loading);
        if (message != null) {
            lblStatus.setText(message);
        }
    }

    public void setStatus(String message) {
        lblStatus.setText(message);
    }

    public void applyPermissions(boolean canAdd, boolean canEdit, boolean canDelete) {
        btnTambah.setEnabled(canAdd);
        btnEdit.setEnabled(canEdit);
        btnHapus.setEnabled(canDelete);
    }

    public JButton getBtnTambah() { return btnTambah; }
    public JButton getBtnCari() { return btnCari; }
    public JButton getBtnDetail() { return btnDetail; }
    public JButton getBtnEdit() { return btnEdit; }
    public JButton getBtnHapus() { return btnHapus; }
    public JButton getBtnRefresh() { return btnRefresh; }
    public JTextField getTxtPencarian() { return txtPencarian; }
    public JTable getTablePelanggan() { return tablePelanggan; }
    public PelangganTableModel getTableModel() { return tableModel; }
}
