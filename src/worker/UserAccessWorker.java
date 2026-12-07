package worker;

import api.ApiClient;

import javax.swing.SwingWorker;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class UserAccessWorker extends SwingWorker<String, Void> {
    private final String mode; // GET_USERS, GET_PERMISSIONS, SAVE_USER, UPDATE_USER, SAVE_PERMISSIONS
    private final String jsonPayload;

    public UserAccessWorker(String mode, String jsonPayload) {
        this.mode = mode;
        this.jsonPayload = jsonPayload;
    }

    @Override
    protected String doInBackground() throws Exception {
        return switch (mode) {
            case "GET_USERS" -> ApiClient.get("auth/users.php?action=users");
            case "GET_PERMISSIONS" -> ApiClient.get("auth/users.php?action=permissions");
            case "SAVE_USER", "SAVE_PERMISSIONS" -> ApiClient.post("auth/users.php", jsonPayload);
            case "UPDATE_USER" -> sendPut("http://localhost/bengkelin-server/api/auth/users.php", jsonPayload);
            default -> throw new IllegalArgumentException("Mode tidak dikenal: " + mode);
        };
    }

    private String sendPut(String url, String body) throws Exception {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(body))
                .build();
        HttpResponse<String> res = HttpClient.newHttpClient().send(req, HttpResponse.BodyHandlers.ofString());
        return res.body();
    }
}