CREATE TABLE wallets (
                         id          BIGSERIAL PRIMARY KEY,
                         owner_name  VARCHAR(100) NOT NULL,
                         balance     NUMERIC(19,2) NOT NULL DEFAULT 0 CHECK (balance >= 0),
                         created_at  TIMESTAMP NOT NULL DEFAULT now()
);

CREATE TABLE transactions (
                              id               BIGSERIAL PRIMARY KEY,
                              from_wallet_id   BIGINT REFERENCES wallets(id),
                              to_wallet_id     BIGINT REFERENCES wallets(id),
                              amount           NUMERIC(19,2) NOT NULL CHECK (amount > 0),
                              status           VARCHAR(20) NOT NULL,
                              idempotency_key  VARCHAR(100) UNIQUE,
                              created_at       TIMESTAMP NOT NULL DEFAULT now()
);