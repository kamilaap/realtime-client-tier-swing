package api;

import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;

import java.net.URI;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

public class WebSocketClientHandler extends WebSocketClient {

    private final Consumer<String> messageHandler;
    private final Consumer<Boolean> statusHandler;
    private final AtomicBoolean reconnecting = new AtomicBoolean(false);
    private volatile boolean manualClose = false;

    public WebSocketClientHandler(
            URI serverUri,
            Consumer<String> messageHandler) {
        this(serverUri, messageHandler, null);
    }

    public WebSocketClientHandler(
            URI serverUri,
            Consumer<String> messageHandler,
            Consumer<Boolean> statusHandler) {
        super(serverUri);
        this.messageHandler = messageHandler;
        this.statusHandler = statusHandler;
    }

    @Override
    public void onOpen(ServerHandshake handshake) {
        reconnecting.set(false);

        if (statusHandler != null) {
            statusHandler.accept(true);
        }

        System.out.println(
                "BOOGOR WebSocket connected!");
    }

    @Override
    public void onMessage(String message) {
        System.out.println(
                "WebSocket message: " + message);

        if (messageHandler != null) {
            messageHandler.accept(message);
        }
    }

    @Override
    public void onClose(
            int code,
            String reason,
            boolean remote) {
        System.out.println(
                "WebSocket disconnected: " + reason);

        if (statusHandler != null) {
            statusHandler.accept(false);
        }

        if (!manualClose) {
            reconnectAfterDelay();
        }
    }

    @Override
    public void onError(Exception ex) {
        if (statusHandler != null) {
            statusHandler.accept(false);
        }

        System.err.println(
                "BOOGOR WebSocket error: " + ex.getMessage());
    }

    private void reconnectAfterDelay() {

        if (!reconnecting.compareAndSet(false, true)) {
            return;
        }

        Thread reconnectThread = new Thread(() -> {

            try {
                while (!manualClose && !isOpen()) {

                    Thread.sleep(5000);

                    if (manualClose) {
                        break;
                    }

                    System.out.println(
                            "Reconnecting to BOOGOR WebSocket...");

                    try {
                        reconnectBlocking();

                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;

                    } catch (Exception e) {
                        System.err.println(
                                "Reconnect failed: " + e.getMessage());
                    }

                    if (isOpen()) {
                        System.out.println(
                                "BOOGOR WebSocket reconnected!");
                        break;
                    }
                }

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();

            } finally {
                reconnecting.set(false);
            }

        });

        reconnectThread.setName("BOOGOR-WebSocket-Reconnect");
        reconnectThread.setDaemon(true);
        reconnectThread.start();
    }

    public void disconnectManually() {
        manualClose = true;

        try {
            close();
        } catch (Exception e) {
            System.err.println(
                    "Error closing WebSocket: " + e.getMessage());
        }
    }
}
