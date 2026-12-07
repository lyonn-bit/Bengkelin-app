package controller;

import view.PelangganPanel;
import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class PelangganController {
    private PelangganPanel panel;

    public PelangganController(PelangganPanel panel) {
        this.panel = panel;
        initController();
    }

    private void initController() {
        // Event tombol Cari
        panel.getBtnCari().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String keyword = panel.getTxtPencarian().getText();
                // Nanti panggil Worker/API untuk cari data berdasarkan keyword
                JOptionPane.showMessageDialog(panel, "Mencari data pelanggan: " + keyword);
            }
        });

        // Event tombol Tambah
        panel.getBtnTambah().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Nanti buka Form Dialog Tambah Pelanggan
                JOptionPane.showMessageDialog(panel, "Form Tambah Pelanggan akan dibuka di sini.");
            }
        });
    }
}