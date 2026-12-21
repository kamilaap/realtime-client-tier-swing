package worker.pelanggan;

import api.BoogorApiClient;
import model.Pelanggan;

import javax.swing.SwingWorker;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

/** Menambah pelanggan (POST), atau mengubahnya (PUT) jika editingId terisi. */
public class SavePelangganWorker extends SwingWorker<Pelanggan, Void> {
    private final BoogorApiClient api;
    private final Integer editingId;
    private final Pelanggan pelanggan;
    private final Consumer<Pelanggan> onSuccess;
    private final Consumer<String> onError;

    public SavePelangganWorker(BoogorApiClient api, Integer editingId, Pelanggan pelanggan,
                               Consumer<Pelanggan> onSuccess, Consumer<String> onError) {
        this.api = api;
        this.editingId = editingId;
        this.pelanggan = pelanggan;
        this.onSuccess = onSuccess;
        this.onError = onError;
    }

    @Override
    protected Pelanggan doInBackground() throws Exception {
        BoogorApiClient.Result r = editingId == null
                ? api.postJson("/pelanggan", pelanggan.toRequest())
                : api.putJson("/pelanggan/" + editingId, pelanggan.toRequest());
        return Pelanggan.fromMap(r.map());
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