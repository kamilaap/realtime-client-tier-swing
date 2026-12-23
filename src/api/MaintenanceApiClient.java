package api;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.annotations.SerializedName;
import com.google.gson.reflect.TypeToken;

import controller.MaintenanceController;
import model.Lapangan;
import model.Maintenance;

public class MaintenanceApiClient implements MaintenanceController.Service {
	private static final String DEFAULT_BASE_URL = "http://127.0.0.1:8000/api";
	private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(60);

	private final String baseUrl;
	private final HttpClient httpClient;
	private final Gson gson = new Gson();
	private final LapanganApiClient lapanganApiClient;

	public MaintenanceApiClient() {
		this(System.getProperty("boogor.api.baseUrl", DEFAULT_BASE_URL));
	}

	public MaintenanceApiClient(String baseUrl) {
		if (baseUrl == null || baseUrl.isBlank()) {
			throw new IllegalArgumentException("URL API tidak boleh kosong.");
		}
		this.baseUrl = baseUrl.replaceAll("/+$", "");
		this.httpClient = HttpClient.newBuilder()
				.connectTimeout(Duration.ofSeconds(5))
				.cookieHandler(AuthSession.cookieManager())
				.build();
		this.lapanganApiClient = new LapanganApiClient(this.baseUrl);
	}

	@Override
	public List<Maintenance> findAll() throws Exception {
		JsonElement data = send(buildRequest("maintenance", "GET", null));
		if (data == null || data.isJsonNull()) {
			return List.of();
		}

		List<ApiMaintenance> records = gson.fromJson(data,
				new TypeToken<List<ApiMaintenance>>() { }.getType());
		List<Maintenance> maintenanceList = new ArrayList<>();
		if (records != null) {
			for (ApiMaintenance record : records) {
				maintenanceList.add(toModel(record));
			}
		}
		return maintenanceList;
	}

	@Override
	public List<Lapangan> findLapangan() throws Exception {
		return lapanganApiClient.findAll();
	}

	@Override
	public void create(Maintenance maintenance) throws Exception {
		send(buildRequest("maintenance", "POST", toRequestBody(maintenance)));
	}

	@Override
	public void update(Maintenance maintenance) throws Exception {
		send(buildRequest("maintenance/" + maintenance.getId(), "PUT", toRequestBody(maintenance)));
	}

	@Override
	public void delete(int id) throws Exception {
		send(buildRequest("maintenance/" + id, "DELETE", null));
	}

	private HttpRequest buildRequest(String path, String method, Map<String, Object> body) {
		HttpRequest.Builder builder = HttpRequest.newBuilder()
				.uri(URI.create(baseUrl + "/" + path))
				.timeout(REQUEST_TIMEOUT)
				.header("Accept", "application/json");
		if (body != null) {
			builder.header("Content-Type", "application/json; charset=UTF-8");
			builder.method(method, HttpRequest.BodyPublishers.ofString(gson.toJson(body)));
		} else {
			builder.method(method, HttpRequest.BodyPublishers.noBody());
		}
		return builder.build();
	}

	private JsonElement send(HttpRequest request) throws Exception {
		HttpResponse<String> response = httpClient.send(request,
				HttpResponse.BodyHandlers.ofString());
		JsonObject envelope;
		try {
			envelope = JsonParser.parseString(response.body()).getAsJsonObject();
		} catch (RuntimeException exception) {
			throw new IOException("Server mengirim response JSON yang tidak valid (HTTP "
					+ response.statusCode() + ").", exception);
		}

		String message = envelope.has("message") && !envelope.get("message").isJsonNull()
				? envelope.get("message").getAsString()
				: "Request API maintenance gagal.";
		boolean successful = envelope.has("success") && envelope.get("success").getAsBoolean();
		if (response.statusCode() < 200 || response.statusCode() >= 300 || !successful) {
			throw new IOException("HTTP " + response.statusCode() + ": " + message);
		}
		return envelope.has("data") ? envelope.get("data") : null;
	}

	private Map<String, Object> toRequestBody(Maintenance maintenance) {
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("id_lapangan", maintenance.getIdLapangan());
		body.put("id_prioritas", maintenance.getIdPrioritas());
		body.put("id_admin", maintenance.getIdAdmin());
		body.put("tanggal_maintenance", maintenance.getTanggalMaintenance());
		body.put("deskripsi", maintenance.getDeskripsi());
		body.put("biaya", maintenance.getBiaya());
		body.put("status", maintenance.getStatus());
		return body;
	}

	private Maintenance toModel(ApiMaintenance record) {
		Maintenance maintenance = new Maintenance();
		maintenance.setId(record.id);
		maintenance.setIdLapangan(record.idLapangan);
		maintenance.setIdPrioritas(record.idPrioritas);
		maintenance.setIdAdmin(record.idAdmin);
		maintenance.setTanggalMaintenance(record.tanggalMaintenance);
		maintenance.setDeskripsi(record.deskripsi);
		maintenance.setBiaya(record.biaya);
		maintenance.setStatus(normalizeStatus(record.status));
		maintenance.setNamaLapangan(record.namaLapangan);
		maintenance.setNamaPrioritas(record.namaPrioritas);
		maintenance.setNamaAdmin(record.namaAdmin);
		return maintenance;
	}

	private String normalizeStatus(String status) {
		if (status == null) {
			return "Dijadwalkan";
		}
		return switch (status.trim()) {
			case "Dalam Proses", "Proses" -> "Proses";
			case "Selesai" -> "Selesai";
			default -> "Dijadwalkan";
		};
	}

	private static final class ApiMaintenance {
		private int id;
		@SerializedName("id_lapangan")
		private int idLapangan;
		@SerializedName("id_prioritas")
		private int idPrioritas;
		@SerializedName("id_admin")
		private int idAdmin;
		@SerializedName("tanggal_maintenance")
		private String tanggalMaintenance;
		private String deskripsi;
		private java.math.BigDecimal biaya;
		private String status;
		@SerializedName("nama_lapangan")
		private String namaLapangan;
		@SerializedName("nama_prioritas")
		private String namaPrioritas;
		@SerializedName("nama_admin")
		private String namaAdmin;
	}
}