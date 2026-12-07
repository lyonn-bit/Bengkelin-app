package controller;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import model.UserSession;
import view.LoginFrame;
import view.MainFrame;
import worker.LoginWorker;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.util.concurrent.ExecutionException;

public class LoginController {
    private final LoginFrame view;

    public LoginController(LoginFrame view) {
        this.view = view;
    }

    public void login(String username, String password) {
        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty()) {
            JOptionPane.showMessageDialog(
                    view,
                    "Username dan password wajib diisi.",
                    "Peringatan",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        view.setLoading(true);

        LoginWorker worker = new LoginWorker(username.trim(), password) {
            @Override
            protected void done() {
                view.setLoading(false);
                try {
                    String responseBody = get();
                    JsonObject json = JsonParser.parseString(responseBody).getAsJsonObject();
                    String status = json.has("status") ? json.get("status").getAsString() : "error";

                    if (!"success".equalsIgnoreCase(status)) {
                        String message = json.has("message")
                                ? json.get("message").getAsString()
                                : "Username atau password salah.";
                        JOptionPane.showMessageDialog(view, message, "Login Gagal", JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    JsonObject data = json.getAsJsonObject("data");
                    JsonObject user = data.getAsJsonObject("user");

                    UserSession.startSession(
                            user.get("id_user").getAsInt(),
                            user.get("nama_lengkap").getAsString(),
                            user.get("username").getAsString(),
                            user.get("role").getAsString()
                    );

                    if (data.has("permissions") && data.get("permissions").isJsonArray()) {
                        JsonArray perms = data.getAsJsonArray("permissions");
                        for (int i = 0; i < perms.size(); i++) {
                            JsonObject p = perms.get(i).getAsJsonObject();
                            UserSession.addPermission(
                                    p.get("modul_key").getAsString(),
                                    p.get("boleh_lihat").getAsInt() == 1,
                                    p.get("boleh_tambah").getAsInt() == 1,
                                    p.get("boleh_ubah").getAsInt() == 1,
                                    p.get("boleh_hapus").getAsInt() == 1
                            );
                        }
                    }

                    JOptionPane.showMessageDialog(
                            view,
                            "Login berhasil! Selamat datang, " + UserSession.getNamaLengkap() + " (" + UserSession.getRole() + ")",
                            "Sukses",
                            JOptionPane.INFORMATION_MESSAGE
                    );

                    SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
                    view.dispose();

                } catch (InterruptedException | ExecutionException e) {
                    Throwable cause = e.getCause() != null ? e.getCause() : e;
                    JOptionPane.showMessageDialog(
                            view,
                            "Gagal terhubung ke server PHP Native:\n" + cause.getMessage(),
                            "Error Koneksi",
                            JOptionPane.ERROR_MESSAGE
                    );
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(
                            view,
                            "Respon server tidak valid:\n" + ex.getMessage(),
                            "Error Parsing",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        };

        worker.execute();
    }
}