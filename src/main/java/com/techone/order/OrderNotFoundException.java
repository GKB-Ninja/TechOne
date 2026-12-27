package com.techone.order;

/** ORDER-03: there is no order with this id. */
public final class OrderNotFoundException extends RuntimeException {

    public OrderNotFoundException(long orderId) {
        super("Order " + orderId + " doesn't exist");
    }
}
