package com.techone.order;

/** ORDER-01, ORDER-03: the status of an order. An order goes through these steps in this order. */
public enum OrderStatus {
    CREATED,
    PAID,
    SHIPPED,
    DELIVERED
}
