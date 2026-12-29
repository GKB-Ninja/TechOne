package com.techone.catalog;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.sun.net.httpserver.HttpServer;
import com.techone.user.Role;
import com.techone.user.Sessions;
import com.techone.user.StaffOnly;
import com.techone.user.User;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.OptionalInt;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * INVENTORY-01: staff change a product's stock with {@code POST /stock/<id>/add} and
 * {@code POST /stock/<id>/subtract}, and {@code GET /products} shows the new stock at once.
 *
 * <p>The database is replaced with {@link FakeProductRepository}, so these tests run without Docker.
 */
class StockHandlerTest {

    private static final long CABLE = 3;
    private static final long MONITOR = 4;
    private static final String ADD = "/stock/4/add";
    private static final String SUBTRACT = "/stock/4/subtract";

    private final FakeProductRepository repository = new FakeProductRepository();
    private final Sessions sessions = new Sessions();
    private final String staff = sessions.start(new User(2, "staff1@techone.test", Role.STAFF));
    private final String customer = sessions.start(new User(7, "customer1@techone.test", Role.CUSTOMER));
    private final HttpClient client = HttpClient.newHttpClient();
    private HttpServer server;

    @BeforeEach
    void startServer() throws IOException {
        repository.addProduct(new Product(CABLE, "USB-C cable", "Accessories", new BigDecimal("9.90"), 25));
        repository.addProduct(new Product(MONITOR, "27-inch monitor", "Displays", new BigDecimal("189.00"), 3));
        server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        server.createContext("/products", new CatalogHandler(new CatalogService(repository)));
        server.createContext("/stock/", stockChangesOn(repository));
        server.start();
    }

    @AfterEach
    void stopServer() {
        server.stop(0);
    }

    private StaffOnly stockChangesOn(StockRepository stock) {
        return new StaffOnly(sessions, new StockHandler(new InventoryService(stock)));
    }

    private HttpResponse<String> send(String method, String path, String token, String body) throws Exception {
        HttpRequest.Builder request = HttpRequest.newBuilder(
                        URI.create("http://localhost:" + server.getAddress().getPort() + path))
                .method(method, HttpRequest.BodyPublishers.ofString(body));
        if (token != null) {
            request.header("Authorization", "Bearer " + token);
        }
        return client.send(request.build(), HttpResponse.BodyHandlers.ofString());
    }

    /** The product's stock in {@code GET /products}, as a customer sees it. */
    private int stockInCatalogue(long productId) throws Exception {
        for (JsonElement item : JsonParser.parseString(send("GET", "/products", null, "").body()).getAsJsonArray()) {
            JsonObject product = item.getAsJsonObject();
            if (product.get("id").getAsLong() == productId) {
                return product.get("availableStock").getAsInt();
            }
        }
        throw new AssertionError("The catalogue has no product " + productId);
    }

    @Test
    @DisplayName("INVENTORY-01: staff add 10 to a stock of 3, and the catalogue shows 13 at once")
    void staffAddStock() throws Exception {
        HttpResponse<String> response = send("POST", ADD, staff, "{\"amount\":10}");

        assertEquals(200, response.statusCode());
        JsonObject answer = JsonParser.parseString(response.body()).getAsJsonObject();
        assertEquals(MONITOR, answer.get("id").getAsLong());
        assertEquals(13, answer.get("availableStock").getAsInt());
        assertEquals(13, stockInCatalogue(MONITOR));
        assertEquals(25, stockInCatalogue(CABLE), "another product's stock stays the same");
    }

    @Test
    @DisplayName("INVENTORY-01: staff subtract 1 from a stock of 3, and the catalogue shows 2 at once")
    void staffSubtractStock() throws Exception {
        HttpResponse<String> response = send("POST", SUBTRACT, staff, "{\"amount\":1}");

        assertEquals(200, response.statusCode());
        JsonObject answer = JsonParser.parseString(response.body()).getAsJsonObject();
        assertEquals(MONITOR, answer.get("id").getAsLong());
        assertEquals(2, answer.get("availableStock").getAsInt());
        assertEquals(2, stockInCatalogue(MONITOR));
    }

    @Test
    @DisplayName("INVENTORY-01: with a stock of 3, subtracting 4 gets 409 and changes nothing, and subtracting 3 leaves 0")
    void subtractingBelow0Gets409() throws Exception {
        assertEquals(409, send("POST", SUBTRACT, staff, "{\"amount\":4}").statusCode());
        assertEquals(3, stockInCatalogue(MONITOR));

        assertEquals(200, send("POST", SUBTRACT, staff, "{\"amount\":3}").statusCode());
        assertEquals(0, stockInCatalogue(MONITOR));
    }

    @Test
    @DisplayName("INVENTORY-01: 0, a negative amount, a fraction or no amount gets 400, and the stock stays the same")
    void invalidAmountGets400() throws Exception {
        List<String> bodies = List.of("{\"amount\":0}", "{\"amount\":-1}", "{\"amount\":2.5}",
                "{\"amount\":\"two\"}", "{\"amount\":null}", "{}", "[]", "not JSON", "");
        for (String body : bodies) {
            assertEquals(400, send("POST", ADD, staff, body).statusCode(), "adding " + body);
            assertEquals(400, send("POST", SUBTRACT, staff, body).statusCode(), "subtracting " + body);
        }

        assertEquals(3, stockInCatalogue(MONITOR));
    }

    @Test
    @DisplayName("INVENTORY-01: adding more than the database can store gets 400, and the stock stays the same")
    void addingTooMuchGets400() throws Exception {
        assertEquals(400, send("POST", ADD, staff, "{\"amount\":2147483647}").statusCode());
        assertEquals(400, send("POST", ADD, staff, "{\"amount\":99999999999}").statusCode());

        assertEquals(3, stockInCatalogue(MONITOR));
    }

    @Test
    @DisplayName("INVENTORY-01: a product that doesn't exist, or another path under /stock/, gets 404, and no stock changes")
    void unknownProductGets404() throws Exception {
        for (String path : List.of("/stock/999/add", "/stock/999/subtract",
                "/stock/4", "/stock/4/set", "/stock/4/add/5", "/stock/abc/add")) {
            assertEquals(404, send("POST", path, staff, "{\"amount\":1}").statusCode(), path);
        }

        assertEquals(3, stockInCatalogue(MONITOR));
    }

    @Test
    @DisplayName("INVENTORY-01: customers get 403 and anonymous users 401 on both addresses, and the stock stays the same")
    void onlyStaffChangeStock() throws Exception {
        for (String path : List.of(ADD, SUBTRACT)) {
            assertEquals(403, send("POST", path, customer, "{\"amount\":1}").statusCode(), path);
            assertEquals(401, send("POST", path, null, "{\"amount\":1}").statusCode(), path);
        }

        assertEquals(3, stockInCatalogue(MONITOR));
    }

    @Test
    @DisplayName("INVENTORY-01: another method than POST gets 405, and the stock stays the same")
    void getGets405() throws Exception {
        HttpResponse<String> response = send("GET", ADD, staff, "");

        assertEquals(405, response.statusCode());
        assertEquals("POST", response.headers().firstValue("Allow").orElse(""));
        assertEquals(3, stockInCatalogue(MONITOR));
    }

    @Test
    @DisplayName("INVENTORY-01: when the database can't be reached, staff get 503")
    void databaseDownGets503() throws Exception {
        server.removeContext("/stock/");
        server.createContext("/stock/", stockChangesOn(new StockRepository() {
            @Override
            public OptionalInt change(long productId, int change) {
                throw new IllegalStateException("Could not change the stock: connection refused");
            }

            @Override
            public boolean exists(long productId) {
                throw new IllegalStateException("Could not look for the product: connection refused");
            }
        }));

        assertEquals(503, send("POST", ADD, staff, "{\"amount\":1}").statusCode());
        assertEquals(503, send("POST", SUBTRACT, staff, "{\"amount\":1}").statusCode());
    }
}
