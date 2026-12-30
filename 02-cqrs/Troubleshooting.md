# Troubleshooting

Start with `docker compose ps -a` and `docker compose logs --tail 100`. If a listener cannot bind, check local port usage. A Kafka bootstrap URL inside Compose uses `kafka:29092`. A host client uses the published port.

### Query returns 404

Check for a committed order through the snapshot and inspect the query logs. Resume the listener or rebuild if the document is absent.

### Rebuild fails

The query service needs the command snapshot and MongoDB. Check both connections and rerun rebuild after recovery.

### Duplicate command returns 409

The command service treats the order ID as a unique business key. Inspect the existing order before retrying with a new ID.

Inspect Kafka dead letters with:

```sh
docker compose exec kafka /opt/kafka/bin/kafka-console-consumer.sh \
  --bootstrap-server kafka:29092 --topic lab.02-cqrs.DLT \
  --from-beginning --property print.key=true --timeout-ms 5000
```

The timeout ends the sample consumer when there are no more records.
