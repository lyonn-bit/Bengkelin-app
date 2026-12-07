package view;

import com.formdev.flatlaf.FlatClientProperties;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class PelayananPanel extends JPanel {

    public PelayananPanel() {
        setLayout(new MigLayout("insets 20 30 20 30, wrap 1", "[fill, grow]", "[][grow]"));
        setBackground(new Color(245, 247, 250));

        // Tab Utama di dalam menu Pelayanan (Pendaftaran, Antrean, Monitoring)
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Pendaftaran", createPendaftaranTab());
        tabbedPane.addTab("Antrean", createAntreanTab());
        tabbedPane.addTab("Monitoring", createMonitoringTab());

        add(tabbedPane, "grow");
    }

    // 1. TAB PENDAFTARAN (Form seperti sebelumnya)
    private JPanel createPendaftaranTab() {
        JPanel panel = new JPanel(new MigLayout("insets 25, wrap 1", "[fill, grow]", "[][][][][][grow]"));
        panel.putClientProperty(FlatClientProperties.STYLE, "arc: 12; background: #ffffff;");
        panel.setBorder(BorderFactory.createLineBorder(new Color(220, 224, 230), 1, true));

        JLabel lblTitle = new JLabel("Form Pendaftaran Servis");
        lblTitle.putClientProperty(FlatClientProperties.STYLE, "font: bold +4");
        JLabel lblSub = new JLabel("Pilih pelanggan, kendaraan milik pelanggan, dan produk ban untuk menerbitkan nomor antrean baru.");
        lblSub.putClientProperty(FlatClientProperties.STYLE, "font: -2; foreground: #6b7280;");
        
        panel.add(lblTitle);
        panel.add(lblSub, "gapy 0 15");

        panel.add(new JLabel("Pilih pelanggan"));
        panel.add(new JComboBox<>(new String[]{"Budi Santoso — 0812-3456-7890"}), "height 35, gapy 2 15");

        panel.add(new JLabel("Pilih kendaraan (hanya milik pelanggan)"));
        panel.add(new JComboBox<>(new String[]{"B 1234 ABC · Honda Beat"}), "height 35, gapy 2 15");

        JPanel rowPanel = new JPanel(new MigLayout("insets 0", "[grow, 70%][30%]", "[]"));
        rowPanel.setOpaque(false);
        
        JPanel p1 = new JPanel(new MigLayout("insets 0, wrap 1", "[fill, grow]"));
        p1.setOpaque(false);
        p1.add(new JLabel("Pilih produk ban"));
        p1.add(new JComboBox<>(new String[]{"IRC NR91 · 80/90-14 (Stok: 14)"}), "height 35, gapy 2");

        JPanel p2 = new JPanel(new MigLayout("insets 0, wrap 1", "[fill, grow]"));
        p2.setOpaque(false);
        p2.add(new JLabel("Jumlah"));
        p2.add(new JTextField("2"), "height 35, gapy 2");

        rowPanel.add(p1);
        rowPanel.add(p2);
        panel.add(rowPanel, "gapy 0 15");

        JButton btnDaftarkan = new JButton("Daftarkan");
        btnDaftarkan.putClientProperty(FlatClientProperties.STYLE, "background: #18486c; foreground: #ffffff; font: bold; arc: 8;");
        panel.add(btnDaftarkan, "width 120, height 38, gapy 5 20");

        return panel;
    }

    // 2. TAB ANTREAN (Tabel Data Servis & Status sesuai gambar Anda)
    private JPanel createAntreanTab() {
        JPanel panel = new JPanel(new MigLayout("insets 20, wrap 1", "[fill, grow]", "[][grow]"));
        panel.putClientProperty(FlatClientProperties.STYLE, "arc: 12; background: #ffffff;");
        panel.setBorder(BorderFactory.createLineBorder(new Color(220, 224, 230), 1, true));

        // Baris Filter & Search
        JPanel filterPanel = new JPanel(new MigLayout("insets 0", "[grow][][][][]", "[]"));
        filterPanel.setOpaque(false);

        JTextField tfSearch = new JTextField();
        tfSearch.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Cari nomor antrean atau nomor polisi...");
        
        JButton btnSemua = new JButton("Semua (5)");
        JButton btnMenunggu = new JButton("Menunggu");
        JButton btnDikerjakan = new JButton("Dikerjakan");
        JButton btnSelesai = new JButton("Selesai");

        filterPanel.add(tfSearch, "grow, height 35");
        filterPanel.add(btnSemua, "height 35");
        filterPanel.add(btnMenunggu, "height 35");
        filterPanel.add(btnDikerjakan, "height 35");
        filterPanel.add(btnSelesai, "height 35");

        panel.add(filterPanel, "gapy 0 15");

        // Tabel Data Servis
        String[] columns = {"No.", "Antrean", "Motor", "Pelanggan", "Produk Ban", "Masuk", "Status", "Aksi"};
        Object[][] data = {
            {"1", "A014", "B 7890 DEF · Honda Vario 125", "Budi Santoso", "IRC NR91 80/90-14 (2)", "09:24", "Menunggu", "Mulai"},
            {"2", "A013", "B 1234 ABC · Honda Beat", "Budi Santoso", "Michelin Pilot Street 90/80-14 (1)", "09:20", "Menunggu", "Panggil"},
            {"3", "A012", "B 5678 XYZ · Yamaha NMAX", "Siti Aminah", "FDR Sport XR Evo 100/80-14 (2)", "09:05", "Dikerjakan", "Selesai"},
            {"4", "A011", "B 4321 KJL · Suzuki Nex II", "Rudi Hartono", "IRC NR91 80/90-14 (1)", "08:40", "Selesai", "Buat Transaksi"},
            {"5", "A010", "B 9988 GHI · Honda PCX 160", "Agus Wijaya", "Michelin Pilot Street 110/70-13 (1)", "08:15", "Selesai", "Lunas"}
        };

        JTable table = new JTable(new DefaultTableModel(data, columns));
        table.setRowHeight(40);
        table.getTableHeader().setReorderingAllowed(false);
        JScrollPane scrollPane = new JScrollPane(table);

        panel.add(scrollPane, "grow");

        return panel;
    }

    // 3. TAB MONITORING (Papan Status / Kanban Board)
    private JPanel createMonitoringTab() {
        JPanel panel = new JPanel(new MigLayout("insets 20, wrap 3", "[grow][grow][grow]", "[grow]"));
        panel.putClientProperty(FlatClientProperties.STYLE, "background: #f5f7fa;");

        // Kolom Menunggu
        panel.add(createKanbanCard("MENUNGGU", "2", "A013", "B 1234 ABC · Honda Beat", "09:20", "Mulai", new Color(254, 243, 199)), "grow");
        // Kolom Dikerjakan
        panel.add(createKanbanCard("DIKERJAKAN", "1", "A012", "B 5678 XYZ · Yamaha NMAX", "09:05", "Selesai", new Color(224, 242, 254)), "grow");
        // Kolom Selesai
        panel.add(createKanbanCard("SELESAI", "2", "A011", "B 4321 KJL · Suzuki Nex II", "08:40", null, new Color(220, 252, 231)), "grow");

        return panel;
    }

    private JPanel createKanbanCard(String title, String count, String antrean, String motor, String waktu, String actionText, Color headerBg) {
        JPanel card = new JPanel(new MigLayout("insets 15, wrap 1", "[fill, grow]", "[][][grow]"));
        card.putClientProperty(FlatClientProperties.STYLE, "arc: 12; background: #ffffff;");
        card.setBorder(BorderFactory.createLineBorder(new Color(220, 224, 230), 1, true));

        JLabel lblHeader = new JLabel(title + "   " + count);
        lblHeader.putClientProperty(FlatClientProperties.STYLE, "font: bold; foreground: #1e3a8a;");
        card.add(lblHeader);

        JPanel innerItem = new JPanel(new MigLayout("insets 12, wrap 1", "[fill, grow]", "[][][]"));
        innerItem.putClientProperty(FlatClientProperties.STYLE, "background: #f8fafc; arc: 8;");
        innerItem.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240), 1, true));

        JLabel lblAntrean = new JLabel("<html><b>" + antrean + "</b><span style='float:right; color:#6b7280;'>" + waktu + "</span></html>");
        JLabel lblMotor = new JLabel(motor);
        lblMotor.putClientProperty(FlatClientProperties.STYLE, "font: -1; foreground: #4b5563;");

        innerItem.add(lblAntrean);
        innerItem.add(lblMotor);

        if (actionText != null) {
            JButton btnAction = new JButton(actionText);
            btnAction.putClientProperty(FlatClientProperties.STYLE, "background: #18486c; foreground: #ffffff; arc: 6;");
            innerItem.add(btnAction, "gapy 5");
        }

        card.add(innerItem, "gapy 10");
        return card;
    }
}