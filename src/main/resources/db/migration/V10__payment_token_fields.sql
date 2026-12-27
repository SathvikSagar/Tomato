ALTER TABLE payments
ADD COLUMN payment_token_id VARCHAR(100) UNIQUE,
ADD COLUMN payment_token_expires_at TIMESTAMPTZ,
ADD COLUMN payment_token_used BOOLEAN NOT NULL DEFAULT FALSE;