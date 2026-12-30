# Success and failure scenarios

Use fresh IDs or run the collection’s **Health and new IDs** request first. Poll status for asynchronous results.

1. Place a fresh order. Poll for COMPLETED with reserved and paid true.
2. Place a fresh order starting with `fail`, or use `?fail=payment`. Expect CANCELLED with both flags false.
3. Stop the payment service, place an order, observe RESERVED, and start payment again. The saga resumes from its stored offset.
4. Submit a duplicate POST at any point. It should return the current state without restarting the workflow.
