package com.techone.order;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.techone.TestDatabase;
import com.techone.user.Role;
import com.techone.user.User;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * ORDER-02: {@link JdbcOrderRepository} against the real PostgreSQL database in CI, beyond
 * {@link LastUnitTest}. These are tests of behaviour ORDER-01 and ORDER-03 already have (their unit
 * tests use a fake); here the SQL and the transaction are checked.
 */
class JdbcOrderRepositoryTest {

    private static final Instant NOW = Instant.parse("2027-03-01T08:00:00Z");

    private static TestDatabase database;
    private static JdbcOrderRepository repository;
    private static OrderService orders;

    @BeforeAll
    static void connect() {
        database = TestDatabase.migrated();
        repository = new JdbcOrderRepository(database.url(), database.user(), database.password());
        orders = new OrderService(repository, new SimulatedPaymentGateway(), Clock.fixed(NOW, java.time.ZoneOffset.UTC));
    }

    private static long stockOf(long product) throws Exception {
        return database.queryLong("SELECT available_stock FROM product WHERE id = ?", product);
    }

    @Test
    @DisplayName("ORDER-02: a placed order is saved as Paid with its lines and prices, and the stock goes down")
    void placedOrderIsSaved() throws Exception {
        User customer = database.newUser(Role.CUSTOMER);
        long cable = database.newProduct(5);
        long mouse = database.newProduct(1);

        PlacedOrder placed = orders.placeOrder(customer,
                List.of(new RequestedLine(mouse, 1), new RequestedLine(cable, 2)));

        List<CustomerOrder> list = repository.ordersOf(customer.id());
        assertEquals(1, list.size());
        CustomerOrder saved = list.getFirst();
        assertEquals(placed.id(), saved.id());
        assertEquals(OrderStatus.PAID, saved.status());
        assertEquals(Optional.empty(), saved.deliveredAt());
        assertEquals(List.of(cable, mouse), saved.lines().stream().map(CustomerOrder.Line::productId).toList());
        assertEquals(List.of(2, 1), saved.lines().stream().map(CustomerOrder.Line::quantity).toList());
        assertEquals(0, new BigDecimal("10.00").compareTo(saved.lines().getFirst().unitPrice()));
        assertEquals(3, stockOf(cable));
        assertEquals(0, stockOf(mouse));
    }

    @Test
    @DisplayName("RETURN-06: each line of an order is read with its product's category (CH-1)")
    void linesAreReadWithTheirCategory() throws Exception {
        User customer = database.newUser(Role.CUSTOMER);
        long laptop = database.newProduct(5, "Laptops");
        long cable = database.newProduct(5);

        orders.placeOrder(customer, List.of(new RequestedLine(laptop, 1), new RequestedLine(cable, 1)));

        List<CustomerOrder.Line> lines = repository.ordersOf(customer.id()).getFirst().lines();
        assertEquals(List.of("Laptops", "Accessories"), lines.stream().map(CustomerOrder.Line::category).toList());
    }

    @Test
    @DisplayName("ORDER-02: an order with one short product is rolled back whole: no order, and no stock taken")
    void shortOrderIsRolledBack() throws Exception {
        User customer = database.newUser(Role.CUSTOMER);
        long plenty = database.newProduct(5);
        long short1 = database.newProduct(1);

        assertThrows(InsufficientStockException.class, () -> orders.placeOrder(customer,
                List.of(new RequestedLine(plenty, 2), new RequestedLine(short1, 2))));

        assertEquals(List.of(), repository.ordersOf(customer.id()));
        assertEquals(5, stockOf(plenty));
        assertEquals(1, stockOf(short1));
    }

    @Test
    @DisplayName("UI-01, CR-12: a refused order names every short product with its name and stock from the database")
    void shortProductsAreReadWithTheirNameAndStock() throws Exception {
        User customer = database.newUser(Role.CUSTOMER);
        long plenty = database.newProduct(5);
        long few = database.newProduct(1);
        long none = database.newProduct(0);

        InsufficientStockException refused = assertThrows(InsufficientStockException.class,
                () -> orders.placeOrder(customer, List.of(new RequestedLine(plenty, 2),
                        new RequestedLine(few, 2), new RequestedLine(none, 1))));

        assertEquals(List.of(new ShortProduct(few, nameOf(few), 1), new ShortProduct(none, nameOf(none), 0)),
                refused.shortProducts());
        assertEquals(5, stockOf(plenty));
    }

    @Test
    @DisplayName("UI-01, CR-12: a product on two lines is named once, with the stock it had before the order, from the database")
    void productOnTwoLinesIsReadOnceWithItsStockBeforeTheOrder() throws Exception {
        User customer = database.newUser(Role.CUSTOMER);
        long monitor = database.newProduct(5);

        InsufficientStockException refused = assertThrows(InsufficientStockException.class,
                () -> orders.placeOrder(customer, List.of(new RequestedLine(monitor, 4), new RequestedLine(monitor, 4))));

        assertEquals(List.of(new ShortProduct(monitor, nameOf(monitor), 5)), refused.shortProducts());
        assertEquals(5, stockOf(monitor));
    }

    private static String nameOf(long product) throws Exception {
        return database.queryString("SELECT name FROM product WHERE id = ?", product);
    }

    @Test
    @DisplayName("ORDER-02: shipping and delivering save the steps and the delivery time; a skipped step changes nothing")
    void stepsAreSaved() throws Exception {
        User customer = database.newUser(Role.CUSTOMER);
        long id = orders.placeOrder(customer, List.of(new RequestedLine(database.newProduct(1), 1))).id();

        assertThrows(InvalidOrderStepException.class, () -> orders.moveTo(id, OrderStatus.DELIVERED));
        assertEquals(OrderStatus.PAID, repository.ordersOf(customer.id()).getFirst().status());

        orders.moveTo(id, OrderStatus.SHIPPED);
        orders.moveTo(id, OrderStatus.DELIVERED);

        CustomerOrder delivered = repository.ordersOf(customer.id()).getFirst();
        assertEquals(OrderStatus.DELIVERED, delivered.status());
        assertEquals(Optional.of(NOW), delivered.deliveredAt());
        assertThrows(OrderNotFoundException.class, () -> orders.moveTo(-1, OrderStatus.SHIPPED));
    }

    @Test
    @DisplayName("ORDER-02: when the database can't be reached, both methods fail with IllegalStateException (503 at the API)")
    void unreachableDatabaseFails() {
        JdbcOrderRepository down = new JdbcOrderRepository("jdbc:postgresql://localhost:1/none", "none", "none");

        assertThrows(IllegalStateException.class, () -> down.ordersOf(1));
        assertThrows(IllegalStateException.class, () -> down.inTransaction(transaction -> true));
    }
}
