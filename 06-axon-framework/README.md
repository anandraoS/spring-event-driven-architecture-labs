# Axon Framework and Axon Saga

Axon Server routes commands and queries and stores aggregate event streams. The API, domain, inventory and fulfillment saga run as separate processes. The domain owns the order aggregate and a durable PostgreSQL CQRS projection. Inventory owns the reservation aggregate. A tracking Axon Saga persists state and a command outbox in PostgreSQL.

Start with [Setup](Setup.md). Explore the [architecture](Architecture.md), [concepts](Concepts.md), [notes](Notes.md), [interview questions](Questions.md), [scenarios](Scenarios.md) and [troubleshooting](Troubleshooting.md). Import [the Postman collection](postman.json) to exercise the API.
