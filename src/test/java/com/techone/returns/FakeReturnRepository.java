package com.techone.returns;

import com.techone.order.OrderStatus;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** RETURN-01: an in-memory stand-in for the order lines and return requests in the database. */
final class FakeReturnRepository implements ReturnRepository {

    private final Map<Long, ReturnableLine> lines = new HashMap<>();
    private final List<ReturnRequest> saved = new ArrayList<>();

    void addLine(long orderLineId, long customerId, OrderStatus orderStatus, Instant deliveredAt) {
        lines.put(orderLineId,
                new ReturnableLine(orderLineId, customerId, orderStatus, Optional.ofNullable(deliveredAt)));
    }

    /** An earlier request for the line, already in this status (RETURN-03 to RETURN-05 move it on). */
    void addRequest(long orderLineId, long customerId, ReturnStatus status) {
        saved.add(new ReturnRequest(saved.size() + 1, orderLineId, customerId, status,
                Instant.parse("2027-03-02T09:00:00Z")));
    }

    List<ReturnRequest> savedRequests() {
        return saved;
    }

    @Override
    public Optional<ReturnableLine> findLine(long orderLineId) {
        return Optional.ofNullable(lines.get(orderLineId));
    }

    @Override
    public boolean hasRequest(long orderLineId) {
        return saved.stream().anyMatch(request -> request.orderLineId() == orderLineId);
    }

    @Override
    public ReturnRequest save(long orderLineId, long customerId, Instant requestedAt) {
        ReturnRequest request = new ReturnRequest(
                saved.size() + 1, orderLineId, customerId, ReturnStatus.REQUESTED, requestedAt);
        saved.add(request);
        return request;
    }
}
