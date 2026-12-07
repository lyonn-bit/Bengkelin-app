package controller;

import view.KendaraanPanel;
import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class KendaraanController {
    private KendaraanPanel panel;

    public KendaraanController(KendaraanPanel panel) {
        this.panel = panel;
        initController();
    }

    private void initController() {
        // Event tombol Cari
        panel.getBtnCari().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String keyword = panel.getTxtPencarian().getText();
                // Nanti panggil Worker/API untuk cari data kendaraan berdasarkan no polisi
                JOptionPane.showMessageDialog(panel, "Mencari kendaraan dengan no polisi: " + keyword);
            }
        });

        // Event tombol Tambah
        panel.getBtnTambah().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Nanti buka Form Dialog Tambah Kendaraan
                JOptionPane.showMessageDialog(panel, "Form Tambah Kendaraan akan dibuka di sini.");
            }
        });
    }
}