# Event-Driven Architecture

Orders publish placement events via an outbox. Inventory and notifications subscribe with independent Kafka consumer groups and persist their own effects. Each emits a completion fact. The orders service records those facts in a status read model.

Start with [Setup](Setup.md). Explore the [architecture](Architecture.md), [concepts](Concepts.md), [notes](Notes.md), [interview questions](Questions.md), [scenarios](Scenarios.md) and [troubleshooting](Troubleshooting.md). Import [the Postman collection](postman.json) to exercise the API.
