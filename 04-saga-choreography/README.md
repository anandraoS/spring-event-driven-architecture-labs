# Saga Choreography

Orders, inventory and payment own independent schemas and run as separate services. Inventory reacts to placement and payment rejection. Payment reacts to reservation. The orders service records observed facts for HTTP status.

Start with [Setup](Setup.md). Explore the [architecture](Architecture.md), [concepts](Concepts.md), [notes](Notes.md), [interview questions](Questions.md), [scenarios](Scenarios.md) and [troubleshooting](Troubleshooting.md). Import [the Postman collection](postman.json) to exercise the API.
