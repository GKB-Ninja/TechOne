package com.techone.catalog;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.techone.TestDatabase;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * ORDER-02: {@link JdbcProductRepository} against the real PostgreSQL database in CI. These are
 * tests of behaviour CATALOG-01 already has; here the SQL is checked.
 */
class JdbcProductRepositoryTest {

    private static TestDatabase database;
    private static JdbcProductRepository repository;

    @BeforeAll
    static void connect() {
        database = TestDatabase.migrated();
        repository = new JdbcProductRepository(database.url(), database.user(), database.password());
    }

    @Test
    @DisplayName("ORDER-02: the catalogue has each product with its category name, price and stock, ordered by category and name")
    void productsAreReadWithTheirCategory() throws Exception {
        long id = database.newProduct(7);

        List<Product> products = repository.findAll();

        Product added = products.stream().filter(p -> p.id() == id).findFirst().orElseThrow();
        assertEquals("Accessories", added.category());
        assertEquals(0, new BigDecimal("10.00").compareTo(added.price()));
        assertEquals(7, added.availableStock());
        assertEquals(products.stream().sorted(Comparator.comparing(Product::category).thenComparing(Product::name)).toList(),
                products);
    }

    @Test
    @DisplayName("ORDER-02: when the database can't be reached, the catalogue fails with IllegalStateException (503 at the API)")
    void unreachableDatabaseFails() {
        JdbcProductRepository down = new JdbcProductRepository("jdbc:postgresql://localhost:1/none", "none", "none");

        assertThrows(IllegalStateException.class, down::findAll);
    }
}
