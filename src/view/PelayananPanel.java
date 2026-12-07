package view;

import com.formdev.flatlaf.FlatClientProperties;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;

public class PelayananPanel extends JPanel {

    private JComboBox<String> cbPelanggan;
    private JComboBox<String> cbKendaraan;
    private JComboBox<String> cbProduk;
    private JTextField tfJumlah;
    private JButton btnDaftarkan;
    private JLabel lblHasilAntrean;
    private JLabel lblStatusBadge;

    public PelayananPanel() {
        setLayout(new MigLayout("insets 20 30 20 30, wrap 1", "[fill, grow]", "[][grow]"));
        setBackground(new Color(245, 247, 250));

        JTabbedPane subTabs = new JTabbedPane();
        subTabs.addTab("Pendaftaran", createPendaftaranForm());
        subTabs.addTab("Antrean", new JPanel());
        subTabs.addTab("Monitoring", new JPanel());

        add(subTabs, "grow");
    }

    private JPanel createPendaftaranForm() {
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
        cbPelanggan = new JComboBox<>(new String[]{"Budi Santoso — 0812-3456-7890", "Rina Marlina — 0812-3456-7891"});
        panel.add(cbPelanggan, "height 35, gapy 2 15");

        panel.add(new JLabel("Pilih kendaraan (hanya milik pelanggan)"));
        cbKendaraan = new JComboBox<>(new String[]{"B 1234 ABC · Honda Beat", "B 5678 XYZ · Yamaha Mio"});
        panel.add(cbKendaraan, "height 35, gapy 2 15");

        JPanel rowPanel = new JPanel(new MigLayout("insets 0", "[grow, 70%][30%]", "[]"));
        rowPanel.setOpaque(false);

        JPanel p1 = new JPanel(new MigLayout("insets 0, wrap 1", "[fill, grow]"));
        p1.setOpaque(false);
        p1.add(new JLabel("Pilih produk ban"));
        cbProduk = new JComboBox<>(new String[]{"IRC NR91 · 80/90-14 (Stok: 14)", "Corsa Platinum · 90/90-14 (Stok: 8)"});
        p1.add(cbProduk, "height 35, gapy 2");

        JPanel p2 = new JPanel(new MigLayout("insets 0, wrap 1", "[fill, grow]"));
        p2.setOpaque(false);
        p2.add(new JLabel("Jumlah"));
        tfJumlah = new JTextField("2");
        p2.add(tfJumlah, "height 35, gapy 2");

        rowPanel.add(p1);
        rowPanel.add(p2);
        panel.add(rowPanel, "gapy 0 15");

        btnDaftarkan = new JButton("Daftarkan");
        btnDaftarkan.putClientProperty(FlatClientProperties.STYLE, "background: #18486c; foreground: #ffffff; font: bold; arc: 8;");
        panel.add(btnDaftarkan, "width 120, height 38, gapy 5 20");

        JPanel resultBox = new JPanel(new MigLayout("insets 12 15 12 15", "[grow][]", "[]"));
        resultBox.putClientProperty(FlatClientProperties.STYLE, "background: #f0fdf4; arc: 8;");
        resultBox.setBorder(BorderFactory.createLineBorder(new Color(187, 247, 208), 1, true));

        lblHasilAntrean = new JLabel("Hasil: Nomor antrean A014");
        lblHasilAntrean.putClientProperty(FlatClientProperties.STYLE, "foreground: #166534; font: bold;");
        
        lblStatusBadge = new JLabel("Terdaftar");
        lblStatusBadge.putClientProperty(FlatClientProperties.STYLE, "background: #dcfce7; foreground: #166534; font: bold -1;");

        resultBox.add(lblHasilAntrean);
        resultBox.add(lblStatusBadge);

        panel.add(resultBox, "fillx");

        return panel;
    }
}