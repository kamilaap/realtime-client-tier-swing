package worker.booking;

import api.BoogorApiClient;
import model.Booking;

import javax.swing.SwingWorker;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

/** Mengubah status booking. Status Dibatalkan memakai endpoint cancel beserta alasan. */
public class UpdateBookingWorker extends SwingWorker<Booking, Void> {
    private final BoogorApiClient api;
    private final int id;
    private final int idStatus;
    private final String alasan;
    private final Consumer<Booking> onSuccess;
    private final Consumer<String> onError;

    public UpdateBookingWorker(BoogorApiClient api, int id, int idStatus, String alasan,
                               Consumer<Booking> onSuccess, Consumer<String> onError) {
        this.api = api;
        this.id = id;
        this.idStatus = idStatus;
        this.alasan = alasan;
        this.onSuccess = onSuccess;
        this.onError = onError;
    }

    @Override
    protected Booking doInBackground() throws Exception {
        Map<String, Object> body = new LinkedHashMap<>();
        if (idStatus == Booking.DIBATALKAN) {
            body.put("alasan_pembatalan", alasan);
            return Booking.fromMap(api.putJson("/bookings/" + id + "/cancel", body).map());
        }
        body.put("id_status", idStatus);
        return Booking.fromMap(api.putJson("/bookings/" + id + "/status", body).map());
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