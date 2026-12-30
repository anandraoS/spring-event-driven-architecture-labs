package labs;

import static labs.Protocol.*;

import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
@ProcessingGroup("order-projection")
@ConditionalOnProperty(name = "lab.role", havingValue = "domain")
class OrderProjection {
    private final JdbcTemplate db;

    OrderProjection(JdbcTemplate db) {
        this.db = db;
    }

    @EventHandler
    public void on(Created event) {
        update(event.orderId(), "CREATED");
    }

    @EventHandler
    public void on(FulfillmentRequested event) {
        update(event.orderId(), "FULFILLING");
    }

    @EventHandler
    public void on(Confirmed event) {
        update(event.orderId(), "CONFIRMED");
    }

    @EventHandler
    public void on(Cancelled event) {
        update(event.orderId(), "CANCELLED");
    }

    @QueryHandler
    public String find(Find query) {
        return db.queryForList("select status from order_projection where id=?", String.class, query.id())
                .stream().findFirst().orElse("UNKNOWN");
    }

    private void update(String id, String status) {
        db.update("""
                insert into order_projection(id,status) values (?,?)
                on conflict (id) do update set status=excluded.status
                """, id, status);
    }
}
