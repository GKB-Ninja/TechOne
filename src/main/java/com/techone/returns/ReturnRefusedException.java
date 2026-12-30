package com.techone.returns;

/** RETURN-01: a return request is refused; nothing was saved. The reason follows decision table DT-1. */
public final class ReturnRefusedException extends RuntimeException {

    /** Why the request was refused, in the order DT-1 checks them. */
    public enum Reason {
        /** The line doesn't exist or isn't on one of the customer's own orders (DT-1, R1). */
        NOT_FOUND,
        /** The order isn't delivered yet (R2). */
        NOT_DELIVERED,
        /** The request is after the end of the line's last day: day 14, or day 30 for a laptop (R3). */
        WINDOW_ENDED,
        /** The line already has a return request, whatever its status (R4, R5). */
        ALREADY_REQUESTED
    }

    private final Reason reason;

    public ReturnRefusedException(Reason reason, String message) {
        super(message);
        this.reason = reason;
    }

    public Reason reason() {
        return reason;
    }
}
