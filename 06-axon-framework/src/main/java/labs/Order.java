package labs;

import static labs.Protocol.*;
import static org.axonframework.modelling.command.AggregateLifecycle.apply;

import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateCreationPolicy;
import org.axonframework.modelling.command.CreationPolicy;
import org.axonframework.spring.stereotype.Aggregate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;

@Aggregate
@ConditionalOnProperty(name = "lab.role", havingValue = "domain")
public class Order {
    @AggregateIdentifier
    private String id;
    private String state;

    protected Order() {}

    @CommandHandler
    @CreationPolicy(AggregateCreationPolicy.CREATE_IF_MISSING)
    public void create(Create command) {
        if (id == null) {
            apply(new Created(command.id()));
        }
    }

    @CommandHandler
    public void confirm(Confirm command) {
        if ("CREATED".equals(state)) {
            apply(new Confirmed(id));
        }
    }

    @CommandHandler
    public void fulfill(Fulfill command) {
        if ("CREATED".equals(state)) {
            apply(new FulfillmentRequested(id, command.fail()));
        }
    }

    @CommandHandler
    public void finish(Finish command) {
        if ("FULFILLING".equals(state)) {
            if (command.cancelled()) {
                apply(new Cancelled(id));
            } else {
                apply(new Confirmed(id));
            }
        }
    }

    @EventSourcingHandler
    public void on(Created event) {
        id = event.orderId();
        state = "CREATED";
    }

    @EventSourcingHandler
    public void on(FulfillmentRequested event) {
        state = "FULFILLING";
    }

    @EventSourcingHandler
    public void on(Confirmed event) {
        state = "CONFIRMED";
    }

    @EventSourcingHandler
    public void on(Cancelled event) {
        state = "CANCELLED";
    }
}
