# Concepts

CQRS separates write invariants from the read model. This lab propagates state asynchronously, so a successful command does not guarantee an immediately visible query result. The projection uses one atomic, idempotent MongoDB write per event.
