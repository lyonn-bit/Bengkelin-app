package worker;

import model.Kendaraan;
import service.KendaraanService;

import javax.swing.SwingWorker;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

public class KendaraanWorker extends SwingWorker<List<Kendaraan>, Void> {
    private final KendaraanService service;
    private final String keyword;
    private final Integer idPelanggan;
    private final Consumer<List<Kendaraan>> onSuccess;
    private final Consumer<Throwable> onError;

    public KendaraanWorker(KendaraanService service,
                           String keyword,
                           Integer idPelanggan,
                           Consumer<List<Kendaraan>> onSuccess,
                           Consumer<Throwable> onError) {
        this.service = service;
        this.keyword = keyword;
        this.idPelanggan = idPelanggan;
        this.onSuccess = onSuccess;
        this.onError = onError;
    }

    @Override
    protected List<Kendaraan> doInBackground() throws Exception {
        return service.getAll(keyword, idPelanggan);
    }

    @Override
    protected void done() {
        try {
            List<Kendaraan> result = get();
            if (onSuccess != null) {
                onSuccess.accept(result);
            }
        } catch (InterruptedException | ExecutionException e) {
            Throwable cause = e.getCause() != null ? e.getCause() : e;
            if (onError != null) {
                onError.accept(cause);
            }
        }
    }
}
