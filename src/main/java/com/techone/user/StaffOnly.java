package com.techone.user;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;

/**
 * Wraps a staff-only action, such as changing stock (INVENTORY-01) or deciding a return
 * (RETURN-03). The request must carry a staff user's token in the header
 * {@code Authorization: Bearer <token>}. Without a valid token the answer is 401, for a customer
 * it is 403, and in both cases the action never runs, so nothing changes.
 */
public final class StaffOnly implements HttpHandler {

    private final Sessions sessions;
    private final HttpHandler action;

    public StaffOnly(Sessions sessions, HttpHandler action) {
        this.sessions = sessions;
        this.action = action;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        // Not implemented yet: the action runs for everyone.
        action.handle(exchange);
    }
}
