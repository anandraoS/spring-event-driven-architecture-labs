# Success and failure scenarios

Use fresh IDs or run the collection’s **Health and new IDs** request first. Poll status for asynchronous results.

1. Deposit 100 at version 0, replay it with the same key, then withdraw 40 at version 1. Both the event list and balance should show only two events and a balance of 60.
2. Submit amount -61 at version 2. Expect 400 and unchanged history. Submit version 0 again without a key. Expect 409.
3. Stop Kafka with `docker compose stop kafka` after startup. Submit a valid POST for a fresh account. The ledger commits and `outbox.sent_at` remains null. Run `docker compose start kafka` and check that the pending row is sent.
4. Restart `ledger`. The same balance is reconstructed from PostgreSQL.
