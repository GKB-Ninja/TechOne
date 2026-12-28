package com.techone.returns;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.techone.order.OrderStatus;
import com.techone.user.Role;
import com.techone.user.User;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * RETURN-01: a return can be requested from the delivery until midnight at the end of day 14,
 * store time (assumptions A-01 and A-09; SR-13, DT-1 rules R3 and R6). The delivery day is day 0.
 *
 * <p>The clock is fixed, so the boundaries are tested exactly (architecture note D3). The
 * database is replaced with {@link FakeReturnRepository}.
 */
class ReturnWindowTest {

    private static final ZoneId STORE = ZoneId.of("Europe/Istanbul");
    private static final long LINE = 11;
    private static final User CUSTOMER = new User(7, "customer1@techone.test", Role.CUSTOMER);

    private final FakeReturnRepository repository = new FakeReturnRepository();

    /** The service with its clock fixed at this store time. */
    private ReturnService at(String storeTime) {
        return new ReturnService(repository, Clock.fixed(storeTime(storeTime), STORE));
    }

    /** An instant given as a store time, for example "2027-03-01T10:00". */
    private static Instant storeTime(String storeTime) {
        return ZonedDateTime.of(LocalDateTime.parse(storeTime), STORE).toInstant();
    }

    @Test
    @DisplayName("RETURN-01: delivered on 1 March, a request at 23:59 on 15 March (day 14) is saved as Requested")
    void requestAtTheEndOfDay14IsAccepted() {
        repository.addLine(LINE, CUSTOMER.id(), OrderStatus.DELIVERED, storeTime("2027-03-01T10:00"));

        ReturnRequest request = at("2027-03-15T23:59").requestReturn(CUSTOMER, LINE);

        assertEquals(ReturnStatus.REQUESTED, request.status());
        assertEquals(List.of(request), repository.savedRequests());
    }

    @Test
    @DisplayName("RETURN-01: delivered on 1 March, a request at 00:00 on 16 March (day 15) is refused, and nothing is saved")
    void requestFromMidnightOfDay15IsRefused() {
        repository.addLine(LINE, CUSTOMER.id(), OrderStatus.DELIVERED, storeTime("2027-03-01T10:00"));

        ReturnRefusedException refused = assertThrows(ReturnRefusedException.class,
                () -> at("2027-03-16T00:00").requestReturn(CUSTOMER, LINE));

        assertEquals(ReturnRefusedException.Reason.WINDOW_ENDED, refused.reason());
        assertTrue(repository.savedRequests().isEmpty());
    }

    @Test
    @DisplayName("RETURN-01: days are counted in store time: delivered at 01:30 on 1 March store time (22:30 UTC the day before), 15 March is still day 14")
    void daysAreCountedInStoreTime() {
        repository.addLine(LINE, CUSTOMER.id(), OrderStatus.DELIVERED, Instant.parse("2027-02-28T22:30:00Z"));

        ReturnRequest request = at("2027-03-15T23:59").requestReturn(CUSTOMER, LINE);

        assertEquals(List.of(request), repository.savedRequests());
    }
}
