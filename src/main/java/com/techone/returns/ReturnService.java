package com.techone.returns;

import com.techone.user.User;
import java.time.Clock;
import java.time.Instant;

/**
 * RETURN-01: a customer requests a return of one whole line of their own delivered order, within
 * 14 days of the delivery (SR-13, form FS-1). The rule itself is {@link ReturnEligibility}, decision
 * table DT-1.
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
        Instant now = clock.instant();
        ReturnEligibility.check(orderLineId, returns.findLine(orderLineId), customer.id(), now,
                () -> returns.hasRequest(orderLineId));
        return returns.save(orderLineId, customer.id(), now);
    }

    /**
     * Moves a return to this status, if the state diagram has that step (RETURN-05, SR-17).
     *
     * @throws ReturnNotFoundException if there is no return with this id
     * @throws InvalidReturnStepException for any other step; then the status stays the same
     */
    public void moveTo(User user, long returnId, ReturnStatus status) {
        boolean moved = status.previous()
                .map(from -> returns.changeStatus(returnId, from, status))
                .orElse(false);
        if (!moved) {
            if (!returns.exists(returnId)) {
                throw new ReturnNotFoundException(returnId);
            }
            throw new InvalidReturnStepException(returnId, status);
        }
    }
}
