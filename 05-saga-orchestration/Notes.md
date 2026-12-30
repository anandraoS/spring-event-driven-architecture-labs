# Implementation notes

The original start response is now asynchronous and returns the current status snapshot. Valid triggers are inventory, payment and shipping. Stop and start exercises rely on durable Kafka offsets and outbox retries. There is no elapsed-time business deadline. An absent acknowledgment leaves the order at its current durable stage so that a late success cannot race an automatic timeout compensation.

The Kafka topic has one partition in this lab. Services key messages by business ID. Outbox relays mark delivery after broker acknowledgment, so consumers must tolerate duplicates. A failed relay leaves a pending row and retries. Each deployment role has its own schema in the local PostgreSQL instance where it uses SQL.

Consumer errors get two retries spaced 500 ms apart, followed by publication to the topic with the `.DLT` suffix. Fix the cause and inspect the original record before any manual redrive.

Local containers use demo credentials and single-node infrastructure. State, effects and failure controls are for training.
