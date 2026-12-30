# Implementation notes

The query API runs on port 20212. The original read and projection URLs on port 20112 issue HTTP 307 redirects. Rebuild upserts every current order from the command snapshot and works while Kafka is paused. It repairs absent or wrong documents for real orders. There are no deletes or mutable versions in this example. The pause flag is local to the running query process.

The Kafka topic has one partition in this lab. Services key messages by business ID. Outbox relays mark delivery after broker acknowledgment, so consumers must tolerate duplicates. A failed relay leaves a pending row and retries. Each deployment role has its own schema in the local PostgreSQL instance where it uses SQL.

Consumer errors get two retries spaced 500 ms apart, followed by publication to the topic with the `.DLT` suffix. Fix the cause and inspect the original record before any manual redrive.

Local containers use demo credentials and single-node infrastructure. State, effects and failure controls are for training.
