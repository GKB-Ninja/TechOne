package com.techone.returns;

import java.util.Optional;

/**
 * RETURN-04: what staff record about the item of an approved return (SR-16, form FS-2), with the
 * status it gives the return and the reason the customer sees when the return is closed.
 */
public enum ItemOutcome {
    /** Received complete and undamaged. */
    GOOD(ReturnStatus.RESTOCKED, null),
    /** Received damaged or incomplete. */
    DAMAGED(ReturnStatus.CLOSED, "The item was damaged or incomplete"),
    NEVER_RECEIVED(ReturnStatus.CLOSED, "The item was never received");

    private final ReturnStatus status;
    private final String reason;

    ItemOutcome(ReturnStatus status, String reason) {
        this.status = status;
        this.reason = reason;
    }

    /** The status the return moves to. */
    public ReturnStatus status() {
        return status;
    }

    /** Why the return was closed, or empty when the item goes back in stock. */
    public Optional<String> reason() {
        return Optional.ofNullable(reason);
    }
}
