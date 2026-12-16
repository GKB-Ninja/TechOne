package com.techone.order;

import com.techone.user.User;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** ORDER-01: places a customer's order, taking the stock it needs. */
public final class OrderService {

    private final OrderRepository orders;

    public OrderService(OrderRepository orders) {
        this.orders = orders;
    }

    /**
     * Places an order for the customer and returns it. In one transaction, each line takes its
     * quantity out of the product's stock, then the order is saved with status Created.
     */
    public PlacedOrder placeOrder(User customer, List<RequestedLine> lines) {
        return orders.inTransaction(transaction -> {
            List<OrderLine> placed = new ArrayList<>();
            for (RequestedLine line : lines) {
                BigDecimal price = transaction.reserve(line.productId(), line.quantity())
                        .orElseThrow(() -> new InsufficientStockException(line.productId()));
                placed.add(new OrderLine(line.productId(), line.quantity(), price));
            }
            long id = transaction.save(customer.id(), placed);
            return new PlacedOrder(id, customer.id(), OrderStatus.CREATED, List.copyOf(placed));
        });
    }
}
