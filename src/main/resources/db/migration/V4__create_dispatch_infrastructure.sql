CREATE TABLE rider_offers (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    order_id BIGINT NOT NULL,
    rider_id BIGINT NOT NULL,

    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMPTZ NOT NULL,
    responded_at TIMESTAMPTZ,

    CONSTRAINT fk_offer_order
        FOREIGN KEY (order_id)
        REFERENCES orders(id),

    CONSTRAINT fk_offer_rider
        FOREIGN KEY (rider_id)
        REFERENCES riders(id),

    CONSTRAINT chk_offer_status
        CHECK (status IN (
            'PENDING',
            'ACCEPTED',
            'REJECTED',
            'EXPIRED'
        )),

    CONSTRAINT uq_order_rider_offer
        UNIQUE (order_id, rider_id),

    CONSTRAINT chk_offer_expiry
        CHECK (expires_at > created_at)
);

CREATE INDEX idx_rider_offers_rider_status
ON rider_offers(rider_id, status);

CREATE INDEX idx_rider_offers_order_status
ON rider_offers(order_id, status);

CREATE TABLE rider_assignments (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    order_id BIGINT NOT NULL,
    rider_id BIGINT NOT NULL,

    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',

    assigned_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMPTZ,

    CONSTRAINT fk_assignment_order
        FOREIGN KEY (order_id)
        REFERENCES orders(id),

    CONSTRAINT fk_assignment_rider
        FOREIGN KEY (rider_id)
        REFERENCES riders(id),

    CONSTRAINT chk_assignment_status
        CHECK (status IN (
            'ACTIVE',
            'COMPLETED',
            'CANCELLED'
        ))
);

CREATE UNIQUE INDEX uq_active_assignment_per_order
ON rider_assignments(order_id)
WHERE status = 'ACTIVE';

CREATE INDEX idx_rider_assignments_rider_status
ON rider_assignments(rider_id, status);

CREATE TABLE order_status_history (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    order_id BIGINT NOT NULL,

    old_status VARCHAR(30),
    new_status VARCHAR(30) NOT NULL,

    changed_by BIGINT,
    reason VARCHAR(500),

    changed_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_status_history_order
        FOREIGN KEY (order_id)
        REFERENCES orders(id),

    CONSTRAINT fk_status_history_user
        FOREIGN KEY (changed_by)
        REFERENCES users(id),

    CONSTRAINT chk_status_history_new_status
        CHECK (new_status IN (
            'PENDING_PAYMENT',
            'PLACED',
            'ACCEPTED',
            'READY',
            'PICKED_UP',
            'DELIVERED',
            'CANCELLED'
        )),

    CONSTRAINT chk_status_history_old_status
        CHECK (
            old_status IS NULL OR old_status IN (
                'PENDING_PAYMENT',
                'PLACED',
                'ACCEPTED',
                'READY',
                'PICKED_UP',
                'DELIVERED',
                'CANCELLED'
            )
        )
);

CREATE INDEX idx_order_status_history_order
ON order_status_history(order_id, changed_at DESC);

CREATE TABLE idempotency_keys (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    user_id BIGINT NOT NULL,
    idempotency_key VARCHAR(255) NOT NULL,

    request_hash VARCHAR(64) NOT NULL,

    order_id BIGINT,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_idempotency_user
        FOREIGN KEY (user_id)
        REFERENCES users(id),

    CONSTRAINT fk_idempotency_order
        FOREIGN KEY (order_id)
        REFERENCES orders(id),

    CONSTRAINT uq_user_idempotency_key
        UNIQUE (user_id, idempotency_key)
);

CREATE INDEX idx_idempotency_order
ON idempotency_keys(order_id);

CREATE TABLE outbox_events (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    aggregate_type VARCHAR(100) NOT NULL,
    aggregate_id BIGINT NOT NULL,

    event_type VARCHAR(100) NOT NULL,
    payload JSONB NOT NULL,

    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',

    attempts INT NOT NULL DEFAULT 0,
    next_attempt_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    locked_at TIMESTAMPTZ,
    published_at TIMESTAMPTZ,

    last_error TEXT,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_outbox_status
        CHECK (status IN (
            'PENDING',
            'PROCESSING',
            'PUBLISHED',
            'FAILED'
        )),

    CONSTRAINT chk_outbox_attempts
        CHECK (attempts >= 0)
);

CREATE INDEX idx_outbox_pending_events
ON outbox_events(next_attempt_at, created_at)
WHERE status = 'PENDING';

CREATE INDEX idx_active_assignments_rider
ON rider_assignments(rider_id)
WHERE status = 'ACTIVE';