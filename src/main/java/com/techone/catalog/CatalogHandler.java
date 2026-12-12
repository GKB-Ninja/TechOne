package com.techone.catalog;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.logging.Logger;
import java.util.stream.Collectors;

/**
 * CATALOG-01: answers GET /products with the catalogue as a JSON array. No login is needed
 * (assumption Q7 in the DESIGN-01 architecture note). The rules live in {@link CatalogService}.
 */
public final class CatalogHandler implements HttpHandler {

    private static final Logger LOG = Logger.getLogger(CatalogHandler.class.getName());

    private final CatalogService catalog;

    public CatalogHandler(CatalogService catalog) {
        this.catalog = catalog;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try (exchange) {
            if (!"GET".equals(exchange.getRequestMethod())) {
                exchange.getResponseHeaders().set("Allow", "GET");
                exchange.sendResponseHeaders(405, -1);
                return;
            }

            int status;
            String body;
            try {
                body = toJson(catalog.catalogue());
                status = 200;
            } catch (RuntimeException e) {
                LOG.warning("Catalogue failed: " + e.getMessage());
                body = "{\"error\":\"The catalogue is not available right now\"}";
                status = 503;
            }

            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
            exchange.sendResponseHeaders(status, bytes.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(bytes);
            }
        }
    }

    static String toJson(List<CatalogItem> items) {
        return items.stream()
                .map(item -> "{\"id\":" + item.id()
                        + ",\"name\":" + quote(item.name())
                        + ",\"category\":" + quote(item.category())
                        + ",\"price\":" + item.price().toPlainString()
                        + ",\"availableStock\":" + item.availableStock()
                        + ",\"outOfStock\":" + item.outOfStock() + "}")
                .collect(Collectors.joining(",", "[", "]"));
    }

    private static String quote(String text) {
        StringBuilder json = new StringBuilder("\"");
        for (char c : text.toCharArray()) {
            switch (c) {
                case '"' -> json.append("\\\"");
                case '\\' -> json.append("\\\\");
                default -> {
                    if (c < 0x20) {
                        json.append(String.format("\\u%04x", (int) c));
                    } else {
                        json.append(c);
                    }
                }
            }
        }
        return json.append('"').toString();
    }
}
