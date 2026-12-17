package com.techone.order;

import java.util.List;

/** ORDER-01: an order that was saved, with its lines. */
public record PlacedOrder(long id, long customerId, OrderStatus status, List<OrderLine> lines) {
}
