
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

    private static final String DEFAULT_BASE_URL =
            "http://127.0.0.1:8000/api";

    private static final Duration REQUEST_TIMEOUT =
            Duration.ofSeconds(60);

    private final String baseUrl;
    private final HttpClient httpClient;
    private final Gson gson = new Gson();

    public LapanganApiClient() {
        this(System.getProperty(
                "boogor.api.baseUrl",
                DEFAULT_BASE_URL
        ));
    }

    public LapanganApiClient(String baseUrl) {

        if (baseUrl == null || baseUrl.isBlank()) {
            throw new IllegalArgumentException(
                    "URL API tidak boleh kosong."
            );
        }

        this.baseUrl = baseUrl.replaceAll("/+$", "");

        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(15))
                .version(HttpClient.Version.HTTP_1_1)
                .cookieHandler(AuthSession.cookieManager())
                .build();
    }

    @Override
    public List<Lapangan> findAll() throws Exception {

        System.out.println("[LAPANGAN] Mengambil data lapangan...");

        JsonElement data = send(
                buildRequest("lapangan", "GET", null)
        );

        if (data == null || data.isJsonNull()) {
            return new ArrayList<>();
        }

        if (!data.isJsonArray()) {
            throw new IOException(
                    "Format data lapangan dari server tidak sesuai."
            );
        }

        List<ApiLapangan> records = gson.fromJson(
                data,
                new TypeToken<List<ApiLapangan>>() {}.getType()
        );

        List<Lapangan> lapanganList = new ArrayList<>();

        if (records != null) {
            for (ApiLapangan record : records) {
                if (record != null) {
                    lapanganList.add(toModel(record));
                }
            }
        }

        System.out.println(
                "[LAPANGAN] Berhasil memuat "
                + lapanganList.size() + " data."
        );

        return lapanganList;
    }

    @Override
    public void create(Lapangan lapangan) throws Exception {

        send(buildRequest(
                "lapangan",
                "POST",
                toRequestBody(lapangan)
        ));
    }

    @Override
    public void update(Lapangan lapangan) throws Exception {

        send(buildRequest(
                "lapangan/" + lapangan.getId(),
                "PUT",
                toRequestBody(lapangan)
        ));
    }

    @Override
    public void delete(int id) throws Exception {

        send(buildRequest(
                "lapangan/" + id,
                "DELETE",
                null
        ));
    }

    private HttpRequest buildRequest(
            String path,
            String method,
            Map<String, Object> body
    ) {

        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/" + path))
                .timeout(REQUEST_TIMEOUT)
                .header("Accept", "application/json");

        if (body != null) {

            builder.header(
                    "Content-Type",
                    "application/json; charset=UTF-8"
            );

            builder.method(
                    method,
                    HttpRequest.BodyPublishers.ofString(
                            gson.toJson(body)
                    )
            );

        } else {

            builder.method(
                    method,
                    HttpRequest.BodyPublishers.noBody()
            );
        }

        return builder.build();
    }

    private JsonElement send(HttpRequest request)
            throws IOException, InterruptedException {

        long start = System.currentTimeMillis();

        System.out.println(
                "[API LAPANGAN] " + request.method()
                + " " + request.uri()
        );

        HttpResponse<String> response;

        try {

            response = httpClient.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();
            throw e;

        } catch (IOException e) {

            System.err.println(
                    "[API LAPANGAN] Gagal: " + e.getMessage()
            );

            throw new IOException(
                    "Tidak dapat menghubungi API lapangan: "
                    + e.getMessage(),
                    e
            );
        }

        System.out.println(
                "[API LAPANGAN] HTTP "
                + response.statusCode()
                + " | "
                + (System.currentTimeMillis() - start)
                + " ms"
        );

        JsonObject envelope;

        try {

            JsonElement parsed = JsonParser.parseString(
                    response.body()
            );

            if (!parsed.isJsonObject()) {
                throw new IllegalStateException(
                        "Respons bukan JSON object."
                );
            }

            envelope = parsed.getAsJsonObject();

        } catch (RuntimeException e) {

            throw new IOException(
                    "Server mengirim JSON tidak valid. HTTP "
                    + response.statusCode()
                    + ". Respons: "
                    + response.body(),
                    e
            );
        }

        String message = envelope.has("message")
                && !envelope.get("message").isJsonNull()
                ? envelope.get("message").getAsString()
                : "Request API lapangan gagal.";

        boolean successful = envelope.has("success")
                && !envelope.get("success").isJsonNull()
                && envelope.get("success").getAsBoolean();

        if (response.statusCode() < 200
                || response.statusCode() >= 300
                || !successful) {

            throw new IOException(
                    "HTTP " + response.statusCode()
                    + ": " + message
            );
        }

        return envelope.has("data")
                ? envelope.get("data")
                : null;
    }

    private Map<String, Object> toRequestBody(
            Lapangan lapangan
    ) {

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