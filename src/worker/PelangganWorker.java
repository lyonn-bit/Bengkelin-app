package worker;

import model.Pelanggan;
import view.PelangganPanel;
import javax.swing.*;
import java.util.List;

public class PelangganWorker extends SwingWorker<List<Pelanggan>, Void> {
    private PelangganPanel panel;

    public PelangganWorker(PelangganPanel panel) {
        this.panel = panel;
    }

    @Override
    protected List<Pelanggan> doInBackground() throws Exception {
        // TODO: Nanti panggil API/DAO client buat ambil data list pelanggan dari server/database
        // Contoh data dummy sementara biar tabel nggak kosong pas dites:
        List<Pelanggan> list = new java.util.ArrayList<>();
        // list.add(new Pelanggan(1, "Budi Santoso", "0812-3456-7890", "Jl. Melati No. 14, Bekasi", "3275011205920004"));
        
        return list;
    }

    @Override
    protected void done() {
        try {
            List<Pelanggan> result = get();
            panel.getTableModel().setListPelanggan(result);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(panel, "Gagal memuat data pelanggan: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}