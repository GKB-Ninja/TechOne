package com.techone.returns;

import com.techone.order.OrderStatus;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * RETURN-01: an in-memory stand-in for the order lines and return requests in the database. Like a
 * real transaction, the work only changes them if it finishes without throwing (RETURN-05).
 */
final class FakeReturnRepository implements ReturnRepository {

    private final Map<Long, ReturnableLine> lines = new HashMap<>();
    private final List<ReturnRequest> saved = new ArrayList<>();
    private final Map<Long, ReturnedItem> items = new HashMap<>();
    private final List<HistoryEntry> history = new ArrayList<>();
    private final Map<Long, Integer> stock = new HashMap<>();
    private boolean historyFails;

    void addLine(long orderLineId, long customerId, OrderStatus orderStatus, Instant deliveredAt) {
        addLine(orderLineId, customerId, orderStatus, deliveredAt, "Accessories");
    }

    /** RETURN-06: a line whose product is in this category. */
    void addLine(long orderLineId, long customerId, OrderStatus orderStatus, Instant deliveredAt, String category) {
        lines.put(orderLineId, new ReturnableLine(orderLineId, customerId, orderStatus,
                Optional.ofNullable(deliveredAt), category));
    }

    /** RETURN-05: a line of a delivered order, with the product that the lists show. */
    void addDeliveredItem(long customerId, Instant deliveredAt, ReturnedItem item) {
        addLine(item.orderLineId(), customerId, OrderStatus.DELIVERED, deliveredAt);
        items.put(item.orderLineId(), item);
    }

    /** RETURN-04: the product has this much stock now. */
    void setStock(long productId, int units) {
        stock.put(productId, units);
    }

    int stockOf(long productId) {
        return stock.get(productId);
    }

    /** An earlier request for the line, already in this status. Returns its id. */
    long addRequest(long orderLineId, long customerId, ReturnStatus status) {
        long id = saved.size() + 1;
        saved.add(new ReturnRequest(id, orderLineId, customerId, status, Instant.parse("2027-03-02T09:00:00Z")));
        return id;
    }

    ReturnStatus statusOf(long returnId) {
        return saved.stream().filter(request -> request.id() == returnId).findFirst().orElseThrow().status();
    }

    /** RETURN-05: the changes saved for this return, oldest first. */
    List<ReturnStatusChange> historyOf(long returnId) {
        return history.stream().filter(entry -> entry.returnId() == returnId).map(HistoryEntry::change).toList();
    }

    /** RETURN-05: from now on the database connection drops when a change is added to the history. */
    void failOnHistory() {
        historyFails = true;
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
    public List<TrackedReturn> returnsOf(long customerId) {
        return tracked(request -> request.customerId() == customerId);
    }

    @Override
    public List<TrackedReturn> withStatus(ReturnStatus status) {
        return tracked(request -> request.status() == status);
    }

    private List<TrackedReturn> tracked(Predicate<ReturnRequest> wanted) {
        return saved.stream()
                .filter(wanted)
                .map(request -> new TrackedReturn(request.id(), request.customerId(),
                        items.get(request.orderLineId()), request.status(), historyOf(request.id())))
                .toList();
    }

    @Override
    public <T> T inTransaction(Function<ReturnTransaction, T> work) {
        List<ReturnRequest> workingRequests = new ArrayList<>(saved);
        List<HistoryEntry> workingHistory = new ArrayList<>(history);
        Map<Long, Integer> workingStock = new HashMap<>(stock);
        T result = work.apply(new ReturnTransaction() {
            @Override
            public ReturnRequest save(long orderLineId, long customerId, Instant requestedAt) {
                ReturnRequest request = new ReturnRequest(
                        workingRequests.size() + 1, orderLineId, customerId, ReturnStatus.REQUESTED, requestedAt);
                workingRequests.add(request);
                return request;
            }

            @Override
            public boolean changeStatus(long returnId, ReturnStatus from, ReturnStatus to) {
                // Same condition as the UPDATE: only if the return has the status "from" now.
                for (int i = 0; i < workingRequests.size(); i++) {
                    ReturnRequest request = workingRequests.get(i);
                    if (request.id() == returnId && request.status() == from) {
                        workingRequests.set(i, new ReturnRequest(
                                returnId, request.orderLineId(), request.customerId(), to, request.requestedAt()));
                        return true;
                    }
                }
                return false;
            }

            @Override
            public void addToStock(long returnId) {
                ReturnRequest request = workingRequests.stream()
                        .filter(r -> r.id() == returnId).findFirst().orElseThrow();
                ReturnedItem item = items.get(request.orderLineId());
                // Tests that are only about the status add their line without a product.
                if (item != null) {
                    workingStock.merge(item.productId(), item.quantity(), Integer::sum);
                }
            }

            @Override
            public boolean exists(long returnId) {
                return workingRequests.stream().anyMatch(request -> request.id() == returnId);
            }

            @Override
            public void saveChange(long returnId, ReturnStatusChange change) {
                if (historyFails) {
                    throw new IllegalStateException("Could not save the change: connection refused");
                }
                workingHistory.add(new HistoryEntry(returnId, change));
            }
        });
        // Commit: only reached when the work didn't throw.
        saved.clear();
        saved.addAll(workingRequests);
        history.clear();
        history.addAll(workingHistory);
        stock.putAll(workingStock);
        return result;
    }

    private record HistoryEntry(long returnId, ReturnStatusChange change) {
    }
}
