package api;

import java.io.IOException;
import java.lang.reflect.Type;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

public class BoogorApiClient {
    private final String baseUrl;
    private final HttpClient httpClient;
    private final Gson gson = new Gson();

    public static class ApiEnvelope {
        public boolean success;
        public String message;
        public Object data;
    }

    public BoogorApiClient(String baseUrl) {
        this.baseUrl = baseUrl.endsWith("/")
                ? baseUrl.substring(0, baseUrl.length() - 1)
                : baseUrl;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    public String getDashboardRaw(String tanggal, int limit) throws IOException, InterruptedException {
        StringBuilder url = new StringBuilder(baseUrl + "/api/dashboard");
        boolean hasParam = false;

        if (tanggal != null && !tanggal.isBlank()) {
            url.append("?tanggal=")
               .append(URLEncoder.encode(tanggal.trim(), StandardCharsets.UTF_8));
            hasParam = true;
        }

        if (limit > 0) {
            url.append(hasParam ? "&" : "?")
               .append("limit=")
               .append(limit);
        }

        return sendGetAndValidate(url.toString(), "Gagal memuat data dashboard.");
    }

    public String getLaporanRaw(String startDate, String endDate) throws IOException, InterruptedException {
        StringBuilder url = new StringBuilder(baseUrl + "/api/laporan");
        boolean hasParam = false;

        if (startDate != null && !startDate.isBlank()) {
            url.append("?start_date=")
               .append(URLEncoder.encode(startDate.trim(), StandardCharsets.UTF_8));
            hasParam = true;
        }

        if (endDate != null && !endDate.isBlank()) {
            url.append(hasParam ? "&" : "?")
               .append("end_date=")
               .append(URLEncoder.encode(endDate.trim(), StandardCharsets.UTF_8));
        }

        return sendGetAndValidate(url.toString(), "Gagal memuat data laporan.");
    }

    private String sendGetAndValidate(String fullUrl, String fallbackError) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(fullUrl))
                .timeout(Duration.ofSeconds(15))
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        String body = response.body();

        Type envelopeType = new TypeToken<ApiEnvelope>() {}.getType();
        ApiEnvelope envelope = null;
        try {
            envelope = gson.fromJson(body, envelopeType);
        } catch (Exception ignored) {
            // Jika body bukan JSON valid, tangani di pengecekan status/kosong di bawah
        }

        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            String msg = (envelope != null && envelope.message != null && !envelope.message.isBlank())
                    ? envelope.message
                    : "HTTP " + response.statusCode() + ": " + body;
            throw new IOException(msg);
        }

        if (envelope == null || !envelope.success) {
            String msg = (envelope != null && envelope.message != null && !envelope.message.isBlank())
                    ? envelope.message
                    : fallbackError;
            throw new IOException(msg);
        }

        return body;
    }

    public Map<String, Object> parseJsonToMap(String rawJson) {
        if (rawJson == null || rawJson.isBlank()) {
            return Map.of();
        }
        Map<?, ?> rawMap = gson.fromJson(rawJson, Map.class);
        if (rawMap == null) {
            return Map.of();
        }
        Map<String, Object> result = new java.util.LinkedHashMap<>();
        for (Map.Entry<?, ?> entry : rawMap.entrySet()) {
            if (entry.getKey() != null) {
                result.put(entry.getKey().toString(), entry.getValue());
            }
        }
        return result;
    }
}