# Concepts

Event sourcing stores state changes as immutable facts. The current balance is a deterministic fold over those facts. Optimistic version checking detects stale clients. A transaction-scoped PostgreSQL advisory lock serializes writers even for new accounts. A unique account/version key is the backstop.
