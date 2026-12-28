package com.techone.returns;

import java.time.Instant;

/** RETURN-01: a customer's request to return one whole order line. */
public record ReturnRequest(long id, long orderLineId, long customerId, ReturnStatus status, Instant requestedAt) {
}
