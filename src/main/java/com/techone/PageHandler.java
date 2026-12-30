package com.techone;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * UI-01: serves the browser pages from one folder on the classpath. The pages only call the JSON
 * API, so every rule stays in the services (architecture note D2). Any other path gets 404.
 */
final class PageHandler implements HttpHandler {

    /** A page is a plain file name in the folder: no folders, no dots before the type. */
    private static final Pattern PAGE = Pattern.compile("/([a-z0-9-]+)\\.(html|js|css)");

    private static final Map<String, String> TYPES = Map.of(
            "html", "text/html; charset=utf-8",
            "js", "text/javascript; charset=utf-8",
            "css", "text/css; charset=utf-8");

    private final String folder;

    /** @param folder the classpath folder the pages are in, such as {@code /pages} */
    PageHandler(String folder) {
        this.folder = folder;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try (exchange) {
            answer(exchange);
        }
    }

    private void answer(HttpExchange exchange) throws IOException {
        if (!"GET".equals(exchange.getRequestMethod())) {
            exchange.getResponseHeaders().set("Allow", "GET");
            JsonResponse.error(exchange, 405, "Pages can only be read");
            return;
        }
        // The raw path, so an encoded slash or dot can't slip past the check.
        String path = exchange.getRequestURI().getRawPath();
        Matcher page = PAGE.matcher("/".equals(path) ? "/index.html" : path);
        if (!page.matches()) {
            JsonResponse.error(exchange, 404, "Not found");
            return;
        }
        try (InputStream file = PageHandler.class.getResourceAsStream(folder + page.group(0))) {
            if (file == null) {
                JsonResponse.error(exchange, 404, "Not found");
                return;
            }
            byte[] body = file.readAllBytes();
            exchange.getResponseHeaders().set("Content-Type", TYPES.get(page.group(2)));
            exchange.sendResponseHeaders(200, body.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(body);
            }
        }
    }
}
