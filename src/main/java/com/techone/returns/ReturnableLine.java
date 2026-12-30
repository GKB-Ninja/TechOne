package com.techone.returns;

import com.techone.order.OrderStatus;
import java.time.Instant;
import java.util.Optional;

/**
 * RETURN-01: what the return rule needs to know about an order line: whose order it is, the
 * order's status, and when it was delivered (empty until then). RETURN-06: also the category of
 * its product, because the return window depends on it (CH-1).
 */
public record ReturnableLine(long orderLineId, long customerId, OrderStatus orderStatus, Optional<Instant> deliveredAt,
        String category) {
}
