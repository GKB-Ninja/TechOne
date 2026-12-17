package com.techone.order;

/**
 * ORDER-01: thrown when a product in the order doesn't have enough stock. The whole order is
 * rejected: no order is saved and no stock changes.
 */
public final class InsufficientStockException extends RuntimeException {

    private final long productId;

    public InsufficientStockException(long productId) {
        super("Not enough stock for product " + productId);
        this.productId = productId;
    }

    /** The product that is short. */
    public long productId() {
        return productId;
    }
}
