

CREATE TABLE IF NOT EXISTS urls (
    id             BIGSERIAL PRIMARY KEY,
    original_url   TEXT                     NOT NULL,
    short_code     VARCHAR(20)              NOT NULL UNIQUE,
    created_at     TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    expires_at     TIMESTAMP WITH TIME ZONE NOT NULL,
    redirect_count INTEGER                  NOT NULL DEFAULT 0
);

CREATE INDEX IF NOT EXISTS idx_urls_expires_at ON urls (expires_at);