package com.techone.returns;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.techone.JsonResponse;
import com.techone.user.Sessions;
import java.io.IOException;

/**
 * RETURN-03: answers {@code POST /returns/<id>/approve} and {@code POST /returns/<id>/reject}.
 * {@link com.techone.user.StaffOnly} wraps this handler, so only staff get here.
 */
public final class ReturnDecisionHandler implements HttpHandler {

    private final ReturnService returns;
    private final Sessions sessions;

    public ReturnDecisionHandler(ReturnService returns, Sessions sessions) {
        this.returns = returns;
        this.sessions = sessions;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try (exchange) {
            // Skeleton for the failing test: nothing is decided yet.
            JsonResponse.error(exchange, 501, "Not implemented yet");
        }
    }
}
