package com.techone.order;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.sun.net.httpserver.HttpServer;
import com.techone.user.Role;
import com.techone.user.Sessions;
import com.techone.user.StaffOnly;
import com.techone.user.User;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Clock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * ORDER-03: staff mark an order as shipped, and pass on the delivery service's message that it was
 * delivered. The delivery service is simulated, so it has no account of its own.
 *
 * <p>The database is replaced with {@link FakeOrderRepository}, so these tests run without Docker.
 */
class OrderStepHandlerTest {

    private static final long CUSTOMER = 7;

    private final FakeOrderRepository repository = new FakeOrderRepository();
    private final Sessions sessions = new Sessions();
    private final String staff = sessions.start(new User(2, "staff1@techone.test", Role.STAFF));
    private final String customer = sessions.start(new User(CUSTOMER, "customer1@techone.test", Role.CUSTOMER));
    private HttpServer server;

    @BeforeEach
    void startServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        server.createContext("/orders/", stepsOn(repository));
        server.start();
    }

    @AfterEach
    void stopServer() {
        server.stop(0);
    }

    private StaffOnly stepsOn(OrderRepository orders) {
        return new StaffOnly(sessions, new OrderStepHandler(
                new OrderService(orders, new SimulatedPaymentGateway(), Clock.systemUTC())));
    }

    private HttpResponse<String> send(String method, String path, String token) throws Exception {
        HttpRequest.Builder request = HttpRequest.newBuilder(
                        URI.create("http://localhost:" + server.getAddress().getPort() + path))
                .method(method, HttpRequest.BodyPublishers.noBody());
        if (token != null) {
            request.header("Authorization", "Bearer " + token);
        }
        return HttpClient.newHttpClient().send(request.build(), HttpResponse.BodyHandlers.ofString());
    }

    @Test
    @DisplayName("ORDER-03: staff ship a Paid order, then the delivery is recorded")
    void paidOrderIsShippedThenDelivered() throws Exception {
        long order = repository.addOrder(CUSTOMER, OrderStatus.PAID);

        HttpResponse<String> shipped = send("POST", "/orders/" + order + "/ship", staff);
        assertEquals(200, shipped.statusCode());
        JsonObject answer = JsonParser.parseString(shipped.body()).getAsJsonObject();
        assertEquals(order, answer.get("id").getAsLong());
        assertEquals("SHIPPED", answer.get("status").getAsString());

        assertEquals(200, send("POST", "/orders/" + order + "/deliver", staff).statusCode());
        assertEquals(OrderStatus.DELIVERED, repository.statusOf(order));
    }

    @Test
    @DisplayName("ORDER-03: delivering an order that wasn't shipped gets 409, and the status stays Paid")
    void skippingAStepGets409() throws Exception {
        long order = repository.addOrder(CUSTOMER, OrderStatus.PAID);

        assertEquals(409, send("POST", "/orders/" + order + "/deliver", staff).statusCode());
        assertEquals(OrderStatus.PAID, repository.statusOf(order));
    }

    @Test
    @DisplayName("ORDER-03: an order that doesn't exist, or another path under /orders/, gets 404")
    void unknownOrderGets404() throws Exception {
        long order = repository.addOrder(CUSTOMER, OrderStatus.PAID);

        assertEquals(404, send("POST", "/orders/999/ship", staff).statusCode());
        assertEquals(404, send("POST", "/orders/" + order + "/pay", staff).statusCode());
        assertEquals(404, send("POST", "/orders/abc/ship", staff).statusCode());
        assertEquals(OrderStatus.PAID, repository.statusOf(order));
    }

    @Test
    @DisplayName("ORDER-03: customers get 403 and anonymous users 401, and the status stays the same")
    void onlyStaffMoveAnOrder() throws Exception {
        long order = repository.addOrder(CUSTOMER, OrderStatus.PAID);

        assertEquals(403, send("POST", "/orders/" + order + "/ship", customer).statusCode());
        assertEquals(401, send("POST", "/orders/" + order + "/ship", null).statusCode());
        assertEquals(OrderStatus.PAID, repository.statusOf(order));
    }

    @Test
    @DisplayName("NFR-4: only staff record a delivery: customers get 403 and anonymous users 401, and the order stays Shipped")
    void onlyStaffRecordADelivery() throws Exception {
        // Shipped, so the step itself is allowed: only the staff check can refuse it.
        long order = repository.addOrder(CUSTOMER, OrderStatus.SHIPPED);

        assertEquals(403, send("POST", "/orders/" + order + "/deliver", customer).statusCode());
        assertEquals(401, send("POST", "/orders/" + order + "/deliver", null).statusCode());
        assertEquals(OrderStatus.SHIPPED, repository.statusOf(order));
    }

    @Test
    @DisplayName("ORDER-03: another method than POST gets 405, and the status stays the same")
    void getGets405() throws Exception {
        long order = repository.addOrder(CUSTOMER, OrderStatus.PAID);

        HttpResponse<String> response = send("GET", "/orders/" + order + "/ship", staff);

        assertEquals(405, response.statusCode());
        assertEquals("POST", response.headers().firstValue("Allow").orElse(""));
        assertEquals(OrderStatus.PAID, repository.statusOf(order));
    }

    @Test
    @DisplayName("ORDER-03: when the database can't be reached, staff get 503")
    void databaseDownGets503() throws Exception {
        server.removeContext("/orders/");
        server.createContext("/orders/", stepsOn(new DatabaseDownOrderRepository()));

        assertEquals(503, send("POST", "/orders/1/ship", staff).statusCode());
    }
}
