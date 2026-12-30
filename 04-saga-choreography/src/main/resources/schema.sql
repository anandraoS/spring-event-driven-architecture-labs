CREATE TABLE IF NOT EXISTS outbox (
    sequence bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    aggregate_id text NOT NULL,
    payload text NOT NULL,
    sent_at timestamptz
);
CREATE INDEX IF NOT EXISTS outbox_pending ON outbox (sequence) WHERE sent_at IS NULL;

CREATE TABLE IF NOT EXISTS inbox (
    event_id uuid PRIMARY KEY
);

CREATE TABLE IF NOT EXISTS orders (
    id text PRIMARY KEY,
    status text NOT NULL,
    failure text NOT NULL,
    reserved boolean NOT NULL DEFAULT false,
    paid boolean NOT NULL DEFAULT false
);
