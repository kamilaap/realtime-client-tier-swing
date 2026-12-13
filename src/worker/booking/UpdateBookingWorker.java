package worker.booking;

import controller.BookingController;

import javax.swing.SwingWorker;
import java.util.function.Consumer;

public class UpdateBookingWorker extends SwingWorker<Boolean, Void> {

    private final BookingController controller;
    private final int idBooking;
    private final int idStatus;

    private final Consumer<Boolean> onSuccess;
    private final Consumer<String> onError;

    public UpdateBookingWorker(
            BookingController controller,
            int idBooking,
            int idStatus,
            Consumer<Boolean> onSuccess,
            Consumer<String> onError
    ) {
        this.controller = controller;
        this.idBooking = idBooking;
        this.idStatus = idStatus;
        this.onSuccess = onSuccess;
        this.onError = onError;
    }

    @Override
    protected Boolean doInBackground() throws Exception {
        return controller.updateBookingStatus(idBooking, idStatus);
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
                    : "Gagal mengubah status booking"
            );
        }
    }
}
