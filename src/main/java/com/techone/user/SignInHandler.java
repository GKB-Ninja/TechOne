package com.techone.user;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;

/**
 * Answers {@code POST /sign-in}. The request body is JSON with the email and password. When they
 * are right, the answer is 200 with a session token and the user's role; the token goes in the
 * header {@code Authorization: Bearer <token>} of later requests. A wrong email or password gets
 * 401, and a body that isn't the expected JSON gets 400.
 */
public final class SignInHandler implements HttpHandler {

    private final SignInService signIn;
    private final Sessions sessions;

    public SignInHandler(SignInService signIn, Sessions sessions) {
        this.signIn = signIn;
        this.sessions = sessions;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try (exchange) {
            // Not implemented yet.
            exchange.sendResponseHeaders(501, -1);
        }
    }
}
