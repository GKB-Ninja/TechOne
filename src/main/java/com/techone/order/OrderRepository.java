package com.techone.order;

import java.util.List;
import java.util.function.Function;

/** ORDER-01: stores orders and the stock they take. Tests replace it with a fake. */
public interface OrderRepository {

    /**
     * Runs the work in one transaction. If the work throws, everything it did is rolled back:
     * no order is saved and no stock is taken.
     */
    <T> T inTransaction(Function<OrderTransaction, T> work);

    /** This customer's orders with their lines, oldest first (ORDER-03). */
    List<CustomerOrder> ordersOf(long customerId);
}
