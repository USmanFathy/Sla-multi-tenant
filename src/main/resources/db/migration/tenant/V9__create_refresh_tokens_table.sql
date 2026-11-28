CREATE TABLE refresh_tokens (

                                id BINARY(16) NOT NULL,

                                user_id BINARY(16) NOT NULL,

                                token_hash CHAR(64) NOT NULL,

                                expires_at DATETIME(6) NOT NULL,

                                revoked_at DATETIME(6) NULL,

                                created_at DATETIME(6) NOT NULL,

                                PRIMARY KEY (id),

                                CONSTRAINT uk_refresh_tokens_hash
                                    UNIQUE (token_hash),

                                INDEX idx_refresh_tokens_user_id (user_id),

                                CONSTRAINT fk_refresh_tokens_user
                                    FOREIGN KEY (user_id)
                                        REFERENCES users(id)
                                        ON DELETE CASCADE

) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci;