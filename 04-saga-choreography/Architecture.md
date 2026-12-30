# Saga Choreography architecture

Orders, inventory and payment own independent schemas and run as separate services. Inventory reacts to placement and payment rejection. Payment reacts to reservation. The orders service records observed facts for HTTP status.

```mermaid
flowchart LR
    Client --> Orders
    Orders --> OrderDB[(Orders schema)]
    Orders <--> Kafka[(Kafka facts and DLT)]
    Kafka <--> Inventory
    Kafka <--> Payments
    Inventory --> InvDB[(Inventory schema)]
    Payments --> PayDB[(Payment schema)]
```

## Request and failure sequence

```mermaid
sequenceDiagram
    participant O as Orders
    participant K as Kafka
    participant I as Inventory
    participant P as Payment
    O->>K: PLACED
    K->>I: PLACED
    I->>K: RESERVED
    K->>P: RESERVED
    alt Paid
        P->>K: PAID
        K->>O: Mark COMPLETED
    else Rejected
        P->>K: PAYMENT_REJECTED
        K->>I: Release reservation
        I->>K: RELEASED
        K->>O: Mark CANCELLED
    end
```
