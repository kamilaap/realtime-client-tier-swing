package worker.booking;

import api.BoogorApiClient;
import model.Booking;

import javax.swing.SwingWorker;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

/** Membuat booking baru: POST /bookings. */
public class SaveBookingWorker extends SwingWorker<Booking, Void> {
    private final BoogorApiClient api;
    private final Booking booking;
    private final Consumer<Booking> onSuccess;
    private final Consumer<String> onError;

    public SaveBookingWorker(BoogorApiClient api, Booking booking, Consumer<Booking> onSuccess,
                             Consumer<String> onError) {
        this.api = api;
        this.booking = booking;
        this.onSuccess = onSuccess;
        this.onError = onError;
    }

    @Override
    protected Booking doInBackground() throws Exception {
        Map<String, Object> body = booking.toRequest();
        body.put("id_admin", BoogorApiClient.getAdminId());
        return Booking.fromMap(api.postJson("/bookings", body).map());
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