CREATE TABLE department_managers (

                                     department_id BINARY(16) NOT NULL,

                                     user_id BINARY(16) NOT NULL,

                                     assigned_at DATETIME(6) NOT NULL,

                                     assigned_by BINARY(16) NULL,

                                     PRIMARY KEY (department_id, user_id),

                                     CONSTRAINT fk_department_managers_department
                                         FOREIGN KEY (department_id)
                                             REFERENCES departments(id)
                                             ON DELETE RESTRICT,

                                     CONSTRAINT fk_department_managers_user
                                         FOREIGN KEY (user_id)
                                             REFERENCES users(id)
                                             ON DELETE RESTRICT,

                                     CONSTRAINT fk_department_managers_assigned_by
                                         FOREIGN KEY (assigned_by)
                                             REFERENCES users(id)
                                             ON DELETE SET NULL,

                                     INDEX idx_department_managers_user (user_id)

) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci;