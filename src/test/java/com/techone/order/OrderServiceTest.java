package com.techone.order;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.techone.user.Role;
import com.techone.user.User;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * ORDER-01: a customer orders one or more products that are in stock. The examples are the
 * card's: product A has stock 5, product B has stock 3, and product C has none (the card's
 * "product B (stock 0)" in the short-product example).
 *
 * <p>The database is replaced with {@link FakeOrderRepository}, so these tests run without Docker.
 */
class OrderServiceTest {

    private static final long PRODUCT_A = 1;
    private static final long PRODUCT_B = 2;
    private static final long PRODUCT_C = 3;

    private final User customer = new User(7, "customer1@techone.test", Role.CUSTOMER);
    private final FakeOrderRepository repository = new FakeOrderRepository();
    private final OrderService orders = new OrderService(repository);

    @BeforeEach
    void addProducts() {
        repository.addProduct(PRODUCT_A, "24.50", 5);
        repository.addProduct(PRODUCT_B, "9.90", 3);
        repository.addProduct(PRODUCT_C, "189.00", 0);
    }

    @Test
    @DisplayName("ORDER-01: ordering 3 of a product with stock 5 creates the order, and stock becomes 2")
    void ordering3Of5LeavesStock2() {
        PlacedOrder order = orders.placeOrder(customer, List.of(new RequestedLine(PRODUCT_A, 3)));

        assertEquals(List.of(order), repository.savedOrders());
        assertEquals(customer.id(), order.customerId());
        assertEquals(OrderStatus.CREATED, order.status());
        assertEquals(List.of(new OrderLine(PRODUCT_A, 3, new BigDecimal("24.50"))), order.lines());
        assertEquals(2, repository.stockOf(PRODUCT_A));
    }

    @Test
    @DisplayName("ORDER-01: ordering 5 of a product with stock 5 creates the order, and stock becomes 0")
    void ordering5Of5LeavesStock0() {
        orders.placeOrder(customer, List.of(new RequestedLine(PRODUCT_A, 5)));

        assertEquals(1, repository.savedOrders().size());
        assertEquals(0, repository.stockOf(PRODUCT_A));
    }

    @Test
    @DisplayName("ORDER-01: ordering 2 of A (stock 5) and 1 of B (stock 3) creates one order, and the stocks become 3 and 2")
    void severalProductsMakeOneOrder() {
        PlacedOrder order = orders.placeOrder(customer, List.of(
                new RequestedLine(PRODUCT_A, 2),
                new RequestedLine(PRODUCT_B, 1)));

        assertEquals(List.of(order), repository.savedOrders());
        assertEquals(2, order.lines().size());
        assertEquals(3, repository.stockOf(PRODUCT_A));
        assertEquals(2, repository.stockOf(PRODUCT_B));
    }

    @Test
    @DisplayName("ORDER-01: ordering 6 of a product with stock 5 is rejected, no order is created and stock stays 5")
    void ordering6Of5IsRejected() {
        InsufficientStockException refused = assertThrows(InsufficientStockException.class,
                () -> orders.placeOrder(customer, List.of(new RequestedLine(PRODUCT_A, 6))));

        assertEquals(PRODUCT_A, refused.productId());
        assertTrue(repository.savedOrders().isEmpty());
        assertEquals(5, repository.stockOf(PRODUCT_A));
    }

    @Test
    @DisplayName("ORDER-01: ordering a product with stock 0 is rejected the same way")
    void productWithNoStockIsRejected() {
        InsufficientStockException refused = assertThrows(InsufficientStockException.class,
                () -> orders.placeOrder(customer, List.of(new RequestedLine(PRODUCT_C, 1))));

        assertEquals(PRODUCT_C, refused.productId());
        assertTrue(repository.savedOrders().isEmpty());
        assertEquals(0, repository.stockOf(PRODUCT_C));
    }

    @Test
    @DisplayName("ORDER-01: if one product is short, the whole order is rejected, the answer names it, and no stock changes")
    void shortProductRejectsTheWholeOrder() {
        InsufficientStockException refused = assertThrows(InsufficientStockException.class,
                () -> orders.placeOrder(customer, List.of(
                        new RequestedLine(PRODUCT_A, 2),
                        new RequestedLine(PRODUCT_C, 1))));

        assertEquals(PRODUCT_C, refused.productId());
        assertTrue(repository.savedOrders().isEmpty());
        assertEquals(5, repository.stockOf(PRODUCT_A));
        assertEquals(0, repository.stockOf(PRODUCT_C));
    }

    @Test
    @DisplayName("ORDER-01: a quantity of 0 is rejected, no order is created, and the stock stays the same")
    void quantity0IsRejected() {
        assertThrows(InvalidOrderException.class,
                () -> orders.placeOrder(customer, List.of(new RequestedLine(PRODUCT_A, 0))));

        assertTrue(repository.savedOrders().isEmpty());
        assertEquals(5, repository.stockOf(PRODUCT_A));
    }

    @Test
    @DisplayName("ORDER-01: a negative quantity is rejected, no order is created, and the stock stays the same")
    void negativeQuantityIsRejected() {
        assertThrows(InvalidOrderException.class, () -> orders.placeOrder(customer, List.of(
                new RequestedLine(PRODUCT_A, 2),
                new RequestedLine(PRODUCT_B, -1))));

        assertTrue(repository.savedOrders().isEmpty());
        assertEquals(5, repository.stockOf(PRODUCT_A));
        assertEquals(3, repository.stockOf(PRODUCT_B));
    }

    @Test
    @DisplayName("ORDER-01: an order with no products is rejected and nothing is saved")
    void emptyOrderIsRejected() {
        assertThrows(InvalidOrderException.class, () -> orders.placeOrder(customer, List.of()));

        assertTrue(repository.savedOrders().isEmpty());
    }
}
