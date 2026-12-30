# CQRS

The command service owns immutable orders in PostgreSQL. It records an order and its outbox row in one transaction. The query service receives Kafka records and upserts documents by ID in MongoDB. The query service can repair the projection using a command-side snapshot.

Start with [Setup](Setup.md). Explore the [architecture](Architecture.md), [concepts](Concepts.md), [notes](Notes.md), [interview questions](Questions.md), [scenarios](Scenarios.md) and [troubleshooting](Troubleshooting.md). Import [the Postman collection](postman.json) to exercise the API.
