# Concepts

Event-sourcing handlers rebuild aggregate state. Tracking processors keep durable tokens and can catch up after restart. The saga associates events by order ID and starts on FulfillmentRequested. The command outbox persists each action alongside saga state and retries delivery if the target handler is unavailable.
