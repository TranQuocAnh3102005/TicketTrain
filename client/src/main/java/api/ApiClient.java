package api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

public class ApiClient {

    private static final String BASE_URL = "http://localhost:8080";
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();
    public static final ObjectMapper MAPPER = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    public static JsonNode get(String path) {
        try {
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + path))
                    .header("Accept", "application/json")
                    .GET()
                    .build();
            HttpResponse<String> res = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
            if (res.statusCode() >= 200 && res.statusCode() < 300) {
                String body = res.body();
                if (body == null || body.isBlank()) return MAPPER.createArrayNode();
                return MAPPER.readTree(body);
            }
            System.err.println("GET " + path + " → " + res.statusCode() + ": " + res.body());
        } catch (Exception e) {
            System.err.println("GET " + path + " failed: " + e.getMessage());
        }
        return MAPPER.createArrayNode();
    }

    // ─────────────────────────────────────────────────────
    //  POST
    // ─────────────────────────────────────────────────────
    public static JsonNode post(String path, Object body) {
        try {
            String json = MAPPER.writeValueAsString(body);
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + path))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();
            HttpResponse<String> res = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
            if (res.statusCode() >= 200 && res.statusCode() < 300) {
                String rb = res.body();
                if (rb == null || rb.isBlank()) return MAPPER.createObjectNode();
                return MAPPER.readTree(rb);
            }
            System.err.println("POST " + path + " → " + res.statusCode() + ": " + res.body());
        } catch (Exception e) {
            System.err.println("POST " + path + " failed: " + e.getMessage());
        }
        return null;
    }

    // ─────────────────────────────────────────────────────
    //  PUT
    // ─────────────────────────────────────────────────────
    public static JsonNode put(String path, Object body) {
        try {
            String json = MAPPER.writeValueAsString(body);
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + path))
                    .header("Content-Type", "application/json")
                    .PUT(HttpRequest.BodyPublishers.ofString(json))
                    .build();
            HttpResponse<String> res = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
            if (res.statusCode() >= 200 && res.statusCode() < 300) {
                String rb = res.body();
                if (rb == null || rb.isBlank()) return MAPPER.createObjectNode();
                return MAPPER.readTree(rb);
            }
            System.err.println("PUT " + path + " → " + res.statusCode() + ": " + res.body());
        } catch (Exception e) {
            System.err.println("PUT " + path + " failed: " + e.getMessage());
        }
        return null;
    }

    // ─────────────────────────────────────────────────────
    //  PATCH
    // ─────────────────────────────────────────────────────
    public static JsonNode patch(String path, Object body) {
        try {
            String json = body != null ? MAPPER.writeValueAsString(body) : "{}";
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + path))
                    .header("Content-Type", "application/json")
                    .method("PATCH", HttpRequest.BodyPublishers.ofString(json))
                    .build();
            HttpResponse<String> res = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
            if (res.statusCode() >= 200 && res.statusCode() < 300) {
                String rb = res.body();
                if (rb == null || rb.isBlank()) return MAPPER.createObjectNode();
                return MAPPER.readTree(rb);
            }
            System.err.println("PATCH " + path + " → " + res.statusCode() + ": " + res.body());
        } catch (Exception e) {
            System.err.println("PATCH " + path + " failed: " + e.getMessage());
        }
        return null;
    }

    // ─────────────────────────────────────────────────────
    //  DELETE
    // ─────────────────────────────────────────────────────
    public static boolean delete(String path) {
        try {
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + path))
                    .DELETE()
                    .build();
            HttpResponse<String> res = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
            return res.statusCode() >= 200 && res.statusCode() < 300;
        } catch (Exception e) {
            System.err.println("DELETE " + path + " failed: " + e.getMessage());
        }
        return false;
    }

    // ─────────────────────────────────────────────────────
    //  Utility
    // ─────────────────────────────────────────────────────
    public static String encode(String value) {
        if (value == null || value.isEmpty()) return "";
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
