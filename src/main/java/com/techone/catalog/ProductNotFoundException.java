package com.techone.catalog;

/** INVENTORY-01: there is no product with this id. */
public final class ProductNotFoundException extends RuntimeException {

    public ProductNotFoundException(long productId) {
        super("Product " + productId + " doesn't exist");
    }
}
