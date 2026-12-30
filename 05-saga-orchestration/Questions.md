# Interview questions and answers

### Why reverse the compensation order?

Later effects can depend on earlier ones. In this flow, refund is confirmed before the reservation is released.

### What happens if the coordinator restarts?

It reloads no in-memory saga state. PostgreSQL already has the step and any pending outbound record, and Kafka redelivers unacknowledged results.

### Does Kafka acknowledgment mean the business step succeeded?

No. An acknowledged command is in Kafka. A correlated participant result reports the outcome.
