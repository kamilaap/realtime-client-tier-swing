package controller;

import api.BoogorApiClient;
import model.Booking;
import model.Pelanggan;
import view.BookingPanel;

import worker.booking.CheckAvailabilityWorker;
import worker.booking.DeleteBookingWorker;
import worker.booking.LoadBookingWorker;
import worker.booking.SaveBookingWorker;
import worker.booking.UpdateBookingDataWorker;
import worker.booking.UpdateBookingWorker;
import worker.pelanggan.LoadPelangganWorker;

import javax.swing.SwingWorker;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.concurrent.ExecutionException;

public class BookingController {

    private static final int PAGE_SIZE = 20;

    private final BookingPanel view;
    private final BoogorApiClient api;

    private final Map<String, String> filter = new LinkedHashMap<>();

    private int offset;
    private boolean hasMore;
    private int pending;

    public BookingController(BookingPanel view, BoogorApiClient api) {
        this.view = view;
        this.api = api;
    }

    public void initialize() {
        loadLapangan();
        searchPelanggan("");
        reload();
    }

    private void loadLapangan() {

        begin();

        new SwingWorker<List<Map<String, Object>>, Void>() {

            @Override
            protected List<Map<String, Object>> doInBackground()
                    throws Exception {

                BoogorApiClient.Result result =
                        api.getJson("lapangan");

                List<Map<String, Object>> items =
                        new ArrayList<>();

                if (result == null) {
                    return items;
                }

                for (Map<String, Object> row : result.list()) {

                    String status = BoogorApiClient.text(
                            row.get("status")
                    );

                    if ("Tersedia".equalsIgnoreCase(status)) {
                        items.add(row);
                    }
                }

                return items;
            }

            @Override
            protected void done() {

                try {

                    List<Map<String, Object>> items = get();

                    view.showLapangan(items);

                    System.out.println(
                            "[BOOKING] Berhasil memuat "
                            + items.size()
                            + " lapangan tersedia."
                    );

                    if (items.isEmpty()) {
                        view.showError(
                                "Tidak ada lapangan tersedia. "
                                + "Periksa data lapangan di database."
                        );
                    }

                } catch (InterruptedException e) {

                    Thread.currentThread().interrupt();

                    view.showError(
                            "Pengambilan data lapangan terinterupsi."
                    );

                } catch (ExecutionException e) {

                    Throwable cause = e.getCause();

                    view.showError(
                            "Gagal mengambil data lapangan: "
                            + (cause == null
                                ? e.getMessage()
                                : cause.getMessage())
                    );

                } finally {
                    end();
                }
            }

        }.execute();
    }

    public void reload() {
        begin();

        new LoadBookingWorker(
                api,
                filter,
                PAGE_SIZE,
                offset,
                ok(r -> {
                    List<Booking> items = new ArrayList<>();

                    for (Map<String, Object> m : r.list()) {
                        items.add(Booking.fromMap(m));
                    }

                    hasMore = r.hasMore();

                    view.showBookings(items, hasMore, offset);
                }),
                fail()).execute();
    }

    public void search(String q, String tanggal, String idStatus) {

        if (tanggal != null && !tanggal.isBlank()) {
            try {
                LocalDate.parse(tanggal.trim());
            } catch (DateTimeParseException e) {
                view.showError(
                        "Format tanggal filter harus yyyy-MM-dd"
                );
                return;
            }
        }

        filter.clear();
        filter.put("q", q);
        filter.put("tanggal_main", tanggal);
        filter.put("id_status", idStatus);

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

    public void searchPelanggan(String q) {

        begin();

        Map<String, String> f = new LinkedHashMap<>();
        f.put("q", q == null ? "" : q);

        new LoadPelangganWorker(
                api,
                f,
                20,
                0,
                ok(r -> {
                    List<Pelanggan> items = new ArrayList<>();

                    for (Map<String, Object> m : r.list()) {
                        items.add(Pelanggan.fromMap(m));
                    }

                    view.showPelanggan(items);
                }),
                fail()).execute();
    }

    public void checkAvailability(Booking b, Integer editingId) {

        String err = b.validateJadwal();

        if (err != null) {
            view.showError(err);
            return;
        }

        begin();

        new CheckAvailabilityWorker(
                api,
                b,
                editingId == null ? 0 : editingId,
                ok(view::showAvailability),
                fail()).execute();
    }

    public void save(Booking b, Integer editingId) {

        String err = b.validate();

        if (err != null) {
            view.showError(err);
            return;
        }

        begin();

        Consumer<Booking> done = ok(saved -> {

            view.showInfo(
                    (editingId == null
                            ? "Booking dibuat: "
                            : "Booking diperbarui: ")
                            + saved.getKodeBooking());

            view.closeDialog();
            reload();
        });

        if (editingId == null) {

            new SaveBookingWorker(
                    api,
                    b,
                    done,
                    fail()).execute();

        } else {

            new UpdateBookingDataWorker(
                    api,
                    editingId,
                    b,
                    done,
                    fail()).execute();
        }
    }

    public void changeStatus(int id, int idStatus) {

        begin();

        new UpdateBookingWorker(
                api,
                id,
                idStatus,
                null,
                ok(b -> {

                    view.showInfo(
                            "Status booking "
                                    + b.getKodeBooking()
                                    + " menjadi "
                                    + b.getNamaStatus());

                    reload();
                }),
                fail()).execute();
    }

    public void cancel(int id, String alasan) {

        if (alasan == null || alasan.isBlank()) {
            view.showError("Alasan pembatalan wajib diisi");
            return;
        }

        begin();

        new UpdateBookingWorker(
                api,
                id,
                Booking.DIBATALKAN,
                alasan.trim(),
                ok(b -> {

                    view.showInfo(
                            "Booking "
                                    + b.getKodeBooking()
                                    + " dibatalkan");

                    reload();
                }),
                fail()).execute();
    }

    public void delete(int id) {

        begin();

        new DeleteBookingWorker(
                api,
                id,
                ok(done -> {

                    view.showInfo("Booking berhasil dihapus");
                    reload();
                }),
                fail()).execute();
    }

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
