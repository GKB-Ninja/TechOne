package com.techone.returns;

/** RETURN-03: a return can't be rejected without a reason the customer can see (SR-15). */
public final class MissingReasonException extends RuntimeException {

    public MissingReasonException() {
        super("Give a reason the customer can see");
    }
}
