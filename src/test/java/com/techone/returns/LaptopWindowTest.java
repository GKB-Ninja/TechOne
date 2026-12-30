package com.techone.returns;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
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
 * RETURN-06, change CH-1: a line whose product is a laptop can be returned until midnight at the
 * end of day 30, store time; every other category keeps day 14 (SR-13, DT-1 rules R3 and R6). The
 * days are counted as before: the delivery day is day 0.
 *
 * <p>The clock is fixed (architecture note D3), and the database is replaced with
 * {@link FakeReturnRepository}. {@link ReturnWindowTest} keeps the 14 days for the other categories.
 */
class LaptopWindowTest {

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

    private void deliveredOnFirstMarch(String category) {
        repository.addLine(LINE, CUSTOMER.id(), OrderStatus.DELIVERED, storeTime("2027-03-01T10:00"), category);
    }

    @Test
    @DisplayName("RETURN-06: a laptop delivered on 1 March can be returned at 23:59 on 31 March (day 30)")
    void laptopIsAcceptedUntilTheEndOfDay30() {
        deliveredOnFirstMarch("Laptops");

        ReturnRequest request = assertDoesNotThrow(() -> at("2027-03-31T23:59").requestReturn(CUSTOMER, LINE));

        assertEquals(ReturnStatus.REQUESTED, request.status());
        assertEquals(List.of(request), repository.savedRequests());
    }

    @Test
    @DisplayName("RETURN-06: a laptop request at 00:00 on 1 April (day 31) is refused with the last day, and nothing is saved")
    void laptopIsRefusedFromMidnightOfDay31() {
        deliveredOnFirstMarch("Laptops");

        ReturnRefusedException refused = assertThrows(ReturnRefusedException.class,
                () -> at("2027-04-01T00:00").requestReturn(CUSTOMER, LINE));

        assertEquals("The return window ended on 2027-03-31", refused.getMessage());
        assertTrue(repository.savedRequests().isEmpty());
    }

    @Test
    @DisplayName("RETURN-06: a laptop request on day 15, refused under the old rule, is accepted now (CH-1)")
    void laptopIsAcceptedOnDay15() {
        deliveredOnFirstMarch("Laptops");

        assertDoesNotThrow(() -> at("2027-03-16T00:00").requestReturn(CUSTOMER, LINE));
    }

    @Test
    @DisplayName("RETURN-06: a display keeps its 14 days: a request at 00:00 on 16 March (day 15) is refused")
    void otherCategoriesKeep14Days() {
        deliveredOnFirstMarch("Displays");

        ReturnRefusedException refused = assertThrows(ReturnRefusedException.class,
                () -> at("2027-03-16T00:00").requestReturn(CUSTOMER, LINE));

        assertEquals("The return window ended on 2027-03-15", refused.getMessage());
    }
}
