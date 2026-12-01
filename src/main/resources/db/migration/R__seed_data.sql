-- SETUP-03: synthetic seed data for local runs and demos. No real customer data here.
-- Flyway runs this file after the V migrations, and again whenever its content changes.
-- Write the inserts so they can run more than once, for example with ON CONFLICT DO NOTHING.
--
-- CATALOG-01 adds fake products here.
-- USER-01 adds fake customer and staff accounts here.
SELECT 1;
