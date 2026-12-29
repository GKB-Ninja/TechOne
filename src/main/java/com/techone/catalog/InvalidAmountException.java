package com.techone.catalog;

/** INVENTORY-01: the stock can't change by this amount. Nothing changed. */
public final class InvalidAmountException extends RuntimeException {

    public InvalidAmountException(String message) {
        super(message);
    }
}
