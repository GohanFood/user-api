CREATE TABLE idempotency_keys (
    id              BIGSERIAL     PRIMARY KEY,
    key             VARCHAR(255)  NOT NULL,
    response_code   INTEGER       NOT NULL,
    response_body   JSONB         NOT NULL,
    created_at      TIMESTAMPTZ   NOT NULL DEFAULT NOW()
);

CREATE UNIQUE INDEX idx_idempotency_key ON idempotency_keys (key);
