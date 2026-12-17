package com.techone.order;

/**
 * ORDER-01: thrown when the order itself is invalid, such as a quantity of 0 or less. Nothing is
 * saved and no stock changes.
 */
public final class InvalidOrderException extends RuntimeException {

    public InvalidOrderException(String message) {
        super(message);
    }
}
