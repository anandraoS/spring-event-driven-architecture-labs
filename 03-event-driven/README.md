# 03-event-driven

Java 21. Run from this directory with mvn spring-boot:run. Base URL http://localhost:20113.

Start Kafka using docker compose up -d. POST /orders/o1 twice; GET /status shows independent consumer groups and in-memory deduplication. POST /delay/5000 then publish multiple orders to demonstrate slow inventory consumption. Stop Kafka to observe producer failure. Consumers run in one JVM; independent deployment, durable idempotency, outbox and DLT remain pending.

Initial educational implementation; build and runtime validation pending.
