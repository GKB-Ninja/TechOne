package com.techone.returns;

/** RETURN-04: what staff record about the item of an approved return (SR-16, form FS-2). */
public enum ItemOutcome {
    /** Received complete and undamaged. */
    GOOD,
    /** Received damaged or incomplete. */
    DAMAGED,
    NEVER_RECEIVED
}
