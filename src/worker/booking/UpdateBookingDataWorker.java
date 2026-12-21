package worker.booking;

import api.BoogorApiClient;
import model.Booking;

import javax.swing.SwingWorker;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

/** Mengubah jadwal atau catatan booking: PUT /bookings/{id}. */
public class UpdateBookingDataWorker extends SwingWorker<Booking, Void> {
    private final BoogorApiClient api;
    private final int id;
    private final Booking booking;
    private final Consumer<Booking> onSuccess;
    private final Consumer<String> onError;

    public UpdateBookingDataWorker(BoogorApiClient api, int id, Booking booking, Consumer<Booking> onSuccess,
                                   Consumer<String> onError) {
        this.api = api;
        this.id = id;
        this.booking = booking;
        this.onSuccess = onSuccess;
        this.onError = onError;
    }

    @Override
    protected Booking doInBackground() throws Exception {
        return Booking.fromMap(api.putJson("/bookings/" + id, booking.toRequest()).map());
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