package com.techone.order;

import java.util.List;
import java.util.function.Function;

/** An order database that can't be reached. */
final class DatabaseDownOrderRepository implements OrderRepository {

    @Override
    public <T> T inTransaction(Function<OrderTransaction, T> work) {
        throw new IllegalStateException("Could not reach the orders: connection refused");
    }

    @Override
    public List<CustomerOrder> ordersOf(long customerId) {
        throw new IllegalStateException("Could not reach the orders: connection refused");
    }
}
