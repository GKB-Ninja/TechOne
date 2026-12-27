package com.techone.order;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.techone.JsonResponse;
import java.io.IOException;

/** ORDER-03: answers {@code POST /orders/<id>/ship} and {@code POST /orders/<id>/deliver}. */
public final class OrderStepHandler implements HttpHandler {

    private final OrderService orders;

    public OrderStepHandler(OrderService orders) {
        this.orders = orders;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try (exchange) {
            // Red: no step is made yet.
            JsonResponse.error(exchange, 501, "Not built yet");
        }
    }
}
