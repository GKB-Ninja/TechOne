package com.techone.returns;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.sun.net.httpserver.HttpServer;
import com.techone.order.OrderStatus;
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
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * RETURN-01: POST /returns requests a return for the signed-in customer, with the answers in form
 * FS-1. The database is replaced with {@link FakeReturnRepository}, and the clock is fixed on
 * 5 March, day 4 of an order delivered on 1 March.
 */
class ReturnHandlerTest {

    private static final long LINE = 11;
    private static final Instant DELIVERED = Instant.parse("2027-03-01T08:00:00Z");
    private static final Instant NOW = Instant.parse("2027-03-05T09:00:00Z");

    private final FakeReturnRepository repository = new FakeReturnRepository();
    private final Sessions sessions = new Sessions();
    private final User customer = new User(7, "customer1@techone.test", Role.CUSTOMER);
    private final User staff = new User(2, "staff@techone.test", Role.STAFF);
    private HttpServer server;
    private URI url;

    @BeforeEach
    void startServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        server.createContext("/returns", new ReturnHandler(
                new ReturnService(repository, Clock.fixed(NOW, ReturnEligibility.STORE)), sessions));
        server.start();
        url = URI.create("http://localhost:" + server.getAddress().getPort() + "/returns");
    }

    @AfterEach
    void stopServer() {
        server.stop(0);
    }

    /** Sends this method and body to this address with this token, or with no token when it is null. */
    private HttpResponse<String> send(URI address, String method, String token, String body) throws Exception {
        HttpRequest.Builder request = HttpRequest.newBuilder(address)
                .header("Content-Type", "application/json")
                .method(method, HttpRequest.BodyPublishers.ofString(body));
        if (token != null) {
            request.header("Authorization", "Bearer " + token);
        }
        return HttpClient.newHttpClient().send(request.build(), HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> post(String token, String body) throws Exception {
        return send(url, "POST", token, body);
    }

    private static String error(HttpResponse<String> response) {
        return JsonParser.parseString(response.body()).getAsJsonObject().get("error").getAsString();
    }

    @Test
    @DisplayName("RETURN-01: a customer requests a return of a delivered line and gets 201 with the request")
    void customerGets201WithTheRequest() throws Exception {
        repository.addLine(LINE, customer.id(), OrderStatus.DELIVERED, DELIVERED);

        HttpResponse<String> response = post(sessions.start(customer), "{\"orderLineId\":11}");

        assertEquals(201, response.statusCode());
        JsonObject request = JsonParser.parseString(response.body()).getAsJsonObject();
        assertEquals(LINE, request.get("orderLineId").getAsLong());
        assertEquals("REQUESTED", request.get("status").getAsString());
        assertEquals(1, repository.savedRequests().size());
    }

    @Test
    @DisplayName("RETURN-01: without signing in the answer is 401, for staff 403, and nothing is saved")
    void onlyCustomersRequestReturns() throws Exception {
        repository.addLine(LINE, customer.id(), OrderStatus.DELIVERED, DELIVERED);

        assertEquals(401, post(null, "{\"orderLineId\":11}").statusCode());
        assertEquals(403, post(sessions.start(staff), "{\"orderLineId\":11}").statusCode());
        assertTrue(repository.savedRequests().isEmpty());
    }

    @Test
    @DisplayName("RETURN-01: another customer's line gets 404, as if it didn't exist")
    void otherCustomersLineGets404() throws Exception {
        repository.addLine(LINE, 8, OrderStatus.DELIVERED, DELIVERED);

        assertEquals(404, post(sessions.start(customer), "{\"orderLineId\":11}").statusCode());
    }

    @Test
    @DisplayName("RETURN-01: an order not delivered yet gets 409 with the reason")
    void undeliveredOrderGets409() throws Exception {
        repository.addLine(LINE, customer.id(), OrderStatus.SHIPPED, null);

        HttpResponse<String> response = post(sessions.start(customer), "{\"orderLineId\":11}");

        assertEquals(409, response.statusCode());
        assertEquals("The order isn't delivered yet", error(response));
    }

    @Test
    @DisplayName("RETURN-01: after the window the answer is 409 and names the last day")
    void windowEndedGets409WithTheLastDay() throws Exception {
        repository.addLine(LINE, customer.id(), OrderStatus.DELIVERED, Instant.parse("2027-02-10T08:00:00Z"));

        HttpResponse<String> response = post(sessions.start(customer), "{\"orderLineId\":11}");

        assertEquals(409, response.statusCode());
        assertEquals("The return window ended on 2027-02-24", error(response));
    }

    @Test
    @DisplayName("RETURN-01: a second request for the same line gets 409, and only one request is saved")
    void secondRequestGets409() throws Exception {
        repository.addLine(LINE, customer.id(), OrderStatus.DELIVERED, DELIVERED);
        String token = sessions.start(customer);
        post(token, "{\"orderLineId\":11}");

        HttpResponse<String> response = post(token, "{\"orderLineId\":11}");

        assertEquals(409, response.statusCode());
        assertEquals("This item already has a return request", error(response));
        assertEquals(1, repository.savedRequests().size());
    }

    @Test
    @DisplayName("RETURN-01: a body that isn't the expected JSON gets 400, and a method other than GET and POST 405")
    void badRequestsAreRefused() throws Exception {
        String token = sessions.start(customer);

        assertEquals(400, post(token, "not json").statusCode());
        assertEquals(400, post(token, "{}").statusCode());
        HttpResponse<String> delete = send(url, "DELETE", token, "");
        assertEquals(405, delete.statusCode());
        assertEquals(Optional.of("GET, POST"), delete.headers().firstValue("Allow"));
    }

    @Test
    @DisplayName("RETURN-01, RETURN-05: when the database can't be reached, a request and both lists get 503")
    void databaseDownGets503() throws Exception {
        ReturnRepository databaseDown = new ReturnRepository() {
            @Override
            public Optional<ReturnableLine> findLine(long orderLineId) {
                throw new IllegalStateException("Could not read the order line: connection refused");
            }

            @Override
            public boolean hasRequest(long orderLineId) {
                throw new IllegalStateException("connection refused");
            }

            @Override
            public List<TrackedReturn> returnsOf(long customerId) {
                throw new IllegalStateException("connection refused");
            }

            @Override
            public List<TrackedReturn> withStatus(ReturnStatus status) {
                throw new IllegalStateException("connection refused");
            }

            @Override
            public <T> T inTransaction(Function<ReturnTransaction, T> work) {
                throw new IllegalStateException("connection refused");
            }
        };
        ReturnService broken = new ReturnService(databaseDown, Clock.fixed(NOW, ReturnEligibility.STORE));
        server.createContext("/returns-database-down", new ReturnHandler(broken, sessions));
        server.createContext("/waiting-database-down", new StaffOnly(sessions, new WaitingReturnsHandler(broken)));
        URI address = url.resolve("/returns-database-down");
        String token = sessions.start(customer);

        assertEquals(503, send(address, "POST", token, "{\"orderLineId\":11}").statusCode());
        // RETURN-05: the two lists answer the same way.
        assertEquals(503, send(address, "GET", token, "").statusCode());
        assertEquals(503,
                send(url.resolve("/waiting-database-down"), "GET", sessions.start(staff), "").statusCode());
    }
}
