package com.techone.order;

import java.util.Optional;

/** ORDER-01, ORDER-03: the status of an order. An order goes through these steps in this order. */
public enum OrderStatus {
    CREATED,
    PAID,
    SHIPPED,
    DELIVERED;

    /** The status an order must have right before this one, or empty for the first status. */
    public Optional<OrderStatus> previous() {
        return ordinal() == 0 ? Optional.empty() : Optional.of(values()[ordinal() - 1]);
    }
}
