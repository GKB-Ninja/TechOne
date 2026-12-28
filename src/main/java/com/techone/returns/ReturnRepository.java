package com.techone.returns;

import java.util.Optional;
import java.util.function.Function;

/** RETURN-01: reads order lines and stores return requests. Tests replace it with a fake. */
public interface ReturnRepository {

    /** The order line with this id, or empty if there is none. */
    Optional<ReturnableLine> findLine(long orderLineId);

    /** Whether this order line already has a return request, whatever its status. */
    boolean hasRequest(long orderLineId);

    /**
     * Runs the work in one transaction (RETURN-05). If the work throws, everything it did is
     * rolled back.
     */
    <T> T inTransaction(Function<ReturnTransaction, T> work);
}
