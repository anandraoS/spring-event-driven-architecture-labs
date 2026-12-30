# Success and failure scenarios

Use fresh IDs or run the collection’s **Health and new IDs** request first. Poll status for asynchronous results.

1. Place an order twice. Poll status and verify one entry per group.
2. Set the inventory delay to 5000 ms, then place a fresh order. Watch notifications arrive first. Reset delay to 0.
3. Place an order with `?fail=inventory`. Notification still completes. The inventory handler is attempted three times and the original message goes to the DLT.
4. Stop and start Kafka after accepting a new order. The outbox resumes delivery when Kafka returns.
