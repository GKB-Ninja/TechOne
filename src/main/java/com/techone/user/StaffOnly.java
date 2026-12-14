package com.techone.user;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

/**
 * Wraps a staff-only action, such as changing stock (INVENTORY-01) or deciding a return
 * (RETURN-03). The request must carry a staff user's token in the header
 * {@code Authorization: Bearer <token>}. Without a valid token the answer is 401, for a customer
 * it is 403, and in both cases the action never runs, so nothing changes.
 */
public final class StaffOnly implements HttpHandler {

    private static final String BEARER = "Bearer ";

    private final Sessions sessions;
    private final HttpHandler action;

    public StaffOnly(Sessions sessions, HttpHandler action) {
        this.sessions = sessions;
        this.action = action;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        Optional<User> user = bearerToken(exchange).flatMap(sessions::find);
        try {
            Access.requireStaff(user);
        } catch (AccessDeniedException e) {
            refuse(exchange, e.reason());
            return;
        }
        action.handle(exchange);
    }

    private static Optional<String> bearerToken(HttpExchange exchange) {
        String header = exchange.getRequestHeaders().getFirst("Authorization");
        if (header == null || !header.startsWith(BEARER)) {
            return Optional.empty();
        }
        return Optional.of(header.substring(BEARER.length()));
    }

    private static void refuse(HttpExchange exchange, AccessDeniedException.Reason reason) throws IOException {
        try (exchange) {
            int status;
            String body;
            if (reason == AccessDeniedException.Reason.NOT_SIGNED_IN) {
                status = 401;
                body = "{\"error\":\"Sign in first\"}";
                exchange.getResponseHeaders().set("WWW-Authenticate", "Bearer");
            } else {
                status = 403;
                body = "{\"error\":\"Only staff can do this\"}";
            }
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
            exchange.sendResponseHeaders(status, bytes.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(bytes);
            }
        }
    }
}
