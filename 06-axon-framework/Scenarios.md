# Success and failure scenarios

Use fresh IDs or run the collection’s **Health and new IDs** request first. Poll status for asynchronous results.

1. Create an order, poll for CREATED, confirm it manually and poll for CONFIRMED.
2. Create a new order and call fulfill. Poll for CONFIRMED.
3. Create another order and call fulfill with `?fail=true`. Poll for CANCELLED. The reservation has been released before cancellation.
4. Stop inventory before fulfillment. Watch the saga command outbox accumulate retry attempts. Restart inventory and observe the saga finish.
