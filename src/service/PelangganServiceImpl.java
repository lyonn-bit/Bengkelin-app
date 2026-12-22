package service;

import api.ApiClient;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import model.Pelanggan;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class PelangganServiceImpl implements PelangganService {
    private static final String ENDPOINT = "api/pelanggan";

    @Override
    public List<Pelanggan> getAll(String keyword) throws Exception {
        String query = keyword == null ? "" : keyword.trim();
        String url = query.isEmpty()
                ? ENDPOINT
                : ENDPOINT + "?q=" + URLEncoder.encode(query, StandardCharsets.UTF_8);

        JsonArray arr = JsonResponseHelper.getDataArray(ApiClient.get(url));
        List<Pelanggan> list = new ArrayList<>(arr.size());
        for (int i = 0; i < arr.size(); i++) {
            list.add(mapPelanggan(arr.get(i).getAsJsonObject()));
        }
        return list;
    }

    @Override
    public Pelanggan getById(int id) throws Exception {
        JsonObject res = JsonResponseHelper.parseAndEnsureSuccess(ApiClient.get(ENDPOINT + "?id=" + id));
        if (!res.has("data") || res.get("data").isJsonNull()) {
            return null;
        }
        if (res.get("data").isJsonArray()) {
            JsonArray arr = res.getAsJsonArray("data");
            return arr.isEmpty() ? null : mapPelanggan(arr.get(0).getAsJsonObject());
        }
        return mapPelanggan(res.getAsJsonObject("data"));
    }

    @Override
    public int create(Pelanggan pelanggan) throws Exception {
        JsonObject payload = toPayload(pelanggan, false);
        JsonObject res = JsonResponseHelper.parseAndEnsureSuccess(ApiClient.post(ENDPOINT, payload.toString()));
        if (res.has("data") && res.get("data").isJsonObject()) {
            return JsonResponseHelper.getIntOrDefault(res.getAsJsonObject("data"), "id", 0);
        }
        return 0;
    }

    @Override
    public void update(Pelanggan pelanggan) throws Exception {
        JsonObject payload = toPayload(pelanggan, true);
        JsonResponseHelper.parseAndEnsureSuccess(ApiClient.put(ENDPOINT, payload.toString()));
    }

    @Override
    public void delete(int id) throws Exception {
        JsonResponseHelper.parseAndEnsureSuccess(ApiClient.delete(ENDPOINT + "?id=" + id));
    }

    private Pelanggan mapPelanggan(JsonObject o) {
        return new Pelanggan(
                JsonResponseHelper.getIntOrDefault(o, "id", 0),
                JsonResponseHelper.getStringOrDefault(o, "nama", ""),
                JsonResponseHelper.getStringOrDefault(o, "nomor_telepon", ""),
                JsonResponseHelper.getStringOrDefault(o, "alamat", ""),
                JsonResponseHelper.getStringOrDefault(o, "nomor_identitas", ""),
                JsonResponseHelper.getStringOrDefault(o, "tanggal_daftar", null)
        );
    }

    private JsonObject toPayload(Pelanggan p, boolean includeId) {
        JsonObject body = new JsonObject();
        if (includeId) {
            body.addProperty("id", p.getId());
        }
        body.addProperty("nama", p.getNama() == null ? "" : p.getNama().trim());
        body.addProperty("nomor_telepon", p.getTelepon() == null ? "" : p.getTelepon().trim());
        body.addProperty("alamat", p.getAlamat() == null ? "" : p.getAlamat().trim());
        if (p.getNoIdentitas() != null && !p.getNoIdentitas().isBlank()) {
            body.addProperty("nomor_identitas", p.getNoIdentitas().trim());
        }
        if (p.getTanggalDaftar() != null && !p.getTanggalDaftar().isBlank()) {
            body.addProperty("tanggal_daftar", p.getTanggalDaftar().trim());
        }
        return body;
    }
}
