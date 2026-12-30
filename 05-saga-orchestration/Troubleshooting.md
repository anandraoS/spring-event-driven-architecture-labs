# Troubleshooting

Start with `docker compose ps -a` and `docker compose logs --tail 100`. If a listener cannot bind, check local port usage. A Kafka bootstrap URL inside Compose uses `kafka:29092`. A host client uses the published port.

### Order stays at PAID

The shipping service or relay has yet to deliver a result. Inspect shipping logs, pending rows and the DLT.

### Order stays at REFUNDING

Payment must commit and report a refund before release can start. Check the payment role and restore its dependencies.

### Unexpected status after duplicate POST

The original trigger belongs to the order ID. Use a new ID to exercise a different path.

Inspect Kafka dead letters with:

```sh
docker compose exec kafka /opt/kafka/bin/kafka-console-consumer.sh \
  --bootstrap-server kafka:29092 --topic lab.05-saga-orchestration.DLT \
  --from-beginning --property print.key=true --timeout-ms 5000
```

The timeout ends the sample consumer when there are no more records.
