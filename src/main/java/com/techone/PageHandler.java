package com.techone;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;

/**
 * UI-01: serves the browser pages from one folder on the classpath. The pages only call the JSON
 * API, so every rule stays in the services (architecture note D2). Any other path gets 404.
 */
final class PageHandler implements HttpHandler {

    private final String folder;

    /** @param folder the classpath folder the pages are in, such as {@code /pages} */
    PageHandler(String folder) {
        this.folder = folder;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        // UI-01 skeleton: no page is served yet.
        JsonResponse.error(exchange, 404, "Not found");
    }
}
