package com.techone.catalog;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * CATALOG-01: the customer sees every product with its name, category, price and available
 * stock, and products with no stock are shown as out of stock.
 *
 * <p>The database is replaced with a fake repository, so these tests run without Docker.
 */
class CatalogServiceTest {

    private final ProductRepository products = () -> List.of(
            new Product(1, "USB-C cable", "Accessories", new BigDecimal("9.90"), 12),
            new Product(2, "Wireless mouse", "Accessories", new BigDecimal("24.50"), 0),
            new Product(3, "27-inch monitor", "Displays", new BigDecimal("189.00"), 3));

    private final CatalogService catalog = new CatalogService(products);

    @Test
    @DisplayName("CATALOG-01: the catalogue shows each product's name, category, price and stock")
    void showsNameCategoryPriceAndStock() {
        List<CatalogItem> items = catalog.catalogue();

        assertEquals(3, items.size());
        CatalogItem monitor = items.get(2);
        assertEquals("27-inch monitor", monitor.name());
        assertEquals("Displays", monitor.category());
        assertEquals(new BigDecimal("189.00"), monitor.price());
        assertEquals(3, monitor.availableStock());
    }

    @Test
    @DisplayName("CATALOG-01: a product with no stock is shown as out of stock")
    void productWithNoStockIsOutOfStock() {
        List<CatalogItem> items = catalog.catalogue();

        assertEquals(3, items.size());
        assertFalse(items.get(0).outOfStock(), "USB-C cable has 12 in stock");
        assertTrue(items.get(1).outOfStock(), "Wireless mouse has 0 in stock");
        assertFalse(items.get(2).outOfStock(), "27-inch monitor has 3 in stock");
    }

    @Test
    @DisplayName("CATALOG-01: a product with one left is not out of stock")
    void productWithOneLeftIsNotOutOfStock() {
        CatalogService oneLeft = new CatalogService(() -> List.of(
                new Product(4, "HDMI cable", "Accessories", new BigDecimal("12.00"), 1)));

        assertFalse(oneLeft.catalogue().get(0).outOfStock(), "HDMI cable has 1 in stock");
    }
}
