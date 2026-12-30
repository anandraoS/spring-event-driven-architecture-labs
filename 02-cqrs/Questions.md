# Interview questions and answers

### Does CQRS need event sourcing?

No. The write model here stores full orders in a relational table.

### Why is MongoDB writes-at-least-once safe here?

Each immutable order always replaces the same document under the same ID.

### How does rebuild avoid races?

Snapshot and live delivery upsert identical immutable data, so either order converges.
