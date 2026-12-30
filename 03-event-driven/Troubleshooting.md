# Troubleshooting

Start with `docker compose ps -a` and `docker compose logs --tail 100`. If a listener cannot bind, check local port usage. A Kafka bootstrap URL inside Compose uses `kafka:29092`. A host client uses the published port.

### Only notification is visible

Inventory may be delayed or its record may be in the DLT. Inspect inventory logs and the DLT before placing a fresh order.

### Neither consumer receives an accepted order

Check the orders outbox to distinguish publication backlog from consumer lag.

### Replay has no effect

A duplicate event UUID is expected to hit the inbox guard. An intentional new business attempt needs a new order ID in this lab.

Inspect Kafka dead letters with:

```sh
docker compose exec kafka /opt/kafka/bin/kafka-console-consumer.sh \
  --bootstrap-server kafka:29092 --topic lab.03-event-driven.DLT \
  --from-beginning --property print.key=true --timeout-ms 5000
```

The timeout ends the sample consumer when there are no more records.
