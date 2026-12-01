CREATE TABLE team_members (

                              team_id BINARY(16) NOT NULL,

                              user_id BINARY(16) NOT NULL,

                              membership_role VARCHAR(20) NOT NULL DEFAULT 'MEMBER',

                              joined_at DATETIME(6) NOT NULL,

                              added_by BINARY(16) NULL,

                              PRIMARY KEY (team_id, user_id),

                              CONSTRAINT fk_team_members_team
                                  FOREIGN KEY (team_id)
                                      REFERENCES teams(id)
                                      ON DELETE RESTRICT,

                              CONSTRAINT fk_team_members_user
                                  FOREIGN KEY (user_id)
                                      REFERENCES users(id)
                                      ON DELETE RESTRICT,

                              CONSTRAINT fk_team_members_added_by
                                  FOREIGN KEY (added_by)
                                      REFERENCES users(id)
                                      ON DELETE SET NULL,

                              INDEX idx_team_members_user (user_id),

                              CONSTRAINT chk_team_members_role
                                  CHECK (membership_role IN ('MEMBER', 'LEADER'))

) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci;