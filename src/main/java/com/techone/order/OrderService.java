package com.techone.order;

import com.techone.user.User;
import java.math.BigDecimal;
import java.time.Clock;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** ORDER-01: places a customer's order, taking the stock it needs. */
public final class OrderService {

    private final OrderRepository orders;
    private final PaymentGateway payments;
    private final Clock clock;

    public OrderService(OrderRepository orders, PaymentGateway payments, Clock clock) {
        this.orders = orders;
        this.payments = payments;
        this.clock = clock;
    }

    /**
     * Places an order for the customer and returns it. In one transaction, each line takes its
     * quantity out of the product's stock, then the order is saved with status Created. Then the
     * payment service charges the total, and the order becomes Paid (ORDER-03).
     *
     * <p>The lines are reserved in productId order. In the database a reserved product stays locked
     * until the transaction ends, so two orders for the same products lock them in the same order
     * and can't wait for each other.
     *
     * @throws InvalidOrderException if the order has no lines or a quantity is 0 or less
     * @throws InsufficientStockException if a product doesn't have enough stock
     */
    public PlacedOrder placeOrder(User customer, List<RequestedLine> lines) {
        requireValid(lines);
        PlacedOrder created = orders.inTransaction(transaction -> {
            List<OrderLine> placed = new ArrayList<>();
            List<RequestedLine> byProduct = lines.stream()
                    .sorted(Comparator.comparingLong(RequestedLine::productId))
                    .toList();
            for (RequestedLine line : byProduct) {
                BigDecimal price = transaction.reserve(line.productId(), line.quantity())
                        .orElseThrow(() -> new InsufficientStockException(line.productId()));
                placed.add(new OrderLine(line.productId(), line.quantity(), price));
            }
            long id = transaction.save(customer.id(), placed);
            return new PlacedOrder(id, customer.id(), OrderStatus.CREATED, List.copyOf(placed));
        });
        // Paid only after the order is saved, so an order that is short is never charged.
        payments.charge(created.id(), total(created.lines()));
        moveTo(created.id(), OrderStatus.PAID);
        return new PlacedOrder(created.id(), created.customerId(), OrderStatus.PAID, created.lines());
    }

    private static BigDecimal total(List<OrderLine> lines) {
        return lines.stream()
                .map(line -> line.unitPrice().multiply(BigDecimal.valueOf(line.quantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Moves an order to its next status (ORDER-03): Created, Paid, Shipped, Delivered. The time
     * of delivery is saved with the last step, because the return window starts there (A-06).
     *
     * @throws OrderNotFoundException if there is no order with this id
     * @throws InvalidOrderStepException if this would skip or reverse a step
     */
    public void moveTo(long orderId, OrderStatus status) {
        boolean moved = status.previous()
                .map(from -> orders.inTransaction(transaction -> {
                    boolean changed = transaction.changeStatus(orderId, from, status);
                    if (!changed && !transaction.exists(orderId)) {
                        throw new OrderNotFoundException(orderId);
                    }
                    if (changed && status == OrderStatus.DELIVERED) {
                        transaction.saveDeliveryTime(orderId, clock.instant());
                    }
                    return changed;
                }))
                .orElse(false);
        if (!moved) {
            throw new InvalidOrderStepException(orderId, status);
        }
    }

    /** The customer's own orders, oldest first (ORDER-03). */
    public List<CustomerOrder> ordersOf(User customer) {
        return orders.ordersOf(customer.id());
    }

    /** Checks the order before any stock is touched. */
    private static void requireValid(List<RequestedLine> lines) {
        if (lines.isEmpty()) {
            throw new InvalidOrderException("An order needs at least one product");
        }
        for (RequestedLine line : lines) {
            if (line.quantity() <= 0) {
                throw new InvalidOrderException(
                        "Quantity must be 1 or more, product " + line.productId() + " has " + line.quantity());
            }
        }
    }
}
