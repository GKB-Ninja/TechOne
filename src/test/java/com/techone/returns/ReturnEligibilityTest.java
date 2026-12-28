package com.techone.returns;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.techone.order.OrderStatus;
import com.techone.user.Role;
import com.techone.user.User;
import java.time.Clock;
import java.time.Instant;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * RETURN-01: only a line of the customer's own delivered order can be returned (SR-13, decision
 * table DT-1 rules R1 and R2). The checks run in DT-1's order, so another customer's order is
 * refused as not found even when it isn't delivered: the answer doesn't tell whether the line exists.
 *
 * <p>The database is replaced with {@link FakeReturnRepository}.
 */
class ReturnEligibilityTest {

    private static final long LINE = 11;
    private static final User CUSTOMER = new User(7, "customer1@techone.test", Role.CUSTOMER);
    private static final long OTHER_CUSTOMER = 8;
    private static final Instant DELIVERED = Instant.parse("2027-03-01T08:00:00Z");
    private static final Instant NOW = Instant.parse("2027-03-05T09:00:00Z");

    private final FakeReturnRepository repository = new FakeReturnRepository();
    private final ReturnService returns = new ReturnService(repository, Clock.fixed(NOW, ReturnEligibility.STORE));

    private ReturnRefusedException.Reason refusal() {
        ReturnRefusedException refused = assertThrows(ReturnRefusedException.class,
                () -> returns.requestReturn(CUSTOMER, LINE));
        assertTrue(repository.savedRequests().isEmpty());
        return refused.reason();
    }

    @Test
    @DisplayName("RETURN-01: a line that doesn't exist is refused as not found, and nothing is saved")
    void unknownLineIsNotFound() {
        assertEquals(ReturnRefusedException.Reason.NOT_FOUND, refusal());
    }

    @Test
    @DisplayName("RETURN-01: a line of another customer's order is refused as not found, and nothing is saved")
    void otherCustomersLineIsNotFound() {
        repository.addLine(LINE, OTHER_CUSTOMER, OrderStatus.DELIVERED, DELIVERED);

        assertEquals(ReturnRefusedException.Reason.NOT_FOUND, refusal());
    }

    @Test
    @DisplayName("RETURN-01: a line of an order that isn't delivered yet is refused, and nothing is saved")
    void undeliveredOrderIsRefused() {
        repository.addLine(LINE, CUSTOMER.id(), OrderStatus.SHIPPED, null);

        assertEquals(ReturnRefusedException.Reason.NOT_DELIVERED, refusal());
    }

    @Test
    @DisplayName("RETURN-01: another customer's undelivered order is refused as not found, not as undelivered (DT-1 order)")
    void otherCustomersUndeliveredOrderIsNotFound() {
        repository.addLine(LINE, OTHER_CUSTOMER, OrderStatus.PAID, null);

        assertEquals(ReturnRefusedException.Reason.NOT_FOUND, refusal());
    }
}
