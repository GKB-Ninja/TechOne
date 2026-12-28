package com.techone.returns;

/** RETURN-05: there is no return with this id. */
public final class ReturnNotFoundException extends RuntimeException {

    public ReturnNotFoundException(long returnId) {
        super("No return " + returnId);
    }
}
