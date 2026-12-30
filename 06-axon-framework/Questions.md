# Interview questions and answers

### What is an Axon saga association?

It maps an event property, here orderId, to the saga instance that handles related events.

### Why write an outbox from an Axon Saga?

Persisting an action with the saga avoids losing an outbound command after the tracking token advances.

### What is the difference between a command gateway and event store?

The gateway routes requests to handlers. The event store durably records facts for aggregate replay and event processors.
