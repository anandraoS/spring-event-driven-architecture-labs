package labs;

import java.time.Duration;
import java.util.Arrays;
import java.util.Objects;
import org.bson.Document;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.config.KafkaListenerEndpointRegistry;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.json.JsonMapper;

@RestController
@ConditionalOnProperty(name = "lab.role", havingValue = "query")
class OrderQueries {
    private final MongoTemplate mongo;
    private final JsonMapper json;
    private final KafkaListenerEndpointRegistry listeners;
    private final RestClient commands;

    OrderQueries(MongoTemplate mongo, JsonMapper json, KafkaListenerEndpointRegistry listeners,
                 @Value("${lab.command-url}") String commandUrl) {
        this.mongo = mongo;
        this.json = json;
        this.listeners = listeners;
        var requests = new SimpleClientHttpRequestFactory();
        requests.setConnectTimeout(Duration.ofSeconds(3));
        requests.setReadTimeout(Duration.ofSeconds(10));
        this.commands = RestClient.builder().baseUrl(commandUrl).requestFactory(requests).build();
    }

    @KafkaListener(id = "projection", topics = "${lab.topic}", groupId = "cqrs-query")
    void consume(String payload) {
        upsert(json.readValue(payload, Order.class));
    }

    private void upsert(Order order) {
        order.validate();
        mongo.save(new Document("_id", order.id()).append("product", order.product())
                .append("quantity", order.quantity()), "orders");
    }

    @GetMapping("/queries/orders/{id}")
    public Order read(@PathVariable String id) {
        var document = mongo.findById(id, Document.class, "orders");
        if (document == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Projection has no order");
        }
        return new Order(id, document.getString("product"), document.getInteger("quantity"));
    }

    @PostMapping("/projection/pause/{value}")
    public synchronized void pause(@PathVariable boolean value) throws InterruptedException {
        var listener = Objects.requireNonNull(listeners.getListenerContainer("projection"));
        if (value) {
            listener.pause();
            long deadline = System.nanoTime() + Duration.ofSeconds(6).toNanos();
            while (!listener.isContainerPaused()) {
                if (System.nanoTime() >= deadline) {
                    throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Projection pause is pending");
                }
                Thread.sleep(50);
            }
        } else {
            listener.resume();
        }
    }

    @PostMapping("/projection/rebuild")
    public void rebuild() {
        // The write model is append-only. Backfill and concurrent Kafka delivery can safely overlap.
        Arrays.stream(Objects.requireNonNull(commands.get().uri("/internal/orders").retrieve()
                .body(Order[].class))).forEach(this::upsert);
    }
}
