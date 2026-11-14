CREATE TABLE reservations (
                              id                BIGSERIAL      PRIMARY KEY,
                              event_id          BIGINT         NOT NULL REFERENCES events (id),
                              customer_name     VARCHAR(255)   NOT NULL,
                              email             VARCHAR(255)   NOT NULL,
                              number_of_tickets INTEGER        NOT NULL,
                              unit_price        NUMERIC(10, 2) NOT NULL,
                              status            VARCHAR(20)    NOT NULL,
                              created_at        TIMESTAMPTZ    NOT NULL,
                              CONSTRAINT chk_reservations_tickets CHECK (number_of_tickets BETWEEN 1 AND 5),
                              CONSTRAINT chk_reservations_status CHECK (status IN ('RESERVED', 'CANCELLED'))
);

CREATE INDEX idx_reservations_event_status ON reservations (event_id, status);