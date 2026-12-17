-- ORDER-01: orders and their lines.
-- The table is called customer_order because "order" is a reserved word in PostgreSQL.
-- Each line keeps the price the product had when it was ordered, so later price changes don't
-- change old orders. ORDER-03 adds the other statuses (Paid, Shipped, Delivered).
-- RETURN-01 and RETURN-02 point a return request at one order line (architecture note D5).

CREATE TABLE customer_order (
    id          BIGSERIAL PRIMARY KEY,
    customer_id BIGINT NOT NULL REFERENCES app_user (id),
    status      TEXT NOT NULL CHECK (status IN ('CREATED'))
);

CREATE TABLE order_line (
    id         BIGSERIAL PRIMARY KEY,
    order_id   BIGINT NOT NULL REFERENCES customer_order (id),
    product_id BIGINT NOT NULL REFERENCES product (id),
    quantity   INTEGER NOT NULL CHECK (quantity > 0),
    unit_price NUMERIC(10, 2) NOT NULL CHECK (unit_price >= 0)
);
