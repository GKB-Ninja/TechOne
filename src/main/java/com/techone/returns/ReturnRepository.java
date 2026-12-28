package com.techone.returns;

import java.time.Instant;
import java.util.Optional;

/** RETURN-01: reads order lines and stores return requests. Tests replace it with a fake. */
public interface ReturnRepository {

    /** The order line with this id, or empty if there is none. */
    Optional<ReturnableLine> findLine(long orderLineId);

    /** Whether this order line already has a return request, whatever its status. */
    boolean hasRequest(long orderLineId);

    /** Saves a new request with status Requested and returns it. */
    ReturnRequest save(long orderLineId, long customerId, Instant requestedAt);
}
