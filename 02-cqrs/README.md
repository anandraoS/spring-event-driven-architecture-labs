# 02-cqrs

Java 21. Run from this directory with mvn spring-boot:run. Base URL http://localhost:20112.

POST /commands/orders with {"id":"o1","product":"phone","quantity":1}; GET /queries/orders/o1 after two seconds. POST /projection/pause/true before creating another order to observe stale reads; resume with false. POST /projection/rebuild. Separate in-memory models demonstrate CQRS; durable databases and distributed projection delivery are not implemented.

Initial educational implementation; build and runtime validation pending.
