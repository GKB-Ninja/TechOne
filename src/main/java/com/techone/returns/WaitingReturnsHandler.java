package com.techone.returns;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.techone.JsonResponse;
import java.io.IOException;

/**
 * RETURN-05: answers {@code GET /returns/waiting}: the returns waiting for a decision (SR-17).
 * {@link com.techone.user.StaffOnly} wraps this handler, so only staff get here.
 */
public final class WaitingReturnsHandler implements HttpHandler {

    private final ReturnService returns;

    public WaitingReturnsHandler(ReturnService returns) {
        this.returns = returns;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        // Skeleton for the failing tests: there is no list yet.
        try (exchange) {
            JsonResponse.error(exchange, 501, "Not there yet");
        }
    }
}
