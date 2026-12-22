package service;

import api.ApiClient;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import model.Kendaraan;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class KendaraanServiceImpl implements KendaraanService {
    private static final String ENDPOINT = "api/kendaraan";

    @Override
    public List<Kendaraan> getAll(String keyword, Integer idPelanggan) throws Exception {
        StringBuilder params = new StringBuilder();
        String query = keyword == null ? "" : keyword.trim();
        if (!query.isEmpty()) {
            params.append("q=").append(URLEncoder.encode(query, StandardCharsets.UTF_8));
        }
        if (idPelanggan != null && idPelanggan > 0) {
            if (!params.isEmpty()) {
                params.append("&");
            }
            params.append("id_pelanggan=").append(idPelanggan);
        }

        String url = params.isEmpty() ? ENDPOINT : ENDPOINT + "?" + params;
        JsonArray arr = JsonResponseHelper.getDataArray(ApiClient.get(url));
        List<Kendaraan> list = new ArrayList<>(arr.size());
        for (int i = 0; i < arr.size(); i++) {
            list.add(mapKendaraan(arr.get(i).getAsJsonObject()));
        }
        return list;
    }

    @Override
    public int create(Kendaraan kendaraan) throws Exception {
        JsonObject payload = toPayload(kendaraan, false);
        JsonObject res = JsonResponseHelper.parseAndEnsureSuccess(ApiClient.post(ENDPOINT, payload.toString()));
        if (res.has("data") && res.get("data").isJsonObject()) {
            return JsonResponseHelper.getIntOrDefault(res.getAsJsonObject("data"), "id", 0);
        }
        return 0;
    }

    @Override
    public void update(Kendaraan kendaraan) throws Exception {
        JsonObject payload = toPayload(kendaraan, true);
        JsonResponseHelper.parseAndEnsureSuccess(ApiClient.put(ENDPOINT, payload.toString()));
    }

    @Override
    public void delete(int id) throws Exception {
        JsonResponseHelper.parseAndEnsureSuccess(ApiClient.delete(ENDPOINT + "?id=" + id));
    }

    private Kendaraan mapKendaraan(JsonObject o) {
        return new Kendaraan(
                JsonResponseHelper.getIntOrDefault(o, "id", 0),
                JsonResponseHelper.getIntOrDefault(o, "id_pelanggan", 0),
                JsonResponseHelper.getStringOrDefault(o, "nomor_polisi", ""),
                JsonResponseHelper.getStringOrDefault(o, "merek_motor", ""),
                JsonResponseHelper.getStringOrDefault(o, "tipe_motor", ""),
                JsonResponseHelper.getStringOrDefault(o, "nama_pemilik", "-")
        );
    }

    private JsonObject toPayload(Kendaraan k, boolean includeId) {
        JsonObject body = new JsonObject();
        if (includeId) {
            body.addProperty("id", k.getId());
        }
        body.addProperty("id_pelanggan", k.getPelangganId());
        body.addProperty("nomor_polisi", k.getNoPolisi() == null ? "" : k.getNoPolisi().trim().toUpperCase());
        body.addProperty("merek_motor", k.getMerek() == null ? "" : k.getMerek().trim());
        body.addProperty("tipe_motor", k.getTipe() == null ? "" : k.getTipe().trim());
        return body;
    }
}
