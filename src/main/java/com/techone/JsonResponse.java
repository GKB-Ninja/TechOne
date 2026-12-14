package com.techone;

import com.google.gson.Gson;
import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/** Writes a JSON answer with its status code. Shared by the handlers that answer with JSON. */
public final class JsonResponse {

    private static final Gson GSON = new Gson();

    private JsonResponse() {
    }

    /** Sends the status code and the JSON body. The caller still closes the exchange. */
    public static void send(HttpExchange exchange, int status, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }

    /** Sends the status code and {@code {"error":"<message>"}}. The caller still closes the exchange. */
    public static void error(HttpExchange exchange, int status, String message) throws IOException {
        send(exchange, status, GSON.toJson(new ErrorBody(message)));
    }

    private record ErrorBody(String error) {
    }
}
