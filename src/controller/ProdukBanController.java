package controller;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import model.ProdukBan;
import view.ProdukBanPanel;
import worker.ProdukBanWorker;

import javax.swing.JOptionPane;
import java.util.ArrayList;
import java.util.List;

public class ProdukBanController {
    private final ProdukBanPanel view;

    public ProdukBanController(ProdukBanPanel view) {
        this.view = view;
    }

    public void loadProduk(String keyword, String jenis, boolean lowStockOnly) {
        new ProdukBanWorker(keyword, jenis, lowStockOnly) {
            @Override
            protected void done() {
                try {
                    JsonObject res = JsonParser.parseString(get()).getAsJsonObject();
                    ensureSuccess(res);
                    JsonArray arr = res.getAsJsonArray("data");
                    List<ProdukBan> list = new ArrayList<>();

                    for (int i = 0; i < arr.size(); i++) {
                        JsonObject o = arr.get(i).getAsJsonObject();
                        String info = (o.has("spesifikasi_info") && !o.get("spesifikasi_info").isJsonNull())
                                ? o.get("spesifikasi_info").getAsString()
                                : "-";

                        list.add(new ProdukBan(
                                o.get("id_ban").getAsInt(),
                                o.get("kode_ban").getAsString(),
                                o.get("merk_ban").getAsString(),
                                o.get("ukuran_ban").getAsString(),
                                o.get("jenis_ban").getAsString(),
                                o.has("compound") && !o.get("compound").isJsonNull()
                                        ? o.get("compound").getAsString() : "Standard",
                                o.get("harga_jual").getAsDouble(),
                                o.get("stok").getAsInt(),
                                o.has("stok_minimum") ? o.get("stok_minimum").getAsInt() : 5,
                                o.has("status_stok") ? o.get("status_stok").getAsString() : "Aman",
                                info
                        ));
                    }
                    view.setProdukList(list);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(view, "Gagal memuat data produk ban:\n" + ex.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    public void saveOrUpdateProduk(Integer idBan, String kode, String merk, String ukuran,
                                   String jenis, String compound, String hargaStr,
                                   String stokStr, String minStokStr, String spesifikasi) {
        if (kode.isBlank() || merk.isBlank() || ukuran.isBlank() || hargaStr.isBlank() || stokStr.isBlank()) {
            JOptionPane.showMessageDialog(view, "Kode, merk, ukuran, harga, dan stok wajib diisi.",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double harga;
        int stok;
        int minStok;
        try {
            harga = Double.parseDouble(hargaStr.trim());
            stok = Integer.parseInt(stokStr.trim());
            minStok = minStokStr.isBlank() ? 5 : Integer.parseInt(minStokStr.trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(view, "Format harga atau stok harus berupa angka.",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JsonObject body = new JsonObject();
        if (idBan != null) {
            body.addProperty("id_ban", idBan);
        }
        body.addProperty("kode_ban", kode.trim());
        body.addProperty("merk_ban", merk.trim());
        body.addProperty("ukuran_ban", ukuran.trim());
        body.addProperty("jenis_ban", jenis);
        body.addProperty("compound", compound.isBlank() ? "Standard" : compound.trim());
        body.addProperty("harga_jual", harga);
        body.addProperty("stok", stok);
        body.addProperty("stok_minimum", minStok);
        body.addProperty("spesifikasi_info", spesifikasi.trim());

        String mode = (idBan == null) ? "CREATE" : "UPDATE";
        new ProdukBanWorker(mode, body.toString()) {
            @Override
            protected void done() {
                try {
                    JsonObject res = JsonParser.parseString(get()).getAsJsonObject();
                    ensureSuccess(res);
                    JOptionPane.showMessageDialog(view, res.get("message").getAsString(),
                            "Sukses", JOptionPane.INFORMATION_MESSAGE);
                    view.clearForm();
                    view.refreshData();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(view, "Gagal menyimpan produk:\n" + ex.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    public void updateStok(int idBan, String modeStok, int qty) {
        JsonObject body = new JsonObject();
        body.addProperty("action", "update_stok");
        body.addProperty("id_ban", idBan);
        body.addProperty("mode", modeStok); // add, sub, set
        body.addProperty("qty", qty);

        new ProdukBanWorker("UPDATE_STOK", body.toString()) {
            @Override
            protected void done() {
                try {
                    JsonObject res = JsonParser.parseString(get()).getAsJsonObject();
                    ensureSuccess(res);
                    JOptionPane.showMessageDialog(view, res.get("message").getAsString(),
                            "Sukses", JOptionPane.INFORMATION_MESSAGE);
                    view.refreshData();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(view, "Gagal memperbarui stok:\n" + ex.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    public void deleteProduk(int idBan) {
        new ProdukBanWorker(idBan) {
            @Override
            protected void done() {
                try {
                    JsonObject res = JsonParser.parseString(get()).getAsJsonObject();
                    ensureSuccess(res);
                    JOptionPane.showMessageDialog(view, res.get("message").getAsString(),
                            "Sukses", JOptionPane.INFORMATION_MESSAGE);
                    view.clearForm();
                    view.refreshData();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(view, "Gagal menghapus produk:\n" + ex.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void ensureSuccess(JsonObject response) {
        if (!response.has("success") || !response.get("success").getAsBoolean()) {
            String message = response.has("message") ? response.get("message").getAsString() : "Permintaan API gagal.";
            throw new IllegalStateException(message);
        }
    }
}