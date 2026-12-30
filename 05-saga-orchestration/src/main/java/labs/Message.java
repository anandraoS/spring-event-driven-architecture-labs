package labs;

import java.util.Objects;
import java.util.UUID;

record Message(UUID eventId, String orderId, Kind kind, String failure) {
    Message {
        Objects.requireNonNull(eventId, "eventId");
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(failure, "failure");
        if (orderId == null || orderId.isBlank() || orderId.length() > 100) {
            throw new IllegalArgumentException("Invalid order ID");
        }
    }

    static Message create(String id, Kind kind, String failure) {
        return new Message(UUID.randomUUID(), id, kind, failure);
    }

    Message next(Kind outcome) {
        return create(orderId, outcome, failure);
    }

    enum Kind {
        RESERVE, RESERVED, RESERVATION_REJECTED, PAY, PAID, PAYMENT_REJECTED,
        SHIP, SHIPPED, SHIPPING_REJECTED, REFUND, REFUNDED, RELEASE, RELEASED
    }
}
