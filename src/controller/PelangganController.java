package controller;

import api.BoogorApiClient;
import model.Pelanggan;
import view.PelangganPanel;
import worker.pelanggan.DeletePelangganWorker;
import worker.pelanggan.LoadPelangganWorker;
import worker.pelanggan.SavePelangganWorker;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class PelangganController {
    private static final int PAGE_SIZE = 20;

    private final PelangganPanel view;
    private final BoogorApiClient api;
    private final Map<String, String> filter = new LinkedHashMap<>();
    private int offset;
    private boolean hasMore;
    private int pending;

    public PelangganController(PelangganPanel view, BoogorApiClient api) {
        this.view = view;
        this.api = api;
    }

    public void initialize() {
        reload();
    }

    public void reload() {
        begin();
        new LoadPelangganWorker(api, filter, PAGE_SIZE, offset, ok(r -> {
            List<Pelanggan> items = new ArrayList<>();
            for (Map<String, Object> m : r.list()) {
                items.add(Pelanggan.fromMap(m));
            }
            hasMore = r.hasMore();
            view.showPelanggan(items, hasMore, offset);
        }), fail()).execute();
    }

    public void search(String q) {
        filter.clear();
        if (q != null && !q.isBlank()) {
            filter.put("q", q.trim());
        }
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

    public void save(Pelanggan p, Integer editingId) {
        String err = p.validate();
        if (err != null) {
            view.showError(err);
            return;
        }
        begin();
        new SavePelangganWorker(api, editingId, p, ok(saved -> {
            view.showInfo((editingId == null ? "Pelanggan ditambahkan: " : "Pelanggan diperbarui: ") + saved.getNama());
            view.closeDialog();
            reload();
        }), fail()).execute();
    }

    public void delete(int id) {
        begin();
        new DeletePelangganWorker(api, id, ok(done -> {
            view.showInfo("Pelanggan berhasil dihapus");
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