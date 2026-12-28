-- RETURN-05: every status change of a return, with its time and the user who made it (SR-17).
-- from_status is empty for the request itself. reason is why a return was rejected or closed, for
-- the customer to read. The app saves each change in the same transaction as the new status.

CREATE TABLE return_status_change (
    id          BIGSERIAL PRIMARY KEY,
    return_id   BIGINT NOT NULL REFERENCES return_request (id),
    from_status TEXT CHECK (from_status IN ('REQUESTED', 'APPROVED', 'REJECTED', 'RESTOCKED', 'CLOSED')),
    to_status   TEXT NOT NULL CHECK (to_status IN ('REQUESTED', 'APPROVED', 'REJECTED', 'RESTOCKED', 'CLOSED')),
    changed_at  TIMESTAMPTZ NOT NULL,
    changed_by  BIGINT NOT NULL REFERENCES app_user (id),
    reason      TEXT
);

CREATE INDEX return_status_change_return_id ON return_status_change (return_id);

-- Requests saved before this table existed: their first change is the request itself.
INSERT INTO return_status_change (return_id, from_status, to_status, changed_at, changed_by)
SELECT id, NULL, 'REQUESTED', requested_at, customer_id
FROM return_request;
