package com.techone.returns;

import com.techone.user.User;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * RETURN-01: a customer requests a return of one whole line of their own delivered order, within
 * 14 days of the delivery, or 30 days for a laptop (RETURN-06, CH-1) (SR-13, form FS-1). The rule
 * itself is {@link ReturnEligibility}, decision table DT-1.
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
        return returns.inTransaction(transaction -> {
            ReturnRequest request = transaction.save(orderLineId, customer.id(), now);
            transaction.saveChange(request.id(), new ReturnStatusChange(
                    Optional.empty(), request.status(), now, customer.id(), Optional.empty()));
            return request;
        });
    }

    /**
     * Moves a return to this status, if the state diagram has that step (RETURN-05, SR-17). The
     * change is saved in the return's history with its time and the user who made it, in the same
     * transaction as the new status.
     *
     * @throws ReturnNotFoundException if there is no return with this id
     * @throws InvalidReturnStepException for any other step; then the status stays the same
     */
    public void moveTo(User user, long returnId, ReturnStatus status) {
        moveTo(user, returnId, status, Optional.empty());
    }

    /**
     * The same step with the reason the customer sees. Only a rejected or closed return has one
     * (RETURN-03), so the customer never sees a reason on another step. The step to Restocked also
     * adds the item to the stock, in the same transaction (RETURN-04).
     *
     * @throws IllegalArgumentException if another step has a reason; then nothing changes
     */
    public void moveTo(User user, long returnId, ReturnStatus status, Optional<String> reason) {
        if (reason.isPresent() && status != ReturnStatus.REJECTED && status != ReturnStatus.CLOSED) {
            throw new IllegalArgumentException("A return that moves to " + status + " can't have a reason");
        }
        returns.inTransaction(transaction -> {
            boolean moved = status.previous()
                    .map(from -> transaction.changeStatus(returnId, from, status))
                    .orElse(false);
            if (!moved) {
                if (!transaction.exists(returnId)) {
                    throw new ReturnNotFoundException(returnId);
                }
                throw new InvalidReturnStepException(returnId, status);
            }
            if (status == ReturnStatus.RESTOCKED) {
                transaction.addToStock(returnId);
            }
            transaction.saveChange(returnId, new ReturnStatusChange(
                    status.previous(), status, clock.instant(), user.id(), reason));
            return moved;
        });
    }

    /**
     * Staff approve a Requested return (RETURN-03, SR-15).
     *
     * @throws ReturnNotFoundException if there is no return with this id
     * @throws InvalidReturnStepException if the return is not Requested; then nothing changes
     */
    public void approve(User staff, long returnId) {
        moveTo(staff, returnId, ReturnStatus.APPROVED);
    }

    /**
     * Staff reject a Requested return with a reason, which the customer sees (RETURN-03, SR-15).
     *
     * @throws MissingReasonException if the reason is missing or blank; then nothing changes
     * @throws ReturnNotFoundException if there is no return with this id
     * @throws InvalidReturnStepException if the return is not Requested; then nothing changes
     */
    public void reject(User staff, long returnId, String reason) {
        if (reason == null || reason.isBlank()) {
            throw new MissingReasonException();
        }
        moveTo(staff, returnId, ReturnStatus.REJECTED, Optional.of(reason.strip()));
    }

    /**
     * Staff record what happened to the item of an Approved return (RETURN-04, SR-16, form FS-2). An
     * item in good condition goes back in stock and the return becomes Restocked. For any other
     * outcome the stock stays the same and the return becomes Closed, with a reason the customer sees.
     *
     * @throws ReturnNotFoundException if there is no return with this id
     * @throws InvalidReturnStepException if the return is not Approved, so a return never adds stock
     *         twice; then nothing changes
     */
    public void recordItem(User staff, long returnId, ItemOutcome outcome) {
        moveTo(staff, returnId, outcome.status(), outcome.reason());
    }

    /** The customer's own returns, oldest first (RETURN-05, SR-18). */
    public List<TrackedReturn> returnsOf(User customer) {
        return returns.returnsOf(customer.id());
    }

    /** The returns staff still have to approve or reject, oldest first (RETURN-05, SR-17). */
    public List<TrackedReturn> waitingForDecision() {
        return returns.withStatus(ReturnStatus.REQUESTED);
    }
}
