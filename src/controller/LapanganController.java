package controller;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

import model.Lapangan;
import worker.lapangan.DeleteLapanganWorker;
import worker.lapangan.LoadLapanganWorker;
import worker.lapangan.SaveLapanganWorker;

public class LapanganController {
	public interface Service {
		List<Lapangan> findAll() throws Exception;

		void create(Lapangan lapangan) throws Exception;

		void update(Lapangan lapangan) throws Exception;

		void delete(int id) throws Exception;
	}

	private final Service service;

	public LapanganController(Service service) {
		this.service = Objects.requireNonNull(service, "service tidak boleh null");
	}

	public void loadAll(Consumer<List<Lapangan>> onSuccess, Consumer<Exception> onError) {
		new LoadLapanganWorker(service::findAll, onSuccess, onError).execute();
	}

	public void create(Lapangan lapangan, Runnable onSuccess, Consumer<Exception> onError) {
		Objects.requireNonNull(onSuccess, "onSuccess tidak boleh null");
		new SaveLapanganWorker(() -> {
			validate(lapangan);
			service.create(lapangan);
			return null;
		}, onSuccess, onError).execute();
	}

	public void update(Lapangan lapangan, Runnable onSuccess, Consumer<Exception> onError) {
		Objects.requireNonNull(onSuccess, "onSuccess tidak boleh null");
		new SaveLapanganWorker(() -> {
			if (lapangan == null || lapangan.getId() <= 0) {
				throw new IllegalArgumentException("Lapangan yang akan diubah tidak valid.");
			}
			validate(lapangan);
			service.update(lapangan);
			return null;
		}, onSuccess, onError).execute();
	}

	public void delete(int id, Runnable onSuccess, Consumer<Exception> onError) {
		Objects.requireNonNull(onSuccess, "onSuccess tidak boleh null");
		new DeleteLapanganWorker(() -> {
			if (id <= 0) {
				throw new IllegalArgumentException("ID lapangan tidak valid.");
			}
			service.delete(id);
			return null;
		}, onSuccess, onError).execute();
	}

	private void validate(Lapangan lapangan) {
		if (lapangan == null) {
			throw new IllegalArgumentException("Data lapangan wajib diisi.");
		}
		if (lapangan.getIdJenis() <= 0) {
			throw new IllegalArgumentException("Jenis olahraga wajib dipilih.");
		}
		if (lapangan.getNamaLapangan() == null || lapangan.getNamaLapangan().isBlank()) {
			throw new IllegalArgumentException("Nama lapangan wajib diisi.");
		}
		BigDecimal harga = lapangan.getHargaPerJam();
		if (harga == null || harga.signum() <= 0) {
			throw new IllegalArgumentException("Harga per jam harus lebih dari nol.");
		}
		if (lapangan.getLokasi() == null || lapangan.getLokasi().isBlank()) {
			throw new IllegalArgumentException("Lokasi lapangan wajib diisi.");
		}
		if (lapangan.getStatus() == null || lapangan.getStatus().isBlank()) {
			throw new IllegalArgumentException("Status lapangan wajib dipilih.");
		}
	}

}
