# Implementation notes

The existing API and PostgreSQL ledger table are retained. `Idempotency-Key` is optional and scoped to an account. Reusing it with the same version and numeric amount returns the original event. Reusing it with a different command returns 409. Without a key, retrying a committed version returns 409. The integration stream starts with new writes. Historic ledger rows remain available through replay. The lab has no inbound consumer, so there is no consumer DLT.

The Kafka topic has one partition in this lab. Services key messages by business ID. Outbox relays mark delivery after broker acknowledgment, so consumers must tolerate duplicates. A failed relay leaves a pending row and retries. Each deployment role has its own schema in the local PostgreSQL instance where it uses SQL.

Local containers use demo credentials and single-node infrastructure. State, effects and failure controls are for training.
