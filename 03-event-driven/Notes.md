# Implementation notes

The delay control changes the delay captured in new requests up to 10 seconds. It resets on orders service restart. The failure trigger `?fail=inventory` injects a consumer error. Inventory retries twice and then publishes to the DLT. Inventory and notification effects are simulated PostgreSQL records. There is no shared business transaction to compensate in this lab.

The Kafka topic has one partition in this lab. Services key messages by business ID. Outbox relays mark delivery after broker acknowledgment, so consumers must tolerate duplicates. A failed relay leaves a pending row and retries. Each deployment role has its own schema in the local PostgreSQL instance where it uses SQL.

Consumer errors get two retries spaced 500 ms apart, followed by publication to the topic with the `.DLT` suffix. Fix the cause and inspect the original record before any manual redrive.

Local containers use demo credentials and single-node infrastructure. State, effects and failure controls are for training.
