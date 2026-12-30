# CQRS architecture

The command service owns immutable orders in PostgreSQL. It records an order and its outbox row in one transaction. The query service receives Kafka records and upserts documents by ID in MongoDB. The query service can repair the projection using a command-side snapshot.

```mermaid
flowchart LR
    Client --> Command
    Client --> Query
    Command --> Postgres[(PostgreSQL writes and outbox)]
    Command --> Kafka[(Kafka events and DLT)]
    Kafka --> Query
    Query --> Mongo[(MongoDB projection)]
    Query -. snapshot backfill .-> Command
```

## Request and failure sequence

```mermaid
sequenceDiagram
    participant C as Client
    participant W as Command service
    participant K as Kafka
    participant R as Query service
    participant M as MongoDB
    C->>W: Create order
    W-->>C: Command committed
    alt Consumer paused or delayed
        C->>R: Query order
        R-->>C: 404 until projection catches up
    end
    W->>K: Relay immutable order
    K->>R: Deliver event
    R->>M: Upsert by order ID
    C->>R: Query order
    R-->>C: Projected document
```
