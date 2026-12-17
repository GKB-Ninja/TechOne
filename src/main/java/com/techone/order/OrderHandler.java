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
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;

/**
 * Answers {@code POST /orders}: a signed-in customer places an order. The request carries the
 * customer's token in the header {@code Authorization: Bearer <token>} and the products as JSON,
 * for example {@code {"lines":[{"productId":1,"quantity":3}]}}.
 *
 * <p>The answer is 201 with the order. Without a valid token it is 401, and for staff it is 403:
 * only customers order (CR-4; the client decided on 2026-12-16 that staff accounts cannot order).
 * Not enough stock gets 409 with the product's id, and a quantity below 1, an empty order or a
 * body that isn't the expected JSON gets 400. A refused request changes nothing. Other methods
 * than POST get 405, and when the database can't be reached the answer is 503.
 */
public final class OrderHandler implements HttpHandler {

    private static final Logger LOG = Logger.getLogger(OrderHandler.class.getName());
    private static final Gson GSON = new Gson();

    private final OrderService orders;
    private final Sessions sessions;

    public OrderHandler(OrderService orders, Sessions sessions) {
        this.orders = orders;
        this.sessions = sessions;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try (exchange) {
            if (!"POST".equals(exchange.getRequestMethod())) {
                exchange.getResponseHeaders().set("Allow", "POST");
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

            Optional<OrderRequest> request = readRequest(exchange);
            if (request.isEmpty()) {
                JsonResponse.error(exchange, 400, "Send the products as JSON lines with productId and quantity");
                return;
            }

            try {
                PlacedOrder order = orders.placeOrder(user.get(), request.get().lines());
                JsonResponse.send(exchange, 201, GSON.toJson(order));
            } catch (InsufficientStockException e) {
                JsonResponse.send(exchange, 409, GSON.toJson(new StockAnswer(e.getMessage(), e.productId())));
            } catch (InvalidOrderException e) {
                JsonResponse.error(exchange, 400, e.getMessage());
            } catch (RuntimeException e) {
                LOG.warning("Order failed: " + e.getMessage());
                JsonResponse.error(exchange, 503, "Ordering is not available right now");
            }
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

    private record StockAnswer(String error, long productId) {
    }
}
