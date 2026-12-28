package com.techone.returns;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/** RETURN-05: a return with its item and its history, oldest change first. */
public record TrackedReturn(long id, long customerId, ReturnedItem item, ReturnStatus status,
        List<ReturnStatusChange> changes) {

    /** When the customer asked for the return: the first change in the history. */
    public Instant requestedAt() {
        return changes.getFirst().changedAt();
    }

    /** Why the return was rejected or closed, or empty when the last change has no reason. */
    public Optional<String> reason() {
        return changes.getLast().reason();
    }

    /** What the customer has to do now, or empty when it isn't their turn (SR-18, F-24). */
    public Optional<String> nextStep() {
        return status == ReturnStatus.APPROVED
                ? Optional.of("Send the item or bring it to the store. If it doesn't arrive, the return is closed.")
                : Optional.empty();
    }
}
