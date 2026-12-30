package com.techone.returns;

import com.techone.order.OrderStatus;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Optional;
import java.util.function.BooleanSupplier;

/**
 * RETURN-01: the return eligibility rule in one place, decision table DT-1 in
 * {@code docs/srs.md}. The conditions are checked in DT-1's order, and the first one that
 * fails decides the answer.
 */
public final class ReturnEligibility {

    /** Store time (A-09): Turkey. The delivery day and day 14 are dates in this zone. */
    static final ZoneId STORE = ZoneId.of("Europe/Istanbul");

    /** The delivery day is day 0, and a request is accepted until the end of day 14 (A-01). */
    static final int LAST_DAY = ReturnPolicy.LAST_DAY;

    private ReturnEligibility() {
    }

    /**
     * Returns normally when the customer may request a return of the line now (DT-1, R6).
     *
     * @param orderLineId the line the customer asked for
     * @param line the order line, or empty if there is none
     * @param hasRequest whether the line already has a request; only asked if the other rules pass
     * @throws ReturnRefusedException with the reason of the first rule that fails (R1 to R5)
     */
    static void check(long orderLineId, Optional<ReturnableLine> line, long customerId, Instant now,
            BooleanSupplier hasRequest) {
        // R1: another customer's line is answered like a missing one.
        ReturnableLine found = line
                .filter(candidate -> candidate.customerId() == customerId)
                .orElseThrow(() -> new ReturnRefusedException(ReturnRefusedException.Reason.NOT_FOUND,
                        "No order line " + orderLineId + " on your orders"));
        // R2: the window starts at the delivery.
        if (found.orderStatus() != OrderStatus.DELIVERED || found.deliveredAt().isEmpty()) {
            throw new ReturnRefusedException(ReturnRefusedException.Reason.NOT_DELIVERED,
                    "The order isn't delivered yet");
        }
        // R3: until midnight at the end of the last day, store time: day 30 for a laptop, day 14 for
        // everything else (CH-1). Nobody can accept a request after it.
        LocalDate lastDay = lastReturnDay(found.deliveredAt().get(), found.category());
        if (!now.isBefore(lastDay.plusDays(1).atStartOfDay(STORE).toInstant())) {
            throw new ReturnRefusedException(ReturnRefusedException.Reason.WINDOW_ENDED,
                    "The return window ended on " + lastDay);
        }
        // R4, R5: one request per line, whatever happened to the first one (A-02, A-12).
        if (hasRequest.getAsBoolean()) {
            throw new ReturnRefusedException(ReturnRefusedException.Reason.ALREADY_REQUESTED,
                    "This item already has a return request");
        }
    }

    /** The last day a return can be requested for an order delivered at this time (SR-14). */
    public static LocalDate lastReturnDay(Instant deliveredAt) {
        return deliveredAt.atZone(STORE).toLocalDate().plusDays(LAST_DAY);
    }

    /** RETURN-06: the last day a return can be requested for a line of this category (CH-1). */
    public static LocalDate lastReturnDay(Instant deliveredAt, String category) {
        return deliveredAt.atZone(STORE).toLocalDate().plusDays(ReturnPolicy.lastDay(category));
    }
}
