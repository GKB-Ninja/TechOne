package com.techone.order;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.sun.net.httpserver.HttpServer;
import com.techone.returns.ReturnEligibility;
import com.techone.user.Role;
import com.techone.user.Sessions;
import com.techone.user.User;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * ORDER-01: POST /orders places an order for the signed-in customer. ORDER-03: GET /orders lists
 * the customer's own orders.
 *
 * <p>Only customers may order (CR-4). The client decided on 2026-12-16 that staff accounts cannot
 * order: a staff member who wants to buy uses a separate customer account with another email.
 *
 * <p>The database is replaced with {@link FakeOrderRepository}, so these tests run without Docker.
 */
class OrderHandlerTest {

    private static final long PRODUCT_A = 1;
    private static final long PRODUCT_C = 3;
    private static final long LAPTOP = 4;
    private static final Instant NOW = Instant.parse("2027-03-01T09:00:00Z");

    private final FakeOrderRepository repository = new FakeOrderRepository();
    private final Sessions sessions = new Sessions();
    private final User customer = new User(7, "customer1@techone.test", Role.CUSTOMER);
    private final User staff = new User(2, "staff@techone.test", Role.STAFF);
    private final OrderService orders = new OrderService(
            repository, new SimulatedPaymentGateway(), Clock.fixed(NOW, ZoneOffset.UTC));
    private HttpServer server;
    private URI url;

    @BeforeEach
    void startServer() throws IOException {
        repository.addProduct(PRODUCT_A, "24.50", 5);
        repository.addProduct(PRODUCT_C, "189.00", 0);
        repository.addProduct(LAPTOP, "849.00", 4, "Laptops");
        server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        server.createContext("/orders", new OrderHandler(orders, sessions, ReturnEligibility::lastReturnDay));
        server.start();
        url = URI.create("http://localhost:" + server.getAddress().getPort() + "/orders");
    }

    @AfterEach
    void stopServer() {
        server.stop(0);
    }

    /** Posts this body with this token, or with no token when it is null, and returns the response. */
    private HttpResponse<String> postOrder(String token, String body) throws Exception {
        return postOrder(url, token, body);
    }

    /** Posts this body to this address with this token, or with no token when it is null. */
    private HttpResponse<String> postOrder(URI address, String token, String body) throws Exception {
        HttpRequest.Builder request = HttpRequest.newBuilder(address)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body));
        if (token != null) {
            request.header("Authorization", "Bearer " + token);
        }
        return HttpClient.newHttpClient().send(request.build(), HttpResponse.BodyHandlers.ofString());
    }

    /** A refused request leaves everything as it was: no order is saved and no stock changes. */
    private void assertNothingChanged() {
        assertTrue(repository.savedOrders().isEmpty());
        assertEquals(5, repository.stockOf(PRODUCT_A));
        assertEquals(0, repository.stockOf(PRODUCT_C));
    }

    @Test
    @DisplayName("ORDER-01: a customer orders 3 of product A and gets 201 with the order")
    void customerGets201WithTheOrder() throws Exception {
        String token = sessions.start(customer);

        HttpResponse<String> response =
                postOrder(token, "{\"lines\":[{\"productId\":1,\"quantity\":3}]}");

        assertEquals(201, response.statusCode());
        JsonObject order = JsonParser.parseString(response.body()).getAsJsonObject();
        assertEquals(repository.savedOrders().get(0).id(), order.get("id").getAsLong());
        assertEquals("PAID", order.get("status").getAsString());
        JsonObject line = order.getAsJsonArray("lines").get(0).getAsJsonObject();
        assertEquals(PRODUCT_A, line.get("productId").getAsLong());
        assertEquals(3, line.get("quantity").getAsInt());
        assertEquals(new BigDecimal("24.50"), line.get("unitPrice").getAsBigDecimal());
        assertEquals(2, repository.stockOf(PRODUCT_A));
    }

    @Test
    @DisplayName("ORDER-01: ordering without signing in gets 401 and nothing changes")
    void anonymousUserGets401() throws Exception {
        HttpResponse<String> response =
                postOrder(null, "{\"lines\":[{\"productId\":1,\"quantity\":3}]}");

        assertEquals(401, response.statusCode());
        assertNothingChanged();
    }

    @Test
    @DisplayName("ORDER-01: staff cannot order (client decision 2026-12-16): 403 and nothing changes")
    void staffGets403() throws Exception {
        String token = sessions.start(staff);

        HttpResponse<String> response =
                postOrder(token, "{\"lines\":[{\"productId\":1,\"quantity\":3}]}");

        assertEquals(403, response.statusCode());
        assertNothingChanged();
    }

    @Test
    @DisplayName("UI-01, CR-12: not enough stock gets 409 naming every short product with how many are left, and nothing changes")
    void notEnoughStockGets409NamingEveryShortProduct() throws Exception {
        String token = sessions.start(customer);

        HttpResponse<String> response = postOrder(token,
                "{\"lines\":[{\"productId\":1,\"quantity\":6},{\"productId\":3,\"quantity\":1}]}");

        assertEquals(409, response.statusCode());
        JsonObject body = JsonParser.parseString(response.body()).getAsJsonObject();
        assertEquals(JsonParser.parseString("[{\"productId\":1,\"name\":\"Product 1\",\"availableStock\":5},"
                + "{\"productId\":3,\"name\":\"Product 3\",\"availableStock\":0}]"), body.get("shortProducts"));
        assertEquals("Not enough stock", body.has("error") ? body.get("error").getAsString() : null);
        assertFalse(body.has("productId"), "the short products are listed, not only the first one's id");
        assertNothingChanged();
    }

    @Test
    @DisplayName("ORDER-01: quantity 0 gets 400 and nothing changes")
    void quantity0Gets400() throws Exception {
        String token = sessions.start(customer);

        HttpResponse<String> response =
                postOrder(token, "{\"lines\":[{\"productId\":1,\"quantity\":0}]}");

        assertEquals(400, response.statusCode());
        assertNothingChanged();
    }

    @Test
    @DisplayName("ORDER-01: a body that isn't the expected JSON gets 400 and nothing changes")
    void badJsonGets400() throws Exception {
        String token = sessions.start(customer);

        HttpResponse<String> response = postOrder(token, "not json");

        assertEquals(400, response.statusCode());
        assertNothingChanged();
    }

    /** Sends a request without a body to /orders with this token, or with no token when it is null. */
    private HttpResponse<String> send(String method, URI address, String token) throws Exception {
        HttpRequest.Builder request = HttpRequest.newBuilder(address)
                .method(method, HttpRequest.BodyPublishers.noBody());
        if (token != null) {
            request.header("Authorization", "Bearer " + token);
        }
        return HttpClient.newHttpClient().send(request.build(), HttpResponse.BodyHandlers.ofString());
    }

    @Test
    @DisplayName("ORDER-03: other methods than GET and POST get 405, and nothing changes")
    void putGets405() throws Exception {
        HttpResponse<String> response = send("PUT", url, sessions.start(customer));

        assertEquals(405, response.statusCode());
        assertEquals("GET, POST", response.headers().firstValue("Allow").orElse(""));
        assertNothingChanged();
    }

    @Test
    @DisplayName("ORDER-03: a customer sees their own orders with their status, never another customer's")
    void customerSeesOnlyTheirOwnOrders() throws Exception {
        User otherCustomer = new User(8, "customer2@techone.test", Role.CUSTOMER);
        PlacedOrder delivered = orders.placeOrder(customer, List.of(new RequestedLine(PRODUCT_A, 2)));
        orders.placeOrder(otherCustomer, List.of(new RequestedLine(PRODUCT_A, 1)));
        PlacedOrder paid = orders.placeOrder(customer, List.of(new RequestedLine(PRODUCT_A, 1)));
        orders.moveTo(delivered.id(), OrderStatus.SHIPPED);
        orders.moveTo(delivered.id(), OrderStatus.DELIVERED);

        HttpResponse<String> response = send("GET", url, sessions.start(customer));

        assertEquals(200, response.statusCode());
        JsonArray list = JsonParser.parseString(response.body()).getAsJsonArray();
        assertEquals(2, list.size());
        JsonObject first = list.get(0).getAsJsonObject();
        assertEquals(delivered.id(), first.get("id").getAsLong());
        assertEquals("DELIVERED", first.get("status").getAsString());
        assertEquals("2027-03-01T09:00:00Z", first.get("deliveredAt").getAsString());
        JsonObject line = first.getAsJsonArray("lines").get(0).getAsJsonObject();
        assertTrue(line.has("id"), "RETURN-01 needs the line's id to say which item comes back");
        assertEquals(PRODUCT_A, line.get("productId").getAsLong());
        assertEquals(2, line.get("quantity").getAsInt());
        JsonObject second = list.get(1).getAsJsonObject();
        assertEquals(paid.id(), second.get("id").getAsLong());
        assertEquals("PAID", second.get("status").getAsString());
        assertFalse(second.has("deliveredAt"));
    }

    /** RETURN-06: the last return day on the line of this product, or null when it has none. */
    private static String lastReturnDayOf(JsonObject order, long productId) {
        for (var line : order.getAsJsonArray("lines")) {
            JsonObject fields = line.getAsJsonObject();
            if (fields.get("productId").getAsLong() == productId) {
                return fields.has("lastReturnDay") ? fields.get("lastReturnDay").getAsString() : null;
            }
        }
        throw new AssertionError("no line of product " + productId + " in " + order);
    }

    @Test
    @DisplayName("RETURN-06: each line of a delivered order gives its own last return day: day 30 for a laptop, day 14 for the rest (CH-1)")
    void eachLineGivesItsLastReturnDay() throws Exception {
        // Delivered at 09:00 UTC on 1 March, 12:00 store time (SR-14).
        PlacedOrder delivered = orders.placeOrder(customer,
                List.of(new RequestedLine(PRODUCT_A, 1), new RequestedLine(LAPTOP, 1)));
        PlacedOrder notDelivered = orders.placeOrder(customer, List.of(new RequestedLine(LAPTOP, 1)));
        orders.moveTo(delivered.id(), OrderStatus.SHIPPED);
        orders.moveTo(delivered.id(), OrderStatus.DELIVERED);

        JsonArray list = JsonParser.parseString(send("GET", url, sessions.start(customer)).body()).getAsJsonArray();

        JsonObject first = list.get(0).getAsJsonObject();
        assertEquals("2027-03-31", lastReturnDayOf(first, LAPTOP));
        assertEquals("2027-03-15", lastReturnDayOf(first, PRODUCT_A));
        assertFalse(first.has("lastReturnDay"), "the last return day belongs to the line, not the order");
        assertEquals(notDelivered.id(), list.get(1).getAsJsonObject().get("id").getAsLong());
        assertEquals(null, lastReturnDayOf(list.get(1).getAsJsonObject(), LAPTOP));
    }

    @Test
    @DisplayName("ORDER-03: the order list needs a signed-in customer: anonymous 401, staff 403")
    void onlyCustomersHaveAnOrderList() throws Exception {
        assertEquals(401, send("GET", url, null).statusCode());
        assertEquals(403, send("GET", url, sessions.start(staff)).statusCode());
    }

    @Test
    @DisplayName("ORDER-01: when the database can't be reached, the customer gets 503")
    void databaseDownGets503() throws Exception {
        server.createContext("/orders-database-down",
                new OrderHandler(new OrderService(
                        new DatabaseDownOrderRepository(), new SimulatedPaymentGateway(), Clock.systemUTC()), sessions, ReturnEligibility::lastReturnDay));
        URI address = url.resolve("/orders-database-down");
        String token = sessions.start(customer);

        HttpResponse<String> response =
                postOrder(address, token, "{\"lines\":[{\"productId\":1,\"quantity\":1}]}");

        assertEquals(503, response.statusCode());
        assertEquals(503, send("GET", address, token).statusCode());
    }
}
