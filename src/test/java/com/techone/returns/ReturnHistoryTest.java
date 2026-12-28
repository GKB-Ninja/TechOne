package com.techone.returns;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.techone.order.OrderStatus;
import com.techone.user.Role;
import com.techone.user.User;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * RETURN-05: every status change of a return is saved with its time and the user who made it
 * (SR-17), starting with the request itself. The status and its history change together or not at
 * all.
 *
 * <p>The database is replaced with {@link FakeReturnRepository}.
 */
class ReturnHistoryTest {

    private static final long LINE = 11;
    private static final User CUSTOMER = new User(7, "customer1@techone.test", Role.CUSTOMER);
    private static final User STAFF = new User(2, "staff@techone.test", Role.STAFF);
    private static final User OTHER_STAFF = new User(3, "staff2@techone.test", Role.STAFF);
    private static final Instant DAY_4 = Instant.parse("2027-03-05T09:00:00Z");
    private static final Instant DAY_5 = Instant.parse("2027-03-06T10:30:00Z");

    private final FakeReturnRepository repository = new FakeReturnRepository();

    private ReturnService at(Instant now) {
        return new ReturnService(repository, Clock.fixed(now, ReturnEligibility.STORE));
    }

    @Test
    @DisplayName("RETURN-05: a new request is the first change in the history, made by the customer")
    void requestIsTheFirstChange() {
        repository.addLine(LINE, CUSTOMER.id(), OrderStatus.DELIVERED, Instant.parse("2027-03-01T08:00:00Z"));

        ReturnRequest request = at(DAY_4).requestReturn(CUSTOMER, LINE);

        assertEquals(
                List.of(new ReturnStatusChange(
                        Optional.empty(), ReturnStatus.REQUESTED, DAY_4, CUSTOMER.id(), Optional.empty())),
                repository.historyOf(request.id()));
    }

    @Test
    @DisplayName("RETURN-05: each step is saved with its time and the user who made it")
    void eachStepIsSavedWithItsTimeAndUser() {
        long id = repository.addRequest(LINE, CUSTOMER.id(), ReturnStatus.REQUESTED);

        at(DAY_4).moveTo(STAFF, id, ReturnStatus.APPROVED);
        at(DAY_5).moveTo(OTHER_STAFF, id, ReturnStatus.RESTOCKED);

        assertEquals(
                List.of(new ReturnStatusChange(Optional.of(ReturnStatus.REQUESTED), ReturnStatus.APPROVED,
                                DAY_4, STAFF.id(), Optional.empty()),
                        new ReturnStatusChange(Optional.of(ReturnStatus.APPROVED), ReturnStatus.RESTOCKED,
                                DAY_5, OTHER_STAFF.id(), Optional.empty())),
                repository.historyOf(id));
    }

    @Test
    @DisplayName("RETURN-05: the reason of a rejection is saved with the change")
    void reasonIsSavedWithTheChange() {
        long id = repository.addRequest(LINE, CUSTOMER.id(), ReturnStatus.REQUESTED);

        at(DAY_4).moveTo(STAFF, id, ReturnStatus.REJECTED, Optional.of("Requested by mistake"));

        assertEquals(
                List.of(new ReturnStatusChange(Optional.of(ReturnStatus.REQUESTED), ReturnStatus.REJECTED,
                        DAY_4, STAFF.id(), Optional.of("Requested by mistake"))),
                repository.historyOf(id));
    }

    @Test
    @DisplayName("RETURN-05: a step that is rejected adds nothing to the history")
    void rejectedStepAddsNothing() {
        long id = repository.addRequest(LINE, CUSTOMER.id(), ReturnStatus.REQUESTED);

        assertThrows(InvalidReturnStepException.class, () -> at(DAY_4).moveTo(STAFF, id, ReturnStatus.CLOSED));

        assertEquals(List.of(), repository.historyOf(id));
    }

    @Test
    @DisplayName("RETURN-05: when the history can't be saved, the status stays the same")
    void statusStaysWhenTheHistoryFails() {
        long id = repository.addRequest(LINE, CUSTOMER.id(), ReturnStatus.REQUESTED);
        repository.failOnHistory();

        assertThrows(IllegalStateException.class, () -> at(DAY_4).moveTo(STAFF, id, ReturnStatus.APPROVED));

        assertEquals(ReturnStatus.REQUESTED, repository.statusOf(id));
    }

    @Test
    @DisplayName("RETURN-05: when the history can't be saved, no request is saved either")
    void noRequestWhenTheHistoryFails() {
        repository.addLine(LINE, CUSTOMER.id(), OrderStatus.DELIVERED, Instant.parse("2027-03-01T08:00:00Z"));
        repository.failOnHistory();

        assertThrows(IllegalStateException.class, () -> at(DAY_4).requestReturn(CUSTOMER, LINE));

        assertEquals(List.of(), repository.savedRequests());
    }
}
