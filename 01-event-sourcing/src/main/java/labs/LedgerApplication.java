package labs;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@SpringBootApplication
@EnableScheduling
@RestController
@RequestMapping("/accounts")
public class LedgerApplication {
    private final JdbcTemplate db;
    private final Outbox outbox;

    LedgerApplication(JdbcTemplate db, Outbox outbox) {
        this.db = db;
        this.outbox = outbox;
    }

    public static void main(String[] args) {
        SpringApplication.run(LedgerApplication.class, args);
    }

    record Event(long version, BigDecimal amount) {}
    record Command(long expectedVersion, BigDecimal amount) {}
    record LedgerPosted(int schemaVersion, String accountId, long version, BigDecimal amount) {}

    @GetMapping("/{id}/events")
    public List<Event> events(@PathVariable String id) {
        return db.query("select version,amount from ledger_event where account_id=? order by version",
                (rs, row) -> new Event(rs.getLong(1), rs.getBigDecimal(2)), id);
    }

    @GetMapping("/{id}")
    public Map<String, Object> balance(@PathVariable String id) {
        var history = events(id);
        return Map.of("version", history.size(), "balance", replay(history));
    }

    @PostMapping("/{id}/events")
    @Transactional
    public Event append(@PathVariable String id, @RequestBody Command command,
                        @RequestHeader(name = "Idempotency-Key", required = false) String key) {
        if (id.length() > 100 || (key != null && (key.isBlank() || key.length() > 120))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid account ID or idempotency key");
        }
        // Serialize writers for this account even before its first event exists.
        db.query("select pg_advisory_xact_lock(hashtext(?))", rs -> {}, id);
        if (key != null) {
            var previous = db.query("""
                    select version, amount from ledger_request where account_id=? and request_key=?
                    """, (rs, row) -> new Event(rs.getLong(1), rs.getBigDecimal(2)), id, key);
            if (!previous.isEmpty()) {
                var event = previous.getFirst();
                if (event.version() - 1 != command.expectedVersion() || command.amount() == null
                        || event.amount().compareTo(command.amount()) != 0) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Idempotency key already used");
                }
                return event;
            }
        }
        var history = events(id);
        var event = decide(history, command);
        db.update("insert into ledger_event(account_id,version,amount) values (?,?,?)",
                id, event.version(), event.amount());
        if (key != null) {
            db.update("insert into ledger_request(account_id,request_key,version,amount) values (?,?,?,?)",
                    id, key, event.version(), event.amount());
        }
        outbox.enqueue(id, new LedgerPosted(1, id, event.version(), event.amount()));
        return event;
    }

    static Event decide(List<Event> history, Command command) {
        if (command.expectedVersion() != history.size()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Stale version");
        }
        var amount = command.amount();
        if (amount == null || amount.signum() == 0 || amount.scale() > 2
                || (long) amount.precision() - amount.scale() > 17) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid amount");
        }
        if (replay(history).add(amount).signum() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Insufficient funds");
        }
        return new Event(command.expectedVersion() + 1, amount);
    }

    static BigDecimal replay(List<Event> history) {
        return history.stream().map(Event::amount).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
