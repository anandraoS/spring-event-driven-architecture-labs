# Saga Orchestration architecture

The coordinator stores the workflow step in PostgreSQL and publishes explicit commands. Independent inventory, payment and shipping services perform local transactions and emit results. Each coordinator transition and its next command are committed in the same transaction.

```mermaid
flowchart LR
    Client --> Coordinator
    Coordinator --> SagaDB[(Coordinator state and outbox)]
    Coordinator <--> Kafka[(Commands, results, and DLT)]
    Kafka <--> Inventory
    Kafka <--> Payment
    Kafka <--> Shipping
    Inventory --> InventoryDB[(Inventory schema)]
    Payment --> PaymentDB[(Payment schema)]
    Shipping --> ShippingDB[(Shipping schema)]
```

## Request and failure sequence

```mermaid
sequenceDiagram
    participant C as Coordinator
    participant I as Inventory
    participant P as Payment
    participant S as Shipping
    C->>I: Reserve via Kafka
    I-->>C: Reserved
    C->>P: Charge via Kafka
    P-->>C: Paid
    C->>S: Ship via Kafka
    alt Shipping succeeds
        S-->>C: Shipped
    else Shipping rejected
        S-->>C: Shipping rejected
        C->>P: Refund
        P-->>C: Refunded
        C->>I: Release
        I-->>C: Released
    end
```
