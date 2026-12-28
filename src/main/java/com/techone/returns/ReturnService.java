package com.techone.returns;

import com.techone.user.User;
import java.time.Clock;

/**
 * RETURN-01: a customer requests a return of one whole line of their own delivered order, within
 * 14 days of the delivery (SR-13, form FS-1, decision table DT-1).
 */
public final class ReturnService {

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
        // Not written yet: the RETURN-01 tests fail until it is.
        return new ReturnRequest(0, orderLineId, customer.id(), ReturnStatus.REQUESTED, clock.instant());
    }
}
