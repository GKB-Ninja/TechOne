-- CATALOG-01: categories and products for the catalogue.
-- Stock can never go below zero; ORDER-01 relies on this check.

CREATE TABLE category (
    id   BIGSERIAL PRIMARY KEY,
    name TEXT NOT NULL UNIQUE
);

CREATE TABLE product (
    id              BIGSERIAL PRIMARY KEY,
    name            TEXT NOT NULL UNIQUE,
    category_id     BIGINT NOT NULL REFERENCES category (id),
    price           NUMERIC(10, 2) NOT NULL CHECK (price >= 0),
    available_stock INTEGER NOT NULL CHECK (available_stock >= 0)
);
