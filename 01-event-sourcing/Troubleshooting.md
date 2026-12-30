# Troubleshooting

Start with `docker compose ps -a` and `docker compose logs --tail 100`. If a listener cannot bind, check local port usage. A Kafka bootstrap URL inside Compose uses `kafka:29092`. A host client uses the published port.

### HTTP 409

The expected version is stale or the idempotency key was reused with a different command. Read the account before deciding whether to retry with a fresh key.

### HTTP 400

The amount is zero, outside the supported decimal range, or would overdraw the account. Inspect the request and current balance.

### Write succeeds while Kafka shows no event

The outbox is pending. Inspect relay logs and Kafka health. Restore the broker and wait for `sent_at`.
