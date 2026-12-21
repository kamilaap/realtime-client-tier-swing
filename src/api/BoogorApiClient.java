package api;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.io.IOException;
import java.lang.reflect.Type;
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

import static java.nio.charset.StandardCharsets.UTF_8;

public class BoogorApiClient {

    private static final String BASE_URL = "http://127.0.0.1:8000/api";

    private final HttpClient client;
    private final Gson gson;

    public BoogorApiClient() {
        this.client = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .connectTimeout(Duration.ofSeconds(10))
                .build();

        this.gson = new Gson();
    }

    public String get(String endpoint) throws Exception {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + endpoint))
                .timeout(Duration.ofSeconds(60))
                .header("Accept", "application/json")
                .GET()
                .build();

        return sendRequest(request);
    }

    public String post(String endpoint, Object data) throws Exception {

        String json = gson.toJson(data);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + endpoint))
                .timeout(Duration.ofSeconds(60))
                .header("Accept", "application/json")
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        return sendRequest(request);
    }

    public String put(String endpoint, Object data) throws Exception {

        String json = gson.toJson(data);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + endpoint))
                .timeout(Duration.ofSeconds(60))
                .header("Accept", "application/json")
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(json))
                .build();

        return sendRequest(request);
    }

    public String delete(String endpoint) throws Exception {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + endpoint))
                .timeout(Duration.ofSeconds(60))
                .header("Accept", "application/json")
                .DELETE()
                .build();

        return sendRequest(request);
    }

    private String sendRequest(HttpRequest request) throws Exception {

        long start = System.currentTimeMillis();

        try {
            System.out.println("\n[API] Request: " + request.uri());

            HttpResponse<String> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString());

            long duration = System.currentTimeMillis() - start;

            int statusCode = response.statusCode();
            String body = response.body();

            System.out.println(
                    "[API] Response: HTTP " + statusCode
                            + " | " + duration + " ms"
                            + " | " + request.uri());

            if (statusCode < 200 || statusCode >= 300) {
                throw new IOException(
                        "HTTP " + statusCode + ": "
                                + extractErrorMessage(body));
            }

            JsonObject json;

            try {
                json = JsonParser.parseString(body)
                        .getAsJsonObject();

            } catch (Exception e) {
                throw new IOException(
                        "Respons API bukan JSON yang valid: " + body,
                        e);
            }

            if (json.has("success")
                    && !json.get("success").isJsonNull()
                    && !json.get("success").getAsBoolean()) {

                throw new IOException(
                        json.has("message")
                                ? json.get("message").getAsString()
                                : "Request API gagal");
            }

            return body;

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            throw new IOException(
                    "Request API terinterupsi",
                    e);

        } catch (IOException e) {

            long duration = System.currentTimeMillis() - start;

            System.err.println("\n[API ERROR] " + request.uri());
            System.err.println("[API ERROR] Durasi: " + duration + " ms");
            System.err.println("[API ERROR] Pesan: " + e.getMessage());

            e.printStackTrace();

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

        } catch (Exception e) {
        }

        return body;
    }

    private static final Gson PARSER = new Gson();

    private static final Type MAP_TYPE = new TypeToken<Map<String, Object>>() {
    }.getType();

    private static final Type LIST_TYPE = new TypeToken<List<Map<String, Object>>>() {
    }.getType();

    private static volatile int adminId = 1;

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

    public static Result parse(String body) throws IOException {

        try {
            JsonObject root = JsonParser.parseString(body)
                    .getAsJsonObject();

            JsonElement data = root.get("data");

            boolean more = false;

            if (root.has("meta") && root.get("meta").isJsonObject()) {

                JsonObject meta = root.getAsJsonObject("meta");

                more = meta.has("has_more")
                        && meta.get("has_more").getAsBoolean();
            }

            return new Result(
                    data == null || data.isJsonNull() ? null : data,
                    more);

        } catch (RuntimeException e) {

            throw new IOException(
                    "Respons API tidak valid",
                    e);
        }
    }

    public Result getJson(String endpoint) throws Exception {
        return parse(get(endpoint));
    }

    public Result postJson(String endpoint, Object data) throws Exception {
        return parse(post(endpoint, data));
    }

    public Result putJson(String endpoint, Object data) throws Exception {
        return parse(put(endpoint, data));
    }

    public Result list(
            String endpoint,
            Map<String, String> filter,
            int limit,
            int offset) throws Exception {

        Map<String, String> p = new LinkedHashMap<>(filter);

        p.put("limit", String.valueOf(limit));
        p.put("offset", String.valueOf(offset));

        return getJson(endpoint + query(p));
    }

    public static int getAdminId() {
        return adminId;
    }

    public static void setAdminId(int id) {
        adminId = id;
    }

    public static String errorMessage(Throwable t) {

        Throwable c = t instanceof ExecutionException
                && t.getCause() != null
                        ? t.getCause()
                        : t;

        String m = c.getMessage();

        if (m == null || m.isBlank()) {
            return "Terjadi kesalahan";
        }

        return m.replaceFirst("^HTTP \\d{3}: ", "");
    }

    public static String text(Object v) {
        return v == null ? "" : String.valueOf(v);
    }

    public static int integer(Object v) {

        if (v instanceof Number n) {
            return n.intValue();
        }

        if (v == null) {
            return 0;
        }

        try {
            return (int) Double.parseDouble(String.valueOf(v).trim());

        } catch (NumberFormatException e) {
            return 0;
        }
    }

    public static double decimal(Object v) {

        if (v instanceof Number n) {
            return n.doubleValue();
        }

        if (v == null) {
            return 0;
        }

        try {
            return Double.parseDouble(String.valueOf(v).trim());

        } catch (NumberFormatException e) {
            return 0;
        }
    }

    public static boolean flag(Object v) {

        if (v instanceof Boolean b) {
            return b;
        }

        return v != null
                && ("1".equals(String.valueOf(v))
                        || "true".equalsIgnoreCase(String.valueOf(v)));
    }

    public static String rupiah(double v) {
        return "Rp" + String.format(Locale.GERMANY, "%,.0f", v);
    }

    public static String jam(String t) {
        return t != null && t.length() >= 5
                ? t.substring(0, 5)
                : text(t);
    }

    public static String query(Map<String, String> params) {

        StringBuilder sb = new StringBuilder();

        for (Map.Entry<String, String> e : params.entrySet()) {

            String v = e.getValue();

            if (v == null || v.isBlank()) {
                continue;
            }

            sb.append(sb.length() == 0 ? '?' : '&')
                    .append(URLEncoder.encode(e.getKey(), UTF_8))
                    .append('=')
                    .append(URLEncoder.encode(v.trim(), UTF_8));
        }

        return sb.toString();
    }

    public static String query(String... kv) {

        Map<String, String> m = new LinkedHashMap<>();

        for (int i = 0; i + 1 < kv.length; i += 2) {
            m.put(kv[i], kv[i + 1]);
        }

        return query(m);
    }
}
