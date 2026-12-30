# Event-Driven Architecture architecture

Orders publish placement events via an outbox. Inventory and notifications subscribe with independent Kafka consumer groups and persist their own effects. Each emits a completion fact. The orders service records those facts in a status read model.

```mermaid
flowchart LR
    Client --> Orders
    Orders --> OrderDB[(Orders schema)]
    Orders --> Kafka[(Kafka events and DLT)]
    Kafka --> Inventory
    Kafka --> Notifications
    Inventory --> InventoryDB[(Inventory schema)]
    Notifications --> NotifyDB[(Notifications schema)]
    Inventory --> Kafka
    Notifications --> Kafka
    Kafka --> Orders
```

## Request and failure sequence

```mermaid
sequenceDiagram
    participant O as Orders
    participant K as Kafka
    participant I as Inventory
    participant N as Notifications
    O->>K: Relay PLACED
    par Inventory group
        K->>I: PLACED
        alt Handler fails repeatedly
            I->>K: Publish original record to DLT
        else Handled
            I->>K: INVENTORY_HANDLED
        end
    and Notifications group
        K->>N: PLACED
        N->>K: NOTIFICATION_HANDLED
    end
    K->>O: Completion facts
```
