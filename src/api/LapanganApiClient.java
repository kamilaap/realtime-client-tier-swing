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

import controller.LapanganController;
import model.Lapangan;

public class LapanganApiClient implements LapanganController.Service {
	private static final String DEFAULT_BASE_URL = "http://127.0.0.1:8000/api";
	private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(15);

	private final String baseUrl;
	private final HttpClient httpClient;
	private final Gson gson = new Gson();

	public LapanganApiClient() {
		this(System.getProperty("boogor.api.baseUrl", DEFAULT_BASE_URL));
	}

	public LapanganApiClient(String baseUrl) {
		if (baseUrl == null || baseUrl.isBlank()) {
			throw new IllegalArgumentException("URL API tidak boleh kosong.");
		}
		this.baseUrl = baseUrl.replaceAll("/+$", "");
		this.httpClient = HttpClient.newBuilder()
				.connectTimeout(Duration.ofSeconds(5))
				.build();
	}

	@Override
	public List<Lapangan> findAll() throws Exception {
		JsonElement data = send(buildRequest("lapangan", "GET", null));
		if (data == null || data.isJsonNull()) {
			return List.of();
		}

		List<ApiLapangan> records = gson.fromJson(data,
				new TypeToken<List<ApiLapangan>>() { }.getType());
		List<Lapangan> lapanganList = new ArrayList<>();
		if (records != null) {
			for (ApiLapangan record : records) {
				lapanganList.add(toModel(record));
			}
		}
		return lapanganList;
	}

	@Override
	public void create(Lapangan lapangan) throws Exception {
		send(buildRequest("lapangan", "POST", toRequestBody(lapangan)));
	}

	@Override
	public void update(Lapangan lapangan) throws Exception {
		send(buildRequest("lapangan/" + lapangan.getId(), "PUT", toRequestBody(lapangan)));
	}

	@Override
	public void delete(int id) throws Exception {
		send(buildRequest("lapangan/" + id, "DELETE", null));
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
				: "Request API lapangan gagal.";
		boolean successful = envelope.has("success") && envelope.get("success").getAsBoolean();
		if (response.statusCode() < 200 || response.statusCode() >= 300 || !successful) {
			throw new IOException("HTTP " + response.statusCode() + ": " + message);
		}
		return envelope.has("data") ? envelope.get("data") : null;
	}

	private Map<String, Object> toRequestBody(Lapangan lapangan) {
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("id_jenis", lapangan.getIdJenis());
		body.put("nama_lapangan", lapangan.getNamaLapangan());
		body.put("harga_per_jam", lapangan.getHargaPerJam());
		body.put("lokasi", lapangan.getLokasi());
		body.put("deskripsi", lapangan.getDeskripsi());
		body.put("status", lapangan.getStatus());
		return body;
	}

	private Lapangan toModel(ApiLapangan record) {
		Lapangan lapangan = new Lapangan();
		lapangan.setId(record.id);
		lapangan.setIdJenis(record.idJenis);
		lapangan.setNamaLapangan(record.namaLapangan);
		lapangan.setHargaPerJam(record.hargaPerJam);
		lapangan.setLokasi(record.lokasi);
		lapangan.setDeskripsi(record.deskripsi);
		lapangan.setStatus(record.status);
		lapangan.setNamaJenis(record.namaJenis);
		return lapangan;
	}

	private static final class ApiLapangan {
		private int id;
		@SerializedName("id_jenis")
		private int idJenis;
		@SerializedName("nama_lapangan")
		private String namaLapangan;
		@SerializedName("harga_per_jam")
		private java.math.BigDecimal hargaPerJam;
		private String lokasi;
		private String deskripsi;
		private String status;
		@SerializedName("nama_olahraga")
		private String namaJenis;
	}
}