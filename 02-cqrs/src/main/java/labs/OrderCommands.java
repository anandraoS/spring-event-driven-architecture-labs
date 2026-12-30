package labs;

import java.net.URI;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.UriComponentsBuilder;

@RestController
@ConditionalOnProperty(name = "lab.role", havingValue = "command")
class OrderCommands {
    private final JdbcTemplate db;
    private final Outbox outbox;

    private final String queryUrl;

    OrderCommands(JdbcTemplate db, Outbox outbox, @Value("${lab.query-url}") String queryUrl) {
        this.db = db;
        this.outbox = outbox;
        this.queryUrl = queryUrl;
    }

    @PostMapping("/commands/orders")
    @Transactional
    public Order create(@RequestBody Order order) {
        order.validate();
        int inserted = db.update("""
                insert into orders(id,product,quantity) values (?,?,?) on conflict (id) do nothing
                """, order.id(), order.product(), order.quantity());
        if (inserted == 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Order ID already exists");
        }
        outbox.enqueue(order.id(), order);
        return order;
    }

    @GetMapping("/queries/orders/{id}")
    public ResponseEntity<Void> redirectRead(@PathVariable String id) {
        return redirect(UriComponentsBuilder.fromUriString(queryUrl).pathSegment("queries", "orders", id)
                .build().encode().toUri());
    }

    @PostMapping("/projection/pause/{value}")
    public ResponseEntity<Void> redirectPause(@PathVariable boolean value) {
        return redirect(URI.create(queryUrl + "/projection/pause/" + value));
    }

    @PostMapping("/projection/rebuild")
    public ResponseEntity<Void> redirectRebuild() {
        return redirect(URI.create(queryUrl + "/projection/rebuild"));
    }

    private ResponseEntity<Void> redirect(URI target) {
        return ResponseEntity.status(HttpStatus.TEMPORARY_REDIRECT).location(target).build();
    }

    @GetMapping("/internal/orders")
    public List<Order> snapshot() {
        return db.query("select id,product,quantity from orders order by id",
                (rs, row) -> new Order(rs.getString(1), rs.getString(2), rs.getInt(3)));
    }
}
