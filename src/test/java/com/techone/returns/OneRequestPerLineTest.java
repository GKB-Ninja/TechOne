package com.techone.returns;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.techone.order.OrderStatus;
import com.techone.user.Role;
import com.techone.user.User;
import java.time.Clock;
import java.time.Instant;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/**
 * RETURN-01: an order line can have only one return request, whatever happened to it (SR-13,
 * decision table DT-1 rules R4 and R5; assumptions A-02 and A-12). In the database a unique
 * constraint on the order line backs this up (architecture note D5).
 *
 * <p>The database is replaced with {@link FakeReturnRepository}.
 */
class OneRequestPerLineTest {

    private static final long LINE = 11;
    private static final User CUSTOMER = new User(7, "customer1@techone.test", Role.CUSTOMER);
    private static final Instant DELIVERED = Instant.parse("2027-03-01T08:00:00Z");

    private final FakeReturnRepository repository = new FakeReturnRepository();

    private ReturnService at(String instant) {
        return new ReturnService(repository, Clock.fixed(Instant.parse(instant), ReturnEligibility.STORE));
    }

    @ParameterizedTest(name = "earlier request {0}")
    @EnumSource(ReturnStatus.class)
    @DisplayName("RETURN-01: a line whose earlier request is Requested, Approved, Rejected, Restocked or Closed is refused, and no second request is saved")
    void earlierRequestInAnyStatusIsRefused(ReturnStatus earlier) {
        repository.addLine(LINE, CUSTOMER.id(), OrderStatus.DELIVERED, DELIVERED);
        repository.addRequest(LINE, CUSTOMER.id(), earlier);

        ReturnRefusedException refused = assertThrows(ReturnRefusedException.class,
                () -> at("2027-03-05T09:00:00Z").requestReturn(CUSTOMER, LINE));

        assertEquals(ReturnRefusedException.Reason.ALREADY_REQUESTED, refused.reason());
        assertEquals(1, repository.savedRequests().size());
    }

    @Test
    @DisplayName("RETURN-01: after the window, a line with an earlier request is refused for the window, as DT-1 checks the window first")
    void windowIsCheckedBeforeTheEarlierRequest() {
        repository.addLine(LINE, CUSTOMER.id(), OrderStatus.DELIVERED, DELIVERED);
        repository.addRequest(LINE, CUSTOMER.id(), ReturnStatus.CLOSED);

        ReturnRefusedException refused = assertThrows(ReturnRefusedException.class,
                () -> at("2027-03-20T09:00:00Z").requestReturn(CUSTOMER, LINE));

        assertEquals(ReturnRefusedException.Reason.WINDOW_ENDED, refused.reason());
    }
}
