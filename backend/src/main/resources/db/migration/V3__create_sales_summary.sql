CREATE TABLE sales_summary (
                               event_id     BIGINT         PRIMARY KEY REFERENCES events (id),
                               tickets_sold INTEGER        NOT NULL DEFAULT 0,
                               revenue      NUMERIC(14, 2) NOT NULL DEFAULT 0,
                               updated_at   TIMESTAMPTZ    NOT NULL
);