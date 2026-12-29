package com.techone.returns;

import java.time.Instant;
import java.util.Optional;

/**
 * RETURN-05: one entry in a return's history (SR-17): when its status changed and which user
 * changed it. {@code from} is empty for the request itself. {@code reason} is why a return was
 * rejected or closed, for the customer to read.
 */
public record ReturnStatusChange(Optional<ReturnStatus> from, ReturnStatus to, Instant changedAt, long changedBy,
        Optional<String> reason) {
}
