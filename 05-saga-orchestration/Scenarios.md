# Success and failure scenarios

Use fresh IDs or run the collection’s **Health and new IDs** request first. Poll status for asynchronous results.

1. Place a regular order. Poll until COMPLETED with both flags true.
2. Repeat with separate IDs and each failure trigger. All three should reach COMPENSATED with both flags false. Shipping failure visits REFUNDING before RELEASING.
3. Stop shipping, create a regular order and wait for PAID. Start shipping and observe completion.
4. Repeat a POST with a different trigger for the same order. The original workflow governs the order.
