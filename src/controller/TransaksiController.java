package controller;

import api.ApiClient;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.util.ArrayList;
import java.util.List;

public class TransaksiController {
    public List<JsonObject> getTransactions() throws Exception {
        return getData("api/transaksi");
    }

    public List<JsonObject> getCustomers() throws Exception {
        return getData("api/pelanggan");
    }

    public List<JsonObject> getProducts() throws Exception {
        return getData("api/produk");
    }

    public List<JsonObject> getServices() throws Exception {
        return getData("api/pelayanan");
    }

    public JsonObject createTransaction(int idPelanggan, Integer idPelayanan, List<JsonObject> items) throws Exception {
        JsonObject payload = new JsonObject();
        payload.addProperty("id_pelanggan", idPelanggan);
        if (idPelayanan != null) {
            payload.addProperty("id_pelayanan", idPelayanan);
        }
        JsonArray lines = new JsonArray();
        items.forEach(lines::add);
        payload.add("items", lines);
        return readSuccess(ApiClient.post("api/transaksi", payload.toString()));
    }

    public JsonObject processPayment(int idTransaksi, String metodePembayaran, double uangDiterima) throws Exception {
        JsonObject payload = new JsonObject();
        payload.addProperty("id_transaksi", idTransaksi);
        payload.addProperty("metode_pembayaran", metodePembayaran);
        payload.addProperty("uang_diterima", uangDiterima);
        payload.addProperty("status_pembayaran", "Lunas");
        return readSuccess(ApiClient.put("api/transaksi", payload.toString()));
    }

    public void cancelTransaction(int idTransaksi) throws Exception {
        readSuccess(ApiClient.delete("api/transaksi?id=" + idTransaksi));
    }

    private List<JsonObject> getData(String endpoint) throws Exception {
        JsonObject response = readSuccess(ApiClient.get(endpoint));
        if (!response.has("data") || !response.get("data").isJsonArray()) {
            throw new Exception("Format data dari server tidak sesuai.");
        }
        JsonArray rows = response.getAsJsonArray("data");
        List<JsonObject> result = new ArrayList<>();
        for (int i = 0; i < rows.size(); i++) {
            result.add(rows.get(i).getAsJsonObject());
        }
        return result;
    }

    private JsonObject readSuccess(String body) throws Exception {
        JsonObject response = JsonParser.parseString(body).getAsJsonObject();
        if (!response.has("success") || !response.get("success").getAsBoolean()) {
            String message = response.has("message")
                    ? response.get("message").getAsString()
                    : "Permintaan API gagal.";
            throw new Exception(message);
        }
        return response;
    }
}
