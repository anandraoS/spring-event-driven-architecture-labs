# Saga Orchestration

The coordinator stores the workflow step in PostgreSQL and publishes explicit commands. Independent inventory, payment and shipping services perform local transactions and emit results. Each coordinator transition and its next command are committed in the same transaction.

Start with [Setup](Setup.md). Explore the [architecture](Architecture.md), [concepts](Concepts.md), [notes](Notes.md), [interview questions](Questions.md), [scenarios](Scenarios.md) and [troubleshooting](Troubleshooting.md). Import [the Postman collection](postman.json) to exercise the API.
