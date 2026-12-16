package com.techone.order;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.techone.JsonResponse;
import com.techone.user.Sessions;
import java.io.IOException;

/**
 * Answers {@code POST /orders}: a signed-in customer places an order. The request carries the
 * customer's token in the header {@code Authorization: Bearer <token>} and the products as JSON,
 * for example {@code {"lines":[{"productId":1,"quantity":3}]}}.
 */
public final class OrderHandler implements HttpHandler {

    private final OrderService orders;
    private final Sessions sessions;

    public OrderHandler(OrderService orders, Sessions sessions) {
        this.orders = orders;
        this.sessions = sessions;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try (exchange) {
            JsonResponse.error(exchange, 501, "Not implemented yet");
        }
    }
}
