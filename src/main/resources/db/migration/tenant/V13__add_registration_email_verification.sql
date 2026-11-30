ALTER TABLE user_registration_requests

    ADD COLUMN verification_token_hash CHAR(64) NULL,

ADD COLUMN verification_expires_at DATETIME(6) NULL,

ADD CONSTRAINT uk_registration_verification_token
    UNIQUE (verification_token_hash);