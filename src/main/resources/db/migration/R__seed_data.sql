-- SETUP-03: synthetic seed data for local runs and demos. No real customer data here.
-- Flyway runs this file after the V migrations, and again whenever its content changes.
-- Write the inserts so they can run more than once, for example with ON CONFLICT DO NOTHING.
--
-- USER-01 adds fake customer and staff accounts here.

-- CATALOG-01: fake products in more than one category (RETURN-06 needs a second one).
-- One product has no stock, so the catalogue shows an out of stock item.
-- Existing rows are left alone, so stock changed by orders is not reset.
INSERT INTO category (name)
VALUES ('Accessories'), ('Displays'), ('Laptops')
ON CONFLICT (name) DO NOTHING;

INSERT INTO product (name, category_id, price, available_stock)
SELECT seed.name, category.id, seed.price, seed.available_stock
FROM (VALUES
        ('USB-C cable 1 m',     'Accessories',   9.90, 25),
        ('Wireless mouse',      'Accessories',  24.50,  0),
        ('Mechanical keyboard', 'Accessories',  79.00,  8),
        ('24-inch monitor',     'Displays',    129.00,  6),
        ('27-inch monitor',     'Displays',    189.00,  3),
        ('14-inch laptop',      'Laptops',     849.00,  4)
     ) AS seed (name, category_name, price, available_stock)
JOIN category ON category.name = seed.category_name
ON CONFLICT (name) DO NOTHING;
