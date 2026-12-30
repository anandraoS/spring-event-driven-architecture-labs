# Axon Framework and Axon Saga architecture

Axon Server routes commands and queries and stores aggregate event streams. The API, domain, inventory and fulfillment saga run as separate processes. The domain owns the order aggregate and a durable PostgreSQL CQRS projection. Inventory owns the reservation aggregate. A tracking Axon Saga persists state and a command outbox in PostgreSQL.

```mermaid
flowchart LR
    Client --> API
    API <--> Axon[(Axon Server)]
    Axon <--> Domain
    Axon <--> Inventory
    Axon <--> Saga
    Domain --> ReadDB[(PostgreSQL projection and tokens)]
    Saga --> SagaDB[(PostgreSQL saga, tokens, outbox)]
```

## Request and failure sequence

```mermaid
sequenceDiagram
    participant C as Client
    participant A as Axon Server
    participant O as Order aggregate
    participant G as Fulfillment saga
    participant I as Reservation aggregate
    C->>A: API sends Fulfill
    A->>O: Route command
    O->>A: Store FulfillmentRequested
    A->>G: Deliver start event
    G->>I: Route Reserve from outbox through Axon
    I->>A: Store Reserved
    A->>G: Deliver reservation event
    alt Fulfillment accepted
        G->>O: Finish and confirm
    else Simulated rejection
        G->>I: Release reservation
        I->>A: Store Released
        A->>G: Deliver release confirmation
        G->>O: Finish and cancel
    end
    A->>G: Terminal order event ends saga
```
