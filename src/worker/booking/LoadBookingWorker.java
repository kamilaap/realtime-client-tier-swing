package worker.booking;

import controller.BookingController;
import model.Booking;

import javax.swing.SwingWorker;
import java.util.List;
import java.util.function.Consumer;

public class LoadBookingWorker extends SwingWorker<List<Booking>, Void> {

    private final BookingController controller;
    private final Consumer<List<Booking>> onSuccess;
    private final Consumer<String> onError;

    public LoadBookingWorker(
            BookingController controller,
            Consumer<List<Booking>> onSuccess,
            Consumer<String> onError
    ) {
        this.controller = controller;
        this.onSuccess = onSuccess;
        this.onError = onError;
    }

    @Override
    protected List<Booking> doInBackground() throws Exception {
        return controller.getAllBooking();
    }

    @Override
protected void done() {
    try {
        List<Booking> bookings = get();
        onSuccess.accept(bookings);

    } catch (Exception e) {
        Throwable cause = e;

        while (cause.getCause() != null) {
            cause = cause.getCause();
        }

        cause.printStackTrace();

        String message = cause.getMessage();

        onError.accept(
                message != null
                ? message
                : cause.toString()
        );
    }
}
}
