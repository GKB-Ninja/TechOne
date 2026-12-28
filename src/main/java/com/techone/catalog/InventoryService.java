package com.techone.catalog;

/**
 * INVENTORY-01: staff add the goods that arrived to a product's stock, or subtract what was sold at
 * the counter (SR-9).
 */
public final class InventoryService {

    private final StockRepository stock;

    public InventoryService(StockRepository stock) {
        this.stock = stock;
    }

    /** Adds the units that arrived to the product's stock and returns the new stock. */
    public int add(long productId, int amount) {
        return stock.change(productId, amount).orElseThrow();
    }

    /** Subtracts the units sold at the counter from the product's stock and returns the new stock. */
    public int subtract(long productId, int amount) {
        return stock.change(productId, -amount).orElseThrow();
    }
}
