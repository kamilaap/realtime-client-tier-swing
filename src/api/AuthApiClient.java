package api;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import model.User;

public class AuthApiClient {
    private static final URI LOGIN_URI = URI.create(System.getProperty(
            "boogor.api.loginUrl", "http://127.0.0.1:8000/api/login"));

    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();
    private final Gson gson = new Gson();

    public User login(String email, String password) throws Exception {
        Map<String, String> credentials = new HashMap<>();
        credentials.put("email", email);
        credentials.put("password", password);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(LOGIN_URI)
                .timeout(Duration.ofSeconds(15))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(gson.toJson(credentials)))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        JsonObject body;
        try {
            body = JsonParser.parseString(response.body()).getAsJsonObject();
        } catch (RuntimeException exception) {
            throw new Exception("Respons server tidak valid.", exception);
        }

        String message = body.has("message") && !body.get("message").isJsonNull()
                ? body.get("message").getAsString()
                : "Login gagal.";
        if (response.statusCode() < 200 || response.statusCode() >= 300
                || !body.has("success") || !body.get("success").getAsBoolean()) {
            throw new Exception(message);
        }
        if (!body.has("data") || !body.get("data").isJsonObject()) {
            throw new Exception("Data pengguna tidak ditemukan pada respons server.");
        }

        JsonObject data = body.getAsJsonObject("data");
        User user = new User();
        user.setId(data.get("id").getAsInt());
        user.setIdRole(data.get("id_role").getAsInt());
        user.setNama(data.get("nama").getAsString());
        user.setEmail(data.get("email").getAsString());
        user.setNoHp(data.has("no_hp") && !data.get("no_hp").isJsonNull()
                ? data.get("no_hp").getAsString()
                : null);
        return user;
    }
}