package com.techone.order;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

/** ORDER-03: one order in the customer's order list. The delivery time is empty until it is delivered. */
public record CustomerOrder(long id, OrderStatus status, Optional<Instant> deliveredAt, List<Line> lines) {

    /**
     * One line of the order. RETURN-01 uses its id to say which item comes back. RETURN-06: the
     * category of its product decides the line's return window (CH-1).
     */
    public record Line(long id, long productId, int quantity, BigDecimal unitPrice, String category) {
    }
}
