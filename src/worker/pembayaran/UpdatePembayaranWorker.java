package worker.pembayaran;

import api.BoogorApiClient;
import model.Pembayaran;

import javax.swing.SwingWorker;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

/** Mengubah status pembayaran: verifikasi (menjadi Lunas) atau tolak (menjadi Ditolak). */
public class UpdatePembayaranWorker extends SwingWorker<Pembayaran, Void> {
    public enum Aksi { VERIFIKASI, TOLAK }

    private final BoogorApiClient api;
    private final int id;
    private final Aksi aksi;
    private final String catatan;
    private final Consumer<Pembayaran> onSuccess;
    private final Consumer<String> onError;

    public UpdatePembayaranWorker(BoogorApiClient api, int id, Aksi aksi, String catatan,
                                  Consumer<Pembayaran> onSuccess, Consumer<String> onError) {
        this.api = api;
        this.id = id;
        this.aksi = aksi;
        this.catatan = catatan;
        this.onSuccess = onSuccess;
        this.onError = onError;
    }

    @Override
    protected Pembayaran doInBackground() throws Exception {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("id_admin", BoogorApiClient.getAdminId());
        body.put("catatan", catatan == null ? "" : catatan);
        String path = "/pembayaran/" + id + (aksi == Aksi.VERIFIKASI ? "/verifikasi" : "/tolak");
        return Pembayaran.fromMap(api.putJson(path, body).map());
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