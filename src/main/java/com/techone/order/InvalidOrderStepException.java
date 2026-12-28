package com.techone.order;

/** ORDER-03: an order can't move to this status, because that would skip or reverse a step. */
public final class InvalidOrderStepException extends RuntimeException {

    public InvalidOrderStepException(long orderId, OrderStatus to) {
        super("Order " + orderId + " can't move to " + to + " now");
    }
}
