package worker;

import api.ApiClient;

import javax.swing.SwingWorker;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class ProdukBanWorker extends SwingWorker<String, Void> {
    private final String mode; // GET_LIST, CREATE, UPDATE, UPDATE_STOK, DELETE
    private final String query;
    private final String jenis;
    private final boolean lowStockOnly;
    private final String jsonPayload;
    private final int idBan;

    public ProdukBanWorker(String query, String jenis, boolean lowStockOnly) {
        this.mode = "GET_LIST";
        this.query = query;
        this.jenis = jenis;
        this.lowStockOnly = lowStockOnly;
        this.jsonPayload = null;
        this.idBan = 0;
    }

    public ProdukBanWorker(String mode, String jsonPayload) {
        this.mode = mode;
        this.query = null;
        this.jenis = null;
        this.lowStockOnly = false;
        this.jsonPayload = jsonPayload;
        this.idBan = 0;
    }

    public ProdukBanWorker(int idBan) {
        this.mode = "DELETE";
        this.query = null;
        this.jenis = null;
        this.lowStockOnly = false;
        this.jsonPayload = null;
        this.idBan = idBan;
    }

    @Override
    protected String doInBackground() throws Exception {
        return switch (mode) {
            case "GET_LIST" -> {
                String q = URLEncoder.encode(query == null ? "" : query, StandardCharsets.UTF_8);
                String j = URLEncoder.encode(jenis == null ? "Semua" : jenis, StandardCharsets.UTF_8);
                String low = lowStockOnly ? "&status_stok=low" : "";
                yield ApiClient.get("api/produk?q=" + q + "&jenis=" + j + low);
            }
            case "CREATE" -> ApiClient.post("api/produk", jsonPayload);
            case "UPDATE" -> ApiClient.put("api/produk", jsonPayload);
            case "UPDATE_STOK" -> ApiClient.post("api/produk", jsonPayload);
            case "DELETE" -> ApiClient.delete("api/produk?id_ban=" + idBan);
            default -> throw new IllegalArgumentException("Mode tidak dikenal: " + mode);
        };
    }
}