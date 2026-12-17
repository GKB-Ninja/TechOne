package com.techone.user;

/**
 * Thrown when a user may not do an action because of their role. Nothing has been changed when it
 * is thrown.
 */
public class AccessDeniedException extends RuntimeException {

    /** Why the action was refused. */
    public enum Reason {
        /** Nobody is signed in. */
        NOT_SIGNED_IN,
        /** The user is signed in, but is not staff. */
        NOT_STAFF,
        /** The user is signed in, but is not a customer. */
        NOT_CUSTOMER
    }

    private final Reason reason;

    public AccessDeniedException(Reason reason) {
        super(reason.name());
        this.reason = reason;
    }

    public Reason reason() {
        return reason;
    }
}
