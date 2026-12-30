# Event Sourcing

The ledger appends monetary events to PostgreSQL. Reads replay the account stream in version order. The event, optional request receipt and integration outbox row commit together. The Kafka message uses account ID as the key and includes a schema version and stream version.

Start with [Setup](Setup.md). Explore the [architecture](Architecture.md), [concepts](Concepts.md), [notes](Notes.md), [interview questions](Questions.md), [scenarios](Scenarios.md) and [troubleshooting](Troubleshooting.md). Import [the Postman collection](postman.json) to exercise the API.
