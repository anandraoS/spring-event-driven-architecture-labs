package labs;

import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import tools.jackson.databind.json.JsonMapper;

@Component
class Outbox {
    private static final Logger LOG = LoggerFactory.getLogger(Outbox.class);
    private final JdbcTemplate db;
    private final KafkaTemplate<String, String> kafka;
    private final TransactionTemplate transaction;
    private final JsonMapper json;
    private final String topic;

    Outbox(JdbcTemplate db, KafkaTemplate<String, String> kafka, PlatformTransactionManager manager,
           JsonMapper json, @Value("${lab.topic}") String topic) {
        this.db = db;
        this.kafka = kafka;
        this.transaction = new TransactionTemplate(manager);
        this.json = json;
        this.topic = topic;
    }

    void enqueue(String key, Object event) {
        db.update("insert into outbox(aggregate_id,payload) values (?,?)", key, json.writeValueAsString(event));
    }

    @Scheduled(fixedDelay = 250)
    void relay() {
        try {
            for (int i = 0; i < 32; i++) {
                if (!Boolean.TRUE.equals(transaction.execute(status -> publishNext()))) {
                    return;
                }
            }
        } catch (RuntimeException e) {
            LOG.warn("Outbox publish failed. Pending record will be retried: {}", e.getMessage());
        }
    }

    private boolean publishNext() {
        var pending = db.query("""
                select sequence, aggregate_id, payload from outbox
                where sent_at is null order by sequence limit 1 for update
                """, (rs, row) -> new Pending(rs.getLong(1), rs.getString(2), rs.getString(3)));
        if (pending.isEmpty()) {
            return false;
        }
        var event = pending.getFirst();
        try {
            kafka.send(topic, event.key(), event.payload()).get(6, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Relay interrupted", e);
        } catch (Exception e) {
            throw new IllegalStateException("Kafka failed to acknowledge " + event.sequence(), e);
        }
        db.update("update outbox set sent_at=now() where sequence=?", event.sequence());
        return true;
    }

    private record Pending(long sequence, String key, String payload) {}
}
