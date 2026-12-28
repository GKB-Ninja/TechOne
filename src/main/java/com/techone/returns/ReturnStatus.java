package com.techone.returns;

/**
 * RETURN-01: the status of a return request, from the state diagram. RETURN-01 only creates
 * Requested; RETURN-03, RETURN-04 and RETURN-05 move a request on.
 */
public enum ReturnStatus {
    REQUESTED,
    APPROVED,
    REJECTED,
    RESTOCKED,
    CLOSED
}
