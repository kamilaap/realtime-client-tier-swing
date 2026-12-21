package worker.pembayaran;

import api.BoogorApiClient;
import model.Pembayaran;

import javax.swing.SwingWorker;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

/** Mencatat pembayaran baru (POST), atau mengubah yang masih boleh diedit (PUT) jika editingId terisi. */
public class SavePembayaranWorker extends SwingWorker<Pembayaran, Void> {
    private final BoogorApiClient api;
    private final Integer editingId;
    private final Pembayaran pembayaran;
    private final Consumer<Pembayaran> onSuccess;
    private final Consumer<String> onError;

    public SavePembayaranWorker(BoogorApiClient api, Integer editingId, Pembayaran pembayaran,
                                Consumer<Pembayaran> onSuccess, Consumer<String> onError) {
        this.api = api;
        this.editingId = editingId;
        this.pembayaran = pembayaran;
        this.onSuccess = onSuccess;
        this.onError = onError;
    }

    @Override
    protected Pembayaran doInBackground() throws Exception {
        BoogorApiClient.Result r = editingId == null
                ? api.postJson("/pembayaran", pembayaran.toRequest())
                : api.putJson("/pembayaran/" + editingId, pembayaran.toRequest());
        return Pembayaran.fromMap(r.map());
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