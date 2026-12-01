CREATE TABLE number_sequences (

                                  name VARCHAR(50) NOT NULL,

                                  last_number BIGINT NOT NULL DEFAULT 0,

                                  PRIMARY KEY (name),

                                  CONSTRAINT chk_sequence_number
                                      CHECK (last_number >= 0)

) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci;


INSERT INTO number_sequences (
    name,
    last_number
)
VALUES (
           'TICKET',
           0
       );


ALTER TABLE tickets

    ADD COLUMN ticket_number BIGINT NOT NULL,

ADD CONSTRAINT uk_tickets_number
    UNIQUE (ticket_number);