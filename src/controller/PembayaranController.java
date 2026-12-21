package controller;

import api.BoogorApiClient;
import model.Pembayaran;
import view.PembayaranPanel;
import worker.pembayaran.DeletePembayaranWorker;
import worker.pembayaran.LoadPembayaranWorker;
import worker.pembayaran.LoadRingkasanWorker;
import worker.pembayaran.SavePembayaranWorker;
import worker.pembayaran.UpdatePembayaranWorker;
import worker.pembayaran.UpdatePembayaranWorker.Aksi;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class PembayaranController {
    private static final int PAGE_SIZE = 20;

    private final PembayaranPanel view;
    private final BoogorApiClient api;
    private final Map<String, String> filter = new LinkedHashMap<>();
    private int offset;
    private boolean hasMore;
    private int pending;

    public PembayaranController(PembayaranPanel view, BoogorApiClient api) {
        this.view = view;
        this.api = api;
    }

    public void initialize() {
        reload();
    }

    public void reload() {
        begin();
        new LoadPembayaranWorker(api, filter, PAGE_SIZE, offset, ok(r -> {
            List<Pembayaran> items = new ArrayList<>();
            for (Map<String, Object> m : r.list()) {
                items.add(Pembayaran.fromMap(m));
            }
            hasMore = r.hasMore();
            view.showPembayaran(items, hasMore, offset);
        }), fail()).execute();
    }

    public void search(String q, String idStatusBayar) {
        filter.clear();
        filter.put("q", q);
        filter.put("id_status_bayar", idStatusBayar);
        offset = 0;
        reload();
    }

    public void next() {
        if (hasMore) {
            offset += PAGE_SIZE;
            reload();
        }
    }

    public void previous() {
        if (offset > 0) {
            offset = Math.max(0, offset - PAGE_SIZE);
            reload();
        }
    }

    public void loadRingkasan(int idBooking, Consumer<Map<String, Object>> onLoaded) {
        begin();
        new LoadRingkasanWorker(api, idBooking, ok(onLoaded), fail()).execute();
    }

    public void save(Pembayaran p, Integer editingId) {
        String err = p.validate();
        if (err != null) {
            view.showError(err);
            return;
        }
        begin();
        new SavePembayaranWorker(api, editingId, p, ok(saved -> {
            view.showInfo((editingId == null ? "Pembayaran dicatat: " : "Pembayaran diperbarui: ")
                    + saved.getJenisPembayaran() + " " + saved.getKodeBooking());
            view.closeDialog();
            reload();
        }), fail()).execute();
    }

    public void verifikasi(int id, String catatan) {
        begin();
        new UpdatePembayaranWorker(api, id, Aksi.VERIFIKASI, catatan, ok(p -> {
            view.showInfo("Pembayaran " + p.getKodeBooking() + " diverifikasi");
            reload();
        }), fail()).execute();
    }

    public void tolak(int id, String alasan) {
        if (alasan == null || alasan.isBlank()) {
            view.showError("Alasan penolakan wajib diisi");
            return;
        }
        begin();
        new UpdatePembayaranWorker(api, id, Aksi.TOLAK, alasan.trim(), ok(p -> {
            view.showInfo("Pembayaran " + p.getKodeBooking() + " ditolak");
            reload();
        }), fail()).execute();
    }

    public void delete(int id) {
        begin();
        new DeletePembayaranWorker(api, id, ok(done -> {
            view.showInfo("Pembayaran berhasil dihapus");
            reload();
        }), fail()).execute();
    }

    // ---------- indikator sibuk ----------

    private void begin() {
        pending++;
        view.setBusy(true);
    }

    private void end() {
        pending--;
        if (pending <= 0) {
            pending = 0;
            view.setBusy(false);
        }
    }

    private <T> Consumer<T> ok(Consumer<T> next) {
        return result -> {
            end();
            next.accept(result);
        };
    }

    private Consumer<String> fail() {
        return message -> {
            end();
            view.showError(message);
        };
    }
}