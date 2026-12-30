package com.techone.order;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

/**
 * ORDER-01: an in-memory stand-in for the database. Like a real transaction, the work only
 * changes the stock and the orders if it finishes without throwing.
 */
final class FakeOrderRepository implements OrderRepository {

    private final Map<Long, Integer> stock = new HashMap<>();
    private final Map<Long, BigDecimal> prices = new HashMap<>();
    private final Map<Long, String> categories = new HashMap<>();
    private final Map<Long, String> names = new HashMap<>();
    private final List<PlacedOrder> saved = new ArrayList<>();
    private final List<Long> reserved = new ArrayList<>();
    private final Map<Long, Instant> deliveryTimes = new HashMap<>();
    private boolean statusChangesFail;

    void addProduct(long productId, String price, int availableStock) {
        addProduct(productId, price, availableStock, "Accessories");
    }

    /** RETURN-06: a product in this category. Its name is "Product" and its id (UI-01). */
    void addProduct(long productId, String price, int availableStock, String category) {
        names.put(productId, "Product " + productId);
        prices.put(productId, new BigDecimal(price));
        stock.put(productId, availableStock);
        categories.put(productId, category);
    }

    int stockOf(long productId) {
        return stock.get(productId);
    }

    /** ORDER-03: puts an order with this status in the database and returns its id. */
    long addOrder(long customerId, OrderStatus status) {
        long id = saved.size() + 1;
        saved.add(new PlacedOrder(id, customerId, status, List.of()));
        return id;
    }

    /** ORDER-03: from now on the database connection drops when an order's status changes. */
    void failOnStatusChange() {
        statusChangesFail = true;
    }

    OrderStatus statusOf(long orderId) {
        return saved.stream().filter(order -> order.id() == orderId).findFirst().orElseThrow().status();
    }

    /** ORDER-03: when the order was delivered, or empty when no delivery time is saved. */
    Optional<Instant> deliveryTimeOf(long orderId) {
        return Optional.ofNullable(deliveryTimes.get(orderId));
    }

    List<PlacedOrder> savedOrders() {
        return saved;
    }

    /** The product ids in the order they were reserved, including reservations that were rolled back. */
    List<Long> reservationOrder() {
        return reserved;
    }

    @Override
    public List<CustomerOrder> ordersOf(long customerId) {
        List<CustomerOrder> orders = new ArrayList<>();
        long lineId = 0;
        for (PlacedOrder order : saved) {
            List<CustomerOrder.Line> lines = new ArrayList<>();
            for (OrderLine line : order.lines()) {
                lines.add(new CustomerOrder.Line(++lineId, line.productId(), line.quantity(), line.unitPrice(),
                        categories.get(line.productId())));
            }
            if (order.customerId() == customerId) {
                orders.add(new CustomerOrder(order.id(), order.status(), deliveryTimeOf(order.id()), lines));
            }
        }
        return orders;
    }

    @Override
    public <T> T inTransaction(Function<OrderTransaction, T> work) {
        Map<Long, Integer> workingStock = new HashMap<>(stock);
        List<PlacedOrder> workingOrders = new ArrayList<>(saved);
        Map<Long, Instant> workingDeliveries = new HashMap<>(deliveryTimes);
        T result = work.apply(new OrderTransaction() {
            @Override
            public ShortProduct shortProduct(long productId) {
                Integer available = workingStock.get(productId);
                return new ShortProduct(productId, names.get(productId), available == null ? 0 : available);
            }

            @Override
            public Optional<BigDecimal> reserve(long productId, int quantity) {
                reserved.add(productId);
                // Same condition as the UPDATE in architecture note D1: only if enough is left.
                Integer available = workingStock.get(productId);
                if (available == null || available < quantity) {
                    return Optional.empty();
                }
                workingStock.put(productId, available - quantity);
                return Optional.of(prices.get(productId));
            }

            @Override
            public long save(long customerId, List<OrderLine> lines) {
                long id = workingOrders.size() + 1;
                workingOrders.add(new PlacedOrder(id, customerId, OrderStatus.CREATED, List.copyOf(lines)));
                return id;
            }

            @Override
            public boolean changeStatus(long orderId, OrderStatus from, OrderStatus to) {
                if (statusChangesFail) {
                    throw new IllegalStateException("Could not change the status: connection refused");
                }
                // Same condition as the UPDATE: only if the order has the status "from" now.
                for (int i = 0; i < workingOrders.size(); i++) {
                    PlacedOrder order = workingOrders.get(i);
                    if (order.id() == orderId && order.status() == from) {
                        workingOrders.set(i, new PlacedOrder(order.id(), order.customerId(), to, order.lines()));
                        return true;
                    }
                }
                return false;
            }

            @Override
            public boolean exists(long orderId) {
                return workingOrders.stream().anyMatch(order -> order.id() == orderId);
            }

            @Override
            public void saveDeliveryTime(long orderId, Instant deliveredAt) {
                workingDeliveries.put(orderId, deliveredAt);
            }
        });
        // Commit: only reached when the work didn't throw.
        stock.clear();
        stock.putAll(workingStock);
        saved.clear();
        saved.addAll(workingOrders);
        deliveryTimes.clear();
        deliveryTimes.putAll(workingDeliveries);
        return result;
    }
}
