package com.techone.order;

import java.util.List;

/**
 * ORDER-01: thrown when a product in the order doesn't have enough stock. The whole order is
 * rejected: no order is saved and no stock changes. UI-01, CR-12: it names every short product
 * with how many are left (SR-7).
 */
public final class InsufficientStockException extends RuntimeException {

    private final List<ShortProduct> shortProducts;

    /** The order is refused because of these products, at least one. */
    public InsufficientStockException(List<ShortProduct> shortProducts) {
        super("Not enough stock");
        this.shortProducts = List.copyOf(shortProducts);
    }

    /** Every short product in the order, by product id, with its name and stock. */
    public List<ShortProduct> shortProducts() {
        return shortProducts;
    }
}
