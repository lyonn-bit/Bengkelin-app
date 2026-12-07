package view;

import model.UserSession;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;

public class MainFrame extends JFrame {
    private static final Color PRIMARY_BLUE = new Color(24, 72, 108);
    private static final Color TOPBAR_BG = Color.WHITE;
    private static final Color BORDER_GRAY = new Color(216, 222, 229);

    public MainFrame() {
        setTitle("BENGKELIN - Sistem Pelayanan Ban");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 720);
        setMinimumSize(new Dimension(800, 560));
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());
        add(buildTopBar(), BorderLayout.NORTH);
        add(buildContentTabs(), BorderLayout.CENTER);
    }

    private JPanel buildTopBar() {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(TOPBAR_BG);
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_GRAY),
                BorderFactory.createEmptyBorder(10, 16, 10, 16)));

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

        // Terapkan hak akses untuk tab Login & Hak Akses (Manajemen Pengguna & Hak
        // Akses)
        if (UserSession.can("users", "lihat")) {
            tabs.addTab("Pengguna & Hak Akses", new UserAccessPanel());
        }

        // Tab Data Pelanggan (milik Iyoshi)
        if (UserSession.can("pelanggan", "lihat")) { // Sesuaikan string permission-nya dengan database hak akses
                                                     // kelompok lo
            PelangganPanel pelangganPanel = new PelangganPanel();
            new controller.PelangganController(pelangganPanel); // Sambungin ke Controller
            new worker.PelangganWorker(pelangganPanel).execute(); // Load data pakai Worker di background
            tabs.addTab("Pelanggan", pelangganPanel);
        }

        // Tab Data Kendaraan (milik Iyoshi)
        if (UserSession.can("kendaraan", "lihat")) { // Sesuaikan string permission-nya
            KendaraanPanel kendaraanPanel = new KendaraanPanel();
            new controller.KendaraanController(kendaraanPanel); // Sambungin ke Controller
            new worker.KendaraanWorker(kendaraanPanel).execute(); // Load data pakai Worker di background
            tabs.addTab("Kendaraan", kendaraanPanel);
        }

        tabs.addTab("Pelayanan", new PelayananPanel());

        if (tabs.getTabCount() == 0) {
            JPanel emptyPanel = new JPanel(new BorderLayout());
            JLabel lblInfo = new JLabel("Tidak ada modul yang diizinkan untuk role ini.", JLabel.CENTER);
            emptyPanel.add(lblInfo, BorderLayout.CENTER);
            tabs.addTab("Beranda", emptyPanel);
        }

        if (tabs.getTabCount() == 0) {
            JPanel emptyPanel = new JPanel(new BorderLayout());
            JLabel lblInfo = new JLabel("Tidak ada modul yang diizinkan untuk role ini.", JLabel.CENTER);
            emptyPanel.add(lblInfo, BorderLayout.CENTER);
            tabs.addTab("Beranda", emptyPanel);
        }

        return tabs;
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Yakin ingin keluar dari sesi ini?",
                "Konfirmasi Logout",
                JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            UserSession.clear();
            dispose();
            SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
        }
    }
}