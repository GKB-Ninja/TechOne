package com.techone.returns;

import com.techone.order.OrderStatus;
import com.techone.user.User;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

/**
 * RETURN-01: a customer requests a return of one whole line of their own delivered order, within
 * 14 days of the delivery (SR-13, form FS-1, decision table DT-1).
 */
public final class ReturnService {

    /** Store time (A-09): Turkey. The delivery day and day 14 are dates in this zone. */
    static final ZoneId STORE = ZoneId.of("Europe/Istanbul");

    /** The delivery day is day 0, and a request is accepted until the end of day 14 (A-01). */
    static final int LAST_DAY = 14;

    private final ReturnRepository returns;
    private final Clock clock;

    public ReturnService(ReturnRepository returns, Clock clock) {
        this.returns = returns;
        this.clock = clock;
    }

    /**
     * Saves a return request for the order line with status Requested and returns it.
     *
     * @throws ReturnRefusedException if a rule in DT-1 refuses it; then nothing is saved
     */
    public ReturnRequest requestReturn(User customer, long orderLineId) {
        // DT-1, R1: another customer's line is answered like a missing one.
        ReturnableLine line = returns.findLine(orderLineId)
                .filter(found -> found.customerId() == customer.id())
                .orElseThrow(() -> new ReturnRefusedException(ReturnRefusedException.Reason.NOT_FOUND,
                        "No order line " + orderLineId + " on your orders"));
        // R2: the window starts at the delivery.
        if (line.orderStatus() != OrderStatus.DELIVERED || line.deliveredAt().isEmpty()) {
            throw new ReturnRefusedException(ReturnRefusedException.Reason.NOT_DELIVERED,
                    "The order isn't delivered yet");
        }
        Instant now = clock.instant();
        // R3: until midnight at the end of day 14, store time.
        LocalDate lastDay = lastReturnDay(line.deliveredAt().get());
        if (!now.isBefore(lastDay.plusDays(1).atStartOfDay(STORE).toInstant())) {
            throw new ReturnRefusedException(ReturnRefusedException.Reason.WINDOW_ENDED,
                    "The return window ended on " + lastDay);
        }
        // R4, R5: one request per line, whatever happened to the first one (A-02, A-12).
        if (returns.hasRequest(orderLineId)) {
            throw new ReturnRefusedException(ReturnRefusedException.Reason.ALREADY_REQUESTED,
                    "This item already has a return request");
        }
        return returns.save(orderLineId, customer.id(), now);
    }

    /** The last day a return can be requested for an order delivered at this time (SR-14). */
    static LocalDate lastReturnDay(Instant deliveredAt) {
        return deliveredAt.atZone(STORE).toLocalDate().plusDays(LAST_DAY);
    }
}
