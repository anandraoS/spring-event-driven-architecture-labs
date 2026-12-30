# 05-saga-orchestration

Java 21. Run from this directory with mvn spring-boot:run. Base URL http://localhost:20115.

POST /orders/o1 for success. POST /orders/o2?fail=payment to release inventory. POST /orders/o3?fail=shipping to refund payment and release inventory. GET /orders/{id} inspects state. Central coordinator demonstrates reverse compensation; participants are in-process simulations, not independently deployed services. Durable saga state and timeout recovery pending.

Initial educational implementation; build and runtime validation pending.
