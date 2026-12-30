CREATE TABLE IF NOT EXISTS order_projection (
    id text PRIMARY KEY,
    status text NOT NULL
);
CREATE TABLE IF NOT EXISTS command_outbox (
    order_id text NOT NULL,
    action text NOT NULL,
    next_attempt timestamptz NOT NULL DEFAULT now(),
    sent_at timestamptz,
    last_error text,
    PRIMARY KEY(order_id, action)
);
CREATE INDEX IF NOT EXISTS command_outbox_pending ON command_outbox(next_attempt) WHERE sent_at IS NULL;
