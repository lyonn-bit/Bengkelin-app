package view;

import controller.ProdukBanController;
import model.ProdukBan;
import model.UserSession;
import view.tablemodel.ProdukBanTableModel;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;

public class ProdukBanPanel extends JPanel {
    private final ProdukBanController controller;
    private final ProdukBanTableModel tableModel = new ProdukBanTableModel();
    private final JTable table = new JTable(tableModel);

    // Komponen Submodul Pencarian Produk
    private final JTextField txtCari = new JTextField(18);
    private final JComboBox<String> cmbFilterJenis = new JComboBox<>(new String[]{"Semua", "Depan", "Belakang", "Universal"});
    private final JCheckBox chkLowStock = new JCheckBox("Stok Menipis Saja");

    // Komponen Submodul Informasi Data Produk
    private final JTextArea txtDetailInfo = new JTextArea(4, 30);

    // Komponen Submodul Manajemen Data Produk
    private Integer selectedBanId = null;
    private final JTextField txtKode = new JTextField();
    private final JTextField txtMerk = new JTextField();
    private final JTextField txtUkuran = new JTextField();
    private final JComboBox<String> cmbJenis = new JComboBox<>(new String[]{"Depan", "Belakang", "Universal"});
    private final JComboBox<String> cmbCompound = new JComboBox<>(new String[]{"Standard", "Medium", "Soft", "Dual Compound"});
    private final JTextField txtHarga = new JTextField();
    private final JTextField txtStok = new JTextField();
    private final JTextField txtMinStok = new JTextField("5");
    private final JTextField txtSpesifikasi = new JTextField();

    private final JButton btnSimpan = new JButton("Simpan Produk");
    private final JButton btnBaru = new JButton("Baru / Reset");
    private final JButton btnSesuaikanStok = new JButton("Sesuaikan Stok");
    private final JButton btnHapus = new JButton("Hapus Produk");

    public ProdukBanPanel() {
        this.controller = new ProdukBanController(this);
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(buildSearchBar(), BorderLayout.NORTH);
        add(buildCenterSplit(), BorderLayout.CENTER);
        add(buildFormPanel(), BorderLayout.SOUTH);

        applyPermissions();
        refreshData();
    }

    private JPanel buildSearchBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        bar.setBorder(BorderFactory.createTitledBorder("Pencarian & Filter Produk Ban"));

        JButton btnCari = new JButton("Cari");
        JButton btnResetFilter = new JButton("Reset");

        bar.add(new JLabel("Kata Kunci (Kode/Merk/Ukuran):"));
        bar.add(txtCari);
        bar.add(new JLabel("Jenis:"));
        bar.add(cmbFilterJenis);
        bar.add(chkLowStock);
        bar.add(btnCari);
        bar.add(btnResetFilter);

        btnCari.addActionListener(e -> refreshData());
        txtCari.addActionListener(e -> refreshData());
        cmbFilterJenis.addActionListener(e -> refreshData());
        chkLowStock.addActionListener(e -> refreshData());
        btnResetFilter.addActionListener(e -> {
            txtCari.setText("");
            cmbFilterJenis.setSelectedIndex(0);
            chkLowStock.setSelected(false);
            refreshData();
        });

        return bar;
    }

    private JSplitPane buildCenterSplit() {
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                onRowSelected();
            }
        });

        txtDetailInfo.setEditable(false);
        txtDetailInfo.setLineWrap(true);
        txtDetailInfo.setWrapStyleWord(true);
        JScrollPane detailScroll = new JScrollPane(txtDetailInfo);
        detailScroll.setBorder(BorderFactory.createTitledBorder("Informasi Data Produk Ban"));

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(table), detailScroll);
        split.setResizeWeight(0.75);
        return split;
    }

    private JPanel buildFormPanel() {
        JPanel wrapper = new JPanel(new BorderLayout(6, 6));
        wrapper.setBorder(BorderFactory.createTitledBorder("Form Manajemen Data Produk & Stok"));

        JPanel grid = new JPanel(new GridLayout(4, 5, 8, 6));
        grid.add(new JLabel("Kode Ban *"));
        grid.add(new JLabel("Merk Ban *"));
        grid.add(new JLabel("Ukuran Ban * (cth: 90/80-14)"));
        grid.add(new JLabel("Jenis Ban"));
        grid.add(new JLabel("Compound"));

        grid.add(txtKode);
        grid.add(txtMerk);
        grid.add(txtUkuran);
        grid.add(cmbJenis);
        grid.add(cmbCompound);

        grid.add(new JLabel("Harga Jual (Rp) *"));
        grid.add(new JLabel("Stok Awal / Saat Ini *"));
        grid.add(new JLabel("Stok Minimum"));
        grid.add(new JLabel("Catatan / Spesifikasi Produk"));
        grid.add(new JLabel(""));

        grid.add(txtHarga);
        grid.add(txtStok);
        grid.add(txtMinStok);
        grid.add(txtSpesifikasi);
        grid.add(new JLabel(""));

        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionBar.add(btnBaru);
        actionBar.add(btnSesuaikanStok);
        actionBar.add(btnHapus);
        actionBar.add(btnSimpan);

        wrapper.add(grid, BorderLayout.CENTER);
        wrapper.add(actionBar, BorderLayout.SOUTH);

        btnBaru.addActionListener(e -> clearForm());
        btnSimpan.addActionListener(e -> handleSimpan());
        btnSesuaikanStok.addActionListener(e -> handleSesuaikanStok());
        btnHapus.addActionListener(e -> handleHapus());

        return wrapper;
    }

    private void onRowSelected() {
        ProdukBan p = tableModel.getItemAt(table.getSelectedRow());
        if (p == null) {
            txtDetailInfo.setText("");
            return;
        }

        selectedBanId = p.getIdBan();
        txtKode.setText(p.getKodeBan());
        txtMerk.setText(p.getMerkBan());
        txtUkuran.setText(p.getUkuranBan());
        cmbJenis.setSelectedItem(p.getJenisBan());
        cmbCompound.setSelectedItem(p.getCompound());
        txtHarga.setText(String.format("%.0f", p.getHargaJual()));
        txtStok.setText(String.valueOf(p.getStok()));
        txtMinStok.setText(String.valueOf(p.getStokMinimum()));
        txtSpesifikasi.setText(p.getSpesifikasiInfo());

        txtDetailInfo.setText(String.format(
                "Kode Ban: %s | Merk: %s | Ukuran: %s | Posisi: %s | Compound: %s%n" +
                "Harga Jual: Rp %,.0f | Stok Tersedia: %d unit (Batas Minimum: %d unit) | Status: %s%n" +
                "Spesifikasi / Keterangan: %s",
                p.getKodeBan(), p.getMerkBan(), p.getUkuranBan(), p.getJenisBan(), p.getCompound(),
                p.getHargaJual(), p.getStok(), p.getStokMinimum(), p.getStatusStok(),
                p.getSpesifikasiInfo()
        ));
    }

    private void handleSimpan() {
        if (selectedBanId == null && !UserSession.can("produk", "tambah")) {
            JOptionPane.showMessageDialog(this, "Anda tidak memiliki izin menambah produk.");
            return;
        }
        if (selectedBanId != null && !UserSession.can("produk", "ubah")) {
            JOptionPane.showMessageDialog(this, "Anda tidak memiliki izin mengubah produk.");
            return;
        }

        controller.saveOrUpdateProduk(
                selectedBanId,
                txtKode.getText(),
                txtMerk.getText(),
                txtUkuran.getText(),
                String.valueOf(cmbJenis.getSelectedItem()),
                String.valueOf(cmbCompound.getSelectedItem()),
                txtHarga.getText(),
                txtStok.getText(),
                txtMinStok.getText(),
                txtSpesifikasi.getText()
        );
    }

    private void handleSesuaikanStok() {
        if (!UserSession.can("produk", "ubah")) {
            JOptionPane.showMessageDialog(this, "Anda tidak memiliki izin mengubah stok.");
            return;
        }
        ProdukBan p = tableModel.getItemAt(table.getSelectedRow());
        if (p == null) {
            JOptionPane.showMessageDialog(this, "Pilih produk ban di tabel terlebih dahulu.");
            return;
        }

        String[] pilihan = {"Tambah Stok (Masuk)", "Kurangi Stok (Keluar/Rusak)", "Set Stok Opname"};
        String pilih = (String) JOptionPane.showInputDialog(
                this,
                "Produk: " + p.getMerkBan() + " " + p.getUkuranBan() + " (Stok saat ini: " + p.getStok() + ")",
                "Manajemen Stok Ban",
                JOptionPane.QUESTION_MESSAGE,
                null,
                pilihan,
                pilihan[0]
        );
        if (pilih == null) return;

        String modeStok = pilih.startsWith("Tambah") ? "add" : (pilih.startsWith("Kurangi") ? "sub" : "set");
        String qtyInput = JOptionPane.showInputDialog(this, "Masukkan jumlah unit:");
        if (qtyInput == null || qtyInput.isBlank()) return;

        try {
            int qty = Integer.parseInt(qtyInput.trim());
            if (qty < 0) {
                JOptionPane.showMessageDialog(this, "Jumlah unit tidak boleh negatif.");
                return;
            }
            controller.updateStok(p.getIdBan(), modeStok, qty);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Jumlah unit harus angka bulat.");
        }
    }

    private void handleHapus() {
        if (!UserSession.can("produk", "hapus")) {
            JOptionPane.showMessageDialog(this, "Anda tidak memiliki izin menghapus produk.");
            return;
        }
        ProdukBan p = tableModel.getItemAt(table.getSelectedRow());
        if (p == null) {
            JOptionPane.showMessageDialog(this, "Pilih produk ban yang akan dihapus.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Hapus produk " + p.getMerkBan() + " (" + p.getUkuranBan() + ")?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm == JOptionPane.YES_OPTION) {
            controller.deleteProduk(p.getIdBan());
        }
    }

    private void applyPermissions() {
        boolean canAdd = UserSession.can("produk", "tambah");
        boolean canEdit = UserSession.can("produk", "ubah");
        boolean canDelete = UserSession.can("produk", "hapus");

        btnSimpan.setEnabled(canAdd || canEdit);
        btnSesuaikanStok.setEnabled(canEdit);
        btnHapus.setEnabled(canDelete);
    }

    public void setProdukList(List<ProdukBan> list) {
        tableModel.setItems(list);
    }

    public void refreshData() {
        controller.loadProduk(
                txtCari.getText().trim(),
                String.valueOf(cmbFilterJenis.getSelectedItem()),
                chkLowStock.isSelected()
        );
    }

    public void clearForm() {
        selectedBanId = null;
        table.clearSelection();
        txtKode.setText("");
        txtMerk.setText("");
        txtUkuran.setText("");
        cmbJenis.setSelectedIndex(0);
        cmbCompound.setSelectedIndex(0);
        txtHarga.setText("");
        txtStok.setText("");
        txtMinStok.setText("5");
        txtSpesifikasi.setText("");
        txtDetailInfo.setText("");
    }
}