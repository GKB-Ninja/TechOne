package com.techone.returns;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.techone.TestDatabase;
import com.techone.order.JdbcOrderRepository;
import com.techone.order.OrderService;
import com.techone.order.RequestedLine;
import com.techone.order.SimulatedPaymentGateway;
import com.techone.user.Role;
import com.techone.user.User;
import java.sql.SQLException;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/**
 * RETURN-04: what staff do with a return, in the real PostgreSQL database in CI (SR-15, SR-16): a
 * good item goes back in stock once, also when several members of staff act on the same return at
 * the same moment. Every test uses a new customer and new products.
 */
class ReturnStepsDatabaseTest {

    private static final String DONE = "done";
    private static final String REFUSED = "refused";
    private static final Clock DAY_4 =
            Clock.fixed(Instant.parse("2027-03-05T09:00:00Z"), ReturnEligibility.STORE);

    private static TestDatabase database;
    private static JdbcReturnRepository repository;
    private static ReturnService returns;
    private static OrderService orders;
    private static User staff;
    private static ExecutorService people;

    private User customer;

    @BeforeAll
    static void connect() throws SQLException {
        database = TestDatabase.migrated();
        repository = new JdbcReturnRepository(database.url(), database.user(), database.password());
        returns = new ReturnService(repository, DAY_4);
        orders = new OrderService(new JdbcOrderRepository(database.url(), database.user(), database.password()),
                new SimulatedPaymentGateway(), DAY_4);
        staff = database.newUser(Role.STAFF);
        people = Executors.newCachedThreadPool();
    }

    @AfterAll
    static void stop() {
        if (people != null) {
            people.shutdownNow();
        }
    }

    @BeforeEach
    void newCustomer() throws SQLException {
        customer = database.newUser(Role.CUSTOMER);
    }

    /** The customer's request to return this many units of the product, delivered on day 0. Returns its id. */
    private long requestedReturn(long product, int quantity) throws SQLException {
        long order = database.insert("""
                INSERT INTO customer_order (customer_id, status, delivered_at)
                VALUES (?, 'DELIVERED', ?) RETURNING id
                """, customer.id(), Instant.parse("2027-03-01T08:00:00Z").atOffset(ZoneOffset.UTC));
        long line = database.insert("""
                INSERT INTO order_line (order_id, product_id, quantity, unit_price)
                VALUES (?, ?, ?, 10.00) RETURNING id
                """, order, product, quantity);
        return returns.requestReturn(customer, line).id();
    }

    private long approvedReturn(long product, int quantity) throws SQLException {
        long id = requestedReturn(product, quantity);
        returns.approve(staff, id);
        return id;
    }

    private static long stockOf(long product) throws SQLException {
        return database.queryLong("SELECT available_stock FROM product WHERE id = ?", product);
    }

    /** The customer's only return, as it is in the database now. */
    private TrackedReturn savedReturn() {
        List<TrackedReturn> list = repository.returnsOf(customer.id());
        assertEquals(1, list.size());
        return list.getFirst();
    }

    @Test
    @DisplayName("RETURN-04: stock 3, one unit back in good condition: the saved stock is 4 and the return is Restocked")
    void goodItemIsAddedToTheStock() throws Exception {
        long product = database.newProduct(3);

        returns.recordItem(staff, approvedReturn(product, 1), ItemOutcome.GOOD);

        assertEquals(4, stockOf(product));
        assertEquals(ReturnStatus.RESTOCKED, savedReturn().status());
    }

    @Test
    @DisplayName("RETURN-04: the whole line goes back to its own product, and no other product changes")
    void onlyTheReturnedProductChanges() throws Exception {
        long product = database.newProduct(3);
        long otherProduct = database.newProduct(3);

        returns.recordItem(staff, approvedReturn(product, 2), ItemOutcome.GOOD);

        assertEquals(5, stockOf(product));
        assertEquals(3, stockOf(otherProduct));
    }

    @ParameterizedTest(name = "{0}")
    @EnumSource(value = ItemOutcome.class, mode = EnumSource.Mode.EXCLUDE, names = "GOOD")
    @DisplayName("RETURN-04: any other outcome leaves the saved stock at 3 and closes the return with its reason")
    void otherOutcomesLeaveTheStock(ItemOutcome outcome) throws Exception {
        long product = database.newProduct(3);

        returns.recordItem(staff, approvedReturn(product, 1), outcome);

        assertEquals(3, stockOf(product));
        assertEquals(ReturnStatus.CLOSED, savedReturn().status());
        assertEquals(outcome.reason(), savedReturn().reason());
    }

    @Test
    @DisplayName("RETURN-04: when the work fails after the stock change, the stock and the status are rolled back together")
    void failedWorkAddsNothing() throws Exception {
        long product = database.newProduct(3);
        long id = approvedReturn(product, 1);

        assertThrows(IllegalStateException.class, () -> repository.inTransaction(transaction -> {
            transaction.changeStatus(id, ReturnStatus.APPROVED, ReturnStatus.RESTOCKED);
            transaction.addToStock(id);
            throw new IllegalStateException("the history could not be saved");
        }));

        assertEquals(3, stockOf(product));
        assertEquals(ReturnStatus.APPROVED, savedReturn().status());
    }

    @RepeatedTest(value = 100, name = "run {currentRepetition} of {totalRepetitions}")
    @DisplayName("RETURN-04: 8 staff record the same return as good at once: one succeeds, and the stock goes from 3 to 4")
    void stockIsAddedOnceWhenRecordedAtOnce() throws Exception {
        long product = database.newProduct(3);
        long id = approvedReturn(product, 1);

        List<String> outcomes = atOnce(Collections.nCopies(8,
                () -> step(() -> returns.recordItem(staff, id, ItemOutcome.GOOD))));

        assertEquals(1, Collections.frequency(outcomes, DONE));
        assertEquals(7, Collections.frequency(outcomes, REFUSED));
        assertEquals(4, stockOf(product));
        assertEquals(3, savedReturn().changes().size());
    }

    @RepeatedTest(value = 25, name = "run {currentRepetition} of {totalRepetitions}")
    @DisplayName("RETURN-04: an item goes back in stock while a customer orders the same product: both changes count")
    void restockAndOrderAtOnceBothCount() throws Exception {
        long product = database.newProduct(1);
        long id = approvedReturn(product, 1);

        List<String> outcomes = atOnce(List.of(
                () -> step(() -> returns.recordItem(staff, id, ItemOutcome.GOOD)),
                () -> step(() -> orders.placeOrder(customer, List.of(new RequestedLine(product, 1))))));

        assertEquals(List.of(DONE, DONE), outcomes);
        assertEquals(1, stockOf(product));
    }

    @RepeatedTest(value = 25, name = "run {currentRepetition} of {totalRepetitions}")
    @DisplayName("RETURN-03: 4 staff approve and 4 reject the same return at once: only one decision is saved")
    void onlyOneDecisionIsSaved() throws Exception {
        long id = requestedReturn(database.newProduct(3), 1);
        List<Callable<String>> decisions = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            decisions.add(() -> step(() -> returns.approve(staff, id)));
            decisions.add(() -> step(() -> returns.reject(staff, id, "Requested by mistake")));
        }

        List<String> outcomes = atOnce(decisions);

        assertEquals(1, Collections.frequency(outcomes, DONE));
        assertEquals(7, Collections.frequency(outcomes, REFUSED));
        TrackedReturn decided = savedReturn();
        assertEquals(2, decided.changes().size());
        assertEquals(Optional.of(ReturnStatus.REQUESTED), decided.changes().getLast().from());
        assertEquals(decided.status(), decided.changes().getLast().to());
    }

    private static String step(Runnable step) {
        try {
            step.run();
            return DONE;
        } catch (InvalidReturnStepException e) {
            return REFUSED;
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
}
