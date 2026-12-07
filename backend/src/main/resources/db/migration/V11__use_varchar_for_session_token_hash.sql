ALTER TABLE auth_sessions
    ALTER COLUMN token_hash TYPE VARCHAR(64)
    USING rtrim(token_hash)::VARCHAR(64);
