# Concepts

A consumer group keeps its own offset. Inventory lag and errors do not prevent notifications from consuming the same placement. An inbox insert, local effect and outbox insert share one PostgreSQL transaction. A retry after the commit only finds the receipt and acknowledges the record.
