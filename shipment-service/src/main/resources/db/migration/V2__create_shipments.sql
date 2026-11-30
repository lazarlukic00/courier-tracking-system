CREATE TABLE shipments (
                           id                 BIGSERIAL PRIMARY KEY,
                           tracking_number    VARCHAR(20)      NOT NULL UNIQUE,
                           sender_id          BIGINT           NOT NULL REFERENCES users (id),
                           recipient_name     VARCHAR(255)     NOT NULL,
                           recipient_phone    VARCHAR(30)      NOT NULL,
                           recipient_address  VARCHAR(500)     NOT NULL,
                           recipient_lat      DOUBLE PRECISION NOT NULL,
                           recipient_lng      DOUBLE PRECISION NOT NULL,
                           weight_kg          NUMERIC(6, 2)    NOT NULL,
                           note               VARCHAR(500),
                           status             VARCHAR(30)      NOT NULL,
                           courier_id         BIGINT,
                           delivery_attempts  INT              NOT NULL DEFAULT 0,
                           created_at         TIMESTAMPTZ      NOT NULL DEFAULT now(),
                           version            BIGINT           NOT NULL DEFAULT 0
);

CREATE INDEX idx_shipments_sender_created ON shipments (sender_id, created_at);
CREATE INDEX idx_shipments_status ON shipments (status);

CREATE TABLE shipment_events (
                                 id           BIGSERIAL PRIMARY KEY,
                                 shipment_id  BIGINT       NOT NULL REFERENCES shipments (id),
                                 status       VARCHAR(30)  NOT NULL,
                                 description  VARCHAR(500),
                                 occurred_at  TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE INDEX idx_shipment_events_shipment ON shipment_events (shipment_id);

CREATE SEQUENCE tracking_number_seq;