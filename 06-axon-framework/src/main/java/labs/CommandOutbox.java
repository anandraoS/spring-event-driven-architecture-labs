package labs;

import static labs.Protocol.*;

import java.util.concurrent.TimeUnit;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@Component
@ConditionalOnProperty(name = "lab.role", havingValue = "saga")
class CommandOutbox {
    private static final Logger LOG = LoggerFactory.getLogger(CommandOutbox.class);
    private final JdbcTemplate db;
    private final CommandGateway gateway;
    private final TransactionTemplate transaction;

    CommandOutbox(JdbcTemplate db, CommandGateway gateway, PlatformTransactionManager manager) {
        this.db = db;
        this.gateway = gateway;
        this.transaction = new TransactionTemplate(manager);
    }

    void enqueue(String id, String action) {
        db.update("insert into command_outbox(order_id,action) values (?,?) on conflict do nothing", id, action);
    }

    @Scheduled(fixedDelay = 500)
    void send() {
        try {
            transaction.executeWithoutResult(status -> dispatchNext());
        } catch (RuntimeException e) {
            LOG.warn("Command delivery will retry: {}", e.getMessage());
        }
    }

    private void dispatchNext() {
        var rows = db.query("""
                select order_id,action from command_outbox
                where sent_at is null and next_attempt <= now()
                order by next_attempt, order_id, action limit 1 for update skip locked
                """, (rs, row) -> new Job(rs.getString(1), rs.getString(2)));
        if (rows.isEmpty()) {
            return;
        }
        var job = rows.getFirst();
        try {
            gateway.send(job.command()).get(5, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Dispatch interrupted", e);
        } catch (Exception e) {
            db.update("""
                    update command_outbox set next_attempt=now()+interval '3 seconds', last_error=?
                    where order_id=? and action=?
                    """, e.toString(), job.orderId(), job.action());
            LOG.warn("Command {} for {} will retry", job.action(), job.orderId());
            return;
        }
        db.update("update command_outbox set sent_at=now(),last_error=null where order_id=? and action=?",
                job.orderId(), job.action());
    }

    record Job(String orderId, String action) {
        Object command() {
            return switch (action) {
                case "RESERVE" -> new Reserve(reservationKey(orderId), orderId);
                case "RELEASE" -> new Release(reservationKey(orderId));
                case "CONFIRM" -> new Finish(orderId, false);
                case "CANCEL" -> new Finish(orderId, true);
                default -> throw new IllegalArgumentException("Unknown action " + action);
            };
        }
    }
}
