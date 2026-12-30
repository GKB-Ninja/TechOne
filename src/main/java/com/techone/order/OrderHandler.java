package com.techone.order;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.techone.JsonResponse;
import com.techone.user.Access;
import com.techone.user.AccessDeniedException;
import com.techone.user.Sessions;
import com.techone.user.User;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.logging.Logger;

/**
 * Answers {@code POST /orders}: a signed-in customer places an order, and {@code GET /orders}: the
 * customer's own orders with their status and delivery time (ORDER-03). The request carries the
 * customer's token in the header {@code Authorization: Bearer <token>}. A new order also carries the
 * products as JSON, for example {@code {"lines":[{"productId":1,"quantity":3}]}}.
 *
 * <p>The answer is 201 with the new order, or 200 with the list. Without a valid token it is 401,
 * and for staff it is 403: only customers order (CR-4; the client decided on 2026-12-16 that staff
 * accounts cannot order).
 * Not enough stock gets 409 naming every short product with its name and how many are left
 * (CR-12), and a quantity below 1, an empty order or a body that isn't the expected JSON gets
 * 400. A refused request changes nothing. Other methods than GET and POST get 405, and when the
 * database can't be reached the answer is 503.
 */
public final class OrderHandler implements HttpHandler {

    private static final Logger LOG = Logger.getLogger(OrderHandler.class.getName());
    private static final Gson GSON = new Gson();

    private final OrderService orders;
    private final Sessions sessions;
    private final BiFunction<Instant, String, LocalDate> lastReturnDay;

    /**
     * @param lastReturnDay the last day a return can be requested for a line delivered at a given
     *     time, by its product's category (RETURN-01, SR-14; RETURN-06, CH-1). The rule lives with the
     *     returns, so it is handed in here.
     */
    public OrderHandler(OrderService orders, Sessions sessions,
            BiFunction<Instant, String, LocalDate> lastReturnDay) {
        this.orders = orders;
        this.sessions = sessions;
        this.lastReturnDay = lastReturnDay;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try (exchange) {
            String method = exchange.getRequestMethod();
            if (!"GET".equals(method) && !"POST".equals(method)) {
                exchange.getResponseHeaders().set("Allow", "GET, POST");
                exchange.sendResponseHeaders(405, -1);
                return;
            }

            Optional<User> user = sessions.signedInUser(exchange);
            try {
                Access.requireCustomer(user);
            } catch (AccessDeniedException e) {
                if (e.reason() == AccessDeniedException.Reason.NOT_SIGNED_IN) {
                    exchange.getResponseHeaders().set("WWW-Authenticate", "Bearer");
                    JsonResponse.error(exchange, 401, "Sign in first");
                } else {
                    JsonResponse.error(exchange, 403, "Only customers can order");
                }
                return;
            }

            if ("GET".equals(method)) {
                listOrders(exchange, user.get());
            } else {
                placeOrder(exchange, user.get());
            }
        }
    }

    private void listOrders(HttpExchange exchange, User customer) throws IOException {
        List<OrderAnswer> list;
        try {
            list = orders.ordersOf(customer).stream().map(order -> OrderAnswer.of(order, lastReturnDay)).toList();
        } catch (RuntimeException e) {
            LOG.warning("Order list failed: " + e.getMessage());
            JsonResponse.error(exchange, 503, "Orders are not available right now");
            return;
        }
        JsonResponse.send(exchange, 200, GSON.toJson(list));
    }

    private void placeOrder(HttpExchange exchange, User customer) throws IOException {
        Optional<OrderRequest> request = readRequest(exchange);
        if (request.isEmpty()) {
            JsonResponse.error(exchange, 400, "Send the products as JSON lines with productId and quantity");
            return;
        }

        try {
            PlacedOrder order = orders.placeOrder(customer, request.get().lines());
            JsonResponse.send(exchange, 201, GSON.toJson(order));
        } catch (InsufficientStockException e) {
            JsonResponse.send(exchange, 409, GSON.toJson(new StockAnswer(e.getMessage(), e.shortProducts())));
        } catch (InvalidOrderException e) {
            JsonResponse.error(exchange, 400, e.getMessage());
        } catch (RuntimeException e) {
            LOG.warning("Order failed: " + e.getMessage());
            JsonResponse.error(exchange, 503, "Ordering is not available right now");
        }
    }

    /** The JSON request, or empty when the body isn't JSON or has no lines. */
    private static Optional<OrderRequest> readRequest(HttpExchange exchange) throws IOException {
        String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        try {
            OrderRequest request = GSON.fromJson(body, OrderRequest.class);
            if (request == null || request.lines() == null || request.lines().contains(null)) {
                return Optional.empty();
            }
            return Optional.of(request);
        } catch (JsonParseException e) {
            return Optional.empty();
        }
    }

    private record OrderRequest(List<RequestedLine> lines) {
    }

    /**
     * One order in the list. {@code deliveredAt} is left out of the JSON until the order is
     * delivered, and so is each line's {@code lastReturnDay}.
     */
    private record OrderAnswer(long id, OrderStatus status, String deliveredAt, List<LineAnswer> lines) {

        static OrderAnswer of(CustomerOrder order, BiFunction<Instant, String, LocalDate> lastReturnDay) {
            return new OrderAnswer(order.id(), order.status(),
                    order.deliveredAt().map(Instant::toString).orElse(null),
                    order.lines().stream().map(line -> LineAnswer.of(order, line, lastReturnDay)).toList());
        }
    }

    /**
     * One line of an order. RETURN-06: each line has its own last return day, because the window
     * depends on the product's category (CH-1).
     */
    private record LineAnswer(long id, long productId, int quantity, BigDecimal unitPrice,
            String lastReturnDay) {

        static LineAnswer of(CustomerOrder order, CustomerOrder.Line line,
                BiFunction<Instant, String, LocalDate> lastReturnDay) {
            return new LineAnswer(line.id(), line.productId(), line.quantity(), line.unitPrice(),
                    order.deliveredAt().map(at -> lastReturnDay.apply(at, line.category()))
                            .map(LocalDate::toString).orElse(null));
        }
    }

    /** CR-12: the refusal names every short product with how many are left (SR-7). */
    private record StockAnswer(String error, List<ShortProduct> shortProducts) {
    }
}
