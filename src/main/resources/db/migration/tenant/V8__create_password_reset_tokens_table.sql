CREATE TABLE password_reset_tokens (

                                       id BINARY(16) NOT NULL,

                                       user_id BINARY(16) NOT NULL,

                                       token_hash CHAR(64) NOT NULL,

                                       purpose VARCHAR(20) NOT NULL,

                                       expires_at DATETIME(6) NOT NULL,

                                       used_at DATETIME(6) NULL,

                                       created_at DATETIME(6) NOT NULL
        DEFAULT CURRENT_TIMESTAMP(6),

                                       PRIMARY KEY (id),

                                       CONSTRAINT uk_password_tokens_hash
                                           UNIQUE (token_hash),

                                       CONSTRAINT uk_password_tokens_user_purpose
                                           UNIQUE (user_id, purpose),

                                       CONSTRAINT fk_password_tokens_user
                                           FOREIGN KEY (user_id)
                                               REFERENCES users(id)
                                               ON DELETE CASCADE

) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci;