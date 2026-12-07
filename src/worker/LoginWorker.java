package worker;

import api.ApiClient;
import com.google.gson.JsonObject;

import javax.swing.SwingWorker;

public class LoginWorker extends SwingWorker<String, Void> {
    private final String username;
    private final String password;

    public LoginWorker(String username, String password) {
        this.username = username;
        this.password = password;
    }

    @Override
    protected String doInBackground() throws Exception {
        JsonObject payload = new JsonObject();
        payload.addProperty("username", username);
        payload.addProperty("password", password);
        return ApiClient.post("auth/login.php", payload.toString());
    }
}