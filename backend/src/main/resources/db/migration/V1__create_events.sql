CREATE TABLE events (
                        id           BIGSERIAL      PRIMARY KEY,
                        name         VARCHAR(255)   NOT NULL,
                        venue        VARCHAR(255)   NOT NULL,
                        event_date   TIMESTAMPTZ    NOT NULL,
                        capacity     INTEGER        NOT NULL,
                        ticket_price NUMERIC(10, 2) NOT NULL,
                        created_at   TIMESTAMPTZ    NOT NULL,
                        CONSTRAINT chk_events_capacity CHECK (capacity > 0),
                        CONSTRAINT chk_events_ticket_price CHECK (ticket_price >= 0)
);