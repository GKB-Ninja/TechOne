package com.techone.catalog;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.techone.JsonResponse;
import java.io.IOException;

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

    private final InventoryService inventory;

    public StockHandler(InventoryService inventory) {
        this.inventory = inventory;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try (exchange) {
            // Red: no stock changes yet.
            JsonResponse.error(exchange, 501, "Not built yet");
        }
    }
}
