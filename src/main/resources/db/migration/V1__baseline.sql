-- SETUP-03: first migration. It creates nothing on purpose.
-- Flyway runs every V<number>__<name>.sql file in this folder once, in order, on app start.
-- New tables come in later cards as V2, V3 and so on. Never edit a migration that has already run,
-- add a new one instead.
SELECT 1;
