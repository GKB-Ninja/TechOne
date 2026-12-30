package com.techone.order;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.techone.TestDatabase;
import com.techone.user.Role;
import com.techone.user.User;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Clock;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.RepetitionInfo;

/**
 * ORDER-02: two customers order the last unit of a product at the same moment, against the real
 * PostgreSQL database (SR-8, NFR-3). Each of the 100 runs uses a new product with one unit in
 * stock. Both orders wait at a barrier and are sent together.
 */
class LastUnitTest {

    private static final String PLACED = "placed";
    private static final String NOT_ENOUGH_STOCK = "not enough stock";

    private static TestDatabase database;
    private static OrderService orders;
    private static User firstCustomer;
    private static User secondCustomer;
    private static ExecutorService customers;

    @BeforeAll
    static void connect() throws SQLException {
        database = TestDatabase.migrated();
        orders = new OrderService(new JdbcOrderRepository(database.url(), database.user(), database.password()),
                new SimulatedPaymentGateway(), Clock.systemUTC());
        firstCustomer = customer("customer1@techone.test");
        secondCustomer = customer("customer2@techone.test");
        customers = Executors.newFixedThreadPool(2);
    }

    @AfterAll
    static void stop() {
        if (customers != null) {
            customers.shutdownNow();
        }
    }

    @RepeatedTest(value = 100, name = "run {currentRepetition} of {totalRepetitions}")
    @DisplayName("ORDER-02: two orders for the last unit at once: one is placed, the other gets not enough stock, and the stock ends at 0")
    void twoOrdersForTheLastUnit(RepetitionInfo run) throws Exception {
        long product = newProductWithOneUnit(run.getCurrentRepetition());
        CyclicBarrier together = new CyclicBarrier(2);

        Future<String> first = customers.submit(() -> order(firstCustomer, product, together));
        Future<String> second = customers.submit(() -> order(secondCustomer, product, together));
        List<String> outcomes = Stream.of(first.get(30, TimeUnit.SECONDS), second.get(30, TimeUnit.SECONDS))
                .sorted()
                .toList();

        assertEquals(List.of(NOT_ENOUGH_STOCK, PLACED), outcomes);
        assertEquals(0, stockOf(product));
        assertEquals(1, orderLinesFor(product));
    }

    /** Places an order for one unit once both customers are ready, and says how it ended. */
    private static String order(User customer, long product, CyclicBarrier together) throws Exception {
        together.await(10, TimeUnit.SECONDS);
        try {
            orders.placeOrder(customer, List.of(new RequestedLine(product, 1)));
            return PLACED;
        } catch (InsufficientStockException e) {
            List<Long> shortIds = e.shortProducts().stream().map(ShortProduct::productId).toList();
            return shortIds.equals(List.of(product)) ? NOT_ENOUGH_STOCK
                    : "not enough stock of products " + shortIds;
        } catch (RuntimeException e) {
            return e.getClass().getSimpleName() + ": " + e.getMessage();
        }
    }

    private static User customer(String email) throws SQLException {
        try (Connection connection = database.connect();
                PreparedStatement statement = connection.prepareStatement("SELECT id FROM app_user WHERE email = ?")) {
            statement.setString(1, email);
            try (ResultSet rows = statement.executeQuery()) {
                rows.next();
                return new User(rows.getLong("id"), email, Role.CUSTOMER);
            }
        }
    }

    private static long newProductWithOneUnit(int run) throws SQLException {
        try (Connection connection = database.connect();
                PreparedStatement statement = connection.prepareStatement("""
                        INSERT INTO product (name, category_id, price, available_stock)
                        SELECT ?, id, 10.00, 1 FROM category WHERE name = 'Accessories'
                        RETURNING id
                        """)) {
            statement.setString(1, "ORDER-02 last unit, run " + run + ", " + UUID.randomUUID());
            try (ResultSet rows = statement.executeQuery()) {
                rows.next();
                return rows.getLong("id");
            }
        }
    }

    private static int stockOf(long product) throws SQLException {
        return count("SELECT available_stock FROM product WHERE id = ?", product);
    }

    private static int orderLinesFor(long product) throws SQLException {
        return count("SELECT count(*) FROM order_line WHERE product_id = ?", product);
    }

    private static int count(String query, long product) throws SQLException {
        try (Connection connection = database.connect();
                PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setLong(1, product);
            try (ResultSet rows = statement.executeQuery()) {
                rows.next();
                return rows.getInt(1);
            }
        }
    }
}
