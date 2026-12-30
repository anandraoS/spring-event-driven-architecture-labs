# Implementation notes

Boot 4 runs with Axon Framework 4.13 and explicit Jackson 2 serialization modules for Axon. Kafka is unnecessary because Axon Server already provides the durable event stream and routing. The command outbox stores delivery errors and retries indefinitely. A failing tracking handler retries its batch without advancing the token. This lab has no Kafka DLT. Inventory movements are modeled as events in Axon Server. [Axon Spring Boot integration](https://docs.axoniq.io/axon-framework-reference/4.13/spring-boot-integration/)

Local containers use demo credentials and single-node infrastructure. State, effects and failure controls are for training.
