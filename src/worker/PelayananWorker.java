package worker;

import controller.PelayananController;
import javax.swing.*;

public class PelayananWorker extends SwingWorker<Boolean, Void> {

    private final PelayananController controller;
    private final int idPelanggan;
    private final int idKendaraan;
    private final int idProduk;
    private final int qty;
    private final String nomorAntrean;
    private final Runnable onSuccess;

    public PelayananWorker(int idPelanggan, int idKendaraan, int idProduk, int qty, String nomorAntrean, Runnable onSuccess) {
        this.controller = new PelayananController();
        this.idPelanggan = idPelanggan;
        this.idKendaraan = idKendaraan;
        this.idProduk = idProduk;
        this.qty = qty;
        this.nomorAntrean = nomorAntrean;
        this.onSuccess = onSuccess;
    }

    @Override
    protected Boolean doInBackground() throws Exception {
        return controller.simpanPelayanan(idPelanggan, idKendaraan, idProduk, qty, nomorAntrean);
    }

    @Override
    protected void done() {
        try {
            boolean success = get();
            if (success && onSuccess != null) {
                onSuccess.run();
            } else {
                JOptionPane.showMessageDialog(null, "Gagal menyimpan data pelayanan!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Gagal menyimpan data pelayanan:\n" + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}