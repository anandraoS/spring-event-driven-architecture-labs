package labs;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ApiIT {
    private final HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build();
    private final String base = "http://localhost:20116";

    @Test
    void routesCommandsProjectsEventsAndExecutesTheSaga() throws Exception {
        assertEquals(200, http("GET", "/health", null).statusCode());
        assertEquals("UNKNOWN", http("GET", "/orders/" + id(), null).body());
        var manual = "/orders/" + id();
        assertEquals(200, http("POST", manual, null).statusCode());
        eventually(() -> "CREATED".equals(http("GET", manual, null).body()));
        assertEquals(200, http("POST", manual + "/confirm", null).statusCode());
        eventually(() -> "CONFIRMED".equals(http("GET", manual, null).body()));
        for (boolean fail : new boolean[]{false, true}) {
            var order = "/orders/" + id();
            assertEquals(200, http("POST", order, null).statusCode());
            assertEquals(200, http("POST", order + "/fulfill?fail=" + fail, null).statusCode());
            assertEquals(200, http("POST", order + "/fulfill?fail=" + fail, null).statusCode());
            var expected = fail ? "CANCELLED" : "CONFIRMED";
            eventually(() -> expected.equals(http("GET", order, null).body()));
        }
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
