CREATE TABLE users (
    id          BIGSERIAL     PRIMARY KEY,
    name        VARCHAR(100)  NOT NULL,
    email       VARCHAR(255)  NOT NULL,
    cpf         VARCHAR(20)   NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    phone       VARCHAR(20),
    status      VARCHAR(20)   NOT NULL DEFAULT 'active',
    last_login_at TIMESTAMPTZ,
    role        VARCHAR(20)   NOT NULL DEFAULT 'customer',
    created_at  TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ,
    deleted_at  TIMESTAMPTZ
);

CREATE UNIQUE INDEX idx_users_email ON users (email);
CREATE UNIQUE INDEX idx_users_cpf ON users (cpf);
CREATE INDEX idx_users_status ON users (status);
