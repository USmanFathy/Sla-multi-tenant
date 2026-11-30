CREATE TABLE user_registration_requests (

                                            id BINARY(16) NOT NULL,

                                            name VARCHAR(100) NOT NULL,

                                            username VARCHAR(50) NOT NULL,

                                            email VARCHAR(254) NOT NULL,

                                            phone VARCHAR(20) NOT NULL,

                                            password_hash VARCHAR(255) NULL,

                                            avatar_key VARCHAR(512) NULL,

                                            status VARCHAR(20) NOT NULL DEFAULT 'PENDING',

                                            email_verified_at DATETIME(6) NULL,

                                            rejection_reason VARCHAR(255) NULL,

                                            reviewed_by BINARY(16) NULL,

                                            reviewed_at DATETIME(6) NULL,

                                            created_at DATETIME(6) NOT NULL,

                                            updated_at DATETIME(6) NOT NULL,

                                            pending_username VARCHAR(50)
                                                GENERATED ALWAYS AS (
                                                    CASE
                                                        WHEN status = 'PENDING'
                                                            THEN username
                                                        ELSE NULL
                                                        END
                                                    ) STORED,

                                            pending_email VARCHAR(254)
                                                GENERATED ALWAYS AS (
                                                    CASE
                                                        WHEN status = 'PENDING'
                                                            THEN email
                                                        ELSE NULL
                                                        END
                                                    ) STORED,

                                            PRIMARY KEY (id),

                                            CONSTRAINT uk_registration_pending_username
                                                UNIQUE (pending_username),

                                            CONSTRAINT uk_registration_pending_email
                                                UNIQUE (pending_email),

                                            INDEX idx_registration_status_created
                                                (status, created_at),

                                            CONSTRAINT fk_registration_reviewed_by
                                                FOREIGN KEY (reviewed_by)
                                                    REFERENCES users(id)
                                                    ON DELETE SET NULL

) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci;