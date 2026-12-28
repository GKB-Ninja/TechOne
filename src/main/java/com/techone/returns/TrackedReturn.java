package com.techone.returns;

import java.util.List;

/** RETURN-05: a return with its item and its history, oldest change first. */
public record TrackedReturn(long id, long customerId, ReturnedItem item, ReturnStatus status,
        List<ReturnStatusChange> changes) {
}
