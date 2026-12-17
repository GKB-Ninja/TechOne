package com.techone.order;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/** ORDER-01: what {@link OrderService} may do inside one database transaction. */
public interface OrderTransaction {

    /**
     * Takes the quantity out of the product's stock, but only if that much is left: one
     * conditional UPDATE (architecture note D1). Returns the product's price when the stock was
     * taken, or empty when there wasn't enough stock, and then the stock is unchanged.
     */
    Optional<BigDecimal> reserve(long productId, int quantity);

    /** Saves a new order with status Created and returns its id. */
    long save(long customerId, List<OrderLine> lines);
}
