package com.techone.order;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.techone.user.Role;
import com.techone.user.User;
import java.math.BigDecimal;
import java.time.Clock;
import java.util.ArrayList;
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
    private final List<BigDecimal> charged = new ArrayList<>();
    private final OrderService orders = new OrderService(
            repository, (orderId, total) -> charged.add(total), Clock.systemUTC());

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
        assertEquals(List.of(new OrderLine(PRODUCT_A, 3, new BigDecimal("24.50"))), order.lines());
        assertEquals(2, repository.stockOf(PRODUCT_A));
    }

    @Test
    @DisplayName("ORDER-03: placing an order charges its total once, and the order becomes Paid")
    void placedOrderIsPaid() {
        PlacedOrder order = orders.placeOrder(customer, List.of(
                new RequestedLine(PRODUCT_A, 2),
                new RequestedLine(PRODUCT_B, 1)));

        // 2 x 24.50 + 1 x 9.90
        assertEquals(List.of(new BigDecimal("58.90")), charged);
        assertEquals(OrderStatus.PAID, order.status());
        assertEquals(OrderStatus.PAID, repository.statusOf(order.id()));
    }

    @Test
    @DisplayName("ORDER-03: an order that is short on stock is never charged")
    void rejectedOrderIsNotCharged() {
        assertThrows(InsufficientStockException.class,
                () -> orders.placeOrder(customer, List.of(new RequestedLine(PRODUCT_A, 6))));

        assertEquals(List.of(), charged);
    }

    @Test
    @DisplayName("ORDER-03: if the order can't be marked Paid, nothing is left behind: no order, no stock change, no charge")
    void failedPaidStepLeavesNothingBehind() {
        repository.failOnStatusChange();

        assertThrows(IllegalStateException.class,
                () -> orders.placeOrder(customer, List.of(new RequestedLine(PRODUCT_A, 3))));

        assertEquals(5, repository.stockOf(PRODUCT_A));
        assertEquals(List.of(), repository.savedOrders());
        assertEquals(List.of(), charged);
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
    @DisplayName("ORDER-01: lines are reserved in productId order, so two orders for the same products can't lock each other")
    void linesAreReservedInProductIdOrder() {
        // In PostgreSQL each reserved product stays locked until the order's transaction ends. If one
        // order locks A then B and another locks B then A, they wait for each other. In the same order
        // for every order, the second one only waits for the first.
        orders.placeOrder(customer, List.of(
                new RequestedLine(PRODUCT_B, 1),
                new RequestedLine(PRODUCT_A, 2)));

        assertEquals(List.of(PRODUCT_A, PRODUCT_B), repository.reservationOrder());
    }

    @Test
    @DisplayName("ORDER-01: ordering 6 of a product with stock 5 is rejected, no order is created and stock stays 5")
    void ordering6Of5IsRejected() {
        InsufficientStockException refused = assertThrows(InsufficientStockException.class,
                () -> orders.placeOrder(customer, List.of(new RequestedLine(PRODUCT_A, 6))));

        assertEquals(List.of(PRODUCT_A), idsOf(refused));
        assertNothingChanged();
    }

    @Test
    @DisplayName("ORDER-01: ordering a product with stock 0 is rejected the same way")
    void productWithNoStockIsRejected() {
        InsufficientStockException refused = assertThrows(InsufficientStockException.class,
                () -> orders.placeOrder(customer, List.of(new RequestedLine(PRODUCT_C, 1))));

        assertEquals(List.of(PRODUCT_C), idsOf(refused));
        assertNothingChanged();
    }

    private static List<Long> idsOf(InsufficientStockException refused) {
        return refused.shortProducts().stream().map(ShortProduct::productId).toList();
    }

    @Test
    @DisplayName("UI-01, CR-12: an order with two short products is rejected whole and names both, with how many are left")
    void everyShortProductIsNamedWithItsStock() {
        InsufficientStockException refused = assertThrows(InsufficientStockException.class,
                () -> orders.placeOrder(customer, List.of(
                        new RequestedLine(PRODUCT_A, 6),
                        new RequestedLine(PRODUCT_B, 1),
                        new RequestedLine(PRODUCT_C, 1))));

        assertEquals(List.of(
                new ShortProduct(PRODUCT_A, "Product 1", 5),
                new ShortProduct(PRODUCT_C, "Product 3", 0)), refused.shortProducts());
        assertNothingChanged();
    }

    @Test
    @DisplayName("UI-01, CR-12: a product on two lines is named once, with the stock it had before the order (4 + 4 of 5 leaves 5)")
    void productOnTwoLinesIsNamedOnceWithItsStockBeforeTheOrder() {
        InsufficientStockException refused = assertThrows(InsufficientStockException.class,
                () -> orders.placeOrder(customer, List.of(
                        new RequestedLine(PRODUCT_A, 4),
                        new RequestedLine(PRODUCT_A, 4))));

        assertEquals(List.of(new ShortProduct(PRODUCT_A, "Product 1", 5)), refused.shortProducts());
        assertNothingChanged();
    }

    @Test
    @DisplayName("UI-01, CR-12: a product short on both of its lines is named once (6 + 7 of 5)")
    void productShortOnTwoLinesIsNamedOnce() {
        InsufficientStockException refused = assertThrows(InsufficientStockException.class,
                () -> orders.placeOrder(customer, List.of(
                        new RequestedLine(PRODUCT_A, 6),
                        new RequestedLine(PRODUCT_A, 7))));

        assertEquals(List.of(new ShortProduct(PRODUCT_A, "Product 1", 5)), refused.shortProducts());
        assertNothingChanged();
    }

    @Test
    @DisplayName("UI-01, CR-12: a product that doesn't exist is named by its id, with no name and no stock")
    void unknownProductIsListedWithoutNameOrStock() {
        InsufficientStockException refused = assertThrows(InsufficientStockException.class,
                () -> orders.placeOrder(customer, List.of(
                        new RequestedLine(PRODUCT_A, 6),
                        new RequestedLine(999, 1))));

        assertEquals(List.of(
                new ShortProduct(PRODUCT_A, "Product 1", 5),
                new ShortProduct(999, null, 0)), refused.shortProducts());
        assertNothingChanged();
    }

    @Test
    @DisplayName("ORDER-01: a quantity of 0 is rejected, no order is created, and the stock stays the same")
    void quantity0IsRejected() {
        assertThrows(InvalidOrderException.class,
                () -> orders.placeOrder(customer, List.of(new RequestedLine(PRODUCT_A, 0))));

        assertNothingChanged();
    }

    @Test
    @DisplayName("ORDER-01: a negative quantity is rejected, no order is created, and the stock stays the same")
    void negativeQuantityIsRejected() {
        assertThrows(InvalidOrderException.class, () -> orders.placeOrder(customer, List.of(
                new RequestedLine(PRODUCT_A, 2),
                new RequestedLine(PRODUCT_B, -1))));

        assertNothingChanged();
    }

    @Test
    @DisplayName("ORDER-01: an order with no products is rejected and nothing is saved")
    void emptyOrderIsRejected() {
        assertThrows(InvalidOrderException.class, () -> orders.placeOrder(customer, List.of()));

        assertNothingChanged();
    }

    /** A rejected order leaves everything as it was: no order is saved and no stock changes. */
    private void assertNothingChanged() {
        assertTrue(repository.savedOrders().isEmpty());
        assertEquals(5, repository.stockOf(PRODUCT_A));
        assertEquals(3, repository.stockOf(PRODUCT_B));
        assertEquals(0, repository.stockOf(PRODUCT_C));
    }
}
