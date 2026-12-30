# Implementation notes

IDs beginning with `fail` keep the original payment rejection behavior. An explicit `?fail=payment` is also available. Repeating an order ID returns its current state without restarting the saga. Local state is durable, and each participant keeps its own inbox and outbox.

The Kafka topic has one partition in this lab. Services key messages by business ID. Outbox relays mark delivery after broker acknowledgment, so consumers must tolerate duplicates. A failed relay leaves a pending row and retries. Each deployment role has its own schema in the local PostgreSQL instance where it uses SQL.

Consumer errors get two retries spaced 500 ms apart, followed by publication to the topic with the `.DLT` suffix. Fix the cause and inspect the original record before any manual redrive.

Local containers use demo credentials and single-node infrastructure. State, effects and failure controls are for training.
