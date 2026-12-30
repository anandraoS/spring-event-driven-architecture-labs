package labs;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Properties;
import java.util.UUID;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import tools.jackson.databind.json.JsonMapper;

class ApiIT {
    private final HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build();
    private final String base = "http://localhost:20113";
    private final JsonMapper json = new JsonMapper();

    @Test
    void fansOutIndependentlyAndDeduplicatesOrderSubmissions() throws Exception {
        var ok = id();
        var failed = id();
        assertEquals(200, http("GET", "/health", null).statusCode());
        assertEquals(200, http("POST", "/delay/100", null).statusCode());
        assertEquals(200, http("POST", "/orders/" + ok, null).statusCode());
        assertEquals(200, http("POST", "/orders/" + ok, null).statusCode());
        assertEquals(200, http("POST", "/orders/" + failed + "?fail=inventory", null).statusCode());
        assertEquals(200, http("POST", "/delay/0", null).statusCode());
        eventually(() -> {
            var status = json.readTree(http("GET", "/status", null).body());
            return occurrences(status.get("inventory"), ok) == 1
                    && occurrences(status.get("notifications"), ok) == 1
                    && occurrences(status.get("notifications"), failed) == 1
                    && occurrences(status.get("inventory"), failed) == 0;
        });
        var kafka = new Properties();
        kafka.setProperty("bootstrap.servers", "localhost:9092");
        kafka.setProperty("group.id", id());
        kafka.setProperty("auto.offset.reset", "earliest");
        try (var consumer = new KafkaConsumer<>(kafka, new StringDeserializer(), new StringDeserializer())) {
            consumer.subscribe(List.of("lab.03-event-driven.DLT"));
            eventually(() -> {
                for (var record : consumer.poll(Duration.ofMillis(500))) {
                    if (failed.equals(record.key())) {
                        return true;
                    }
                }
                return false;
            });
        }
    }

    private static int occurrences(tools.jackson.databind.JsonNode ids, String id) {
        int count = 0;
        for (var element : ids) {
            if (id.equals(element.asText())) {
                count++;
            }
        }
        return count;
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
