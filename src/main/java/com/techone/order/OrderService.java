package com.techone.order;

import com.techone.user.User;
import java.util.List;

/** ORDER-01: places a customer's order, taking the stock it needs. */
public final class OrderService {

    private final OrderRepository orders;

    public OrderService(OrderRepository orders) {
        this.orders = orders;
    }

    /** Places an order for the customer and returns it. */
    public PlacedOrder placeOrder(User customer, List<RequestedLine> lines) {
        // Not written yet: the ORDER-01 tests fail until it is.
        return new PlacedOrder(0, customer.id(), OrderStatus.CREATED, List.of());
    }
}
