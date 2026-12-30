package com.techone.order;

/**
 * UI-01, CR-12: a product an order asked for more of than the store has. A refused order names
 * each of them with how many are left (SR-7). A product that doesn't exist has no name and no
 * stock.
 */
public record ShortProduct(long productId, String name, int availableStock) {
}
