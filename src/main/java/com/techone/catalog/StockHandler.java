package com.techone.catalog;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.techone.JsonResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * INVENTORY-01: answers {@code POST /stock/<product id>/add} (goods arrived) and
 * {@code POST /stock/<product id>/subtract} (sold at the counter), with the number of units as JSON,
 * for example {@code {"amount":10}}. {@link com.techone.user.StaffOnly} wraps this handler, so only
 * staff get here.
 *
 * <p>The answer is 200 with the product's id and new stock. An amount that isn't a whole number of 1
 * or more, or that is too large to store, gets 400. A product that doesn't exist or another path gets
 * 404, and a subtraction that would take the stock below 0 gets 409. In all these cases nothing
 * changes. Other methods than POST get 405, and when the database can't be reached the answer is 503.
 */
public final class StockHandler implements HttpHandler {

    private static final Logger LOG = Logger.getLogger(StockHandler.class.getName());
    private static final Gson GSON = new Gson();
    private static final Pattern PATH = Pattern.compile("/stock/(\\d{1,18})/(add|subtract)");

    private final InventoryService inventory;

    public StockHandler(InventoryService inventory) {
        this.inventory = inventory;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try (exchange) {
            Matcher path = PATH.matcher(exchange.getRequestURI().getPath());
            if (!path.matches()) {
                JsonResponse.error(exchange, 404, "Not found");
                return;
            }
            if (!"POST".equals(exchange.getRequestMethod())) {
                exchange.getResponseHeaders().set("Allow", "POST");
                exchange.sendResponseHeaders(405, -1);
                return;
            }

            Optional<Integer> amount = readAmount(exchange);
            if (amount.isEmpty()) {
                JsonResponse.error(exchange, 400,
                        "Send the amount as JSON, a whole number from 1 to 2147483647: {\"amount\": 5}");
                return;
            }

            long productId = Long.parseLong(path.group(1));
            try {
                int newStock = path.group(2).equals("add")
                        ? inventory.add(productId, amount.get())
                        : inventory.subtract(productId, amount.get());
                JsonResponse.send(exchange, 200, GSON.toJson(new StockAnswer(productId, newStock)));
            } catch (InvalidAmountException e) {
                JsonResponse.error(exchange, 400, e.getMessage());
            } catch (ProductNotFoundException e) {
                JsonResponse.error(exchange, 404, e.getMessage());
            } catch (NotEnoughStockException e) {
                JsonResponse.error(exchange, 409, e.getMessage());
            } catch (RuntimeException e) {
                LOG.warning("Stock change failed: " + e.getMessage());
                JsonResponse.error(exchange, 503, "Stock changes are not available right now");
            }
        }
    }

    /** The amount in the JSON body, or empty when the body isn't JSON or has no whole number. */
    private static Optional<Integer> readAmount(HttpExchange exchange) throws IOException {
        String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        try {
            StockBody parsed = GSON.fromJson(body, StockBody.class);
            return parsed == null ? Optional.empty() : Optional.ofNullable(parsed.amount());
        } catch (JsonParseException e) {
            return Optional.empty();
        }
    }

    private record StockBody(Integer amount) {
    }

    /** The same field names as in the catalogue. */
    private record StockAnswer(long id, int availableStock) {
    }
}
