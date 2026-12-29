package com.techone.catalog;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.techone.TestDatabase;
import com.techone.order.InsufficientStockException;
import com.techone.order.JdbcOrderRepository;
import com.techone.order.OrderService;
import com.techone.order.RequestedLine;
import com.techone.order.SimulatedPaymentGateway;
import com.techone.user.Role;
import com.techone.user.User;
import java.sql.SQLException;
import java.time.Clock;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;

/**
 * INVENTORY-01: staff change a product's stock in the real PostgreSQL database in CI, also at the
 * moment customers order the same product (SR-9, SR-10). These are tests of behaviour the card
 * already has (its unit tests use a fake); here the SQL is checked. Every test uses a new product.
 */
class StockChangeDatabaseTest {

    private static final String DONE = "done";
    private static final String NOT_ENOUGH_STOCK = "not enough stock";

    private static TestDatabase database;
    private static JdbcProductRepository products;
    private static InventoryService inventory;
    private static OrderService orders;
    private static User customer;
    private static ExecutorService people;

    @BeforeAll
    static void connect() throws SQLException {
        database = TestDatabase.migrated();
        products = new JdbcProductRepository(database.url(), database.user(), database.password());
        inventory = new InventoryService(products);
        orders = new OrderService(new JdbcOrderRepository(database.url(), database.user(), database.password()),
                new SimulatedPaymentGateway(), Clock.systemUTC());
        customer = database.newUser(Role.CUSTOMER);
        people = Executors.newCachedThreadPool();
    }

    @AfterAll
    static void stop() {
        if (people != null) {
            people.shutdownNow();
        }
    }

    @Test
    @DisplayName("INVENTORY-01: an addition and a subtraction are saved, and the catalogue shows the new stock")
    void changesAreSaved() throws Exception {
        long product = database.newProduct(3);

        assertEquals(13, inventory.add(product, 10));
        assertEquals(13, stockInCatalogue(product));
        assertEquals(0, inventory.subtract(product, 13));
        assertEquals(0, stockInCatalogue(product));
    }

    @Test
    @DisplayName("INVENTORY-01: a stock below 0 or too large to store is refused, and the stock stays the same")
    void impossibleStocksAreRefused() throws Exception {
        long product = database.newProduct(3);

        assertThrows(NotEnoughStockException.class, () -> inventory.subtract(product, 4));
        assertEquals(3, stockInCatalogue(product));

        assertEquals(Integer.MAX_VALUE, inventory.add(product, Integer.MAX_VALUE - 3));
        assertThrows(InvalidAmountException.class, () -> inventory.add(product, 1));
        assertEquals(Integer.MAX_VALUE, stockInCatalogue(product));
    }

    @Test
    @DisplayName("INVENTORY-01: a product that doesn't exist is refused")
    void unknownProductIsRefused() {
        assertThrows(ProductNotFoundException.class, () -> inventory.add(-1, 1));
        assertThrows(ProductNotFoundException.class, () -> inventory.subtract(-1, 1));
    }

    @Test
    @DisplayName("INVENTORY-01: when the database can't be reached, both methods fail with IllegalStateException (503 at the API)")
    void unreachableDatabaseFails() {
        JdbcProductRepository down = new JdbcProductRepository("jdbc:postgresql://localhost:1/none", "none", "none");

        assertThrows(IllegalStateException.class, () -> down.change(1, 1));
        assertThrows(IllegalStateException.class, () -> down.exists(1));
    }

    @RepeatedTest(value = 100, name = "run {currentRepetition} of {totalRepetitions}")
    @DisplayName("INVENTORY-01: the last unit is sold at the counter and ordered at once: only one gets it, and the stock ends at 0")
    void onlyOneGetsTheLastUnit() throws Exception {
        long product = database.newProduct(1);

        List<String> outcomes = atOnce(List.of(() -> sellAtTheCounter(product), () -> order(product)));

        assertEquals(List.of(DONE, NOT_ENOUGH_STOCK), outcomes.stream().sorted().toList());
        assertEquals(0, stockInCatalogue(product));
    }

    @RepeatedTest(value = 25, name = "run {currentRepetition} of {totalRepetitions}")
    @DisplayName("INVENTORY-01: 4 deliveries, 4 counter sales and 4 orders at once: every change counts")
    void noChangeIsLost() throws Exception {
        long product = database.newProduct(10);
        List<Callable<String>> changes = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            changes.add(() -> addDelivered(product, 5));
            changes.add(() -> sellAtTheCounter(product));
            changes.add(() -> order(product));
        }

        assertEquals(Collections.nCopies(12, DONE), atOnce(changes));
        assertEquals(10 + 4 * 5 - 4 - 4, stockInCatalogue(product));
    }

    private static String addDelivered(long product, int amount) {
        inventory.add(product, amount);
        return DONE;
    }

    private static String sellAtTheCounter(long product) {
        try {
            inventory.subtract(product, 1);
            return DONE;
        } catch (NotEnoughStockException e) {
            return NOT_ENOUGH_STOCK;
        }
    }

    private static String order(long product) {
        try {
            orders.placeOrder(customer, List.of(new RequestedLine(product, 1)));
            return DONE;
        } catch (InsufficientStockException e) {
            return NOT_ENOUGH_STOCK;
        }
    }

    /** Runs each change in its own thread. They wait for each other, so they start together. */
    private static List<String> atOnce(List<Callable<String>> changes) throws Exception {
        CyclicBarrier together = new CyclicBarrier(changes.size());
        List<Future<String>> running = new ArrayList<>();
        for (Callable<String> change : changes) {
            running.add(people.submit(() -> {
                together.await(10, TimeUnit.SECONDS);
                return change.call();
            }));
        }
        List<String> outcomes = new ArrayList<>();
        for (Future<String> change : running) {
            outcomes.add(change.get(30, TimeUnit.SECONDS));
        }
        return outcomes;
    }

    private static int stockInCatalogue(long product) {
        return new CatalogService(products).catalogue().stream()
                .filter(item -> item.id() == product)
                .findFirst()
                .orElseThrow()
                .availableStock();
    }
}
