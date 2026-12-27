package com.techone.order;

import com.google.gson.Gson;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.techone.JsonResponse;
import java.io.IOException;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * ORDER-03: answers {@code POST /orders/<id>/ship} (staff hand the order to the delivery service)
 * and {@code POST /orders/<id>/deliver} (the delivery service's message that it was delivered). The
 * delivery service is simulated and has no account, so staff send that message for it.
 * {@link com.techone.user.StaffOnly} wraps this handler, so only staff get here.
 *
 * <p>The answer is 200 with the order's id and new status. Skipping or reversing a step gets 409,
 * and an order that doesn't exist or another path gets 404; in both cases nothing changes. Other
 * methods than POST get 405, and when the database can't be reached the answer is 503.
 */
public final class OrderStepHandler implements HttpHandler {

    private static final Logger LOG = Logger.getLogger(OrderStepHandler.class.getName());
    private static final Gson GSON = new Gson();
    private static final Pattern PATH = Pattern.compile("/orders/(\\d{1,18})/(ship|deliver)");

    private final OrderService orders;

    public OrderStepHandler(OrderService orders) {
        this.orders = orders;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try (exchange) {
            Matcher path = PATH.matcher(exchange.getRequestURI().getPath());
            if (!path.matches()) {
                JsonResponse.error(exchange, 404, "Not found");
                return;
            }
            if (!"POST".equals(exchange.getRequestMethod())) {
                exchange.getResponseHeaders().set("Allow", "POST");
                exchange.sendResponseHeaders(405, -1);
                return;
            }

            long orderId = Long.parseLong(path.group(1));
            OrderStatus status = path.group(2).equals("ship") ? OrderStatus.SHIPPED : OrderStatus.DELIVERED;
            try {
                orders.moveTo(orderId, status);
                JsonResponse.send(exchange, 200, GSON.toJson(new StepAnswer(orderId, status)));
            } catch (OrderNotFoundException e) {
                JsonResponse.error(exchange, 404, e.getMessage());
            } catch (InvalidOrderStepException e) {
                JsonResponse.error(exchange, 409, e.getMessage());
            } catch (RuntimeException e) {
                LOG.warning("Order step failed: " + e.getMessage());
                JsonResponse.error(exchange, 503, "Orders are not available right now");
            }
        }
    }

    private record StepAnswer(long id, OrderStatus status) {
    }
}
