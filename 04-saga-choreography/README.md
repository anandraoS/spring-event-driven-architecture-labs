# 04-saga-choreography

Java 21. Run from this directory with mvn spring-boot:run. Base URL http://localhost:20114.

Start Kafka with docker compose up -d. POST /orders/o1 then GET /orders/o1; expect COMPLETED. POST /orders/fail1 then GET /orders/fail1; expect CANCELLED and reserved=false. Participants react to events without a central coordinator. Single JVM simulation; durable state, duplicate/out-of-order recovery and transactional outbox pending.

Initial educational implementation; build and runtime validation pending.
