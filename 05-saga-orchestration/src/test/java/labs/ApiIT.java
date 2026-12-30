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
    private final String base = "http://localhost:20115";
    private final JsonMapper json = new JsonMapper();

    @Test
    void completesOrCompensatesEachFailurePath() throws Exception {
        assertEquals(200, http("GET", "/health", null).statusCode());
        verifyOrder(id(), "", "COMPLETED", true);
        for (var failure : new String[]{"inventory", "payment", "shipping"}) {
            verifyOrder(id(), "?fail=" + failure, "COMPENSATED", false);
        }
    }

    private void verifyOrder(String id, String trigger, String expected, boolean applied) throws Exception {
        var path = "/orders/" + id;
        assertEquals(200, http("POST", path + trigger, null).statusCode());
        eventually(() -> {
            var status = json.readTree(http("GET", path, null).body());
            return expected.equals(status.get("status").asText())
                    && applied == status.get("reserved").asBoolean()
                    && applied == status.get("paid").asBoolean();
        });
        assertEquals(200, http("POST", path + trigger, null).statusCode());
        assertEquals(expected, json.readTree(http("GET", path, null).body()).get("status").asText());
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
