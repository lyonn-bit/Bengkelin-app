package view;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import controller.PelayananController;
import model.UserSession;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.Timer;
import javax.swing.SwingWorker;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Font;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutionException;

import realtime.RealtimeClient;

public class PelayananPanel extends JPanel {
    private static final Color PAGE_BG = new Color(243, 245, 248);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color PRIMARY = new Color(34, 126, 190);
    private final PelayananController controller = new PelayananController();
    private final JComboBox<CustomerOption> cmbPelanggan = new JComboBox<>();
    private final JComboBox<VehicleOption> cmbKendaraan = new JComboBox<>();
    private final JComboBox<ProductOption> cmbProduk = new JComboBox<>();
    private final JSpinner spnJumlah = new JSpinner(new SpinnerNumberModel(1, 1, 20, 1));
    private final JTextField txtCariAntrean = new JTextField(18);
    private final JComboBox<String> cmbFilterStatus = new JComboBox<>(
            new String[]{"Semua", "Menunggu", "Dikerjakan", "Selesai"});
    private final DefaultTableModel antreanModel = tableModel();
    private final DefaultTableModel prosesModel = tableModel();
    private final DefaultTableModel monitoringModel = new DefaultTableModel(
            new Object[]{"No. antrean", "Pelanggan", "Kendaraan", "Ban", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) { return false; }
    };
    private final DefaultTableModel pendaftaranModel = new DefaultTableModel(
            new Object[]{"Produk", "Harga", "Qty", "Subtotal"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable antreanTable = new JTable(antreanModel);
    private final JTable prosesTable = new JTable(prosesModel);
    private final JTable monitoringTable = new JTable(monitoringModel);
    private final JTable pendaftaranTable = new JTable(pendaftaranModel);
    private final JLabel lblJumlahBan = new JLabel("1 ban");
    private final JLabel lblEstimasi = new JLabel("Rp0");
    private final JLabel lblMenunggu = new JLabel("0");
    private final JLabel lblDikerjakan = new JLabel("0");
    private final JLabel lblSelesai = new JLabel("0");
    private final JLabel lblRealtimeStatus = new JLabel("Menghubungkan...");
    private final JComboBox<String> cmbFilterNotifikasi = new JComboBox<>(
            new String[]{"Semua", "Antrean baru", "Dikerjakan", "Selesai"});
    private final JPanel notificationList = new JPanel();
    private List<JsonObject> pelayananList = new ArrayList<>();
    private List<JsonObject> antreanVisible = new ArrayList<>();
    private List<JsonObject> prosesVisible = new ArrayList<>();
    private final List<ServiceNotification> notifications = new ArrayList<>();
    private final Map<Integer, String> knownStatuses = new HashMap<>();
    private final Timer realtimeTimer = new Timer(1500, e -> updateRealtimeStatus());
    private boolean loadingOptions;
    private boolean hasStatusBaseline;

    public PelayananPanel() {
        setLayout(new BorderLayout(0, 12));
        setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        setBackground(PAGE_BG);
        add(buildPageHeader(), BorderLayout.NORTH);
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Pendaftaran", createPendaftaranTab());
        tabs.addTab("Manajemen Antrean", createAntreanTab());
        tabs.addTab("Proses Pergantian Ban", createProsesTab());
        tabs.addTab("Monitoring Pelayanan", createMonitoringTab());
        tabs.addTab("Notifikasi Realtime", createNotifikasiTab());
        add(tabs, BorderLayout.CENTER);

        cmbProduk.addActionListener(e -> updatePendaftaranSummary());
        spnJumlah.addChangeListener(e -> updatePendaftaranSummary());
        cmbFilterNotifikasi.addActionListener(e -> renderNotifications());
        loadOptions();
        refreshData();
        realtimeTimer.start();
    }

    @Override
    public void removeNotify() {
        realtimeTimer.stop();
        super.removeNotify();
    }

    private JPanel buildPageHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("Pelayanan & Pergantian Ban");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
        JLabel subtitle = new JLabel("Daftarkan kendaraan, pilih ban, dan kelola antrean pergantian.");
        subtitle.setForeground(new Color(104, 113, 124));
        JPanel labels = new JPanel(new GridLayout(2, 1, 0, 4));
        labels.setOpaque(false);
        labels.add(title);
        labels.add(subtitle);
        header.add(labels, BorderLayout.WEST);
        return header;
    }

    private JPanel createPendaftaranTab() {
        JPanel panel = new JPanel(new BorderLayout(14, 14));
        panel.setBackground(PAGE_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(14, 0, 0, 0));

        JPanel columns = new JPanel(new BorderLayout(14, 0));
        columns.setOpaque(false);
        JPanel detailsCard = createCard();
        detailsCard.setLayout(new BorderLayout(0, 14));

        JPanel selectors = new JPanel(new GridLayout(2, 2, 10, 8));
        selectors.setOpaque(false);
        selectors.add(new JLabel("Pelanggan"));
        selectors.add(new JLabel("Kendaraan"));
        selectors.add(cmbPelanggan);
        selectors.add(cmbKendaraan);
        detailsCard.add(selectors, BorderLayout.NORTH);

        JPanel productSection = new JPanel(new BorderLayout(0, 8));
        productSection.setOpaque(false);
        JPanel productControls = new JPanel(new GridLayout(2, 2, 10, 6));
        productControls.setOpaque(false);
        productControls.add(new JLabel("Produk ban"));
        productControls.add(new JLabel("Jumlah"));
        productControls.add(cmbProduk);
        productControls.add(spnJumlah);
        productSection.add(productControls, BorderLayout.NORTH);
        configureTable(pendaftaranTable);
        pendaftaranTable.setRowHeight(32);
        productSection.add(new JScrollPane(pendaftaranTable), BorderLayout.CENTER);
        detailsCard.add(productSection, BorderLayout.CENTER);
        columns.add(detailsCard, BorderLayout.CENTER);

        JPanel summaryCard = createCard();
        summaryCard.setPreferredSize(new java.awt.Dimension(250, 190));
        summaryCard.setLayout(new BorderLayout(0, 12));
        JLabel summaryTitle = new JLabel("Ringkasan pelayanan");
        summaryTitle.setFont(summaryTitle.getFont().deriveFont(Font.BOLD, 16f));
        JPanel summaryValues = new JPanel(new GridLayout(4, 1, 0, 8));
        summaryValues.setOpaque(false);
        summaryValues.add(new JLabel("Jumlah ban"));
        summaryValues.add(lblJumlahBan);
        summaryValues.add(new JLabel("Estimasi biaya"));
        summaryValues.add(lblEstimasi);
        lblJumlahBan.setForeground(new Color(90, 98, 108));
        lblEstimasi.setFont(lblEstimasi.getFont().deriveFont(Font.BOLD, 20f));
        lblEstimasi.setForeground(new Color(30, 82, 130));
        JButton btnDaftar = new JButton("Daftarkan Pelayanan");
        btnDaftar.setBackground(PRIMARY);
        btnDaftar.setForeground(Color.WHITE);
        btnDaftar.setEnabled(UserSession.can("pelayanan", "tambah"));
        btnDaftar.addActionListener(e -> daftarkanPelayanan());
        summaryCard.add(summaryTitle, BorderLayout.NORTH);
        summaryCard.add(summaryValues, BorderLayout.CENTER);
        summaryCard.add(btnDaftar, BorderLayout.SOUTH);
        columns.add(summaryCard, BorderLayout.EAST);
        panel.add(columns, BorderLayout.CENTER);

        cmbPelanggan.setEnabled(UserSession.can("pelayanan", "tambah"));
        cmbKendaraan.setEnabled(UserSession.can("pelayanan", "tambah"));
        cmbProduk.setEnabled(UserSession.can("pelayanan", "tambah"));
        spnJumlah.setEnabled(UserSession.can("pelayanan", "tambah"));
        cmbPelanggan.addActionListener(e -> {
            if (!loadingOptions) {
                loadVehicles();
            }
        });
        return panel;
    }

    private JPanel createCard() {
        JPanel card = new JPanel();
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(222, 226, 232)),
                BorderFactory.createEmptyBorder(14, 14, 14, 14)));
        return card;
    }

    private JPanel createAntreanTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT));
        txtCariAntrean.putClientProperty("JTextField.placeholderText", "Cari antrean, pelanggan, atau nomor polisi");
        JButton btnCari = new JButton("Cari");
        JButton btnRefresh = new JButton("Muat Ulang");
        JButton btnPanggil = new JButton("Panggil / Mulai");
        btnPanggil.setEnabled(UserSession.can("pelayanan", "ubah"));
        filters.add(txtCariAntrean);
        filters.add(cmbFilterStatus);
        filters.add(btnCari);
        filters.add(btnRefresh);
        filters.add(btnPanggil);
        panel.add(filters, BorderLayout.NORTH);
        configureTable(antreanTable);
        panel.add(new JScrollPane(antreanTable), BorderLayout.CENTER);
        btnCari.addActionListener(e -> populateTables());
        txtCariAntrean.addActionListener(e -> populateTables());
        cmbFilterStatus.addActionListener(e -> populateTables());
        btnRefresh.addActionListener(e -> refreshData());
        btnPanggil.addActionListener(e -> updateSelectedStatus(antreanTable, antreanVisible, "Dikerjakan"));
        return panel;
    }

    private JPanel createProsesTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        panel.add(new JLabel("Daftar pelayanan yang sedang dikerjakan. Pilih pekerjaan setelah pergantian ban selesai."),
                BorderLayout.NORTH);
        configureTable(prosesTable);
        panel.add(new JScrollPane(prosesTable), BorderLayout.CENTER);
        JButton btnSelesai = new JButton("Selesaikan Pergantian Ban");
        btnSelesai.setEnabled(UserSession.can("pelayanan", "ubah"));
        btnSelesai.addActionListener(e -> updateSelectedStatus(prosesTable, prosesVisible, "Selesai"));
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.add(btnSelesai);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createMonitoringTab() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(PAGE_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(14, 0, 0, 0));

        JPanel content = new JPanel(new BorderLayout(12, 12));
        content.setOpaque(false);
        JPanel summary = new JPanel(new GridLayout(1, 3, 12, 0));
        summary.setOpaque(false);
        summary.add(createMetricCard("Menunggu", lblMenunggu, "Belum ditangani", new Color(214, 137, 27)));
        summary.add(createMetricCard("Dikerjakan", lblDikerjakan, "Sedang diganti bannya", new Color(45, 122, 196)));
        summary.add(createMetricCard("Selesai", lblSelesai, "Sudah rampung", new Color(43, 145, 91)));
        content.add(summary, BorderLayout.NORTH);

        JPanel tableCard = createCard();
        tableCard.setLayout(new BorderLayout(0, 10));
        JPanel tableHeader = new JPanel(new BorderLayout());
        tableHeader.setOpaque(false);
        JLabel tableTitle = new JLabel("Status antrean hari ini");
        tableTitle.setFont(tableTitle.getFont().deriveFont(Font.BOLD, 14f));
        JButton btnRefresh = new JButton("Perbarui monitoring");
        btnRefresh.setBackground(new Color(24, 72, 108));
        btnRefresh.setForeground(Color.WHITE);
        btnRefresh.addActionListener(e -> refreshData());
        tableHeader.add(tableTitle, BorderLayout.WEST);
        tableHeader.add(btnRefresh, BorderLayout.EAST);
        tableCard.add(tableHeader, BorderLayout.NORTH);
        configureMonitoringTable();
        tableCard.add(new JScrollPane(monitoringTable), BorderLayout.CENTER);
        content.add(tableCard, BorderLayout.CENTER);
        panel.add(content, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createMetricCard(String title, JLabel count, String description, Color accent) {
        JPanel card = createCard();
        card.setLayout(new BorderLayout(0, 5));
        JPanel heading = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        heading.setOpaque(false);
        JLabel dot = new JLabel("●");
        dot.setForeground(accent);
        JLabel label = new JLabel(title);
        heading.add(dot);
        heading.add(label);
        count.setFont(count.getFont().deriveFont(Font.BOLD, 26f));
        JLabel detail = new JLabel(description);
        detail.setFont(detail.getFont().deriveFont(11f));
        detail.setForeground(new Color(112, 121, 132));
        card.add(heading, BorderLayout.NORTH);
        card.add(count, BorderLayout.CENTER);
        card.add(detail, BorderLayout.SOUTH);
        return card;
    }

    private JPanel createNotifikasiTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(PAGE_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(14, 0, 0, 0));

        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);
        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        filters.setOpaque(false);
        cmbFilterNotifikasi.setSelectedItem("Semua");
        filters.add(cmbFilterNotifikasi);
        JPanel realtime = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        realtime.setOpaque(false);
        realtime.add(lblRealtimeStatus);
        JButton btnReadAll = new JButton("Tandai semua dibaca");
        btnReadAll.addActionListener(e -> {
            notifications.forEach(notification -> notification.unread = false);
            renderNotifications();
        });
        realtime.add(btnReadAll);
        toolbar.add(filters, BorderLayout.WEST);
        toolbar.add(realtime, BorderLayout.EAST);
        panel.add(toolbar, BorderLayout.NORTH);

        JPanel listCard = createCard();
        listCard.setLayout(new BorderLayout(0, 8));
        JLabel title = new JLabel("Pembaruan pelayanan dan antrean");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 14f));
        listCard.add(title, BorderLayout.NORTH);
        notificationList.setLayout(new javax.swing.BoxLayout(notificationList, javax.swing.BoxLayout.Y_AXIS));
        notificationList.setBackground(CARD_BG);
        JScrollPane scroll = new JScrollPane(notificationList);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        listCard.add(scroll, BorderLayout.CENTER);
        panel.add(listCard, BorderLayout.CENTER);
        renderNotifications();
        return panel;
    }

    private void loadOptions() {
        loadingOptions = true;
        new SwingWorker<List<List<String[]>>, Void>() {
            @Override
            protected List<List<String[]>> doInBackground() throws Exception {
                List<List<String[]>> options = new ArrayList<>();
                options.add(controller.getPelangganList());
                options.add(controller.getProdukList());
                return options;
            }

            @Override
            protected void done() {
                loadingOptions = false;
                try {
                    List<List<String[]>> options = get();
                    setCustomers(options.get(0));
                    setProducts(options.get(1));
                    loadVehicles();
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    showError("Pemuatan pilihan pendaftaran terhenti.");
                } catch (ExecutionException ex) {
                    showError("Gagal memuat pilihan pendaftaran:\n" + errorMessage(ex));
                }
            }
        }.execute();
    }

    private void setCustomers(List<String[]> customers) {
        loadingOptions = true;
        cmbPelanggan.removeAllItems();
        for (String[] customer : customers) {
            cmbPelanggan.addItem(new CustomerOption(Integer.parseInt(customer[0]), customer[1]));
        }
        loadingOptions = false;
    }

    private void setProducts(List<String[]> products) {
        cmbProduk.removeAllItems();
        for (String[] product : products) {
            cmbProduk.addItem(new ProductOption(
                    Integer.parseInt(product[0]), product[1],
                    Double.parseDouble(product[2]), Integer.parseInt(product[3])));
        }
        updatePendaftaranSummary();
    }

    private void loadVehicles() {
        CustomerOption customer = (CustomerOption) cmbPelanggan.getSelectedItem();
        cmbKendaraan.removeAllItems();
        if (customer == null) {
            return;
        }
        new SwingWorker<List<String[]>, Void>() {
            @Override
            protected List<String[]> doInBackground() throws Exception {
                return controller.getKendaraanByPelanggan(customer.id);
            }

            @Override
            protected void done() {
                try {
                    for (String[] vehicle : get()) {
                        cmbKendaraan.addItem(new VehicleOption(Integer.parseInt(vehicle[0]), vehicle[1]));
                    }
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    showError("Pemuatan kendaraan terhenti.");
                } catch (ExecutionException ex) {
                    showError("Gagal memuat kendaraan pelanggan:\n" + errorMessage(ex));
                }
            }
        }.execute();
    }

    private void daftarkanPelayanan() {
        CustomerOption customer = (CustomerOption) cmbPelanggan.getSelectedItem();
        VehicleOption vehicle = (VehicleOption) cmbKendaraan.getSelectedItem();
        ProductOption product = (ProductOption) cmbProduk.getSelectedItem();
        int qty = (Integer) spnJumlah.getValue();
        if (customer == null || vehicle == null || product == null) {
            showWarning("Pilih pelanggan, kendaraan, dan produk ban terlebih dahulu.");
            return;
        }
        if (qty > product.stock) {
            showWarning("Jumlah melebihi stok tersedia (" + product.stock + ").");
            return;
        }
        final int quantity = qty;
        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                String queueNumber = controller.generateNomorAntrean();
                controller.simpanPelayanan(customer.id, vehicle.id, product.id, quantity, queueNumber);
                return queueNumber;
            }

            @Override
            protected void done() {
                try {
                    JOptionPane.showMessageDialog(PelayananPanel.this,
                            "Pelayanan berhasil didaftarkan. Nomor antrean: " + get(),
                            "Pendaftaran berhasil", JOptionPane.INFORMATION_MESSAGE);
                    refreshData();
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    showError("Pendaftaran pelayanan terhenti.");
                } catch (ExecutionException ex) {
                    showError("Gagal mendaftarkan pelayanan:\n" + errorMessage(ex));
                }
            }
        }.execute();
    }

    public void refreshData() {
        new SwingWorker<List<JsonObject>, Void>() {
            @Override
            protected List<JsonObject> doInBackground() throws Exception {
                return controller.getPelayananList();
            }

            @Override
            protected void done() {
                try {
                    List<JsonObject> latest = get();
                    captureNotifications(latest);
                    pelayananList = latest;
                    populateTables();
                    updateMonitoring();
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    showError("Pemuatan data pelayanan terhenti.");
                } catch (ExecutionException ex) {
                    showError("Gagal memuat data pelayanan:\n" + errorMessage(ex));
                }
            }
        }.execute();
    }

    public void handleRealtimeEvent(String message) {
        try {
            JsonObject event = JsonParser.parseString(message).getAsJsonObject();
            if (!event.has("event") || "service.changed".equals(event.get("event").getAsString())) {
                refreshData();
            }
        } catch (RuntimeException ex) {
            showError("Pesan realtime tidak valid:\n" + ex.getMessage());
        }
    }

    private void populateTables() {
        String query = txtCariAntrean.getText().trim().toLowerCase();
        String statusFilter = String.valueOf(cmbFilterStatus.getSelectedItem());
        List<JsonObject> queue = new ArrayList<>();
        List<JsonObject> active = new ArrayList<>();
        for (JsonObject item : pelayananList) {
            String status = value(item, "status", "status_pelayanan", "status_servis");
            String searchable = (value(item, "nomor_antrean", "no_antrean") + " "
                    + value(item, "nama_pelanggan", "pelanggan") + " "
                    + value(item, "nomor_polisi", "no_polisi")).toLowerCase();
            if ((query.isEmpty() || searchable.contains(query))
                    && ("Semua".equals(statusFilter) || statusFilter.equalsIgnoreCase(status))) {
                queue.add(item);
            }

            if ("Dikerjakan".equalsIgnoreCase(status)) {
                active.add(item);
            }
        }
        antreanVisible = queue;
        prosesVisible = active;
        fillTable(antreanModel, antreanVisible);
        fillTable(prosesModel, prosesVisible);
        updateMonitoring();
    }

    private void updatePendaftaranSummary() {
        ProductOption product = (ProductOption) cmbProduk.getSelectedItem();
        int quantity = (Integer) spnJumlah.getValue();
        pendaftaranModel.setRowCount(0);
        if (product == null) {
            lblJumlahBan.setText("0 ban");
            lblEstimasi.setText("Rp0");
            return;
        }
        double subtotal = product.price * quantity;
        pendaftaranModel.addRow(new Object[]{
                product.label,
                formatCurrency(product.price),
                quantity,
                formatCurrency(subtotal)
        });
        lblJumlahBan.setText(quantity + " ban");
        lblEstimasi.setText(formatCurrency(subtotal));
    }

    private void fillTable(DefaultTableModel model, List<JsonObject> rows) {
        model.setRowCount(0);
        for (JsonObject item : rows) {
            model.addRow(new Object[]{
                    value(item, "id_pelayanan", "id"),
                    value(item, "nomor_antrean", "no_antrean"),
                    value(item, "nama_pelanggan", "pelanggan"),
                    value(item, "nomor_polisi", "no_polisi"),
                    value(item, "produk_ban", "nama_produk", "merk_ban"),
                    value(item, "waktu_masuk", "created_at", "tanggal"),
                    value(item, "status", "status_pelayanan", "status_servis")
            });
        }
    }

    private void updateMonitoring() {
        int waiting = 0;
        int working = 0;
        int done = 0;
        monitoringModel.setRowCount(0);
        for (JsonObject item : pelayananList) {
            if (!isToday(item)) {
                continue;
            }
            String status = value(item, "status", "status_pelayanan", "status_servis");
            if ("Menunggu".equalsIgnoreCase(status)) waiting++;
            else if ("Dikerjakan".equalsIgnoreCase(status)) working++;
            else if ("Selesai".equalsIgnoreCase(status)) done++;

            String vehicle = value(item, "nomor_polisi", "no_polisi");
            String vehicleModel = value(item, "merek_motor") + " " + value(item, "tipe_motor");
            if (!vehicleModel.isBlank()) {
                vehicle += ", " + vehicleModel.trim();
            }
            String tire = value(item, "produk_ban", "nama_produk", "merk_ban");
            String quantity = value(item, "qty");
            if (!quantity.isBlank()) {
                tire += " × " + quantity;
            }
            monitoringModel.addRow(new Object[]{
                    value(item, "nomor_antrean", "no_antrean"),
                    value(item, "nama_pelanggan", "pelanggan"),
                    vehicle,
                    tire,
                    status
            });
        }
        lblMenunggu.setText(Integer.toString(waiting));
        lblDikerjakan.setText(Integer.toString(working));
        lblSelesai.setText(Integer.toString(done));
    }

    private void configureMonitoringTable() {
        monitoringTable.setRowHeight(32);
        monitoringTable.setFillsViewportHeight(true);
        monitoringTable.getTableHeader().setReorderingAllowed(false);
        monitoringTable.getTableHeader().setBackground(new Color(236, 241, 246));
        monitoringTable.getColumnModel().getColumn(0).setPreferredWidth(100);
        monitoringTable.getColumnModel().getColumn(1).setPreferredWidth(140);
        monitoringTable.getColumnModel().getColumn(2).setPreferredWidth(210);
        monitoringTable.getColumnModel().getColumn(3).setPreferredWidth(180);
        monitoringTable.getColumnModel().getColumn(4).setPreferredWidth(100);
        monitoringTable.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(
                    JTable table, Object value, boolean selected, boolean focused, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(
                        table, value, selected, focused, row, column);
                label.setHorizontalAlignment(SwingConstants.CENTER);
                String status = value == null ? "" : value.toString();
                if (!selected) {
                    if ("Menunggu".equalsIgnoreCase(status)) {
                        label.setForeground(new Color(151, 92, 0));
                        label.setBackground(new Color(255, 242, 214));
                    } else if ("Dikerjakan".equalsIgnoreCase(status)) {
                        label.setForeground(new Color(29, 94, 157));
                        label.setBackground(new Color(225, 239, 255));
                    } else if ("Selesai".equalsIgnoreCase(status)) {
                        label.setForeground(new Color(30, 112, 69));
                        label.setBackground(new Color(224, 245, 234));
                    }
                    label.setOpaque(true);
                }
                return label;
            }
        });
    }

    private void captureNotifications(List<JsonObject> latest) {
        if (!hasStatusBaseline) {
            for (JsonObject item : latest) {
                if (!isToday(item)) {
                    continue;
                }
                int id = serviceId(item);
                if (id <= 0) {
                    continue;
                }
                String status = value(item, "status", "status_pelayanan", "status_servis");
                knownStatuses.put(id, status);
                notifications.add(notificationFor(item, status, false));
            }
            hasStatusBaseline = true;
            renderNotifications();
            return;
        }

        for (JsonObject item : latest) {
            int id = serviceId(item);
            if (id <= 0) {
                continue;
            }
            String status = value(item, "status", "status_pelayanan", "status_servis");
            String previous = knownStatuses.put(id, status);
            if (!isToday(item)) {
                continue;
            }
            if (previous == null || !previous.equalsIgnoreCase(status)) {
                notifications.add(0, notificationFor(item, status, true));
            }
        }
        renderNotifications();
    }

    private ServiceNotification notificationFor(JsonObject item, String status, boolean unread) {
        String category;
        String title;
        String timeField;
        if ("Dikerjakan".equalsIgnoreCase(status)) {
            category = "Dikerjakan";
            title = "Ban mulai dikerjakan";
            timeField = value(item, "waktu_mulai", "waktu_panggil", "waktu_masuk");
        } else if ("Selesai".equalsIgnoreCase(status)) {
            category = "Selesai";
            title = "Pergantian ban selesai";
            timeField = value(item, "waktu_selesai", "waktu_mulai", "waktu_masuk");
        } else {
            category = "Antrean baru";
            title = "Antrean baru terdaftar";
            timeField = value(item, "waktu_masuk");
        }
        String queue = value(item, "nomor_antrean", "no_antrean");
        String customer = value(item, "nama_pelanggan", "pelanggan");
        String vehicle = value(item, "nomor_polisi", "no_polisi");
        String description = "Antrean " + queue;
        if (!customer.isBlank()) {
            description += " · " + customer;
        }
        if (!vehicle.isBlank()) {
            description += " · " + vehicle;
        }
        String time = timeField.isBlank()
                ? LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"))
                : timeField;
        return new ServiceNotification(category, title, description, time, unread);
    }

    private void renderNotifications() {
        if (notificationList == null) {
            return;
        }
        notificationList.removeAll();
        String filter = String.valueOf(cmbFilterNotifikasi.getSelectedItem());
        int visible = 0;
        for (ServiceNotification notification : notifications) {
            if (!"Semua".equals(filter) && !filter.equals(notification.category)) {
                continue;
            }
            notificationList.add(createNotificationRow(notification));
            notificationList.add(javax.swing.Box.createVerticalStrut(1));
            visible++;
        }
        if (visible == 0) {
            JLabel empty = new JLabel("Belum ada pembaruan pelayanan.", SwingConstants.CENTER);
            empty.setForeground(new Color(108, 117, 128));
            empty.setBorder(BorderFactory.createEmptyBorder(32, 12, 32, 12));
            notificationList.add(empty);
        }
        notificationList.revalidate();
        notificationList.repaint();
    }

    private JPanel createNotificationRow(ServiceNotification notification) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setBackground(CARD_BG);
        row.setBorder(BorderFactory.createEmptyBorder(10, 8, 10, 8));
        JLabel marker = new JLabel("●");
        marker.setForeground(notificationColor(notification.category));
        row.add(marker, BorderLayout.WEST);

        JPanel text = new JPanel(new GridLayout(2, 1, 0, 3));
        text.setOpaque(false);
        JLabel title = new JLabel(notification.title);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 12f));
        JLabel description = new JLabel(notification.description);
        description.setForeground(new Color(98, 107, 118));
        text.add(title);
        text.add(description);
        row.add(text, BorderLayout.CENTER);

        JPanel end = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        end.setOpaque(false);
        JLabel time = new JLabel(notification.time);
        time.setForeground(new Color(91, 103, 116));
        end.add(time);
        if (notification.unread) {
            JLabel badge = new JLabel("Baru");
            badge.setForeground(new Color(35, 101, 165));
            badge.setOpaque(true);
            badge.setBackground(new Color(226, 239, 255));
            badge.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
            end.add(badge);
        }
        row.add(end, BorderLayout.EAST);
        row.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 64));
        return row;
    }

    private Color notificationColor(String category) {
        return switch (category) {
            case "Dikerjakan" -> new Color(45, 122, 196);
            case "Selesai" -> new Color(43, 145, 91);
            default -> new Color(214, 137, 27);
        };
    }

    private boolean isToday(JsonObject item) {
        String date = value(item, "tanggal");
        return date.isBlank() || LocalDate.now().toString().equals(date);
    }

    private int serviceId(JsonObject item) {
        try {
            return Integer.parseInt(value(item, "id_pelayanan", "id"));
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

    private void updateRealtimeStatus() {
        boolean connected = RealtimeClient.isConnected();
        lblRealtimeStatus.setText(connected ? "Terhubung" : "Tidak terhubung");
        lblRealtimeStatus.setForeground(connected ? new Color(43, 145, 91) : new Color(183, 63, 63));
    }

    private void updateSelectedStatus(JTable table, List<JsonObject> rows, String status) {
        if (!UserSession.can("pelayanan", "ubah")) {
            showWarning("Anda tidak memiliki izin mengubah status pelayanan.");
            return;
        }
        int selected = table.getSelectedRow();
        if (selected >= 0) {
            selected = table.convertRowIndexToModel(selected);
        }
        if (selected < 0 || selected >= rows.size()) {
            showWarning("Pilih data pelayanan terlebih dahulu.");
            return;
        }
        JsonObject item = rows.get(selected);
        String currentStatus = value(item, "status", "status_pelayanan", "status_servis");
        if ("Dikerjakan".equals(status) && !"Menunggu".equalsIgnoreCase(currentStatus)) {
            showWarning("Hanya pelayanan berstatus Menunggu yang dapat dipanggil untuk dikerjakan.");
            return;
        }
        if ("Selesai".equals(status) && !"Dikerjakan".equalsIgnoreCase(currentStatus)) {
            showWarning("Hanya pelayanan yang sedang dikerjakan yang dapat diselesaikan.");
            return;
        }
        String id = value(item, "id_pelayanan", "id");
        if (id.isBlank()) {
            showError("Data pelayanan tidak memiliki id_pelayanan.");
            return;
        }
        int serviceId;
        try {
            serviceId = Integer.parseInt(id);
        } catch (NumberFormatException ex) {
            showError("ID pelayanan tidak valid: " + id);
            return;
        }
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                controller.updateStatus(serviceId, status);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    refreshData();
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    showError("Pembaruan status pelayanan terhenti.");
                } catch (ExecutionException ex) {
                    showError("Gagal memperbarui status pelayanan:\n" + errorMessage(ex));
                }
            }
        }.execute();
    }

    private static DefaultTableModel tableModel() {
        return new DefaultTableModel(new Object[]{
                "ID", "Antrean", "Pelanggan", "Nomor Polisi", "Produk Ban", "Waktu Masuk", "Status"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private void configureTable(JTable table) {
        table.setRowHeight(30);
        table.getTableHeader().setReorderingAllowed(false);
        table.setAutoCreateRowSorter(true);
    }

    private static String value(JsonObject object, String... keys) {
        for (String key : keys) {
            if (object.has(key) && !object.get(key).isJsonNull()) {
                return object.get(key).getAsString();
            }
        }
        return "";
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

    private static final class ServiceNotification {
        private final String category;
        private final String title;
        private final String description;
        private final String time;
        private boolean unread;

        private ServiceNotification(String category, String title, String description, String time, boolean unread) {
            this.category = category;
            this.title = title;
            this.description = description;
            this.time = time;
            this.unread = unread;
        }
    }

    private static String formatCurrency(double amount) {
        NumberFormat format = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));
        format.setMaximumFractionDigits(0);
        return format.format(amount);
    }

    private static final class CustomerOption {
        private final int id;
        private final String label;

        private CustomerOption(int id, String label) {
            this.id = id;
            this.label = label;
        }

        @Override
        public String toString() { return label; }
    }

    private static final class VehicleOption {
        private final int id;
        private final String label;

        private VehicleOption(int id, String label) {
            this.id = id;
            this.label = label;
        }

        @Override
        public String toString() { return label; }
    }

    private static final class ProductOption {
        private final int id;
        private final String label;
        private final double price;
        private final int stock;

        private ProductOption(int id, String label, double price, int stock) {
            this.id = id;
            this.label = label;
            this.price = price;
            this.stock = stock;
        }

        @Override
        public String toString() { return label + " · " + formatCurrency(price) + " (Stok: " + stock + ")"; }
    }
}
