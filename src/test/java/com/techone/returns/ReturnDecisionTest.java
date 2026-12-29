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
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * RETURN-03: staff approve or reject a return, only while it is Requested, and a rejection has a
 * reason the customer sees (SR-15). Who may decide is checked before this, by
 * {@link com.techone.user.StaffOnly}.
 *
 * <p>The database is replaced with {@link FakeReturnRepository}.
 */
class ReturnDecisionTest {

    private static final long LINE = 11;
    private static final User CUSTOMER = new User(7, "customer1@techone.test", Role.CUSTOMER);
    private static final User STAFF = new User(2, "staff1@techone.test", Role.STAFF);
    private static final Instant NOW = Instant.parse("2027-03-05T09:00:00Z");

    private final FakeReturnRepository repository = new FakeReturnRepository();
    private final ReturnService returns =
            new ReturnService(repository, Clock.fixed(NOW, ReturnEligibility.STORE));

    private long returnThatIs(ReturnStatus status) {
        return repository.addRequest(LINE, CUSTOMER.id(), status);
    }

    private void assertUnchanged(long id, ReturnStatus status) {
        assertEquals(status, repository.statusOf(id));
        assertEquals(List.of(), repository.historyOf(id));
    }

    @Test
    @DisplayName("RETURN-03: staff approve a Requested return, and it is saved who did it and when")
    void staffApprove() {
        long id = returnThatIs(ReturnStatus.REQUESTED);

        returns.approve(STAFF, id);

        assertEquals(ReturnStatus.APPROVED, repository.statusOf(id));
        assertEquals(List.of(new ReturnStatusChange(Optional.of(ReturnStatus.REQUESTED), ReturnStatus.APPROVED,
                NOW, STAFF.id(), Optional.empty())), repository.historyOf(id));
    }

    @Test
    @DisplayName("RETURN-03: staff reject a Requested return, and the customer sees the reason")
    void staffReject() {
        long id = returnThatIs(ReturnStatus.REQUESTED);

        returns.reject(STAFF, id, "  Requested by mistake ");

        assertEquals(ReturnStatus.REJECTED, repository.statusOf(id));
        assertEquals(List.of(new ReturnStatusChange(Optional.of(ReturnStatus.REQUESTED), ReturnStatus.REJECTED,
                NOW, STAFF.id(), Optional.of("Requested by mistake"))), repository.historyOf(id));
        assertEquals(Optional.of("Requested by mistake"), returns.returnsOf(CUSTOMER).getFirst().reason());
    }

    @ParameterizedTest(name = "reason \"{0}\"")
    @NullSource
    @ValueSource(strings = {"", "   ", "\n\t"})
    @DisplayName("RETURN-03: a rejection without a reason is refused, and the return stays Requested")
    void rejectionNeedsAReason(String reason) {
        long id = returnThatIs(ReturnStatus.REQUESTED);

        assertThrows(MissingReasonException.class, () -> returns.reject(STAFF, id, reason));

        assertUnchanged(id, ReturnStatus.REQUESTED);
    }

    @ParameterizedTest(name = "a return that is {0}")
    @EnumSource(value = ReturnStatus.class, mode = EnumSource.Mode.EXCLUDE, names = "REQUESTED")
    @DisplayName("RETURN-03: a return that is not Requested can't be approved, and nothing changes")
    void onlyRequestedCanBeApproved(ReturnStatus status) {
        long id = returnThatIs(status);

        assertThrows(InvalidReturnStepException.class, () -> returns.approve(STAFF, id));

        assertUnchanged(id, status);
    }

    @ParameterizedTest(name = "a return that is {0}")
    @EnumSource(value = ReturnStatus.class, mode = EnumSource.Mode.EXCLUDE, names = "REQUESTED")
    @DisplayName("RETURN-03: a return that is not Requested can't be rejected, and nothing changes")
    void onlyRequestedCanBeRejected(ReturnStatus status) {
        long id = returnThatIs(status);

        assertThrows(InvalidReturnStepException.class, () -> returns.reject(STAFF, id, "Requested by mistake"));

        assertUnchanged(id, status);
    }

    @Test
    @DisplayName("RETURN-03: a return that doesn't exist can't be decided")
    void unknownReturnIsNotFound() {
        assertThrows(ReturnNotFoundException.class, () -> returns.approve(STAFF, 999));
        assertThrows(ReturnNotFoundException.class, () -> returns.reject(STAFF, 999, "Requested by mistake"));
    }

    @Test
    @DisplayName("RETURN-03: only a rejected or closed return can have a reason, so an approval never shows one")
    void otherStepsHaveNoReason() {
        long requested = returnThatIs(ReturnStatus.REQUESTED);
        long approved = returnThatIs(ReturnStatus.APPROVED);

        assertThrows(IllegalArgumentException.class,
                () -> returns.moveTo(STAFF, requested, ReturnStatus.APPROVED, Optional.of("Looks fine")));
        assertThrows(IllegalArgumentException.class,
                () -> returns.moveTo(STAFF, approved, ReturnStatus.RESTOCKED, Optional.of("Looks fine")));

        assertUnchanged(requested, ReturnStatus.REQUESTED);
        assertUnchanged(approved, ReturnStatus.APPROVED);
    }
}
