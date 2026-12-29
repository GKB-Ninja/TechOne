package com.techone.catalog;

/** INVENTORY-01: a subtraction would take the product's stock below 0. Nothing changed. */
public final class NotEnoughStockException extends RuntimeException {

    public NotEnoughStockException(long productId, int amount) {
        super("Product " + productId + " has fewer than " + amount + " in stock");
    }
}
