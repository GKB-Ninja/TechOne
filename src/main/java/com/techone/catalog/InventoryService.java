package com.techone.catalog;

import java.util.OptionalInt;

/**
 * INVENTORY-01: staff add the goods that arrived to a product's stock, or subtract what was sold at
 * the counter (SR-9). A change that is refused leaves the stock as it was.
 */
public final class InventoryService {

    private final StockRepository stock;

    public InventoryService(StockRepository stock) {
        this.stock = stock;
    }

    /**
     * Adds the units that arrived to the product's stock and returns the new stock.
     *
     * @throws InvalidAmountException if the amount is less than 1, or too large to store
     * @throws ProductNotFoundException if there is no product with this id
     */
    public int add(long productId, int amount) {
        requireAtLeast1(amount);
        return change(productId, amount).orElseThrow(() -> new InvalidAmountException(
                "The stock of product " + productId + " can't go above " + Integer.MAX_VALUE));
    }

    /**
     * Subtracts the units sold at the counter from the product's stock and returns the new stock.
     *
     * @throws InvalidAmountException if the amount is less than 1
     * @throws ProductNotFoundException if there is no product with this id
     * @throws NotEnoughStockException if the stock would go below 0
     */
    public int subtract(long productId, int amount) {
        requireAtLeast1(amount);
        return change(productId, -amount).orElseThrow(() -> new NotEnoughStockException(productId, amount));
    }

    /** Changes the stock and returns the new stock, or empty when it can't change by this much. */
    private OptionalInt change(long productId, int change) {
        OptionalInt newStock = stock.change(productId, change);
        if (newStock.isEmpty() && !stock.exists(productId)) {
            throw new ProductNotFoundException(productId);
        }
        return newStock;
    }

    /** Checks the amount before any stock is touched. */
    private static void requireAtLeast1(int amount) {
        if (amount < 1) {
            throw new InvalidAmountException("The amount must be a whole number of 1 or more");
        }
    }
}
