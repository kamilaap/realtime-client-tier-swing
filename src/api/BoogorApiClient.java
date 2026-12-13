package api;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.io.IOException;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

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

    // GET: Mengambil data
    public String get(String endpoint) throws Exception {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + endpoint))
                .timeout(Duration.ofSeconds(30))
                .header("Accept", "application/json")
                .GET()
                .build();

        return sendRequest(request);
    }

    // POST: Menambahkan data
    public String post(String endpoint, Object data)
            throws Exception {

        String json = gson.toJson(data);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + endpoint))
                .timeout(Duration.ofSeconds(30))
                .header("Accept", "application/json")
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        return sendRequest(request);
    }

    // PUT: Mengubah data
    public String put(String endpoint, Object data)
            throws Exception {

        String json = gson.toJson(data);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + endpoint))
                .timeout(Duration.ofSeconds(30))
                .header("Accept", "application/json")
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(json))
                .build();

        return sendRequest(request);
    }

    // DELETE: Menghapus data
    public String delete(String endpoint) throws Exception {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + endpoint))
                .timeout(Duration.ofSeconds(30))
                .header("Accept", "application/json")
                .DELETE()
                .build();

        return sendRequest(request);
    }

    // Mengirim request dan memeriksa response
    private String sendRequest(HttpRequest request)
            throws Exception {

        try {
            HttpResponse<String> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            int statusCode = response.statusCode();
            String body = response.body();

            // Memeriksa HTTP status
            if (statusCode < 200 || statusCode >= 300) {
                throw new IOException(
                        "HTTP " + statusCode + ": "
                        + extractErrorMessage(body)
                );
            }

            // Memeriksa format JSON
            JsonObject json;

            try {
                json = JsonParser.parseString(body)
                        .getAsJsonObject();

            } catch (Exception e) {
                throw new IOException(
                        "Respons API bukan JSON yang valid: " + body,
                        e
                );
            }

            // Memeriksa status API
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
            System.err.println(
                    "API Request Error: " + request.uri()
            );

            e.printStackTrace();
            throw e;
        }
    }

    // Mengambil pesan error dari JSON
    private String extractErrorMessage(String body) {

        try {
            JsonObject json = JsonParser.parseString(body)
                    .getAsJsonObject();

            if (json.has("message")
                    && !json.get("message").isJsonNull()) {

                return json.get("message").getAsString();
            }

        } catch (Exception e) {
            // Respons bukan JSON, gunakan body asli.
        }

        return body;
    }
}
