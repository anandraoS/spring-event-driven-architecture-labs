package labs;

import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
class Workflow {
    private final String role;
    private final JdbcTemplate db;
    private final Outbox outbox;
    private volatile long delayMillis;

    Workflow(@Value("${lab.role}") String role, JdbcTemplate db, Outbox outbox) {
        this.role = role;
        this.db = db;
        this.outbox = outbox;
    }

    void handle(Message event) throws InterruptedException {
        switch (role) {
            case "inventory" -> {
                if (event.kind() == Message.Kind.PLACED) {
                    Thread.sleep(event.delayMillis());
                    if ("inventory".equals(event.failure())) {
                        throw new IllegalStateException("Simulated inventory consumer failure");
                    }
                    complete(event, Message.Kind.INVENTORY_HANDLED);
                }
            }
            case "notifications" -> {
                if (event.kind() == Message.Kind.PLACED) {
                    complete(event, Message.Kind.NOTIFICATION_HANDLED);
                }
            }
            case "orders" -> {
                switch (event.kind()) {
                    case INVENTORY_HANDLED -> db.update("update orders set reserved=true where id=?", event.orderId());
                    case NOTIFICATION_HANDLED -> db.update("update orders set paid=true where id=?", event.orderId());
                    default -> { }
                }
            }
            default -> throw new IllegalStateException("Unknown role " + role);
        }
    }

    private void complete(Message event, Message.Kind outcome) {
        int inserted = db.update("""
                insert into orders(id,status,failure) values (?,'HANDLED',?) on conflict do nothing
                """, event.orderId(), event.failure());
        if (inserted == 1) {
            outbox.enqueue(event.orderId(), event.next(outcome));
        }
    }

    Map<String, List<String>> status() {
        return Map.of("inventory", handled("reserved"), "notifications", handled("paid"));
    }

    private List<String> handled(String column) {
        return db.queryForList("select id from orders where " + column + " order by id", String.class);
    }

    void delay(long millis) {
        delayMillis = millis;
    }

    long delayMillis() {
        return delayMillis;
    }
}
