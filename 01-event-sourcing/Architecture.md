# Event Sourcing architecture

The ledger appends monetary events to PostgreSQL. Reads replay the account stream in version order. The event, optional request receipt and integration outbox row commit together. The Kafka message uses account ID as the key and includes a schema version and stream version.

```mermaid
flowchart LR
    Client --> Ledger
    Ledger --> Postgres[(PostgreSQL ledger, receipts, outbox)]
    Postgres --> Relay
    Relay --> Kafka[(Kafka ledger events)]
```

## Request and failure sequence

```mermaid
sequenceDiagram
    participant C as Client
    participant L as Ledger
    participant P as PostgreSQL
    participant K as Kafka
    C->>L: Append amount and expected version
    L->>P: Lock account, replay, append event and outbox
    alt Valid command
        P-->>L: Commit
        L-->>C: New event
        L->>K: Relay after commit
    else Stale version or insufficient funds
        L-->>C: 409 or 400
    end
    C->>L: Query current balance
    L->>P: Load ordered events
    L-->>C: Replayed balance and version
```
