package worker.pembayaran;

import api.BoogorApiClient;

import javax.swing.SwingWorker;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

/** Ringkasan tagihan satu booking: GET /bookings/{id}/pembayaran. */
public class LoadRingkasanWorker extends SwingWorker<Map<String, Object>, Void> {
    private final BoogorApiClient api;
    private final int idBooking;
    private final Consumer<Map<String, Object>> onSuccess;
    private final Consumer<String> onError;

    public LoadRingkasanWorker(BoogorApiClient api, int idBooking, Consumer<Map<String, Object>> onSuccess,
                               Consumer<String> onError) {
        this.api = api;
        this.idBooking = idBooking;
        this.onSuccess = onSuccess;
        this.onError = onError;
    }

    @Override
    protected Map<String, Object> doInBackground() throws Exception {
        return api.getJson("/bookings/" + idBooking + "/pembayaran").map();
    }

    @Override
    protected void done() {
        try {
            onSuccess.accept(get());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (ExecutionException e) {
            onError.accept(BoogorApiClient.errorMessage(e));
        }
    }
}