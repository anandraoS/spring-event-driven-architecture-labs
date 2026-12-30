package labs;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

public final class Protocol {
    private Protocol() {}

    public record Create(@TargetAggregateIdentifier String id) {}
    public record Confirm(@TargetAggregateIdentifier String id) {}
    public record Fulfill(@TargetAggregateIdentifier String id, boolean fail) {}
    public record Finish(@TargetAggregateIdentifier String id, boolean cancelled) {}
    public record Reserve(@TargetAggregateIdentifier String reservationId, String orderId) {}
    public record Release(@TargetAggregateIdentifier String reservationId) {}
    public record Created(String orderId) {}
    public record Confirmed(String orderId) {}
    public record FulfillmentRequested(String orderId, boolean fail) {}
    public record Cancelled(String orderId) {}
    public record Reserved(String reservationId, String orderId) {}
    public record Released(String orderId) {}
    public record Find(String id) {}

    static String orderKey(String id) {
        return "order:" + id;
    }

    static String reservationKey(String orderKey) {
        return "reservation:" + orderKey;
    }
}
