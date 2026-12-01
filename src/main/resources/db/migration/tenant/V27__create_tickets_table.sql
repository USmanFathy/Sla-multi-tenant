CREATE TABLE tickets (

                         id BINARY(16) NOT NULL,

                         team_id BINARY(16) NOT NULL,

                         requester_id BINARY(16) NOT NULL,

                         assigned_to BINARY(16) NULL,

                         title VARCHAR(200) NOT NULL,

                         description TEXT NOT NULL,

                         status VARCHAR(30) NOT NULL DEFAULT 'OPEN',

                         priority VARCHAR(20) NOT NULL DEFAULT 'MEDIUM',

                         created_at DATETIME(6) NOT NULL,

                         updated_at DATETIME(6) NOT NULL,

                         PRIMARY KEY (id),

                         CONSTRAINT fk_tickets_team
                             FOREIGN KEY (team_id)
                                 REFERENCES teams(id)
                                 ON DELETE RESTRICT,

                         CONSTRAINT fk_tickets_requester
                             FOREIGN KEY (requester_id)
                                 REFERENCES users(id)
                                 ON DELETE RESTRICT,

                         CONSTRAINT fk_tickets_assignee
                             FOREIGN KEY (assigned_to)
                                 REFERENCES users(id)
                                 ON DELETE RESTRICT,

                         CONSTRAINT chk_tickets_status
                             CHECK (
                                 status IN (
                                            'OPEN',
                                            'IN_PROGRESS',
                                            'RESOLVED',
                                            'CLOSED'
                                     )
                                 ),

                         CONSTRAINT chk_tickets_priority
                             CHECK (
                                 priority IN (
                                              'LOW',
                                              'MEDIUM',
                                              'HIGH',
                                              'URGENT'
                                     )
                                 ),

                         INDEX idx_tickets_team_status_created (
        team_id,
        status,
        created_at
    ),

                         INDEX idx_tickets_assignee_status (
        assigned_to,
        status
    ),

                         INDEX idx_tickets_requester_created (
        requester_id,
        created_at
    )

) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci;