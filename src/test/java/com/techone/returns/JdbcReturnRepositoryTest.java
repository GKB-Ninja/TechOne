package com.techone.returns;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.techone.TestDatabase;
import com.techone.order.OrderStatus;
import com.techone.user.Role;
import com.techone.user.User;
import java.time.Clock;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * ORDER-02: {@link JdbcReturnRepository} against the real PostgreSQL database in CI. These are
 * tests of behaviour RETURN-01 and RETURN-05 already have (their unit tests use a fake); here the
 * SQL, the UNIQUE constraint and the transactions are checked.
 */
class JdbcReturnRepositoryTest {

    private static final Instant NOW = Instant.parse("2027-03-05T09:00:00Z");
    private static final Instant DELIVERED = Instant.parse("2027-03-01T08:00:00Z");

    private static TestDatabase database;
    private static JdbcReturnRepository repository;
    private static ReturnService service;

    private User customer;
    private User staff;
    private long product;

    @BeforeAll
    static void connect() {
        database = TestDatabase.migrated();
        repository = new JdbcReturnRepository(database.url(), database.user(), database.password());
        service = new ReturnService(repository, Clock.fixed(NOW, ReturnEligibility.STORE));
    }

    @BeforeEach
    void newAccountsAndProduct() throws Exception {
        customer = database.newUser(Role.CUSTOMER);
        staff = database.newUser(Role.STAFF);
        product = database.newProduct(5);
    }

    /** A new order of this customer with one line of the product, and returns the line's id. */
    private long orderLine(OrderStatus status, Instant deliveredAt) throws Exception {
        return orderLine(status, deliveredAt, product);
    }

    /** RETURN-06: the same, with a line of this product. */
    private long orderLine(OrderStatus status, Instant deliveredAt, long product) throws Exception {
        long order = database.insert(
                "INSERT INTO customer_order (customer_id, status, delivered_at) VALUES (?, ?, ?) RETURNING id",
                customer.id(), status.name(), deliveredAt == null ? null : deliveredAt.atOffset(ZoneOffset.UTC));
        return database.insert("""
                INSERT INTO order_line (order_id, product_id, quantity, unit_price)
                VALUES (?, ?, 2, 10.00) RETURNING id
                """, order, product);
    }

    @Test
    @DisplayName("ORDER-02: an order line is read with its customer, the order's status and the delivery time")
    void lineIsReadWithItsOrder() throws Exception {
        long delivered = orderLine(OrderStatus.DELIVERED, DELIVERED);
        long shipped = orderLine(OrderStatus.SHIPPED, null);

        assertEquals(Optional.of(new ReturnableLine(delivered, customer.id(), OrderStatus.DELIVERED,
                Optional.of(DELIVERED), "Accessories")), repository.findLine(delivered));
        assertEquals(Optional.empty(), repository.findLine(shipped).orElseThrow().deliveredAt());
        assertEquals(Optional.empty(), repository.findLine(-1));
    }

    @Test
    @DisplayName("RETURN-06: an order line is read with its product's category, which decides its return window (CH-1)")
    void lineIsReadWithItsProductsCategory() throws Exception {
        long laptop = orderLine(OrderStatus.DELIVERED, DELIVERED, database.newProduct(5, "Laptops"));
        long display = orderLine(OrderStatus.DELIVERED, DELIVERED, database.newProduct(5, "Displays"));

        assertEquals("Laptops", repository.findLine(laptop).orElseThrow().category());
        assertEquals("Displays", repository.findLine(display).orElseThrow().category());
    }

    @Test
    @DisplayName("ORDER-02: a request is saved with its first change and shows in the customer's list")
    void requestIsSavedWithItsFirstChange() throws Exception {
        long line = orderLine(OrderStatus.DELIVERED, DELIVERED);
        assertFalse(repository.hasRequest(line));

        ReturnRequest request = service.requestReturn(customer, line);

        assertTrue(repository.hasRequest(line));
        List<TrackedReturn> list = repository.returnsOf(customer.id());
        assertEquals(1, list.size());
        TrackedReturn saved = list.getFirst();
        assertEquals(request.id(), saved.id());
        assertEquals(new ReturnedItem(saved.item().orderId(), line, product, saved.item().productName(), 2),
                saved.item());
        assertTrue(saved.item().productName().startsWith("Test product "));
        assertEquals(List.of(new ReturnStatusChange(Optional.empty(), ReturnStatus.REQUESTED, NOW, customer.id(),
                Optional.empty())), saved.changes());
    }

    @Test
    @DisplayName("ORDER-02: the UNIQUE constraint refuses a second request for a line, and nothing of it is saved")
    void uniqueConstraintRefusesASecondRequest() throws Exception {
        long line = orderLine(OrderStatus.DELIVERED, DELIVERED);
        service.requestReturn(customer, line);

        // Straight to the database, past the service's own check, as when two requests arrive at once.
        ReturnRefusedException refused = assertThrows(ReturnRefusedException.class,
                () -> repository.inTransaction(transaction -> transaction.save(line, customer.id(), NOW)));

        assertEquals(ReturnRefusedException.Reason.ALREADY_REQUESTED, refused.reason());
        assertEquals(1, database.queryLong("SELECT count(*) FROM return_request WHERE order_line_id = ?", line));
    }

    @Test
    @DisplayName("ORDER-02: each step changes the status and adds a change with its user and reason")
    void stepsAreSavedInTheHistory() throws Exception {
        long line = orderLine(OrderStatus.DELIVERED, DELIVERED);
        long id = service.requestReturn(customer, line).id();
        assertTrue(repository.withStatus(ReturnStatus.REQUESTED).stream().anyMatch(r -> r.id() == id));

        service.moveTo(staff, id, ReturnStatus.APPROVED);
        service.moveTo(staff, id, ReturnStatus.CLOSED, Optional.of("Never received"));

        TrackedReturn closed = repository.returnsOf(customer.id()).getFirst();
        assertEquals(ReturnStatus.CLOSED, closed.status());
        assertEquals(List.of(
                new ReturnStatusChange(Optional.empty(), ReturnStatus.REQUESTED, NOW, customer.id(), Optional.empty()),
                new ReturnStatusChange(Optional.of(ReturnStatus.REQUESTED), ReturnStatus.APPROVED, NOW, staff.id(),
                        Optional.empty()),
                new ReturnStatusChange(Optional.of(ReturnStatus.APPROVED), ReturnStatus.CLOSED, NOW, staff.id(),
                        Optional.of("Never received"))), closed.changes());
        assertTrue(repository.withStatus(ReturnStatus.REQUESTED).stream().noneMatch(r -> r.id() == id));
        assertTrue(repository.withStatus(ReturnStatus.CLOSED).stream().anyMatch(r -> r.id() == id));
    }

    @Test
    @DisplayName("ORDER-02: a step that isn't in the state diagram changes nothing, and an unknown return is not found")
    void wrongStepChangesNothing() throws Exception {
        long id = service.requestReturn(customer, orderLine(OrderStatus.DELIVERED, DELIVERED)).id();

        assertThrows(InvalidReturnStepException.class, () -> service.moveTo(staff, id, ReturnStatus.RESTOCKED));
        assertThrows(ReturnNotFoundException.class, () -> service.moveTo(staff, -1, ReturnStatus.APPROVED));

        TrackedReturn unchanged = repository.returnsOf(customer.id()).getFirst();
        assertEquals(ReturnStatus.REQUESTED, unchanged.status());
        assertEquals(1, unchanged.changes().size());
    }

    @Test
    @DisplayName("ORDER-02: when the work in a transaction fails, the request saved in it is rolled back")
    void failedWorkIsRolledBack() throws Exception {
        long line = orderLine(OrderStatus.DELIVERED, DELIVERED);

        assertThrows(IllegalStateException.class, () -> repository.inTransaction(transaction -> {
            transaction.save(line, customer.id(), NOW);
            throw new IllegalStateException("the history could not be saved");
        }));

        assertFalse(repository.hasRequest(line));
    }

    @Test
    @DisplayName("ORDER-02: when the database can't be reached, every method fails with IllegalStateException (503 at the API)")
    void unreachableDatabaseFails() {
        JdbcReturnRepository down = new JdbcReturnRepository("jdbc:postgresql://localhost:1/none", "none", "none");

        assertThrows(IllegalStateException.class, () -> down.findLine(1));
        assertThrows(IllegalStateException.class, () -> down.hasRequest(1));
        assertThrows(IllegalStateException.class, () -> down.returnsOf(1));
        assertThrows(IllegalStateException.class, () -> down.withStatus(ReturnStatus.REQUESTED));
        assertThrows(IllegalStateException.class, () -> down.inTransaction(transaction -> true));
    }

    @Test
    @DisplayName("ORDER-02: a time saved in the database comes back as the same instant")
    void timesKeepTheirInstant() throws Exception {
        Instant delivered = OffsetDateTime.parse("2027-02-28T23:30:00+03:00").toInstant().truncatedTo(ChronoUnit.MICROS);
        long line = orderLine(OrderStatus.DELIVERED, delivered);

        assertEquals(Optional.of(delivered), repository.findLine(line).orElseThrow().deliveredAt());
    }
}
