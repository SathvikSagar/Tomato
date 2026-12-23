ALTER TABLE users
ADD COLUMN phone VARCHAR(20);

ALTER TABLE users
ADD COLUMN account_status VARCHAR(30)
NOT NULL DEFAULT 'ACTIVE';

ALTER TABLE users
ADD CONSTRAINT chk_user_account_status
CHECK (
    account_status IN (
        'PENDING_VERIFICATION',
        'ACTIVE',
        'REJECTED',
        'SUSPENDED'
    )
);

-- Existing customers remain active.
-- New riders and restaurants will be pending by default
-- through application registration logic.