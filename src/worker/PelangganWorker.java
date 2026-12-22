package worker;

import model.Pelanggan;
import service.PelangganService;

import javax.swing.SwingWorker;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

public class PelangganWorker extends SwingWorker<List<Pelanggan>, Void> {
    private final PelangganService service;
    private final String keyword;
    private final Consumer<List<Pelanggan>> onSuccess;
    private final Consumer<Throwable> onError;

    public PelangganWorker(PelangganService service,
                           String keyword,
                           Consumer<List<Pelanggan>> onSuccess,
                           Consumer<Throwable> onError) {
        this.service = service;
        this.keyword = keyword;
        this.onSuccess = onSuccess;
        this.onError = onError;
    }

    @Override
    protected List<Pelanggan> doInBackground() throws Exception {
        return service.getAll(keyword);
    }

    @Override
    protected void done() {
        try {
            List<Pelanggan> result = get();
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
