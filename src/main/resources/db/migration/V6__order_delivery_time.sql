-- ORDER-03: when the order was delivered. Empty until then. The 14-day return window starts on
-- this day (assumption A-06, RETURN-01).
ALTER TABLE customer_order ADD COLUMN delivered_at TIMESTAMPTZ;
