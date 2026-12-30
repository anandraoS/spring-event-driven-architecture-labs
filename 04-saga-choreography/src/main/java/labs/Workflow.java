package labs;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
class Workflow {
    private final String role;
    private final OrderStore store;
    private final Outbox outbox;

    Workflow(@Value("${lab.role}") String role, OrderStore store, Outbox outbox) {
        this.role = role;
        this.store = store;
        this.outbox = outbox;
    }

    void handle(Message event) {
        var id = event.orderId();
        switch (role) {
            case "orders" -> {
                var current = store.find(id);
                var next = observe(current, event.kind());
                if (!current.equals(next)) {
                    store.save(id, next);
                }
            }
            case "inventory" -> {
                if (event.kind() == Message.Kind.PLACED && store.open(id, "RESERVED", event.failure())) {
                    emit(event, Message.Kind.RESERVED);
                }
                if (event.kind() == Message.Kind.PAYMENT_REJECTED && "RESERVED".equals(store.find(id).status())) {
                    store.save(id, new OrderStore.State("RELEASED", false, false));
                    emit(event, Message.Kind.RELEASED);
                }
            }
            case "payment" -> {
                if (event.kind() == Message.Kind.RESERVED) {
                    boolean rejected = "payment".equals(event.failure());
                    if (store.open(id, rejected ? "REJECTED" : "CHARGED", event.failure())) {
                        emit(event, rejected ? Message.Kind.PAYMENT_REJECTED : Message.Kind.PAID);
                    }
                }
            }
            default -> throw new IllegalStateException("Unknown role " + role);
        }
    }

    static OrderStore.State observe(OrderStore.State state, Message.Kind fact) {
        return switch (state.status()) {
            case "PENDING" -> fact == Message.Kind.RESERVED ? new OrderStore.State("RESERVED", true, false) : state;
            case "RESERVED" -> switch (fact) {
                case PAID -> new OrderStore.State("COMPLETED", true, true);
                case PAYMENT_REJECTED -> new OrderStore.State("RELEASING", true, false);
                default -> state;
            };
            case "RELEASING" -> fact == Message.Kind.RELEASED
                    ? new OrderStore.State("CANCELLED", false, false) : state;
            default -> state;
        };
    }

    private void emit(Message event, Message.Kind fact) {
        outbox.enqueue(event.orderId(), event.next(fact));
    }
}
