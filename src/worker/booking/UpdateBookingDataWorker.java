package worker.booking;

import controller.BookingController;
import model.Booking;

import javax.swing.SwingWorker;
import java.util.function.Consumer;

public class UpdateBookingDataWorker extends SwingWorker<Boolean, Void> {

    private final BookingController controller;
    private final Booking booking;

    private final Consumer<Boolean> onSuccess;
    private final Consumer<String> onError;

    public UpdateBookingDataWorker(
            BookingController controller,
            Booking booking,
            Consumer<Boolean> onSuccess,
            Consumer<String> onError
    ) {
        this.controller = controller;
        this.booking = booking;
        this.onSuccess = onSuccess;
        this.onError = onError;
    }

    @Override
    protected Boolean doInBackground() throws Exception {
        return controller.updateBooking(booking);
    }

    @Override
    protected void done() {
        try {
            Boolean result = get();
            onSuccess.accept(result);

        } catch (Exception e) {
            Throwable cause = e.getCause();

            String message = cause != null
                    ? cause.getMessage()
                    : e.getMessage();

            onError.accept(
                    message != null
                            ? message
                            : "Gagal memperbarui booking."
            );
        }
    }
}
