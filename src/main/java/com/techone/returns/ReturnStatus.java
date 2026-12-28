package com.techone.returns;

import java.util.Optional;

/**
 * RETURN-01, RETURN-05: the status of a return request, from the state diagram: Requested to
 * Approved or Rejected, and Approved to Restocked or Closed.
 */
public enum ReturnStatus {
    REQUESTED,
    APPROVED,
    REJECTED,
    RESTOCKED,
    CLOSED;

    /** The status a return must have right before this one, or empty for the first status. */
    public Optional<ReturnStatus> previous() {
        return switch (this) {
            case REQUESTED -> Optional.empty();
            case APPROVED, REJECTED -> Optional.of(REQUESTED);
            case RESTOCKED, CLOSED -> Optional.of(APPROVED);
        };
    }
}
