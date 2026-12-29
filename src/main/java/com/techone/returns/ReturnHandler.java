package com.techone.returns;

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
 * RETURN-01: answers {@code POST /returns}: a signed-in customer requests a return of one order
 * line (SR-13, form FS-1), and {@code GET /returns}: the customer's own returns with their history
 * (RETURN-05, SR-18). The request carries the customer's token in the header
 * {@code Authorization: Bearer <token>}. A new request also carries the line as JSON, for example
 * {@code {"orderLineId":11}}.
 *
 * <p>The answer is 201 with the request, or 200 with the list. Without a valid token it is 401, and
 * for staff 403: only customers request returns. A line that doesn't exist or isn't on the customer's own orders gets
 * 404, without saying which. An order not delivered yet, a request after the window and a second
 * request for the same line get 409 with the reason (decision table DT-1). A body that isn't the
 * expected JSON gets 400, a longer path such as {@code /returnsabc} 404, another method than GET and
 * POST 405, and when the database can't be reached the answer is 503. A refused request saves
 * nothing. Paths under {@code /returns/} go to {@link ReturnDecisionHandler} and
 * {@link WaitingReturnsHandler}, which are staff-only.
 */
public final class ReturnHandler implements HttpHandler {

    private static final Logger LOG = Logger.getLogger(ReturnHandler.class.getName());
    private static final Gson GSON = new Gson();

    private final ReturnService returns;
    private final Sessions sessions;

    public ReturnHandler(ReturnService returns, Sessions sessions) {
        this.returns = returns;
        this.sessions = sessions;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try (exchange) {
            // The server also sends longer paths here, such as /returnsabc.
            if (!exchange.getRequestURI().getPath().equals(exchange.getHttpContext().getPath())) {
                JsonResponse.error(exchange, 404, "Not found");
                return;
            }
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
                    JsonResponse.error(exchange, 403, "Only customers can request and follow their returns");
                }
                return;
            }

            if ("GET".equals(method)) {
                listReturns(exchange, user.get());
            } else {
                requestReturn(exchange, user.get());
            }
        }
    }

    private void listReturns(HttpExchange exchange, User customer) throws IOException {
        List<ReturnAnswer> list;
        try {
            list = returns.returnsOf(customer).stream().map(ReturnAnswer::of).toList();
        } catch (RuntimeException e) {
            LOG.warning("Return list failed: " + e.getMessage());
            JsonResponse.error(exchange, 503, "Returns are not available right now");
            return;
        }
        JsonResponse.send(exchange, 200, GSON.toJson(list));
    }

    private void requestReturn(HttpExchange exchange, User customer) throws IOException {
        Optional<Long> orderLineId = readOrderLineId(exchange);
        if (orderLineId.isEmpty()) {
            JsonResponse.error(exchange, 400, "Send the order line as JSON: {\"orderLineId\": <id>}");
            return;
        }

        try {
            ReturnRequest request = returns.requestReturn(customer, orderLineId.get());
            JsonResponse.send(exchange, 201, GSON.toJson(RequestAnswer.of(request)));
        } catch (ReturnRefusedException e) {
            int status = e.reason() == ReturnRefusedException.Reason.NOT_FOUND ? 404 : 409;
            JsonResponse.error(exchange, status, e.getMessage());
        } catch (RuntimeException e) {
            LOG.warning("Return request failed: " + e.getMessage());
            JsonResponse.error(exchange, 503, "Returns are not available right now");
        }
    }

    /** The order line id in the JSON body, or empty when the body isn't JSON or has none. */
    private static Optional<Long> readOrderLineId(HttpExchange exchange) throws IOException {
        String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        try {
            ReturnBody parsed = GSON.fromJson(body, ReturnBody.class);
            return parsed == null ? Optional.empty() : Optional.ofNullable(parsed.orderLineId());
        } catch (JsonParseException e) {
            return Optional.empty();
        }
    }

    private record ReturnBody(Long orderLineId) {
    }

    /**
     * One return in the customer's list. {@code reason} and {@code nextStep} are left out of the
     * JSON when there is none. Who made a change is saved but not shown to the customer (SR-18).
     */
    private record ReturnAnswer(long id, long orderId, long orderLineId, long productId, String productName,
            int quantity, ReturnStatus status, List<ChangeAnswer> changes, String reason, String nextStep) {

        static ReturnAnswer of(TrackedReturn tracked) {
            ReturnedItem item = tracked.item();
            return new ReturnAnswer(tracked.id(), item.orderId(), item.orderLineId(), item.productId(),
                    item.productName(), item.quantity(), tracked.status(),
                    tracked.changes().stream().map(ChangeAnswer::of).toList(),
                    tracked.reason().orElse(null), tracked.nextStep().orElse(null));
        }
    }

    private record ChangeAnswer(ReturnStatus status, String at) {

        static ChangeAnswer of(ReturnStatusChange change) {
            return new ChangeAnswer(change.to(), change.changedAt().toString());
        }
    }

    /** The new request as JSON; the time is written as text, for example 2027-03-05T09:00:00Z. */
    private record RequestAnswer(long id, long orderLineId, ReturnStatus status, String requestedAt) {

        static RequestAnswer of(ReturnRequest request) {
            return new RequestAnswer(request.id(), request.orderLineId(), request.status(),
                    request.requestedAt().toString());
        }
    }
}
