package controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;

import model.Lapangan;
import model.Maintenance;
import worker.maintenance.DeleteMaintenanceWorker;
import worker.maintenance.LoadMaintenanceWorker;
import worker.maintenance.SaveMaintenanceWorker;
import worker.lapangan.LoadLapanganWorker;

public class MaintenanceController {
	private static final Set<String> VALID_STATUSES = Set.of("Dijadwalkan", "Proses", "Selesai");

	public interface Service {
		List<Maintenance> findAll() throws Exception;

		List<Lapangan> findLapangan() throws Exception;

		void create(Maintenance maintenance) throws Exception;

		void update(Maintenance maintenance) throws Exception;

		void delete(int id) throws Exception;
	}

	private final Service service;

	public MaintenanceController(Service service) {
		this.service = Objects.requireNonNull(service, "service tidak boleh null");
	}

	public void loadAll(Consumer<List<Maintenance>> onSuccess, Consumer<Exception> onError) {
		new LoadMaintenanceWorker(service::findAll, onSuccess, onError).execute();
	}

	public void loadLapangan(Consumer<List<Lapangan>> onSuccess, Consumer<Exception> onError) {
		new LoadLapanganWorker(service::findLapangan, onSuccess, onError).execute();
	}

	public void create(Maintenance maintenance, Runnable onSuccess, Consumer<Exception> onError) {
		Objects.requireNonNull(onSuccess, "onSuccess tidak boleh null");
		new SaveMaintenanceWorker(() -> {
			validate(maintenance);
			service.create(maintenance);
			return null;
		}, onSuccess, onError).execute();
	}

	public void update(Maintenance maintenance, Runnable onSuccess, Consumer<Exception> onError) {
		Objects.requireNonNull(onSuccess, "onSuccess tidak boleh null");
		new SaveMaintenanceWorker(() -> {
			if (maintenance == null || maintenance.getId() <= 0) {
				throw new IllegalArgumentException("Data maintenance yang akan diubah tidak valid.");
			}
			validate(maintenance);
			service.update(maintenance);
			return null;
		}, onSuccess, onError).execute();
	}

	public void delete(int id, Runnable onSuccess, Consumer<Exception> onError) {
		Objects.requireNonNull(onSuccess, "onSuccess tidak boleh null");
		new DeleteMaintenanceWorker(() -> {
			if (id <= 0) {
				throw new IllegalArgumentException("ID maintenance tidak valid.");
			}
			service.delete(id);
			return null;
		}, onSuccess, onError).execute();
	}

	private void validate(Maintenance maintenance) {
		if (maintenance == null) {
			throw new IllegalArgumentException("Data maintenance wajib diisi.");
		}
		if (maintenance.getIdLapangan() <= 0) {
			throw new IllegalArgumentException("Lapangan wajib dipilih.");
		}
		if (maintenance.getIdPrioritas() < 1 || maintenance.getIdPrioritas() > 3) {
			throw new IllegalArgumentException("Prioritas maintenance tidak valid.");
		}
		if (maintenance.getIdAdmin() <= 0) {
			throw new IllegalArgumentException("Admin yang bertugas wajib dipilih.");
		}
		if (maintenance.getTanggalMaintenance() == null || maintenance.getTanggalMaintenance().isBlank()) {
			throw new IllegalArgumentException("Tanggal maintenance wajib diisi.");
		}
		try {
			LocalDate.parse(maintenance.getTanggalMaintenance());
		} catch (DateTimeParseException exception) {
			throw new IllegalArgumentException("Tanggal maintenance harus berformat YYYY-MM-DD.", exception);
		}
		if (maintenance.getDeskripsi() == null || maintenance.getDeskripsi().isBlank()) {
			throw new IllegalArgumentException("Deskripsi maintenance wajib diisi.");
		}
		BigDecimal biaya = maintenance.getBiaya();
		if (biaya == null || biaya.signum() < 0) {
			throw new IllegalArgumentException("Biaya maintenance tidak boleh kosong atau negatif.");
		}
		if (maintenance.getStatus() == null || !VALID_STATUSES.contains(maintenance.getStatus())) {
			throw new IllegalArgumentException("Status maintenance tidak valid.");
		}
	}

}
