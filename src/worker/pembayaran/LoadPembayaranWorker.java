package worker.pembayaran;

import api.BoogorApiClient;

import javax.swing.SwingWorker;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

public class LoadPembayaranWorker extends SwingWorker<BoogorApiClient.Result, Void> {
    private final BoogorApiClient api;
    private final Map<String, String> filter;
    private final int limit;
    private final int offset;
    private final Consumer<BoogorApiClient.Result> onSuccess;
    private final Consumer<String> onError;

    public LoadPembayaranWorker(BoogorApiClient api, Map<String, String> filter, int limit, int offset,
                                Consumer<BoogorApiClient.Result> onSuccess, Consumer<String> onError) {
        this.api = api;
        this.filter = filter;
        this.limit = limit;
        this.offset = offset;
        this.onSuccess = onSuccess;
        this.onError = onError;
    }

    @Override
    protected BoogorApiClient.Result doInBackground() throws Exception {
        return api.list("/pembayaran", filter, limit, offset);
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