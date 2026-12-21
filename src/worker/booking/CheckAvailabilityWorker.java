package worker.booking;

import api.BoogorApiClient;
import model.Booking;

import javax.swing.SwingWorker;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

/** Cek bentrok jadwal: GET /bookings/availability. */
public class CheckAvailabilityWorker extends SwingWorker<Map<String, Object>, Void> {
    private final BoogorApiClient api;
    private final Booking booking;
    private final int excludeId;
    private final Consumer<Map<String, Object>> onSuccess;
    private final Consumer<String> onError;

    public CheckAvailabilityWorker(BoogorApiClient api, Booking booking, int excludeId,
                                   Consumer<Map<String, Object>> onSuccess, Consumer<String> onError) {
        this.api = api;
        this.booking = booking;
        this.excludeId = excludeId;
        this.onSuccess = onSuccess;
        this.onError = onError;
    }

    @Override
    protected Map<String, Object> doInBackground() throws Exception {
        String qs = BoogorApiClient.query(
                "id_lapangan", String.valueOf(booking.getIdLapangan()),
                "tanggal_main", booking.getTanggalMain(),
                "jam_mulai", booking.getJamMulai(),
                "durasi", String.valueOf(booking.getDurasi()),
                "exclude_id", String.valueOf(excludeId));
        return api.getJson("/bookings/availability" + qs).map();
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