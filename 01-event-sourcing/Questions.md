# Interview questions and answers

### Why store deposits as events?

The ordered facts explain how the balance changed and can reconstruct any prefix of its history.

### What stops two writers from overdrawing?

They serialize on the account lock. The second writer sees the new version and must reread and reevaluate.

### What if Kafka acknowledges before the outbox update commits?

The relay can publish again. External consumers should deduplicate by account ID and event version.
