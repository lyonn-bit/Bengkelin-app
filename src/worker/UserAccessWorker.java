package worker;

import api.ApiClient;

import javax.swing.SwingWorker;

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
            case "GET_USERS" -> ApiClient.get("api/users");
            case "GET_PERMISSIONS" -> ApiClient.get("api/permissions");
            case "SAVE_USER" -> ApiClient.post("api/users", jsonPayload);
            case "SAVE_PERMISSIONS" -> ApiClient.post("api/permissions", jsonPayload);
            case "UPDATE_USER" -> ApiClient.put("api/users", jsonPayload);
            default -> throw new IllegalArgumentException("Mode tidak dikenal: " + mode);
        };
    }
}