package api;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.CookieHandler;
import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;

public class ApiClient {
    private static final String BASE_URL = resolveBaseUrl();

    static {
        CookieHandler.setDefault(new CookieManager(null, CookiePolicy.ACCEPT_ALL));
    }

    private static String resolveBaseUrl() {
        String configured = System.getenv("BENGKELIN_API_URL");
        String baseUrl = configured == null || configured.isBlank()
                ? "http://localhost/bengkelin-api/public"
                : configured.trim();
        return baseUrl.replaceAll("/+$", "");
    }

    public static String postJson(String endpoint, String jsonBody) throws Exception {
        return request("POST", endpoint, jsonBody);
    }

    public static String post(String endpoint, String jsonBody) throws Exception {
        return postJson(endpoint, jsonBody);
    }

    public static String get(String endpoint) throws Exception {
        return request("GET", endpoint, null);
    }

    public static String put(String endpoint, String jsonBody) throws Exception {
        return request("PUT", endpoint, jsonBody);
    }

    public static String delete(String endpoint) throws Exception {
        return request("DELETE", endpoint, null);
    }

    private static String request(String method, String endpoint, String body) throws Exception {
        String urlStr = BASE_URL + (endpoint.startsWith("/") ? endpoint : "/" + endpoint);
        HttpURLConnection conn = (HttpURLConnection) URI.create(urlStr).toURL().openConnection();
        conn.setRequestMethod(method);
        conn.setConnectTimeout(5000);
        conn.setReadTimeout(10000);
        conn.setRequestProperty("Accept", "application/json");
        if (body != null) {
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            try (OutputStream os = conn.getOutputStream()) {
                os.write(body.getBytes(StandardCharsets.UTF_8));
            }
        }

        try {
            int status = conn.getResponseCode();
            InputStream stream = (status >= 200 && status < 300) ? conn.getInputStream() : conn.getErrorStream();
            String response = readStream(stream);
            if (response == null || response.isBlank()) {
                throw new Exception("Respons kosong dari server (HTTP " + status + ")");
            }
            if (status >= 200 && status < 300 && !"GET".equals(method)) {
                publishChange(endpoint);
            }
            return response;
        } finally {
            conn.disconnect();
        }
    }

    private static void publishChange(String endpoint) {
        String resource = endpoint.split("\\?", 2)[0];
        switch (resource) {
            case "/api/produk", "api/produk" -> realtime.RealtimeClient.publish("product.changed");
            case "/api/users", "api/users", "/api/permissions", "api/permissions" -> realtime.RealtimeClient.publish("users.changed");
            case "/api/pelayanan", "api/pelayanan" -> realtime.RealtimeClient.publish("service.changed");
            case "/api/transaksi", "api/transaksi", "/api/pembayaran", "api/pembayaran" -> {
                    realtime.RealtimeClient.publish("transaction.changed");
                    realtime.RealtimeClient.publish("service.changed");
                }
            case "/api/pelanggan", "api/pelanggan" -> realtime.RealtimeClient.publish("pelanggan.changed");
            case "/api/kendaraan", "api/kendaraan" -> realtime.RealtimeClient.publish("kendaraan.changed");
            default -> {
            }
        }
    }

    private static String readStream(InputStream stream) throws Exception {
        if (stream == null) {
            return null;
        }
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line);
            }
        }
        return sb.toString();
    }
}