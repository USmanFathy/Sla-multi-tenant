CREATE TABLE departments (

                             id BINARY(16) NOT NULL,

                             name VARCHAR(100) NOT NULL,

                             description VARCHAR(500) NULL,

                             is_active BOOLEAN NOT NULL DEFAULT TRUE,

                             created_at DATETIME(6) NOT NULL,

                             updated_at DATETIME(6) NOT NULL,

                             PRIMARY KEY (id),

                             CONSTRAINT uk_departments_name
                                 UNIQUE (name)

) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci;