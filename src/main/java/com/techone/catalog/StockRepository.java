package com.techone.catalog;

import java.util.OptionalInt;

/** INVENTORY-01: changes a product's stock in the database. Tests replace it with a fake. */
public interface StockRepository {

    /**
     * Adds the change to the product's stock; a negative change lowers it. This is one conditional
     * UPDATE (architecture note D1): the stock only changes if the new stock is 0 or more and not
     * too large to store. Returns the new stock, or empty when nothing changed.
     */
    OptionalInt change(long productId, int change);

    /** Whether there is a product with this id. */
    boolean exists(long productId);
}
