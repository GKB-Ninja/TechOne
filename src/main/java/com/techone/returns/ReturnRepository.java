package com.techone.returns;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;

/** RETURN-01: reads order lines and stores return requests. Tests replace it with a fake. */
public interface ReturnRepository {

    /** The order line with this id, or empty if there is none. */
    Optional<ReturnableLine> findLine(long orderLineId);

    /** Whether this order line already has a return request, whatever its status. */
    boolean hasRequest(long orderLineId);

    /** This customer's returns with their items and history, oldest first (RETURN-05). */
    List<TrackedReturn> returnsOf(long customerId);

    /** Every return that has this status now, with its item and history, oldest first (RETURN-05). */
    List<TrackedReturn> withStatus(ReturnStatus status);

    /**
     * Runs the work in one transaction (RETURN-05). If the work throws, everything it did is
     * rolled back.
     */
    <T> T inTransaction(Function<ReturnTransaction, T> work);
}
