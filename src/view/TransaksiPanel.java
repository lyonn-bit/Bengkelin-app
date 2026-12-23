package view;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import controller.TransaksiController;
import model.UserSession;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.table.DefaultTableModel;
import javax.swing.RowFilter;
import javax.swing.table.TableRowSorter;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutionException;
import java.util.regex.Pattern;

public class TransaksiPanel extends JPanel {
    private static final Color PAGE_BG = new Color(243, 245, 248);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color PRIMARY = new Color(35, 126, 190);
    private static final double SERVICE_FEE_RATE = 0.05;
    private static final double TAX_RATE = 0.11;

    private final TransaksiController controller = new TransaksiController();
    private final JTabbedPane tabs = new JTabbedPane();
    private final JComboBox<CustomerOption> cmbPelanggan = new JComboBox<>();
    private final JComboBox<ServiceOption> cmbPelayanan = new JComboBox<>();
    private final JComboBox<ProductOption> cmbProduk = new JComboBox<>();
    private final JSpinner spnJumlah = new JSpinner(new SpinnerNumberModel(1, 1, 99, 1));
    private final JComboBox<TransactionOption> cmbPembayaran = new JComboBox<>();
    private final JComboBox<String> cmbMetodePembayaran =
            new JComboBox<>(new String[]{"Tunai", "QRIS", "Transfer Bank"});
    private final JComboBox<TransactionOption> cmbBukti = new JComboBox<>();
    private final JTextField txtUangDiterima = new JTextField();
    private final JTextField txtCariRiwayat = new JTextField(20);
    private final JButton btnBatalkanTransaksi = new JButton("Batalkan transaksi");
    private final JLabel lblSubtotal = new JLabel("Rp0");
    private final JLabel lblBiayaLayanan = new JLabel("Rp0");
    private final JLabel lblPajak = new JLabel("Rp0");
    private final JLabel lblTotal = new JLabel("Rp0");
    private final JLabel lblJumlahItem = new JLabel("0 item");
    private final JLabel lblTagihan = new JLabel("Total tagihan: Rp0");
    private final JLabel lblKembalian = new JLabel("Kembalian: Rp0");
    private final JTextArea txtBukti = new JTextArea();
    private final DefaultTableModel cartModel = new DefaultTableModel(
            new Object[]{"Produk", "Harga", "Qty", "Subtotal"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) { return false; }
    };
    private final DefaultTableModel historyModel = new DefaultTableModel(new Object[]{
            "No. Transaksi", "Tanggal", "Pelanggan", "Total", "Metode", "Status"
    }, 0) {
        @Override
        public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable cartTable = new JTable(cartModel);
    private final JTable historyTable = new JTable(historyModel);
    private final TableRowSorter<DefaultTableModel> historySorter = new TableRowSorter<>(historyModel);
    private final List<CartLine> cart = new ArrayList<>();
    private List<JsonObject> transactions = new ArrayList<>();
    private List<JsonObject> customers = new ArrayList<>();
    private List<JsonObject> products = new ArrayList<>();
    private List<JsonObject> services = new ArrayList<>();
    private Integer paymentTargetId;
    private Integer receiptTargetId;
    private boolean syncingOptions;

    public TransaksiPanel() {
        setLayout(new BorderLayout(0, 10));
        setBackground(PAGE_BG);
        setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        add(buildHeader(), BorderLayout.NORTH);

        tabs.addTab("Buat Transaksi", createCreateTab());
        tabs.addTab("Pembayaran", createPaymentTab());
        tabs.addTab("Riwayat", createHistoryTab());
        tabs.addTab("Bukti", createReceiptTab());
        add(tabs, BorderLayout.CENTER);

        cmbPelanggan.addActionListener(e -> customerChanged());
        cmbPelayanan.addActionListener(e -> serviceChanged());
        cmbProduk.addActionListener(e -> updateAddButton());
        cmbPembayaran.addActionListener(e -> updatePaymentFields());
        cmbMetodePembayaran.addActionListener(e -> updatePaymentFields());
        cmbBukti.addActionListener(e -> updateReceipt());
        historyTable.getSelectionModel().addListSelectionListener(this::updateCancelButton);
        txtUangDiterima.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { updateChangePreview(); }
            @Override
            public void removeUpdate(DocumentEvent e) { updateChangePreview(); }
            @Override
            public void changedUpdate(DocumentEvent e) { updateChangePreview(); }
        });
        txtCariRiwayat.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { filterHistory(); }
            @Override
            public void removeUpdate(DocumentEvent e) { filterHistory(); }
            @Override
            public void changedUpdate(DocumentEvent e) { filterHistory(); }
        });
        loadData();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("Transaksi");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
        JLabel subtitle = new JLabel("Buat transaksi penjualan, kelola pembayaran, dan cetak bukti.");
        subtitle.setForeground(new Color(103, 113, 124));
        JPanel labels = new JPanel(new GridLayout(2, 1, 0, 3));
        labels.setOpaque(false);
        labels.add(title);
        labels.add(subtitle);
        header.add(labels, BorderLayout.WEST);
        return header;
    }

    private JPanel createCreateTab() {
        JPanel page = createPage();
        JPanel columns = new JPanel(new BorderLayout(14, 0));
        columns.setOpaque(false);

        JPanel entryCard = createCard();
        entryCard.setLayout(new BorderLayout(0, 12));
        JPanel selectors = new JPanel(new GridLayout(2, 2, 10, 6));
        selectors.setOpaque(false);
        selectors.add(new JLabel("Pelanggan"));
        selectors.add(new JLabel("Pelayanan (opsional)"));
        selectors.add(cmbPelanggan);
        selectors.add(cmbPelayanan);
        entryCard.add(selectors, BorderLayout.NORTH);

        JPanel items = new JPanel(new BorderLayout(0, 8));
        items.setOpaque(false);
        JPanel productControls = new JPanel(new GridLayout(2, 2, 10, 6));
        productControls.setOpaque(false);
        productControls.add(new JLabel("Produk"));
        productControls.add(new JLabel("Jumlah"));
        productControls.add(cmbProduk);
        productControls.add(spnJumlah);
        items.add(productControls, BorderLayout.NORTH);
        configureTable(cartTable);
        cartTable.setRowHeight(32);
        items.add(new JScrollPane(cartTable), BorderLayout.CENTER);
        JPanel itemActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        itemActions.setOpaque(false);
        JButton btnAdd = new JButton("+ Tambah item");
        JButton btnRemove = new JButton("Hapus item");
        JButton btnClear = new JButton("Kosongkan");
        btnAdd.addActionListener(e -> addCartItem());
        btnRemove.addActionListener(e -> removeCartItem());
        btnClear.addActionListener(e -> clearCart());
        itemActions.add(btnAdd);
        itemActions.add(btnRemove);
        itemActions.add(btnClear);
        items.add(itemActions, BorderLayout.SOUTH);
        entryCard.add(items, BorderLayout.CENTER);
        columns.add(entryCard, BorderLayout.CENTER);

        JPanel summary = createCard();
        summary.setPreferredSize(new Dimension(255, 0));
        summary.setLayout(new BorderLayout(0, 12));
        JLabel summaryTitle = new JLabel("Ringkasan");
        summaryTitle.setFont(summaryTitle.getFont().deriveFont(Font.BOLD, 16f));
        JPanel values = new JPanel(new GridLayout(6, 1, 0, 8));
        values.setOpaque(false);
        values.add(lblJumlahItem);
        values.add(summaryRow("Subtotal", lblSubtotal));
        values.add(summaryRow("Layanan 5%", lblBiayaLayanan));
        values.add(summaryRow("PPN 11%", lblPajak));
        JPanel totalRow = new JPanel(new BorderLayout());
        totalRow.setOpaque(false);
        JLabel totalLabel = new JLabel("TOTAL");
        totalLabel.setFont(totalLabel.getFont().deriveFont(Font.BOLD));
        lblTotal.setHorizontalAlignment(SwingConstants.RIGHT);
        lblTotal.setFont(lblTotal.getFont().deriveFont(Font.BOLD, 20f));
        lblTotal.setForeground(new Color(30, 82, 130));
        totalRow.add(totalLabel, BorderLayout.WEST);
        totalRow.add(lblTotal, BorderLayout.EAST);
        values.add(totalRow);
        JButton btnProceed = new JButton("Lanjut bayar");
        btnProceed.setBackground(PRIMARY);
        btnProceed.setForeground(Color.WHITE);
        btnProceed.setEnabled(UserSession.can("transaksi", "tambah"));
        btnProceed.addActionListener(e -> createTransaction());
        summary.add(summaryTitle, BorderLayout.NORTH);
        summary.add(values, BorderLayout.CENTER);
        summary.add(btnProceed, BorderLayout.SOUTH);
        columns.add(summary, BorderLayout.EAST);
        page.add(columns, BorderLayout.CENTER);
        updateAddButton();
        return page;
    }

    private JPanel createPaymentTab() {
        JPanel page = createPage();
        JPanel card = createCard();
        card.setLayout(new BorderLayout(0, 16));
        JLabel title = new JLabel("Pembayaran");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 17f));
        card.add(title, BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridLayout(3, 2, 12, 12));
        fields.setOpaque(false);
        fields.add(new JLabel("Transaksi belum dibayar"));
        fields.add(cmbPembayaran);
        fields.add(new JLabel("Metode pembayaran"));
        fields.add(cmbMetodePembayaran);
        fields.add(new JLabel("Uang diterima"));
        fields.add(txtUangDiterima);
        card.add(fields, BorderLayout.CENTER);

        JPanel actions = new JPanel(new BorderLayout());
        actions.setOpaque(false);
        JPanel amountInfo = new JPanel(new GridLayout(2, 1, 0, 5));
        amountInfo.setOpaque(false);
        lblTagihan.setFont(lblTagihan.getFont().deriveFont(Font.BOLD, 15f));
        lblKembalian.setForeground(new Color(86, 97, 109));
        amountInfo.add(lblTagihan);
        amountInfo.add(lblKembalian);
        JButton btnPay = new JButton("Konfirmasi pembayaran");
        btnPay.setBackground(PRIMARY);
        btnPay.setForeground(Color.WHITE);
        btnPay.setEnabled(UserSession.can("transaksi", "ubah"));
        btnPay.addActionListener(e -> processPayment());
        actions.add(amountInfo, BorderLayout.WEST);
        actions.add(btnPay, BorderLayout.EAST);
        card.add(actions, BorderLayout.SOUTH);
        page.add(card, BorderLayout.NORTH);
        return page;
    }

    private JPanel createHistoryTab() {
        JPanel page = createPage();
        JPanel card = createCard();
        card.setLayout(new BorderLayout(0, 10));
        JPanel toolbar = new JPanel(new BorderLayout(8, 0));
        toolbar.setOpaque(false);
        JLabel title = new JLabel("Riwayat transaksi");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
        JPanel search = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        search.setOpaque(false);
        txtCariRiwayat.putClientProperty("JTextField.placeholderText", "Cari nomor transaksi atau pelanggan");
        JButton refresh = new JButton("Muat ulang");
        refresh.addActionListener(e -> loadData());
        btnBatalkanTransaksi.setEnabled(false);
        btnBatalkanTransaksi.addActionListener(e -> cancelSelectedTransaction());
        search.add(txtCariRiwayat);
        search.add(btnBatalkanTransaksi);
        search.add(refresh);
        toolbar.add(title, BorderLayout.WEST);
        toolbar.add(search, BorderLayout.EAST);
        card.add(toolbar, BorderLayout.NORTH);

        historyTable.setRowSorter(historySorter);
        historyTable.setRowHeight(32);
        historyTable.getTableHeader().setReorderingAllowed(false);
        card.add(new JScrollPane(historyTable), BorderLayout.CENTER);
        page.add(card, BorderLayout.CENTER);
        return page;
    }

    private JPanel createReceiptTab() {
        JPanel page = createPage();
        JPanel card = createCard();
        card.setLayout(new BorderLayout(0, 10));
        JPanel toolbar = new JPanel(new BorderLayout(8, 0));
        toolbar.setOpaque(false);
        JLabel label = new JLabel("Pilih transaksi lunas");
        toolbar.add(label, BorderLayout.WEST);
        toolbar.add(cmbBukti, BorderLayout.CENTER);
        JButton print = new JButton("Cetak bukti");
        print.addActionListener(e -> printReceipt());
        toolbar.add(print, BorderLayout.EAST);
        card.add(toolbar, BorderLayout.NORTH);
        txtBukti.setEditable(false);
        txtBukti.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        txtBukti.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        card.add(new JScrollPane(txtBukti), BorderLayout.CENTER);
        page.add(card, BorderLayout.CENTER);
        return page;
    }

    private JPanel createPage() {
        JPanel page = new JPanel(new BorderLayout());
        page.setBackground(PAGE_BG);
        page.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));
        return page;
    }

    private JPanel createCard() {
        JPanel card = new JPanel();
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(221, 226, 232)),
                BorderFactory.createEmptyBorder(14, 14, 14, 14)));
        return card;
    }

    private JPanel summaryRow(String title, JLabel value) {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setOpaque(false);
        row.add(new JLabel(title), BorderLayout.WEST);
        value.setHorizontalAlignment(SwingConstants.RIGHT);
        row.add(value, BorderLayout.EAST);
        return row;
    }

    public void loadData() {
        new SwingWorker<List<List<JsonObject>>, Void>() {
            @Override
            protected List<List<JsonObject>> doInBackground() throws Exception {
                List<List<JsonObject>> result = new ArrayList<>();
                result.add(controller.getTransactions());
                result.add(controller.getCustomers());
                result.add(controller.getProducts());
                result.add(controller.getServices());
                return result;
            }

            @Override
            protected void done() {
                try {
                    List<List<JsonObject>> result = get();
                    transactions = result.get(0);
                    customers = result.get(1);
                    products = result.get(2);
                    services = result.get(3);
                    populateInputOptions();
                    populateTransactionOptions();
                    populateHistory();
                    updatePaymentFields();
                    updateReceipt();
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    showError("Pemuatan data transaksi terhenti.");
                } catch (ExecutionException ex) {
                    showError("Gagal memuat data transaksi:\n" + errorMessage(ex));
                }
            }
        }.execute();
    }

    private void populateInputOptions() {
        syncingOptions = true;
        cmbPelanggan.removeAllItems();
        for (JsonObject customer : customers) {
            cmbPelanggan.addItem(new CustomerOption(
                    integerValue(customer, "id"),
                    value(customer, "nama"),
                    value(customer, "nomor_telepon")));
        }

        cmbPelayanan.removeAllItems();
        cmbPelayanan.addItem(ServiceOption.none());
        for (JsonObject service : services) {
            String status = value(service, "status");
            String transactionId = value(service, "id_transaksi");
            if (!"Selesai".equalsIgnoreCase(status)
                    || (!transactionId.isBlank() && !"0".equals(transactionId))) {
                continue;
            }
            cmbPelayanan.addItem(new ServiceOption(service,
                    value(service, "nomor_antrean") + " · " + value(service, "nomor_polisi")));
        }

        cmbProduk.removeAllItems();
        for (JsonObject product : products) {
            int stock = integerValue(product, "stok");
            if (stock <= 0) continue;
            cmbProduk.addItem(new ProductOption(
                    integerValue(product, "id_ban", "id"),
                    value(product, "merk_ban") + " " + value(product, "tipe_ban", "jenis_ban")
                            + " " + value(product, "ukuran_ban"),
                    numberValue(product, "harga_jual", "harga_ban"),
                    stock));
        }
        syncingOptions = false;
        updateAddButton();
        updateCartSummary();
    }

    private void populateTransactionOptions() {
        cmbPembayaran.removeAllItems();
        cmbBukti.removeAllItems();
        for (JsonObject transaction : transactions) {
            int id = integerValue(transaction, "id_transaksi", "id");
            if (id <= 0) continue;
            String label = value(transaction, "no_transaksi");
            if (label.isBlank()) label = "TRX-" + id;
            label += " · " + value(transaction, "nama_pelanggan") + " · "
                    + formatCurrency(amount(transaction));
            String status = value(transaction, "status_pembayaran");
            if ("Belum Lunas".equalsIgnoreCase(status)) {
                cmbPembayaran.addItem(new TransactionOption(transaction, label));
            } else if ("Lunas".equalsIgnoreCase(status) || "paid".equalsIgnoreCase(status)) {
                cmbBukti.addItem(new TransactionOption(transaction, label));
            }
        }
        if (paymentTargetId != null) {
            selectTransaction(cmbPembayaran, paymentTargetId);
            paymentTargetId = null;
        }
        if (receiptTargetId != null) {
            selectTransaction(cmbBukti, receiptTargetId);
            receiptTargetId = null;
            tabs.setSelectedIndex(3);
        }
    }

    private void selectTransaction(JComboBox<TransactionOption> combo, int id) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            TransactionOption option = combo.getItemAt(i);
            if (integerValue(option.data, "id_transaksi", "id") == id) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void populateHistory() {
        historyModel.setRowCount(0);
        for (JsonObject transaction : transactions) {
            historyModel.addRow(new Object[]{
                    value(transaction, "no_transaksi"),
                    value(transaction, "tanggal_transaksi", "tanggal"),
                    value(transaction, "nama_pelanggan"),
                    formatCurrency(amount(transaction)),
                    value(transaction, "metode_pembayaran"),
                    value(transaction, "status_pembayaran")
            });
        }
        filterHistory();
        updateCancelButton(null);
    }

    private void updateCancelButton(ListSelectionEvent event) {
        if (event != null && event.getValueIsAdjusting()) return;
        int selectedRow = historyTable.getSelectedRow();
        boolean canCancel = UserSession.can("transaksi", "hapus") && selectedRow >= 0;
        if (canCancel) {
            int modelRow = historyTable.convertRowIndexToModel(selectedRow);
            canCancel = modelRow < transactions.size()
                    && "Belum Lunas".equalsIgnoreCase(
                            value(transactions.get(modelRow), "status_pembayaran"));
        }
        btnBatalkanTransaksi.setEnabled(canCancel);
    }

    private void cancelSelectedTransaction() {
        if (!UserSession.can("transaksi", "hapus")) {
            showWarning("Anda tidak memiliki izin membatalkan transaksi.");
            return;
        }
        int selectedRow = historyTable.getSelectedRow();
        if (selectedRow < 0) {
            showWarning("Pilih transaksi yang akan dibatalkan.");
            return;
        }
        int modelRow = historyTable.convertRowIndexToModel(selectedRow);
        if (modelRow >= transactions.size()) {
            showError("Data transaksi yang dipilih tidak tersedia.");
            return;
        }
        JsonObject selected = transactions.get(modelRow);
        if (!"Belum Lunas".equalsIgnoreCase(value(selected, "status_pembayaran"))) {
            showWarning("Hanya transaksi yang belum lunas yang dapat dibatalkan.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Batalkan transaksi " + value(selected, "no_transaksi")
                        + "? Data tetap tersimpan sebagai riwayat pembatalan.",
                "Konfirmasi pembatalan",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;

        int transactionId = integerValue(selected, "id_transaksi", "id");
        btnBatalkanTransaksi.setEnabled(false);
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                controller.cancelTransaction(transactionId);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    loadData();
                    JOptionPane.showMessageDialog(TransaksiPanel.this,
                            "Transaksi berhasil dibatalkan. Data tetap tersimpan.",
                            "Transaksi dibatalkan", JOptionPane.INFORMATION_MESSAGE);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    showError("Pembatalan transaksi terhenti.");
                } catch (ExecutionException ex) {
                    showError("Gagal membatalkan transaksi:\n" + errorMessage(ex));
                    updateCancelButton(null);
                }
            }
        }.execute();
    }

    private void addCartItem() {
        ProductOption product = (ProductOption) cmbProduk.getSelectedItem();
        if (product == null) {
            showWarning("Pilih produk yang akan ditambahkan.");
            return;
        }
        int quantity = (Integer) spnJumlah.getValue();
        CartLine existing = findCartLine(product.id);
        int currentQuantity = existing == null ? 0 : existing.quantity;
        if (currentQuantity + quantity > product.stock) {
            showWarning("Jumlah melebihi stok tersedia (" + product.stock + ").");
            return;
        }
        if (existing == null) {
            cart.add(new CartLine(product, quantity));
        } else {
            existing.quantity += quantity;
        }
        updateCartTable();
        updateCartSummary();
    }

    private void removeCartItem() {
        int row = cartTable.getSelectedRow();
        if (row < 0) {
            showWarning("Pilih item yang akan dihapus.");
            return;
        }
        cart.remove(cartTable.convertRowIndexToModel(row));
        updateCartTable();
        updateCartSummary();
    }

    private void clearCart() {
        cart.clear();
        updateCartTable();
        updateCartSummary();
    }

    private CartLine findCartLine(int productId) {
        for (CartLine line : cart) {
            if (line.product.id == productId) return line;
        }
        return null;
    }

    private void updateCartTable() {
        cartModel.setRowCount(0);
        for (CartLine line : cart) {
            cartModel.addRow(new Object[]{
                    line.product.name,
                    formatCurrency(line.product.price),
                    line.quantity,
                    formatCurrency(line.subtotal())
            });
        }
    }

    private void updateCartSummary() {
        double subtotal = subtotal();
        double serviceFee = Math.round(subtotal * SERVICE_FEE_RATE);
        double tax = Math.round((subtotal + serviceFee) * TAX_RATE);
        double total = subtotal + serviceFee + tax;
        int itemCount = cart.stream().mapToInt(line -> line.quantity).sum();
        lblJumlahItem.setText(itemCount + " item");
        lblSubtotal.setText(formatCurrency(subtotal));
        lblBiayaLayanan.setText(formatCurrency(serviceFee));
        lblPajak.setText(formatCurrency(tax));
        lblTotal.setText(formatCurrency(total));
    }

    private double subtotal() {
        return cart.stream().mapToDouble(CartLine::subtotal).sum();
    }

    private void updateAddButton() {
        boolean canAdd = UserSession.can("transaksi", "tambah");
        cmbPelanggan.setEnabled(canAdd);
        cmbPelayanan.setEnabled(canAdd);
        cmbProduk.setEnabled(canAdd);
        spnJumlah.setEnabled(canAdd);
    }

    private void customerChanged() {
        if (syncingOptions) return;
        ServiceOption selectedService = (ServiceOption) cmbPelayanan.getSelectedItem();
        CustomerOption selectedCustomer = (CustomerOption) cmbPelanggan.getSelectedItem();
        if (selectedService != null && selectedService.id() > 0
                && selectedCustomer != null && selectedService.customerId() != selectedCustomer.id) {
            cmbPelayanan.setSelectedIndex(0);
        }
    }

    private void serviceChanged() {
        if (syncingOptions) return;
        ServiceOption service = (ServiceOption) cmbPelayanan.getSelectedItem();
        if (service == null || service.id() <= 0) return;
        int customerId = service.customerId();
        for (int i = 0; i < cmbPelanggan.getItemCount(); i++) {
            if (cmbPelanggan.getItemAt(i).id == customerId) {
                cmbPelanggan.setSelectedIndex(i);
                break;
            }
        }
    }

    private void createTransaction() {
        if (!UserSession.can("transaksi", "tambah")) {
            showWarning("Anda tidak memiliki izin membuat transaksi.");
            return;
        }
        CustomerOption customer = (CustomerOption) cmbPelanggan.getSelectedItem();
        ServiceOption service = (ServiceOption) cmbPelayanan.getSelectedItem();
        if (customer == null) {
            showWarning("Pilih pelanggan terlebih dahulu.");
            return;
        }
        if (cart.isEmpty()) {
            showWarning("Tambahkan minimal satu produk ke transaksi.");
            return;
        }
        if (service != null && service.id() > 0 && service.customerId() != customer.id) {
            showWarning("Pelanggan pelayanan harus sama dengan pelanggan transaksi.");
            return;
        }
        List<JsonObject> items = new ArrayList<>();
        for (CartLine line : cart) {
            JsonObject item = new JsonObject();
            item.addProperty("id_produk", line.product.id);
            item.addProperty("qty", line.quantity);
            items.add(item);
        }
        Integer serviceId = service == null || service.id() <= 0 ? null : service.id();
        new SwingWorker<JsonObject, Void>() {
            @Override
            protected JsonObject doInBackground() throws Exception {
                return controller.createTransaction(customer.id, serviceId, items);
            }

            @Override
            protected void done() {
                try {
                    JsonObject response = get();
                    JsonObject data = response.getAsJsonObject("data");
                    paymentTargetId = integerValue(data, "id_transaksi");
                    clearCart();
                    loadData();
                    tabs.setSelectedIndex(1);
                    JOptionPane.showMessageDialog(TransaksiPanel.this,
                            "Transaksi berhasil dibuat. Silakan lanjutkan ke pembayaran.",
                            "Transaksi dibuat", JOptionPane.INFORMATION_MESSAGE);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    showError("Pembuatan transaksi terhenti.");
                } catch (ExecutionException ex) {
                    showError("Gagal membuat transaksi:\n" + errorMessage(ex));
                }
            }
        }.execute();
    }

    private void processPayment() {
        if (!UserSession.can("transaksi", "ubah")) {
            showWarning("Anda tidak memiliki izin memproses pembayaran.");
            return;
        }
        TransactionOption transaction = (TransactionOption) cmbPembayaran.getSelectedItem();
        if (transaction == null) {
            showWarning("Tidak ada transaksi yang menunggu pembayaran.");
            return;
        }
        double due = amount(transaction.data);
        double received;
        String method = String.valueOf(cmbMetodePembayaran.getSelectedItem());
        try {
            received = "Tunai".equals(method) ? parseMoney(txtUangDiterima.getText()) : due;
        } catch (NumberFormatException ex) {
            showWarning("Masukkan jumlah uang yang diterima dengan format angka yang benar.");
            return;
        }
        if (received < due) {
            showWarning("Uang diterima belum mencukupi total tagihan.");
            return;
        }
        int id = integerValue(transaction.data, "id_transaksi", "id");
        double paymentAmount = received;
        new SwingWorker<JsonObject, Void>() {
            @Override
            protected JsonObject doInBackground() throws Exception {
                return controller.processPayment(id, method, paymentAmount);
            }

            @Override
            protected void done() {
                try {
                    get();
                    receiptTargetId = id;
                    loadData();
                    JOptionPane.showMessageDialog(TransaksiPanel.this,
                            "Pembayaran berhasil. Stok produk telah diperbarui.",
                            "Pembayaran berhasil", JOptionPane.INFORMATION_MESSAGE);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    showError("Pemrosesan pembayaran terhenti.");
                } catch (ExecutionException ex) {
                    showError("Gagal memproses pembayaran:\n" + errorMessage(ex));
                }
            }
        }.execute();
    }

    private void updatePaymentFields() {
        TransactionOption transaction = (TransactionOption) cmbPembayaran.getSelectedItem();
        if (transaction == null) {
            lblTagihan.setText("Total tagihan: Rp0");
            txtUangDiterima.setText("");
            txtUangDiterima.setEnabled(false);
            lblKembalian.setText("Kembalian: Rp0");
            return;
        }
        double due = amount(transaction.data);
        lblTagihan.setText("Total tagihan: " + formatCurrency(due));
        boolean cash = "Tunai".equals(String.valueOf(cmbMetodePembayaran.getSelectedItem()));
        txtUangDiterima.setEnabled(cash);
        txtUangDiterima.setText(String.format(Locale.ROOT, "%.0f", due));
        updateChangePreview();
    }

    private void updateChangePreview() {
        TransactionOption transaction = (TransactionOption) cmbPembayaran.getSelectedItem();
        if (transaction == null) {
            lblKembalian.setText("Kembalian: Rp0");
            return;
        }
        double change = 0;
        try {
            change = Math.max(0, parseMoney(txtUangDiterima.getText()) - amount(transaction.data));
        } catch (NumberFormatException ignored) {
            // Keep the preview at zero until the input becomes a valid amount.
        }
        lblKembalian.setText("Kembalian: " + formatCurrency(change));
    }

    private void filterHistory() {
        String query = txtCariRiwayat.getText().trim();
        historySorter.setRowFilter(query.isEmpty()
                ? null
                : RowFilter.regexFilter("(?i)" + Pattern.quote(query)));
    }

    private void updateReceipt() {
        TransactionOption option = (TransactionOption) cmbBukti.getSelectedItem();
        if (option == null) {
            txtBukti.setText("Belum ada transaksi lunas untuk ditampilkan.");
            return;
        }
        JsonObject item = option.data;
        StringBuilder receipt = new StringBuilder()
                .append("                 BENGKELIN\n")
                .append("             BUKTI PEMBAYARAN\n")
                .append("----------------------------------------------\n")
                .append("No. Transaksi : ").append(value(item, "no_transaksi")).append('\n')
                .append("No. Bukti     : ").append(value(item, "nomor_bukti")).append('\n')
                .append("Pelanggan     : ").append(value(item, "nama_pelanggan")).append('\n')
                .append("Tanggal       : ").append(value(item, "tanggal_transaksi")).append('\n')
                .append("Metode        : ").append(value(item, "metode_pembayaran")).append('\n')
                .append("----------------------------------------------\n");
        if (item.has("items") && item.get("items").isJsonArray()) {
            JsonArray lines = item.getAsJsonArray("items");
            for (int i = 0; i < lines.size(); i++) {
                JsonObject line = lines.get(i).getAsJsonObject();
                receipt.append(value(line, "nama_produk")).append(" x ")
                        .append(value(line, "qty")).append("  ")
                        .append(displayAmount(value(line, "sub_total"))).append('\n');
            }
        }
        receipt.append("----------------------------------------------\n")
                .append("Subtotal      : ").append(displayAmount(value(item, "subtotal"))).append('\n')
                .append("Layanan       : ").append(displayAmount(value(item, "biaya_layanan"))).append('\n')
                .append("PPN           : ").append(displayAmount(value(item, "pajak"))).append('\n')
                .append("TOTAL         : ").append(displayAmount(value(item, "total_bayar"))).append('\n')
                .append("Diterima      : ").append(displayAmount(value(item, "uang_diterima"))).append('\n')
                .append("Kembalian     : ").append(displayAmount(value(item, "kembali"))).append('\n')
                .append("----------------------------------------------\n")
                .append("Terima kasih telah berbelanja.");
        txtBukti.setText(receipt.toString());
        txtBukti.setCaretPosition(0);
    }

    private void printReceipt() {
        if (cmbBukti.getSelectedItem() == null) {
            showWarning("Pilih bukti transaksi yang sudah lunas.");
            return;
        }
        try {
            txtBukti.print(null, null);
        } catch (Exception ex) {
            showError("Gagal mencetak bukti pembayaran:\n" + ex.getMessage());
        }
    }

    private static void configureTable(JTable table) {
        table.setRowHeight(30);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setBackground(new Color(34, 79, 119));
        table.getTableHeader().setForeground(Color.WHITE);
    }

    private static double amount(JsonObject item) {
        return numberValue(item, "total_bayar", "total_transaksi", "grand_total", "total");
    }

    private static double numberValue(JsonObject object, String... keys) {
        String text = value(object, keys);
        if (text.isBlank()) return 0;
        try {
            return Double.parseDouble(text);
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

    private static int integerValue(JsonObject object, String... keys) {
        String text = value(object, keys);
        if (text.isBlank()) return 0;
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

    private static String value(JsonObject object, String... keys) {
        for (String key : keys) {
            if (object.has(key) && !object.get(key).isJsonNull()) {
                return object.get(key).getAsString();
            }
        }
        return "";
    }

    private static double parseMoney(String text) {
        String normalized = text == null ? "" : text.trim().replaceAll("[^0-9,.-]", "");
        if (normalized.isBlank()) throw new NumberFormatException();
        if (normalized.contains(",")) {
            normalized = normalized.replace(".", "").replace(',', '.');
        } else {
            normalized = normalized.replace(".", "");
        }
        return Double.parseDouble(normalized);
    }

    private static String displayAmount(String value) {
        if (value.isBlank()) return "-";
        try {
            return formatCurrency(Double.parseDouble(value));
        } catch (NumberFormatException ex) {
            return value;
        }
    }

    private static String formatCurrency(double amount) {
        NumberFormat format = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));
        format.setMaximumFractionDigits(0);
        return format.format(amount);
    }

    private String errorMessage(Exception exception) {
        Throwable cause = exception.getCause() == null ? exception : exception.getCause();
        return cause.getMessage() == null ? cause.getClass().getSimpleName() : cause.getMessage();
    }

    private void showWarning(String message) {
        JOptionPane.showMessageDialog(this, message, "Peringatan", JOptionPane.WARNING_MESSAGE);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private static final class CustomerOption {
        private final int id;
        private final String name;
        private final String phone;

        private CustomerOption(int id, String name, String phone) {
            this.id = id;
            this.name = name;
            this.phone = phone;
        }

        @Override
        public String toString() {
            return phone.isBlank() ? name : name + " · " + phone;
        }
    }

    private static final class ServiceOption {
        private final JsonObject data;
        private final String label;

        private ServiceOption(JsonObject data, String label) {
            this.data = data;
            this.label = label;
        }

        private static ServiceOption none() {
            return new ServiceOption(null, "Pilih pelayanan (opsional)");
        }

        private int id() {
            return data == null ? 0 : integerValue(data, "id_pelayanan", "id");
        }

        private int customerId() {
            return data == null ? 0 : integerValue(data, "id_pelanggan");
        }

        @Override
        public String toString() { return label; }
    }

    private static final class ProductOption {
        private final int id;
        private final String name;
        private final double price;
        private final int stock;

        private ProductOption(int id, String name, double price, int stock) {
            this.id = id;
            this.name = name.trim();
            this.price = price;
            this.stock = stock;
        }

        @Override
        public String toString() {
            return name + " · " + formatCurrency(price) + " (Stok: " + stock + ")";
        }
    }

    private static final class CartLine {
        private final ProductOption product;
        private int quantity;

        private CartLine(ProductOption product, int quantity) {
            this.product = product;
            this.quantity = quantity;
        }

        private double subtotal() {
            return product.price * quantity;
        }
    }

    private static final class TransactionOption {
        private final JsonObject data;
        private final String label;

        private TransactionOption(JsonObject data, String label) {
            this.data = data;
            this.label = label;
        }

        @Override
        public String toString() { return label; }
    }
}
