-- RETURN-01: return requests. A request covers one whole order line (A-05).
-- An order line can have only one request, whatever happened to it (A-02, A-12): the UNIQUE
-- constraint makes sure of it even when two requests for the same line arrive at once
-- (architecture note D5). RETURN-03 to RETURN-05 move a request to the other statuses.

CREATE TABLE return_request (
    id            BIGSERIAL PRIMARY KEY,
    order_line_id BIGINT NOT NULL UNIQUE REFERENCES order_line (id),
    customer_id   BIGINT NOT NULL REFERENCES app_user (id),
    status        TEXT NOT NULL CHECK (status IN ('REQUESTED', 'APPROVED', 'REJECTED', 'RESTOCKED', 'CLOSED')),
    requested_at  TIMESTAMPTZ NOT NULL
);
