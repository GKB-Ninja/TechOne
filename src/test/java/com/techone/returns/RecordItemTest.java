package com.techone.returns;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.techone.user.Role;
import com.techone.user.User;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

/**
 * RETURN-04: staff record what happened to the item of an approved return (SR-16, form FS-2). Only
 * an item in good condition goes back in stock, and a return never adds stock twice. Who may record
 * it is checked before this, by {@link com.techone.user.StaffOnly}.
 *
 * <p>The database is replaced with {@link FakeReturnRepository}. In every test the product has 3
 * units in stock.
 */
class RecordItemTest {

    private static final long LINE = 11;
    private static final long MONITOR = 5;
    private static final User CUSTOMER = new User(7, "customer1@techone.test", Role.CUSTOMER);
    private static final User STAFF = new User(2, "staff1@techone.test", Role.STAFF);
    private static final Instant DELIVERED = Instant.parse("2027-03-01T08:00:00Z");
    private static final Instant NOW = Instant.parse("2027-03-09T10:00:00Z");

    private final FakeReturnRepository repository = new FakeReturnRepository();
    private final ReturnService returns =
            new ReturnService(repository, Clock.fixed(NOW, ReturnEligibility.STORE));

    /** A return of this many monitors, in this status. Returns its id. */
    private long returnThatIs(ReturnStatus status, int quantity) {
        repository.setStock(MONITOR, 3);
        repository.addDeliveredItem(CUSTOMER.id(), DELIVERED,
                new ReturnedItem(6, LINE, MONITOR, "27-inch monitor", quantity));
        return repository.addRequest(LINE, CUSTOMER.id(), status);
    }

    @Test
    @DisplayName("RETURN-04: stock 3, one unit back in good condition: the stock is 4 and the return is Restocked")
    void goodItemGoesBackInStock() {
        long id = returnThatIs(ReturnStatus.APPROVED, 1);

        returns.recordItem(STAFF, id, ItemOutcome.GOOD);

        assertEquals(4, repository.stockOf(MONITOR));
        assertEquals(ReturnStatus.RESTOCKED, repository.statusOf(id));
        assertEquals(List.of(new ReturnStatusChange(Optional.of(ReturnStatus.APPROVED), ReturnStatus.RESTOCKED,
                NOW, STAFF.id(), Optional.empty())), repository.historyOf(id));
    }

    @Test
    @DisplayName("RETURN-04: a return covers the whole order line, so a line of 2 units adds 2 to the stock")
    void wholeLineGoesBackInStock() {
        long id = returnThatIs(ReturnStatus.APPROVED, 2);

        returns.recordItem(STAFF, id, ItemOutcome.GOOD);

        assertEquals(5, repository.stockOf(MONITOR));
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "DAMAGED, The item was damaged or incomplete",
            "NEVER_RECEIVED, The item was never received"})
    @DisplayName("RETURN-04: a damaged, incomplete or never received item: the stock stays 3, the return is Closed and the customer sees why")
    void otherOutcomesCloseTheReturn(ItemOutcome outcome, String reason) {
        long id = returnThatIs(ReturnStatus.APPROVED, 1);

        returns.recordItem(STAFF, id, outcome);

        assertEquals(3, repository.stockOf(MONITOR));
        assertEquals(ReturnStatus.CLOSED, repository.statusOf(id));
        assertEquals(List.of(new ReturnStatusChange(Optional.of(ReturnStatus.APPROVED), ReturnStatus.CLOSED,
                NOW, STAFF.id(), Optional.of(reason))), repository.historyOf(id));
        assertEquals(Optional.of(reason), returns.returnsOf(CUSTOMER).getFirst().reason());
    }

    @ParameterizedTest(name = "recorded again as {0}")
    @EnumSource(ItemOutcome.class)
    @DisplayName("RETURN-04: recording a restocked return again is refused, and the stock stays 4")
    void stockIsAddedOnlyOnce(ItemOutcome again) {
        long id = returnThatIs(ReturnStatus.APPROVED, 1);
        returns.recordItem(STAFF, id, ItemOutcome.GOOD);

        assertThrows(InvalidReturnStepException.class, () -> returns.recordItem(STAFF, id, again));

        assertEquals(4, repository.stockOf(MONITOR));
        assertEquals(ReturnStatus.RESTOCKED, repository.statusOf(id));
        assertEquals(1, repository.historyOf(id).size());
    }

    @ParameterizedTest(name = "a return that is {0}")
    @EnumSource(value = ReturnStatus.class, mode = EnumSource.Mode.EXCLUDE, names = "APPROVED")
    @DisplayName("RETURN-04: for a return that is not Approved every outcome is refused, and nothing changes")
    void onlyAnApprovedReturnCanBeRecorded(ReturnStatus status) {
        long id = returnThatIs(status, 1);

        for (ItemOutcome outcome : ItemOutcome.values()) {
            assertThrows(InvalidReturnStepException.class, () -> returns.recordItem(STAFF, id, outcome));
        }

        assertEquals(3, repository.stockOf(MONITOR));
        assertEquals(status, repository.statusOf(id));
        assertEquals(List.of(), repository.historyOf(id));
    }

    @Test
    @DisplayName("RETURN-04: when the change can't be saved, the stock stays 3 and the return stays Approved")
    void stockStaysWhenTheHistoryFails() {
        long id = returnThatIs(ReturnStatus.APPROVED, 1);
        repository.failOnHistory();

        assertThrows(IllegalStateException.class, () -> returns.recordItem(STAFF, id, ItemOutcome.GOOD));

        assertEquals(3, repository.stockOf(MONITOR));
        assertEquals(ReturnStatus.APPROVED, repository.statusOf(id));
    }

    @Test
    @DisplayName("RETURN-04: the item of a return that doesn't exist can't be recorded")
    void unknownReturnIsNotFound() {
        assertThrows(ReturnNotFoundException.class, () -> returns.recordItem(STAFF, 999, ItemOutcome.GOOD));
    }
}
