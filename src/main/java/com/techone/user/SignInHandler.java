package com.techone.user;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.techone.JsonResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.logging.Logger;

/**
 * Answers {@code POST /sign-in}. The request body is JSON with the email and password. When they
 * are right, the answer is 200 with a session token and the user's role; the token goes in the
 * header {@code Authorization: Bearer <token>} of later requests. A wrong email or password gets
 * 401, and a body that isn't the expected JSON gets 400. When the database can't be reached the
 * answer is 503, and a warning is logged without the email or password.
 */
public final class SignInHandler implements HttpHandler {

    private static final Logger LOG = Logger.getLogger(SignInHandler.class.getName());
    private static final Gson GSON = new Gson();

    private final SignInService signIn;
    private final Sessions sessions;

    public SignInHandler(SignInService signIn, Sessions sessions) {
        this.signIn = signIn;
        this.sessions = sessions;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try (exchange) {
            Optional<SignInRequest> request = readRequest(exchange);
            if (request.isEmpty()) {
                JsonResponse.error(exchange, 400, "Send email and password as JSON");
                return;
            }

            Optional<User> user;
            try {
                user = signIn.signIn(request.get().email(), request.get().password());
            } catch (RuntimeException e) {
                LOG.warning("Sign-in failed: " + e.getMessage());
                JsonResponse.error(exchange, 503, "Sign-in is not available right now");
                return;
            }
            if (user.isEmpty()) {
                JsonResponse.error(exchange, 401, "Wrong email or password");
                return;
            }

            String token = sessions.start(user.get());
            JsonResponse.send(exchange, 200,
                    GSON.toJson(new SignInAnswer(token, user.get().email(), user.get().role())));
        }
    }

    /** The JSON request, or empty when the body isn't JSON or the email or password is missing. */
    private static Optional<SignInRequest> readRequest(HttpExchange exchange) throws IOException {
        String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        try {
            SignInRequest request = GSON.fromJson(body, SignInRequest.class);
            if (request == null || request.email() == null || request.password() == null) {
                return Optional.empty();
            }
            return Optional.of(request);
        } catch (JsonParseException e) {
            return Optional.empty();
        }
    }

    private record SignInRequest(String email, String password) {
    }

    private record SignInAnswer(String token, String email, Role role) {
    }
}
