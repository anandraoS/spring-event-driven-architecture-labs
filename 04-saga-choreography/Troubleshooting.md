# Troubleshooting

Start with `docker compose ps -a` and `docker compose logs --tail 100`. If a listener cannot bind, check local port usage. A Kafka bootstrap URL inside Compose uses `kafka:29092`. A host client uses the published port.

### Stuck at RESERVED

Payment has not emitted an outcome. Inspect its consumer group and outbox.

### Stuck at RELEASING

Inventory release has not been observed. Inspect inventory logs and the DLT before retrying any operation.

### Duplicate fact

Inbox and state guards prevent a repeated compensation. Inspect the event UUID before manually redriving.

Inspect Kafka dead letters with:

```sh
docker compose exec kafka /opt/kafka/bin/kafka-console-consumer.sh \
  --bootstrap-server kafka:29092 --topic lab.04-saga-choreography.DLT \
  --from-beginning --property print.key=true --timeout-ms 5000
```

The timeout ends the sample consumer when there are no more records.
