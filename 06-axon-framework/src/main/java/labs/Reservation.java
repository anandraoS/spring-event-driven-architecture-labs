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
@ConditionalOnProperty(name = "lab.role", havingValue = "inventory")
public class Reservation {
    @AggregateIdentifier
    private String id;
    private String orderId;
    private boolean released;

    protected Reservation() {}

    @CommandHandler
    @CreationPolicy(AggregateCreationPolicy.CREATE_IF_MISSING)
    public void reserve(Reserve command) {
        if (id == null) {
            apply(new Reserved(command.reservationId(), command.orderId()));
        }
    }

    @CommandHandler
    public void release(Release command) {
        if (!released) {
            apply(new Released(orderId));
        }
    }

    @EventSourcingHandler
    public void on(Reserved event) {
        id = event.reservationId();
        orderId = event.orderId();
    }

    @EventSourcingHandler
    public void on(Released event) {
        released = true;
    }
}
