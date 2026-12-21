package worker.pembayaran;

import api.BoogorApiClient;

import javax.swing.SwingWorker;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

public class DeletePembayaranWorker extends SwingWorker<Boolean, Void> {
    private final BoogorApiClient api;
    private final int id;
    private final Consumer<Boolean> onSuccess;
    private final Consumer<String> onError;

    public DeletePembayaranWorker(BoogorApiClient api, int id, Consumer<Boolean> onSuccess,
                                  Consumer<String> onError) {
        this.api = api;
        this.id = id;
        this.onSuccess = onSuccess;
        this.onError = onError;
    }

    @Override
    protected Boolean doInBackground() throws Exception {
        api.delete("/pembayaran/" + id);
        return Boolean.TRUE;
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