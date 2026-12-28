package com.techone.returns;

import com.google.gson.Gson;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.techone.JsonResponse;
import java.io.IOException;
import java.util.List;
import java.util.logging.Logger;

/**
 * RETURN-05: answers {@code GET /returns/waiting}: the returns waiting for a decision (SR-17).
 * {@link com.techone.user.StaffOnly} wraps this handler, so only staff get here.
 *
 * <p>The answer is 200 with the list, oldest request first. Another path gets 404, another method
 * than GET 405, and when the database can't be reached the answer is 503.
 */
public final class WaitingReturnsHandler implements HttpHandler {

    private static final Logger LOG = Logger.getLogger(WaitingReturnsHandler.class.getName());
    private static final Gson GSON = new Gson();

    private final ReturnService returns;

    public WaitingReturnsHandler(ReturnService returns) {
        this.returns = returns;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try (exchange) {
            // The server also sends longer paths here, such as /returns/waiting/abc.
            if (!exchange.getRequestURI().getPath().equals(exchange.getHttpContext().getPath())) {
                JsonResponse.error(exchange, 404, "Not found");
                return;
            }
            if (!"GET".equals(exchange.getRequestMethod())) {
                exchange.getResponseHeaders().set("Allow", "GET");
                exchange.sendResponseHeaders(405, -1);
                return;
            }

            List<WaitingAnswer> list;
            try {
                list = returns.waitingForDecision().stream().map(WaitingAnswer::of).toList();
            } catch (RuntimeException e) {
                LOG.warning("Waiting list failed: " + e.getMessage());
                JsonResponse.error(exchange, 503, "Returns are not available right now");
                return;
            }
            JsonResponse.send(exchange, 200, GSON.toJson(list));
        }
    }

    /** One waiting return as JSON; the time is written as text, for example 2027-03-05T09:00:00Z. */
    private record WaitingAnswer(long id, long customerId, long orderId, long orderLineId, long productId,
            String productName, int quantity, String requestedAt) {

        static WaitingAnswer of(TrackedReturn waiting) {
            ReturnedItem item = waiting.item();
            return new WaitingAnswer(waiting.id(), waiting.customerId(), item.orderId(), item.orderLineId(),
                    item.productId(), item.productName(), item.quantity(), waiting.requestedAt().toString());
        }
    }
}
