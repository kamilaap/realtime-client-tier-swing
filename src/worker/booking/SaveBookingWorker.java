package worker.booking;

import controller.BookingController;
import model.Booking;

import javax.swing.SwingWorker;
import java.util.function.Consumer;

public class SaveBookingWorker extends SwingWorker<Booking, Void> {

    private final BookingController controller;
    private final Booking booking;

    private final Consumer<Booking> onSuccess;
    private final Consumer<String> onError;

    public SaveBookingWorker(
            BookingController controller,
            Booking booking,
            Consumer<Booking> onSuccess,
            Consumer<String> onError
    ) {
        this.controller = controller;
        this.booking = booking;
        this.onSuccess = onSuccess;
        this.onError = onError;
    }

    @Override
    protected Booking doInBackground() throws Exception {
        return controller.saveBooking(booking);
    }

    @Override
    protected void done() {
        try {
            Booking result = get();
            onSuccess.accept(result);

        } catch (Exception e) {
            Throwable cause = e.getCause();

            String message = cause != null
                    ? cause.getMessage()
                    : e.getMessage();

            onError.accept(
                    message != null
                    ? message
                    : "Gagal menyimpan booking"
            );
        }
    }
}
