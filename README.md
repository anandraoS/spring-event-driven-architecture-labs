# Spring Event-Driven Architecture Labs

Six independent Java 21 and Spring Boot 4 labs. Each runs locally with Maven and Docker Compose. Run one stack at a time on a 16 GB Mac.

| Lab | Scenario | Start here |
|---|---|---|
| 01 Event Sourcing | Replay a PostgreSQL bank ledger and publish integration events | [Setup](01-event-sourcing/Setup.md) |
| 02 CQRS | Write orders in PostgreSQL and project them through Kafka to MongoDB | [Setup](02-cqrs/Setup.md) |
| 03 Event-Driven Architecture | Fan out Kafka events to independent inventory and notification services | [Setup](03-event-driven/Setup.md) |
| 04 Saga Choreography | Release inventory in response to payment rejection | [Setup](04-saga-choreography/Setup.md) |
| 05 Saga Orchestration | Coordinate reservation, payment, shipping and reverse compensation | [Setup](05-saga-orchestration/Setup.md) |
| 06 Axon Framework | Route messages with Axon Server and compensate with a persistent Axon Saga | [Setup](06-axon-framework/Setup.md) |

Each lab includes its own Maven build, Compose stack, Postman collection, unit tests, and integration tests against the running stack. The lab READMEs link to architecture and sequence diagrams, concepts, scenarios, troubleshooting and interview questions.
