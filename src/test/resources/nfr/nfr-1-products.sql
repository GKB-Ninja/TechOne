-- TEST-01: the data NFR-1 is measured with: 40 products, each with a stock of 100,000, so no order
-- fails for lack of stock. The seed products count as the first of the 40. Only for a fresh database
-- that is thrown away afterwards, such as the test environment (docs/ci.md, "Response time check").

UPDATE product SET available_stock = 100000;

INSERT INTO product (name, category_id, price, available_stock)
SELECT 'NFR-1 product ' || n, category.id, 10.00 + n, 100000
FROM generate_series(1, 40 - (SELECT count(*)::int FROM product)) AS n
JOIN (SELECT id, row_number() OVER (ORDER BY id) - 1 AS place, count(*) OVER () AS categories
      FROM category) AS category
    ON category.place = n % category.categories;
