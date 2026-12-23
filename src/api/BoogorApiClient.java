
package api;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutionException;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;

public class BoogorApiClient {

    private static final String DEFAULT_BASE_URL =
            "http://127.0.0.1:8000";

    private final String baseUrl;
    private final HttpClient client;
    private final Gson gson;

    private static final Gson PARSER = new Gson();

    private static final java.lang.reflect.Type MAP_TYPE =
            new TypeToken<Map<String, Object>>() {}.getType();

    private static final java.lang.reflect.Type LIST_TYPE =
            new TypeToken<List<Map<String, Object>>>() {}.getType();

    private static volatile int adminId = 1;

    public static class ApiEnvelope {
        public boolean success;
        public String message;
        public Object data;
    }

    public record Result(JsonElement data, boolean hasMore) {

        public Map<String, Object> map() {
            if (data != null && data.isJsonObject()) {
                return PARSER.fromJson(data, MAP_TYPE);
            }
            return new LinkedHashMap<>();
        }

        public List<Map<String, Object>> list() {
            if (data != null && data.isJsonArray()) {
                return PARSER.fromJson(data, LIST_TYPE);
            }
            return new ArrayList<>();
        }
    }

    public BoogorApiClient() {
        this(DEFAULT_BASE_URL);
    }

    public BoogorApiClient(String baseUrl) {

        if (baseUrl == null || baseUrl.isBlank()) {
            throw new IllegalArgumentException(
                    "Base URL tidak boleh kosong"
            );
        }

        String normalized = baseUrl.trim();

        while (normalized.endsWith("/")) {
            normalized = normalized.substring(
                    0,
                    normalized.length() - 1
            );
        }

        this.baseUrl = normalized;

        this.client = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .connectTimeout(Duration.ofSeconds(15))
            .cookieHandler(AuthSession.cookieManager())
                .build();

        this.gson = new Gson();
    }

    private String buildUrl(String endpoint) {

        if (endpoint == null || endpoint.isBlank()) {
            throw new IllegalArgumentException(
                    "Endpoint tidak boleh kosong"
            );
        }

        String path = endpoint.startsWith("/")
                ? endpoint
                : "/" + endpoint;

        if (baseUrl.endsWith("/api")) {
            if (path.equals("/api")) {
                return baseUrl;
            }

            if (path.startsWith("/api/")) {
                return baseUrl + path.substring(4);
            }

            return baseUrl + path;
        }

        if (path.equals("/api") || path.startsWith("/api/")) {
            return baseUrl + path;
        }

        return baseUrl + "/api" + path;
    }

    public String get(String endpoint) throws Exception {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(buildUrl(endpoint)))
                .timeout(Duration.ofSeconds(60))
                .header("Accept", "application/json")
                .GET()
                .build();

        return sendRequest(request);
    }

    public String post(String endpoint, Object data)
            throws Exception {

        String json = gson.toJson(data);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(buildUrl(endpoint)))
                .timeout(Duration.ofSeconds(60))
                .header("Accept", "application/json")
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        return sendRequest(request);
    }

    public String put(String endpoint, Object data)
            throws Exception {

        String json = gson.toJson(data);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(buildUrl(endpoint)))
                .timeout(Duration.ofSeconds(60))
                .header("Accept", "application/json")
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(json))
                .build();

        return sendRequest(request);
    }

    public String delete(String endpoint) throws Exception {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(buildUrl(endpoint)))
                .timeout(Duration.ofSeconds(60))
                .header("Accept", "application/json")
                .DELETE()
                .build();

        return sendRequest(request);
    }

    private String sendRequest(HttpRequest request)
            throws IOException {

        long start = System.currentTimeMillis();

        try {

            System.out.println(
                    "\n[API] Request: " + request.uri()
            );

            HttpResponse<String> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            long duration = System.currentTimeMillis() - start;

            int statusCode = response.statusCode();
            String body = response.body();

            System.out.println(
                    "[API] Response: HTTP " + statusCode
                    + " | " + duration + " ms"
                    + " | " + request.uri()
            );

            if (statusCode < 200 || statusCode >= 300) {
                throw new IOException(
                        "HTTP " + statusCode + ": "
                        + extractErrorMessage(body)
                );
            }

            JsonElement parsed;

            try {
                parsed = JsonParser.parseString(body);
            } catch (RuntimeException e) {
                throw new IOException(
                        "Respons API bukan JSON yang valid: " + body,
                        e
                );
            }

            if (parsed == null || !parsed.isJsonObject()) {
                throw new IOException(
                        "Format respons API tidak sesuai"
                );
            }

            JsonObject json = parsed.getAsJsonObject();

            if (json.has("success")
                    && !json.get("success").isJsonNull()
                    && !json.get("success").getAsBoolean()) {

                throw new IOException(
                        json.has("message")
                                ? json.get("message").getAsString()
                                : "Request API gagal"
                );
            }

            return body;

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            throw new IOException(
                    "Request API terinterupsi",
                    e
            );

        } catch (IOException e) {

            long duration = System.currentTimeMillis() - start;

            System.err.println(
                    "\n[API ERROR] " + request.uri()
            );

            System.err.println(
                    "[API ERROR] Durasi: " + duration + " ms"
            );

            System.err.println(
                    "[API ERROR] Pesan: " + e.getMessage()
            );

            throw e;
        }
    }

    private String extractErrorMessage(String body) {

        try {

            JsonObject json = JsonParser.parseString(body)
                    .getAsJsonObject();

            if (json.has("message")
                    && !json.get("message").isJsonNull()) {

                return json.get("message").getAsString();
            }

        } catch (RuntimeException ignored) {
            // Gunakan body asli jika bukan JSON.
        }

        return body;
    }

    public String getDashboardRaw(
            String tanggal,
            int limit
    ) throws IOException, InterruptedException {

        Map<String, String> params = new LinkedHashMap<>();

        params.put("tanggal", tanggal);

        if (limit > 0) {
            params.put("limit", String.valueOf(limit));
        }

        return sendGetAndValidate(
                buildUrl("/dashboard") + query(params),
                "Gagal memuat data dashboard."
        );
    }

    public String getLaporanRaw(
            String startDate,
            String endDate
    ) throws IOException, InterruptedException {

        Map<String, String> params = new LinkedHashMap<>();

        params.put("start_date", startDate);
        params.put("end_date", endDate);

        return sendGetAndValidate(
                buildUrl("/laporan") + query(params),
                "Gagal memuat data laporan."
        );
    }

    private String sendGetAndValidate(
            String fullUrl,
            String fallbackError
    ) throws IOException, InterruptedException {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(fullUrl))
                .timeout(Duration.ofSeconds(60))
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        String body = response.body();

        ApiEnvelope envelope;

        try {

            envelope = gson.fromJson(
                    body,
                    ApiEnvelope.class
            );

        } catch (RuntimeException e) {

            throw new IOException(
                    "Respons API bukan JSON yang valid: " + body,
                    e
            );
        }

        if (response.statusCode() < 200
                || response.statusCode() >= 300) {

            String message = envelope != null
                    && envelope.message != null
                    && !envelope.message.isBlank()
                    ? envelope.message
                    : "HTTP " + response.statusCode() + ": " + body;

            throw new IOException(message);
        }

        if (envelope == null || !envelope.success) {

            String message = envelope != null
                    && envelope.message != null
                    && !envelope.message.isBlank()
                    ? envelope.message
                    : fallbackError;

            throw new IOException(message);
        }

        return body;
    }

    public Map<String, Object> parseJsonToMap(
            String rawJson
    ) {

        if (rawJson == null || rawJson.isBlank()) {
            return Map.of();
        }

        Map<?, ?> rawMap = gson.fromJson(
                rawJson,
                Map.class
        );

        if (rawMap == null) {
            return Map.of();
        }

        Map<String, Object> result = new LinkedHashMap<>();

        for (Map.Entry<?, ?> entry : rawMap.entrySet()) {

            if (entry.getKey() != null) {

                result.put(
                        entry.getKey().toString(),
                        entry.getValue()
                );
            }
        }

        return result;
    }

    public static Result parse(String body)
            throws IOException {

        try {

            JsonObject root = JsonParser.parseString(body)
                    .getAsJsonObject();

            JsonElement data = root.get("data");

            boolean more = false;

            if (root.has("meta")
                    && root.get("meta").isJsonObject()) {

                JsonObject meta = root.getAsJsonObject("meta");

                more = meta.has("has_more")
                        && !meta.get("has_more").isJsonNull()
                        && meta.get("has_more").getAsBoolean();
            }

            return new Result(
                    data == null || data.isJsonNull()
                            ? null
                            : data,
                    more
            );

        } catch (RuntimeException e) {

            throw new IOException(
                    "Respons API tidak valid",
                    e
            );
        }
    }

    public Result getJson(String endpoint)
            throws Exception {

        return parse(get(endpoint));
    }

    public Result postJson(String endpoint, Object data)
            throws Exception {

        return parse(post(endpoint, data));
    }

    public Result putJson(String endpoint, Object data)
            throws Exception {

        return parse(put(endpoint, data));
    }

    public Result list(
            String endpoint,
            Map<String, String> filter,
            int limit,
            int offset
    ) throws Exception {

        Map<String, String> params = filter == null
                ? new LinkedHashMap<>()
                : new LinkedHashMap<>(filter);

        params.put("limit", String.valueOf(limit));
        params.put("offset", String.valueOf(offset));

        return getJson(endpoint + query(params));
    }

    public static int getAdminId() {
        return adminId;
    }

    public static void setAdminId(int id) {
        adminId = id;
    }

    public static String errorMessage(Throwable throwable) {

        Throwable cause = throwable instanceof ExecutionException
                && throwable.getCause() != null
                ? throwable.getCause()
                : throwable;

        String message = cause.getMessage();

        if (message == null || message.isBlank()) {
            return "Terjadi kesalahan";
        }

        return message.replaceFirst(
                "^HTTP \\d{3}: ",
                ""
        );
    }

    public static String text(Object value) {

        return value == null
                ? ""
                : String.valueOf(value);
    }

    public static int integer(Object value) {

        if (value instanceof Number number) {
            return number.intValue();
        }

        if (value == null) {
            return 0;
        }

        try {

            return (int) Double.parseDouble(
                    String.valueOf(value).trim()
            );

        } catch (NumberFormatException e) {
            return 0;
        }
    }

    public static double decimal(Object value) {

        if (value instanceof Number number) {
            return number.doubleValue();
        }

        if (value == null) {
            return 0;
        }

        try {

            return Double.parseDouble(
                    String.valueOf(value).trim()
            );

        } catch (NumberFormatException e) {
            return 0;
        }
    }

    public static boolean flag(Object value) {

        if (value instanceof Boolean bool) {
            return bool;
        }

        return value != null
                && ("1".equals(String.valueOf(value))
                || "true".equalsIgnoreCase(
                        String.valueOf(value)
                ));
    }

    public static String rupiah(double value) {

        return "Rp" + String.format(
                Locale.GERMANY,
                "%,.0f",
                value
        );
    }

    public static String jam(String time) {

        return time != null && time.length() >= 5
                ? time.substring(0, 5)
                : text(time);
    }

    public static String query(
            Map<String, String> params
    ) {

        StringBuilder builder = new StringBuilder();

        if (params == null) {
            return "";
        }

        for (Map.Entry<String, String> entry : params.entrySet()) {

            String value = entry.getValue();

            if (value == null || value.isBlank()) {
                continue;
            }

            builder.append(
                    builder.length() == 0 ? '?' : '&'
            );

            builder.append(
                    URLEncoder.encode(
                            entry.getKey(),
                            StandardCharsets.UTF_8
                    )
            );

            builder.append('=');

            builder.append(
                    URLEncoder.encode(
                            value.trim(),
                            StandardCharsets.UTF_8
                    )
            );
        }

        return builder.toString();
    }

    public static String query(String... keyValues) {

        Map<String, String> params = new LinkedHashMap<>();

        for (int i = 0; i + 1 < keyValues.length; i += 2) {

            params.put(
                    keyValues[i],
                    keyValues[i + 1]
            );
        }

        return query(params);
    }
}