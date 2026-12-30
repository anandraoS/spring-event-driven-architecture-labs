package labs;

import static labs.Message.Kind.*;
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

    void handle(Message message) {
        switch (role) {
            case "coordinator" -> coordinate(message);
            case "inventory" -> {
                if (message.kind() == RESERVE) {
                    execute(message, "inventory", "RESERVED", RESERVED, RESERVATION_REJECTED);
                } else if (message.kind() == RELEASE) {
                    undo(message, "RESERVED", "RELEASED", RELEASED);
                }
            }
            case "payment" -> {
                if (message.kind() == PAY) {
                    execute(message, "payment", "CHARGED", PAID, PAYMENT_REJECTED);
                } else if (message.kind() == REFUND) {
                    undo(message, "CHARGED", "REFUNDED", REFUNDED);
                }
            }
            case "shipping" -> {
                if (message.kind() == SHIP) {
                    execute(message, "shipping", "SHIPPED", SHIPPED, SHIPPING_REJECTED);
                }
            }
            default -> throw new IllegalStateException("Unknown role " + role);
        }
    }

    private void execute(Message message, String failure, String completed, Message.Kind success, Message.Kind rejection) {
        boolean rejected = failure.equals(message.failure());
        if (store.open(message.orderId(), rejected ? "REJECTED" : completed, message.failure())) {
            emit(message, rejected ? rejection : success);
        }
    }

    private void undo(Message message, String expected, String next, Message.Kind result) {
        if (expected.equals(store.find(message.orderId()).status())) {
            store.save(message.orderId(), new OrderStore.State(next, false, false));
            emit(message, result);
        }
    }

    private void coordinate(Message message) {
        var current = store.find(message.orderId());
        var step = next(current.status(), message.kind());
        if (step == null) {
            return;
        }
        store.save(message.orderId(), step.state());
        if (step.command() != null) {
            emit(message, step.command());
        }
    }

    static Step next(String state, Message.Kind result) {
        return switch (state) {
            case "STARTED" -> switch (result) {
                case RESERVED -> new Step("RESERVED", true, false, PAY);
                case RESERVATION_REJECTED -> new Step("COMPENSATED", false, false, null);
                default -> null;
            };
            case "RESERVED" -> switch (result) {
                case PAID -> new Step("PAID", true, true, SHIP);
                case PAYMENT_REJECTED -> new Step("RELEASING", true, false, RELEASE);
                default -> null;
            };
            case "PAID" -> switch (result) {
                case SHIPPED -> new Step("COMPLETED", true, true, null);
                case SHIPPING_REJECTED -> new Step("REFUNDING", true, true, REFUND);
                default -> null;
            };
            case "REFUNDING" -> result == REFUNDED ? new Step("RELEASING", true, false, RELEASE) : null;
            case "RELEASING" -> result == RELEASED ? new Step("COMPENSATED", false, false, null) : null;
            default -> null;
        };
    }

    private void emit(Message previous, Message.Kind next) {
        outbox.enqueue(previous.orderId(), previous.next(next));
    }

    record Step(OrderStore.State state, Message.Kind command) {
        Step(String status, boolean reserved, boolean paid, Message.Kind command) {
            this(new OrderStore.State(status, reserved, paid), command);
        }
    }
}
