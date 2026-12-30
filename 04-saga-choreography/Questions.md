# Interview questions and answers

### Who decides to release stock?

Inventory listens for payment rejection and compensates its own committed reservation.

### Why keep a separate order status?

Clients need one read model, and observing the workflow does not require directing participants.

### When does cancellation become visible?

After the order service consumes the inventory release confirmation.
