-- USER-01: accounts that can sign in, each with one role.
-- The table is called app_user because "user" is a reserved word in PostgreSQL.
-- Emails are stored in lower case, so sign-in can ignore the case the user types.
-- password_hash is empty until the app sets it on start from SEED_PASSWORD (see the README);
-- an account without a hash can't sign in. The plain password is never stored.

CREATE TABLE app_user (
    id            BIGSERIAL PRIMARY KEY,
    email         TEXT NOT NULL UNIQUE CHECK (email = lower(email)),
    password_hash TEXT,
    role          TEXT NOT NULL CHECK (role IN ('CUSTOMER', 'STAFF'))
);
