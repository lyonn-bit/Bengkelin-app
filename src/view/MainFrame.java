package view;

import api.ApiClient;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import model.UserSession;
import realtime.RealtimeClient;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.function.Consumer;

public class MainFrame extends JFrame {
    private static final Color PRIMARY_BLUE = new Color(24, 72, 108);
    private static final Color TOPBAR_BG = Color.WHITE;
    private static final Color BORDER_GRAY = new Color(216, 222, 229);
    private UserAccessPanel userAccessPanel;
    private ProdukBanPanel productPanel;
    private PelangganPanel pelangganPanel;
    private KendaraanPanel kendaraanPanel;
    private PelayananPanel pelayananPanel;
    private TransaksiPanel transaksiPanel;
    private final Consumer<String> realtimeListener = this::handleRealtimeEvent;

    public MainFrame() {
        setTitle("BENGKELIN - Sistem Pelayanan Ban");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 720);
        setMinimumSize(new Dimension(800, 560));
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());
        add(buildTopBar(), BorderLayout.NORTH);
        add(buildContentTabs(), BorderLayout.CENTER);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                RealtimeClient.unsubscribe(realtimeListener);
            }
        });
        RealtimeClient.subscribe(realtimeListener);
        RealtimeClient.connect();
    }

    private JPanel buildTopBar() {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(TOPBAR_BG);
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_GRAY),
                BorderFactory.createEmptyBorder(10, 16, 10, 16)
        ));

        JLabel lblTitle = new JLabel("BENGKELIN");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblTitle.setForeground(PRIMARY_BLUE);
        topBar.add(lblTitle, BorderLayout.WEST);

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        rightPanel.setOpaque(false);

        String nama = UserSession.getNamaLengkap() != null ? UserSession.getNamaLengkap() : "-";
        String role = UserSession.getRole() != null ? UserSession.getRole() : "-";
        JLabel lblUser = new JLabel(nama + " (" + role + ")");
        lblUser.setFont(new Font("SansSerif", Font.PLAIN, 12));

        JButton btnLogout = new JButton("Logout");
        btnLogout.setFocusPainted(false);
        btnLogout.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnLogout.addActionListener(e -> logout());

        rightPanel.add(lblUser);
        rightPanel.add(btnLogout);
        topBar.add(rightPanel, BorderLayout.EAST);

        return topBar;
    }

    private JTabbedPane buildContentTabs() {
        JTabbedPane tabs = new JTabbedPane();

        if (UserSession.can("users", "lihat")) {
            userAccessPanel = new UserAccessPanel();
            tabs.addTab("Pengguna & Hak Akses", userAccessPanel);
        }

        if (UserSession.can("produk", "lihat")) {
            productPanel = new ProdukBanPanel();
            tabs.addTab("Manajemen Produk Ban", productPanel);
        }

        if (UserSession.can("pelanggan", "lihat")) {
            pelangganPanel = new PelangganPanel();
            tabs.addTab("Data Pelanggan", pelangganPanel);
        }

        if (UserSession.can("kendaraan", "lihat")) {
            kendaraanPanel = new KendaraanPanel();
            tabs.addTab("Data Kendaraan", kendaraanPanel);
        }

        if (UserSession.can("pelayanan", "lihat")) {
            pelayananPanel = new PelayananPanel();
            tabs.addTab("Pelayanan & Pergantian Ban", pelayananPanel);
        }

        if (UserSession.can("transaksi", "lihat")) {
            transaksiPanel = new TransaksiPanel();
            tabs.addTab("Transaksi Penjualan", transaksiPanel);
        }

        if (tabs.getTabCount() == 0) {
            JPanel emptyPanel = new JPanel(new BorderLayout());
            JLabel lblInfo = new JLabel("Tidak ada modul yang diizinkan untuk role ini.", JLabel.CENTER);
            emptyPanel.add(lblInfo, BorderLayout.CENTER);
            tabs.addTab("Beranda", emptyPanel);
        }

        return tabs;
    }

    private void handleRealtimeEvent(String message) {
        try {
            JsonObject event = JsonParser.parseString(message).getAsJsonObject();
            String name = event.has("event") ? event.get("event").getAsString() : "";
            SwingUtilities.invokeLater(() -> {
                if ("product.changed".equals(name) && productPanel != null) {
                    productPanel.refreshData();
                } else if ("users.changed".equals(name) && userAccessPanel != null) {
                    userAccessPanel.refreshData();
                } else if ("pelanggan.changed".equals(name)) {
                    if (pelangganPanel != null) {
                        pelangganPanel.refreshData();
                    }
                    if (kendaraanPanel != null) {
                        kendaraanPanel.refreshData();
                    }
                } else if ("kendaraan.changed".equals(name) && kendaraanPanel != null) {
                    kendaraanPanel.refreshData();
                } else if ("service.changed".equals(name) && pelayananPanel != null) {
                    pelayananPanel.handleRealtimeEvent(message);
                } else if ("transaction.changed".equals(name) && transaksiPanel != null) {
                    transaksiPanel.loadData();
                }
            });
        } catch (RuntimeException exception) {
            System.err.println("Pesan WebSocket tidak valid: " + exception.getMessage());
        }
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Yakin ingin keluar dari sesi ini?",
                "Konfirmasi Logout",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm == JOptionPane.YES_OPTION) {
            new SwingWorker<Void, Void>() {
                @Override
                protected Void doInBackground() throws Exception {
                    ApiClient.post("api/logout", "{}");
                    return null;
                }

                @Override
                protected void done() {
                    try {
                        get();
                    } catch (Exception exception) {
                        JOptionPane.showMessageDialog(
                                MainFrame.this,
                                "Sesi lokal ditutup, tetapi logout server gagal: " + exception.getMessage(),
                                "Peringatan",
                                JOptionPane.WARNING_MESSAGE
                        );
                    }
                    RealtimeClient.unsubscribe(realtimeListener);
                    UserSession.clear();
                    dispose();
                    SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
                }
            }.execute();
        }
    }
}