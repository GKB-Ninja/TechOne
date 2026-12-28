package com.techone.returns;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.techone.user.Role;
import com.techone.user.User;
import java.time.Clock;
import java.time.Instant;
import java.util.Arrays;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * RETURN-05: a return's status only changes along the arrows of the state diagram (SR-17):
 * Requested to Approved or Rejected, and Approved to Restocked or Closed.
 *
 * <p>The database is replaced with {@link FakeReturnRepository}.
 */
class ReturnStepsTest {

    /** The arrows of the state diagram, {@code docs/design/state-return-request.png}. */
    private static final Map<ReturnStatus, Set<ReturnStatus>> DIAGRAM = Map.of(
            ReturnStatus.REQUESTED, Set.of(ReturnStatus.APPROVED, ReturnStatus.REJECTED),
            ReturnStatus.APPROVED, Set.of(ReturnStatus.RESTOCKED, ReturnStatus.CLOSED),
            ReturnStatus.REJECTED, Set.of(),
            ReturnStatus.RESTOCKED, Set.of(),
            ReturnStatus.CLOSED, Set.of());

    private static final long LINE = 11;
    private static final long CUSTOMER = 7;
    private static final User STAFF = new User(2, "staff@techone.test", Role.STAFF);
    private static final Instant NOW = Instant.parse("2027-03-05T09:00:00Z");

    private final FakeReturnRepository repository = new FakeReturnRepository();
    private final ReturnService returns = new ReturnService(repository, Clock.fixed(NOW, ReturnEligibility.STORE));

    /** Every pair of statuses, from and to, that is an arrow in the diagram or that isn't one. */
    private static Stream<Arguments> pairs(boolean inDiagram) {
        return Arrays.stream(ReturnStatus.values())
                .flatMap(from -> Arrays.stream(ReturnStatus.values())
                        .filter(to -> DIAGRAM.get(from).contains(to) == inDiagram)
                        .map(to -> Arguments.of(from, to)));
    }

    static Stream<Arguments> stepsInTheDiagram() {
        return pairs(true);
    }

    static Stream<Arguments> otherSteps() {
        return pairs(false);
    }

    @ParameterizedTest(name = "{0} to {1}")
    @MethodSource("stepsInTheDiagram")
    @DisplayName("RETURN-05: a step in the state diagram changes the status")
    void stepInTheDiagramChangesTheStatus(ReturnStatus from, ReturnStatus to) {
        long id = repository.addRequest(LINE, CUSTOMER, from);

        returns.moveTo(STAFF, id, to);

        assertEquals(to, repository.statusOf(id));
    }

    @ParameterizedTest(name = "{0} to {1}")
    @MethodSource("otherSteps")
    @DisplayName("RETURN-05: any other step is rejected, and the status stays the same")
    void anyOtherStepIsRejected(ReturnStatus from, ReturnStatus to) {
        long id = repository.addRequest(LINE, CUSTOMER, from);

        assertThrows(InvalidReturnStepException.class, () -> returns.moveTo(STAFF, id, to));

        assertEquals(from, repository.statusOf(id));
    }

    @Test
    @DisplayName("RETURN-05: a return that doesn't exist is refused as not found")
    void unknownReturnIsNotFound() {
        assertThrows(ReturnNotFoundException.class, () -> returns.moveTo(STAFF, 999, ReturnStatus.APPROVED));
    }
}
