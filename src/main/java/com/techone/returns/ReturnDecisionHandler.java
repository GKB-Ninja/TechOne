package com.techone.returns;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.techone.JsonResponse;
import com.techone.user.Sessions;
import com.techone.user.User;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * RETURN-03: answers {@code POST /returns/<id>/approve} and {@code POST /returns/<id>/reject}
 * (SR-15). A rejection carries the reason the customer will see as JSON, for example
 * {@code {"reason":"Requested by mistake"}}.
 *
 * <p>RETURN-04: also answers {@code POST /returns/<id>/record} (SR-16, form FS-2), with what happened
 * to the item of an approved return as JSON, for example {@code {"outcome":"GOOD"}}. The outcomes are
 * the names in {@link ItemOutcome}. {@link com.techone.user.StaffOnly} wraps this handler, so only
 * staff get here.
 *
 * <p>The answer is 200 with the return's id and new status. A rejection without a reason and an
 * unknown or missing outcome get 400, a return that doesn't exist or another path 404. A decision on
 * a return that is not Requested, or an outcome for one that is not Approved, gets 409. In all these
 * cases nothing changes. Other methods than POST get 405, and when the database can't be reached the
 * answer is 503.
 */
public final class ReturnDecisionHandler implements HttpHandler {

    private static final Logger LOG = Logger.getLogger(ReturnDecisionHandler.class.getName());
    private static final Gson GSON = new Gson();
    private static final Pattern PATH = Pattern.compile("/returns/(\\d{1,18})/(approve|reject|record)");

    private final ReturnService returns;
    private final Sessions sessions;

    public ReturnDecisionHandler(ReturnService returns, Sessions sessions) {
        this.returns = returns;
        this.sessions = sessions;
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

            // StaffOnly has already checked this user; here it says who did this, for the history.
            User staff = sessions.signedInUser(exchange).orElseThrow();
            long returnId = Long.parseLong(path.group(1));
            try {
                ReturnStatus status;
                switch (path.group(2)) {
                    case "approve" -> {
                        returns.approve(staff, returnId);
                        status = ReturnStatus.APPROVED;
                    }
                    case "reject" -> {
                        returns.reject(staff, returnId, readReason(exchange));
                        status = ReturnStatus.REJECTED;
                    }
                    default -> {
                        ItemOutcome outcome = readOutcome(exchange);
                        if (outcome == null) {
                            JsonResponse.error(exchange, 400, "Send the outcome as JSON: {\"outcome\": \"GOOD\"},"
                                    + " \"DAMAGED\" or \"NEVER_RECEIVED\"");
                            return;
                        }
                        returns.recordItem(staff, returnId, outcome);
                        status = outcome.status();
                    }
                }
                JsonResponse.send(exchange, 200, GSON.toJson(new DecisionAnswer(returnId, status)));
            } catch (MissingReasonException e) {
                JsonResponse.error(exchange, 400, e.getMessage() + " as JSON: {\"reason\": \"...\"}");
            } catch (ReturnNotFoundException e) {
                JsonResponse.error(exchange, 404, e.getMessage());
            } catch (InvalidReturnStepException e) {
                JsonResponse.error(exchange, 409, e.getMessage());
            } catch (RuntimeException e) {
                LOG.warning("Return step failed: " + e.getMessage());
                JsonResponse.error(exchange, 503, "Returns are not available right now");
            }
        }
    }

    /** The reason in the JSON body, or null when the body isn't JSON or has none. */
    private static String readReason(HttpExchange exchange) throws IOException {
        String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        try {
            DecisionBody parsed = GSON.fromJson(body, DecisionBody.class);
            return parsed == null ? null : parsed.reason();
        } catch (JsonParseException e) {
            return null;
        }
    }

    /** The outcome in the JSON body, or null when the body isn't JSON or has no known outcome. */
    private static ItemOutcome readOutcome(HttpExchange exchange) throws IOException {
        String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        try {
            RecordBody parsed = GSON.fromJson(body, RecordBody.class);
            return parsed == null ? null : parsed.outcome();
        } catch (JsonParseException e) {
            return null;
        }
    }

    private record DecisionBody(String reason) {
    }

    private record RecordBody(ItemOutcome outcome) {
    }

    private record DecisionAnswer(long id, ReturnStatus status) {
    }
}
