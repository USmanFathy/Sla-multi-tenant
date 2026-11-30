ALTER TABLE users
    ADD COLUMN suspension_reason VARCHAR(255) NULL,
ADD COLUMN last_suspended_at DATETIME(6) NULL,
ADD COLUMN suspended_by BINARY(16) NULL,

ADD CONSTRAINT fk_users_suspended_by
    FOREIGN KEY (suspended_by)
    REFERENCES users(id)
    ON DELETE SET NULL;