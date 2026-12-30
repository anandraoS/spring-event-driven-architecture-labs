# Interview questions and answers

### How do two independent consumers see the same event?

They use different group IDs, so each group gets a copy and maintains its own offset.

### Why store inbox and effects together?

A failed handler rolls back the receipt, allowing the effect to run on retry.

### Can an outbox eliminate every duplicate?

No. Crashing after Kafka acknowledgment and before marking the row sent can publish a second copy.
