package com.techone.returns;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.techone.JsonResponse;
import com.techone.user.Sessions;
import java.io.IOException;

/**
 * RETURN-01: answers {@code POST /returns}: a signed-in customer requests a return of one order
 * line (SR-13, form FS-1). The request carries the customer's token in the header
 * {@code Authorization: Bearer <token>} and the line as JSON, for example {@code {"orderLineId":11}}.
 */
public final class ReturnHandler implements HttpHandler {

    private final ReturnService returns;
    private final Sessions sessions;

    public ReturnHandler(ReturnService returns, Sessions sessions) {
        this.returns = returns;
        this.sessions = sessions;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try (exchange) {
            JsonResponse.error(exchange, 501, "Not implemented yet");
        }
    }
}
