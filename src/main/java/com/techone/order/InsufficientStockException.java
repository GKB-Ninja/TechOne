package com.techone.order;

import java.util.List;

/**
 * ORDER-01: thrown when a product in the order doesn't have enough stock. The whole order is
 * rejected: no order is saved and no stock changes.
 */
public final class InsufficientStockException extends RuntimeException {

    private final long productId;
    private final List<ShortProduct> shortProducts;

    public InsufficientStockException(long productId) {
        super("Not enough stock for product " + productId);
        this.productId = productId;
        // CR-12 skeleton: only the first short product, without its name and stock.
        this.shortProducts = List.of(new ShortProduct(productId, null, 0));
    }

    /** CR-12: every short product in the order, by product id, with its name and stock. */
    public List<ShortProduct> shortProducts() {
        return shortProducts;
    }

    /** The product that is short. */
    public long productId() {
        return productId;
    }
}
