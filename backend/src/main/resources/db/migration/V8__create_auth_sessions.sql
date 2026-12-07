CREATE TABLE auth_sessions (
    token_hash CHAR(64) PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES application_users(id),
    issued_at TIMESTAMPTZ NOT NULL,
    expires_at TIMESTAMPTZ NOT NULL,
    revoked_at TIMESTAMPTZ NULL,
    CONSTRAINT ck_auth_session_expiry CHECK (expires_at > issued_at)
);

CREATE INDEX ix_auth_sessions_user_expiry ON auth_sessions (user_id, expires_at);
