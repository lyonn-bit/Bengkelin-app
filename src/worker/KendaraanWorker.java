package worker;

import model.Kendaraan;
import view.KendaraanPanel;
import javax.swing.*;
import java.util.List;

public class KendaraanWorker extends SwingWorker<List<Kendaraan>, Void> {
    private KendaraanPanel panel;

    public KendaraanWorker(KendaraanPanel panel) {
        this.panel = panel;
    }

    @Override
    protected List<Kendaraan> doInBackground() throws Exception {
        // TODO: Nanti panggil API/DAO client buat ambil data list kendaraan dari
        // server/database
        List<Kendaraan> list = new java.util.ArrayList<>();

        return list;
    }

    @Override
    protected void done() {
        try {
            List<Kendaraan> result = get();
            panel.getTableModel().setListKendaraan(result);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(panel, "Gagal memuat data kendaraan: " + e.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}