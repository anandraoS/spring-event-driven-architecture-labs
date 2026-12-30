package labs;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import tools.jackson.databind.json.JsonMapper;

class ApiIT {
    private final HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build();
    private final String base = "http://localhost:20112";
    private final JsonMapper json = new JsonMapper();

    @Test
    void projectsCommandsAndCanBackfillWhilePaused() throws Exception {
        var query = "http://localhost:20212";
        var id = id();
        assertEquals(200, http("GET", "/health", null).statusCode());
        assertEquals(200, http(query, "GET", "/health", null, null).statusCode());
        assertEquals(200, http(query, "POST", "/projection/pause/true", null, null).statusCode());
        try {
            var body = json.writeValueAsString(java.util.Map.of("id", id, "product", "phone", "quantity", 1));
            assertEquals(200, http("POST", "/commands/orders", body).statusCode());
            assertEquals(409, http("POST", "/commands/orders", body).statusCode());
            assertEquals(400, http("POST", "/commands/orders", "{}").statusCode());
            assertTrue(http("GET", "/internal/orders", null).body().contains(id));
            assertEquals(404, http(query, "GET", "/queries/orders/" + id, null, null).statusCode());
            assertEquals(200, http(query, "POST", "/projection/rebuild", null, null).statusCode());
            assertEquals(200, http(query, "GET", "/queries/orders/" + id, null, null).statusCode());
        } finally {
            assertEquals(200, http(query, "POST", "/projection/pause/false", null, null).statusCode());
        }
        var next = id();
        assertEquals(200, http("POST", "/commands/orders",
                json.writeValueAsString(java.util.Map.of("id", next, "product", "phone", "quantity", 2))).statusCode());
        eventually(() -> http(query, "GET", "/queries/orders/" + next, null, null).statusCode() == 200);
    }

    private HttpResponse<String> http(String method, String path, String body) throws Exception {
        return http(base, method, path, body, null);
    }

    private HttpResponse<String> http(String url, String method, String path, String body, String key) throws Exception {
        var request = HttpRequest.newBuilder(URI.create(url + path)).timeout(Duration.ofSeconds(12))
                .method(method, body == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(body));
        if (body != null) {
            request.header("Content-Type", "application/json");
        }
        if (key != null) {
            request.header("Idempotency-Key", key);
        }
        return client.send(request.build(), HttpResponse.BodyHandlers.ofString());
    }

    private static String id() {
        return "it-" + UUID.randomUUID();
    }

    private static void eventually(Check check) throws Exception {
        long deadline = System.nanoTime() + Duration.ofSeconds(35).toNanos();
        do {
            if (check.ready()) {
                return;
            }
            Thread.sleep(250);
        } while (System.nanoTime() < deadline);
        fail("The expected state did not appear within 35 seconds");
    }

    @FunctionalInterface
    private interface Check {
        boolean ready() throws Exception;
    }

}
