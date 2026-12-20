package controller;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import model.HakAksesItem;
import model.UserAccount;
import view.UserAccessPanel;
import worker.UserAccessWorker;

import javax.swing.JOptionPane;
import java.util.ArrayList;
import java.util.List;

public class UserAccessController {
    private final UserAccessPanel view;

    public UserAccessController(UserAccessPanel view) {
        this.view = view;
    }

    public void loadUsers() {
        new UserAccessWorker("GET_USERS", null) {
            @Override
            protected void done() {
                try {
                    JsonObject res = JsonParser.parseString(get()).getAsJsonObject();
                    ensureSuccess(res);
                    JsonArray arr = res.getAsJsonArray("data");
                    List<UserAccount> list = new ArrayList<>();
                    for (int i = 0; i < arr.size(); i++) {
                        JsonObject o = arr.get(i).getAsJsonObject();
                        list.add(new UserAccount(
                                o.get("id_user").getAsInt(),
                                o.get("nama_lengkap").getAsString(),
                                o.get("username").getAsString(),
                                o.get("role").getAsString(),
                                o.get("status_aktif").getAsInt() == 1
                        ));
                    }
                    view.setUsers(list);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(view, "Gagal memuat pengguna: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    public void saveOrUpdateUser(Integer idUser, String nama, String username, String password, String role, boolean aktif) {
        if (nama.isBlank() || username.isBlank()) {
            JOptionPane.showMessageDialog(view, "Nama lengkap dan username wajib diisi.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JsonObject body = new JsonObject();
        if (idUser != null) {
            body.addProperty("id_user", idUser);
        }
        body.addProperty("nama_lengkap", nama.trim());
        body.addProperty("username", username.trim());
        if (password != null && !password.isBlank()) {
            body.addProperty("password", password);
        }
        body.addProperty("role", role);
        body.addProperty("status_aktif", aktif ? 1 : 0);

        String mode = (idUser == null) ? "SAVE_USER" : "UPDATE_USER";
        new UserAccessWorker(mode, body.toString()) {
            @Override
            protected void done() {
                try {
                    JsonObject res = JsonParser.parseString(get()).getAsJsonObject();
                    ensureSuccess(res);
                    JOptionPane.showMessageDialog(view, res.get("message").getAsString(), "Info", JOptionPane.INFORMATION_MESSAGE);
                    view.clearUserForm();
                    loadUsers();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(view, "Gagal menyimpan pengguna: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    public void loadPermissions() {
        new UserAccessWorker("GET_PERMISSIONS", null) {
            @Override
            protected void done() {
                try {
                    JsonObject res = JsonParser.parseString(get()).getAsJsonObject();
                    ensureSuccess(res);
                    JsonArray arr = res.getAsJsonArray("data");
                    List<HakAksesItem> list = new ArrayList<>();
                    for (int i = 0; i < arr.size(); i++) {
                        JsonObject o = arr.get(i).getAsJsonObject();
                        list.add(new HakAksesItem(
                                o.get("id_akses").getAsInt(),
                                o.get("role").getAsString(),
                                o.get("modul_key").getAsString(),
                                o.get("boleh_lihat").getAsInt() == 1,
                                o.get("boleh_tambah").getAsInt() == 1,
                                o.get("boleh_ubah").getAsInt() == 1,
                                o.get("boleh_hapus").getAsInt() == 1
                        ));
                    }
                    view.setPermissions(list);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(view, "Gagal memuat hak akses: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    public void savePermissions(List<HakAksesItem> items) {
        JsonArray arr = new JsonArray();
        for (HakAksesItem item : items) {
            JsonObject o = new JsonObject();
            o.addProperty("role", item.getRole());
            o.addProperty("modul_key", item.getModulKey());
            o.addProperty("boleh_lihat", item.isBolehLihat() ? 1 : 0);
            o.addProperty("boleh_tambah", item.isBolehTambah() ? 1 : 0);
            o.addProperty("boleh_ubah", item.isBolehUbah() ? 1 : 0);
            o.addProperty("boleh_hapus", item.isBolehHapus() ? 1 : 0);
            arr.add(o);
        }

        JsonObject body = new JsonObject();
        body.addProperty("action", "save_permissions");
        body.add("permissions", arr);

        new UserAccessWorker("SAVE_PERMISSIONS", body.toString()) {
            @Override
            protected void done() {
                try {
                    JsonObject res = JsonParser.parseString(get()).getAsJsonObject();
                    ensureSuccess(res);
                    JOptionPane.showMessageDialog(view, res.get("message").getAsString(), "Info", JOptionPane.INFORMATION_MESSAGE);
                    loadPermissions();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(view, "Gagal menyimpan hak akses: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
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