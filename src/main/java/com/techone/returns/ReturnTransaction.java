package com.techone.returns;

import java.time.Instant;

/** RETURN-05: what {@link ReturnService} may do inside one database transaction. */
public interface ReturnTransaction {

    /** Saves a new request with status Requested and returns it. */
    ReturnRequest save(long orderLineId, long customerId, Instant requestedAt);

    /**
     * Changes the return's status, but only if it is {@code from} now: one conditional UPDATE, so
     * two requests can't both make a step. Returns whether the status changed.
     */
    boolean changeStatus(long returnId, ReturnStatus from, ReturnStatus to);

    /**
     * Adds the quantity of the return's order line to its product's stock (RETURN-04). It doesn't
     * check the return's status, so only call it after {@link #changeStatus} has made the step.
     */
    void addToStock(long returnId);

    /** Whether there is a return with this id. */
    boolean exists(long returnId);

    /** Adds this change to the return's history. */
    void saveChange(long returnId, ReturnStatusChange change);
}
