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
    private final String base = "http://localhost:20111";
    private final JsonMapper json = new JsonMapper();

    @Test
    void appendsReplaysAndRejectsInvalidLedgerCommands() throws Exception {
        var id = "/accounts/" + id();
        assertEquals(200, http("GET", "/health", null).statusCode());
        var first = postEvent(id, 0, 100, "deposit");
        assertEquals(200, first.statusCode());
        assertEquals(1, json.readTree(first.body()).get("version").asInt());
        assertEquals(200, postEvent(id, 0, 100, "deposit").statusCode());
        assertEquals(409, postEvent(id, 0, 200, "deposit").statusCode());
        assertEquals(409, postEvent(id, 0, 100, null).statusCode());
        assertEquals(200, postEvent(id, 1, -40, null).statusCode());
        assertEquals(400, postEvent(id, 2, -61, null).statusCode());
        var balance = json.readTree(http("GET", id, null).body());
        assertEquals(60, balance.get("balance").asInt());
        assertEquals(2, json.readTree(http("GET", id + "/events", null).body()).size());
    }

    private HttpResponse<String> postEvent(String path, int version, int amount, String key) throws Exception {
        return http(base, "POST", path + "/events",
                json.writeValueAsString(java.util.Map.of("expectedVersion", version, "amount", amount)), key);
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

}
