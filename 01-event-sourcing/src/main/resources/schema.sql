CREATE TABLE IF NOT EXISTS outbox (
    sequence bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    aggregate_id text NOT NULL,
    payload text NOT NULL,
    sent_at timestamptz
);
CREATE INDEX IF NOT EXISTS outbox_pending ON outbox (sequence) WHERE sent_at IS NULL;

CREATE TABLE IF NOT EXISTS ledger_event (
    account_id varchar(100) NOT NULL,
    version bigint NOT NULL,
    amount numeric(19,2) NOT NULL,
    PRIMARY KEY (account_id, version)
);
CREATE TABLE IF NOT EXISTS ledger_request (
    account_id varchar(100) NOT NULL,
    request_key varchar(120) NOT NULL,
    version bigint NOT NULL,
    amount numeric(19,2) NOT NULL,
    PRIMARY KEY (account_id, request_key)
);
