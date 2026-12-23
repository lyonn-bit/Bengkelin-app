package controller;

import api.ApiClient;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class PelayananController {
    public List<String[]> getPelangganList() throws Exception {
        List<String[]> list = new ArrayList<>();
        JsonArray data = data(ApiClient.get("api/pelanggan"));
        for (int i = 0; i < data.size(); i++) {
            JsonObject customer = data.get(i).getAsJsonObject();
            list.add(new String[]{
                    customer.get("id").getAsString(),
                    customer.get("nama").getAsString() + " — " + customer.get("nomor_telepon").getAsString()
            });
        }
        return list;
    }

    public List<String[]> getKendaraanByPelanggan(int idPelanggan) throws Exception {
        List<String[]> list = new ArrayList<>();
        String customerId = URLEncoder.encode(Integer.toString(idPelanggan), StandardCharsets.UTF_8);
        JsonArray data = data(ApiClient.get("api/kendaraan?id_pelanggan=" + customerId));
        for (int i = 0; i < data.size(); i++) {
            JsonObject vehicle = data.get(i).getAsJsonObject();
            list.add(new String[]{
                    vehicle.get("id").getAsString(),
                    vehicle.get("nomor_polisi").getAsString() + " · "
                            + vehicle.get("merek_motor").getAsString() + " " + vehicle.get("tipe_motor").getAsString()
            });
        }
        return list;
    }

    public List<String[]> getProdukList() throws Exception {
        List<String[]> list = new ArrayList<>();
        JsonArray data = data(ApiClient.get("api/produk"));
        for (int i = 0; i < data.size(); i++) {
            JsonObject product = data.get(i).getAsJsonObject();
            int stock = product.get("stok").getAsInt();
            if (stock > 0) {
                list.add(new String[]{
                        product.get("id_ban").getAsString(),
                        product.get("merk_ban").getAsString() + " " + product.get("jenis_ban").getAsString()
                                + " " + product.get("ukuran_ban").getAsString(),
                        product.get("harga_jual").getAsString(),
                        Integer.toString(stock)
                });
            }
        }
        return list;
    }

    public String generateNomorAntrean() throws Exception {
        JsonObject response = JsonParser.parseString(ApiClient.get("api/pelayanan/antrean")).getAsJsonObject();
        ensureSuccess(response);
        return response.getAsJsonObject("data").get("nomor_antrean").getAsString();
    }

    public boolean simpanPelayanan(int idPelanggan, int idKendaraan, int idProduk, int qty, String nomorAntrean) throws Exception {
        JsonObject payload = new JsonObject();
        payload.addProperty("id_pelanggan", idPelanggan);
        payload.addProperty("id_kendaraan", idKendaraan);
        payload.addProperty("id_produk", idProduk);
        payload.addProperty("qty", qty);
        payload.addProperty("nomor_antrean", nomorAntrean);
        JsonObject response = JsonParser.parseString(ApiClient.post("api/pelayanan", payload.toString())).getAsJsonObject();
        ensureSuccess(response);
        return true;
    }

    public List<JsonObject> getPelayananList() throws Exception {
        List<JsonObject> list = new ArrayList<>();
        JsonArray data = data(ApiClient.get("api/pelayanan"));
        for (int i = 0; i < data.size(); i++) {
            list.add(data.get(i).getAsJsonObject());
        }
        return list;
    }

    public void updateStatus(int idPelayanan, String status) throws Exception {
        JsonObject payload = new JsonObject();
        payload.addProperty("id_pelayanan", idPelayanan);
        payload.addProperty("status", status);
        JsonObject response = JsonParser.parseString(ApiClient.put("api/pelayanan", payload.toString())).getAsJsonObject();
        ensureSuccess(response);
    }

    private JsonArray data(String responseBody) throws Exception {
        JsonObject response = JsonParser.parseString(responseBody).getAsJsonObject();
        ensureSuccess(response);
        return response.getAsJsonArray("data");
    }

    private void ensureSuccess(JsonObject response) throws Exception {
        if (!response.has("success") || !response.get("success").getAsBoolean()) {
            String message = response.has("message") ? response.get("message").getAsString() : "Permintaan API gagal.";
            throw new Exception(message);
        }
    }
}
