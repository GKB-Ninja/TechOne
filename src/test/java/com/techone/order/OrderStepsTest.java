package com.techone.order;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * ORDER-03: an order moves Created, Paid, Shipped, Delivered, one step at a time.
 *
 * <p>The database is replaced with {@link FakeOrderRepository}, so these tests run without Docker.
 */
class OrderStepsTest {

    private static final long CUSTOMER = 7;
    private static final Instant NOW = Instant.parse("2027-03-01T09:00:00Z");

    private final FakeOrderRepository repository = new FakeOrderRepository();
    private final OrderService orders = new OrderService(
            repository, new SimulatedPaymentGateway(), Clock.fixed(NOW, ZoneOffset.UTC));

    @Test
    @DisplayName("ORDER-03: an order moves from Created to Paid, Shipped and Delivered")
    void orderMovesThroughEveryStep() {
        long order = repository.addOrder(CUSTOMER, OrderStatus.CREATED);

        orders.moveTo(order, OrderStatus.PAID);
        assertEquals(OrderStatus.PAID, repository.statusOf(order));

        orders.moveTo(order, OrderStatus.SHIPPED);
        assertEquals(OrderStatus.SHIPPED, repository.statusOf(order));

        orders.moveTo(order, OrderStatus.DELIVERED);
        assertEquals(OrderStatus.DELIVERED, repository.statusOf(order));
    }

    @Test
    @DisplayName("ORDER-03: skipping a step is rejected, and the status stays the same")
    void skippingAStepIsRejected() {
        assertRejected(OrderStatus.CREATED, OrderStatus.SHIPPED);
        assertRejected(OrderStatus.CREATED, OrderStatus.DELIVERED);
        assertRejected(OrderStatus.PAID, OrderStatus.DELIVERED);
    }

    @Test
    @DisplayName("ORDER-03: reversing or repeating a step is rejected, and the status stays the same")
    void reversingAStepIsRejected() {
        assertRejected(OrderStatus.PAID, OrderStatus.CREATED);
        assertRejected(OrderStatus.SHIPPED, OrderStatus.PAID);
        assertRejected(OrderStatus.DELIVERED, OrderStatus.SHIPPED);
        assertRejected(OrderStatus.DELIVERED, OrderStatus.DELIVERED);
    }

    @Test
    @DisplayName("ORDER-03: the delivery time is saved when the order is delivered, and not before")
    void deliveryTimeIsSavedOnDelivery() {
        long order = repository.addOrder(CUSTOMER, OrderStatus.PAID);

        orders.moveTo(order, OrderStatus.SHIPPED);
        assertEquals(Optional.empty(), repository.deliveryTimeOf(order));

        orders.moveTo(order, OrderStatus.DELIVERED);
        assertEquals(Optional.of(NOW), repository.deliveryTimeOf(order));
    }

    private void assertRejected(OrderStatus from, OrderStatus to) {
        long order = repository.addOrder(CUSTOMER, from);

        assertThrows(InvalidOrderStepException.class, () -> orders.moveTo(order, to));

        assertEquals(from, repository.statusOf(order));
    }
}
