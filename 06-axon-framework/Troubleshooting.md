# Troubleshooting

Start with `docker compose ps -a` and `docker compose logs --tail 100`. If a listener cannot bind, check local port usage. A Kafka bootstrap URL inside Compose uses `kafka:29092`. A host client uses the published port.

### Axon rejects or times out a request

The target role may still be connecting or its command handler may be unavailable. Check Axon Server and role logs, then retry with the same ID.

### Status remains UNKNOWN

The order projection may be behind. Check domain logs and tracking-token progress.

### Fulfillment stalls

Inspect saga logs and unsent command outbox rows in the saga schema. A missing inventory or domain handler causes retry until it returns.

### JavaTimeModule missing

Axon 4.13 Jackson 2 serialization requires jackson-datatype-jsr310 even when Boot HTTP serialization uses Jackson 3. Build using the supplied dependencies.
