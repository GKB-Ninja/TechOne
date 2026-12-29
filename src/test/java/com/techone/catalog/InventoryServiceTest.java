package com.techone.catalog;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * INVENTORY-01: staff add the goods that arrived to a product's stock, or subtract what was sold at
 * the counter. The monitor's stock of 3 is the card's example.
 *
 * <p>The database is replaced with {@link FakeProductRepository}, so these tests run without Docker.
 */
class InventoryServiceTest {

    private static final long MONITOR = 4;

    private final FakeProductRepository repository = new FakeProductRepository();
    private final InventoryService inventory = new InventoryService(repository);
    private final CatalogService catalog = new CatalogService(repository);

    @BeforeEach
    void addMonitor() {
        repository.addProduct(new Product(MONITOR, "27-inch monitor", "Displays", new BigDecimal("189.00"), 3));
    }

    @Test
    @DisplayName("INVENTORY-01: adding 10 to a product with stock 3 makes it 13, and the catalogue shows 13")
    void addingRaisesTheStock() {
        int newStock = inventory.add(MONITOR, 10);

        assertEquals(13, stockInCatalogue());
        assertEquals(13, newStock);
    }

    @Test
    @DisplayName("INVENTORY-01: subtracting 1 from a product with stock 3 makes it 2, and the catalogue shows 2")
    void subtractingLowersTheStock() {
        int newStock = inventory.subtract(MONITOR, 1);

        assertEquals(2, stockInCatalogue());
        assertEquals(2, newStock);
    }

    @Test
    @DisplayName("INVENTORY-01: subtracting 3 from a product with stock 3 leaves 0")
    void subtractingTheWholeStockLeaves0() {
        int newStock = inventory.subtract(MONITOR, 3);

        assertEquals(0, stockInCatalogue());
        assertEquals(0, newStock);
    }

    @Test
    @DisplayName("INVENTORY-01: subtracting 4 from a product with stock 3 is rejected, and the stock stays 3")
    void subtractingMoreThanTheStockIsRejected() {
        assertThrows(NotEnoughStockException.class, () -> inventory.subtract(MONITOR, 4));

        assertEquals(3, stockInCatalogue());
    }

    @Test
    @DisplayName("INVENTORY-01: an amount of 0 is rejected, and the stock stays the same")
    void amount0IsRejected() {
        assertThrows(InvalidAmountException.class, () -> inventory.add(MONITOR, 0));
        assertThrows(InvalidAmountException.class, () -> inventory.subtract(MONITOR, 0));

        assertEquals(3, stockInCatalogue());
    }

    @Test
    @DisplayName("INVENTORY-01: a negative amount is rejected, and the stock stays the same")
    void negativeAmountIsRejected() {
        assertThrows(InvalidAmountException.class, () -> inventory.add(MONITOR, -1));
        assertThrows(InvalidAmountException.class, () -> inventory.subtract(MONITOR, -1));

        assertEquals(3, stockInCatalogue());
    }

    @Test
    @DisplayName("INVENTORY-01: adding more than the database can store is rejected, and the stock stays the same")
    void addingTooMuchIsRejected() {
        assertThrows(InvalidAmountException.class, () -> inventory.add(MONITOR, Integer.MAX_VALUE));

        assertEquals(3, stockInCatalogue());
    }

    @Test
    @DisplayName("INVENTORY-01: changing a product that doesn't exist is rejected, and no stock changes")
    void unknownProductIsRejected() {
        assertThrows(ProductNotFoundException.class, () -> inventory.add(999, 1));
        assertThrows(ProductNotFoundException.class, () -> inventory.subtract(999, 1));

        assertEquals(3, stockInCatalogue());
    }

    /** The monitor's stock as a customer sees it. */
    private int stockInCatalogue() {
        return catalog.catalogue().get(0).availableStock();
    }
}
