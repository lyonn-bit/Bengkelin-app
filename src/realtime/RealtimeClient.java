package realtime;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.time.Duration;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

public final class RealtimeClient {
    private static final String URL = resolveUrl();
    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();
    private static final ScheduledExecutorService RETRIES = Executors.newSingleThreadScheduledExecutor(task -> {
        Thread thread = new Thread(task, "bengkelin-websocket-retry");
        thread.setDaemon(true);
        return thread;
    });
    private static final CopyOnWriteArrayList<Consumer<String>> LISTENERS = new CopyOnWriteArrayList<>();
    private static final AtomicBoolean CONNECTING = new AtomicBoolean();
    private static final AtomicBoolean RETRY_SCHEDULED = new AtomicBoolean();
    private static volatile WebSocket socket;

    private RealtimeClient() {
    }

    public static void connect() {
        if (isConnected() || !CONNECTING.compareAndSet(false, true)) {
            return;
        }
        CLIENT.newWebSocketBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .buildAsync(URI.create(URL), new Listener())
                .whenComplete((connectedSocket, error) -> {
                    CONNECTING.set(false);
                    if (error == null) {
                        socket = connectedSocket;
                    } else {
                        scheduleReconnect();
                    }
                });
    }

    public static void subscribe(Consumer<String> listener) {
        LISTENERS.add(listener);
    }

    public static void unsubscribe(Consumer<String> listener) {
        LISTENERS.remove(listener);
    }

    public static void publish(String event) {
        WebSocket current = socket;
        if (current != null && !current.isOutputClosed()) {
            current.sendText("{\"event\":\"" + event + "\",\"data\":{}}", true)
                    .exceptionally(error -> {
                        scheduleReconnect();
                        return null;
                    });
        }
    }

    private static boolean isConnected() {
        WebSocket current = socket;
        return current != null && !current.isOutputClosed() && !current.isInputClosed();
    }

    private static void scheduleReconnect() {
        socket = null;
        if (RETRY_SCHEDULED.compareAndSet(false, true)) {
            RETRIES.schedule(() -> {
                RETRY_SCHEDULED.set(false);
                connect();
            }, 3, TimeUnit.SECONDS);
        }
    }

    private static String resolveUrl() {
        String configured = System.getenv("BENGKELIN_WS_URL");
        return configured == null || configured.isBlank() ? "ws://127.0.0.1:8080" : configured.trim();
    }

    private static final class Listener implements WebSocket.Listener {
        private final StringBuilder message = new StringBuilder();

        @Override
        public void onOpen(WebSocket webSocket) {
            socket = webSocket;
            webSocket.request(1);
        }

        @Override
        public CompletionStage<?> onText(WebSocket webSocket, CharSequence data, boolean last) {
            message.append(data);
            if (last) {
                String event = message.toString();
                message.setLength(0);
                LISTENERS.forEach(listener -> listener.accept(event));
            }
            webSocket.request(1);
            return null;
        }

        @Override
        public CompletionStage<?> onClose(WebSocket webSocket, int statusCode, String reason) {
            scheduleReconnect();
            return null;
        }

        @Override
        public void onError(WebSocket webSocket, Throwable error) {
            scheduleReconnect();
        }
    }
}
