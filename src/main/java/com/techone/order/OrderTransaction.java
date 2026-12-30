package com.techone.order;

import java.math.BigDecimal;
import java.time.Instant;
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

    /**
     * UI-01, CR-12: the product's name and how many are left, for the answer to a refused order.
     * A product that doesn't exist has no name and no stock.
     */
    ShortProduct shortProduct(long productId);

    /** Saves a new order with status Created and returns its id. */
    long save(long customerId, List<OrderLine> lines);

    /**
     * Changes the order's status, but only if it is {@code from} now: one conditional UPDATE, so
     * two requests can't both make the same step (ORDER-03). Returns whether the status changed.
     */
    boolean changeStatus(long orderId, OrderStatus from, OrderStatus to);

    /** Whether there is an order with this id (ORDER-03). */
    boolean exists(long orderId);

    /** Saves when the order was delivered (ORDER-03). */
    void saveDeliveryTime(long orderId, Instant deliveredAt);
}
