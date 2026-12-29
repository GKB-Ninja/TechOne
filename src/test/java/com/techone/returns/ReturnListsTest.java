package com.techone.returns;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonArray;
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
import java.time.Instant;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * RETURN-05: GET /returns shows a customer their own returns (SR-18), and GET /returns/waiting
 * shows staff the returns waiting for a decision (SR-17). The database is replaced with
 * {@link FakeReturnRepository}.
 */
class ReturnListsTest {

    private static final Instant DELIVERED = Instant.parse("2027-03-01T08:00:00Z");
    private static final Instant DAY_4 = Instant.parse("2027-03-05T09:00:00Z");
    private static final Instant DAY_5 = Instant.parse("2027-03-06T10:30:00Z");
    private static final Instant DAY_9 = Instant.parse("2027-03-10T14:00:00Z");
    private static final ReturnedItem CABLE = new ReturnedItem(5, 11, 3, "USB-C cable 1 m", 2);
    private static final ReturnedItem LAPTOP = new ReturnedItem(6, 12, 8, "14-inch laptop", 1);

    private final FakeReturnRepository repository = new FakeReturnRepository();
    private final Sessions sessions = new Sessions();
    private final User customer = new User(7, "customer1@techone.test", Role.CUSTOMER);
    private final User otherCustomer = new User(8, "customer2@techone.test", Role.CUSTOMER);
    // An id that is easy to find if an answer gives away who decided.
    private final User staff = new User(424242, "staff@techone.test", Role.STAFF);
    private HttpServer server;
    private URI own;
    private URI waiting;

    @BeforeEach
    void startServer() throws IOException {
        repository.addDeliveredItem(customer.id(), DELIVERED, CABLE);
        repository.addDeliveredItem(otherCustomer.id(), DELIVERED, LAPTOP);
        server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        server.createContext("/returns", new ReturnHandler(at(DAY_9), sessions));
        server.createContext("/returns/waiting", new StaffOnly(sessions, new WaitingReturnsHandler(at(DAY_9))));
        server.start();
        own = URI.create("http://localhost:" + server.getAddress().getPort() + "/returns");
        waiting = own.resolve("/returns/waiting");
    }

    @AfterEach
    void stopServer() {
        server.stop(0);
    }

    private ReturnService at(Instant now) {
        return new ReturnService(repository, Clock.fixed(now, ReturnEligibility.STORE));
    }

    /** Sends this method to this address as this user, or without signing in when the user is null. */
    private HttpResponse<String> send(String method, URI address, User user) throws Exception {
        HttpRequest.Builder request = HttpRequest.newBuilder(address)
                .method(method, HttpRequest.BodyPublishers.ofString("{\"orderLineId\":11}"));
        if (user != null) {
            request.header("Authorization", "Bearer " + sessions.start(user));
        }
        return HttpClient.newHttpClient().send(request.build(), HttpResponse.BodyHandlers.ofString());
    }

    private JsonArray list(URI address, User user) throws Exception {
        HttpResponse<String> response = send("GET", address, user);
        assertEquals(200, response.statusCode());
        return JsonParser.parseString(response.body()).getAsJsonArray();
    }

    /** The customer's only return, after checking that there is one. */
    private JsonObject onlyReturn() throws Exception {
        JsonArray returns = list(own, customer);
        assertEquals(1, returns.size());
        return returns.get(0).getAsJsonObject();
    }

    private static String change(String status, Instant at) {
        return "{\"status\":\"" + status + "\",\"at\":\"" + at + "\"}";
    }

    @Test
    @DisplayName("RETURN-05: a customer sees only their own returns, each with its order and item")
    void customerSeesOnlyTheirOwnReturns() throws Exception {
        assertEquals(0, list(own, customer).size());
        at(DAY_4).requestReturn(customer, CABLE.orderLineId());
        at(DAY_4).requestReturn(otherCustomer, LAPTOP.orderLineId());

        JsonObject cable = onlyReturn();

        assertEquals(5, cable.get("orderId").getAsLong());
        assertEquals(11, cable.get("orderLineId").getAsLong());
        assertEquals(3, cable.get("productId").getAsLong());
        assertEquals("USB-C cable 1 m", cable.get("productName").getAsString());
        assertEquals(2, cable.get("quantity").getAsInt());
        assertEquals("REQUESTED", cable.get("status").getAsString());
        assertEquals("[" + change("REQUESTED", DAY_4) + "]", cable.get("changes").toString());
        assertFalse(cable.has("reason"));
        assertFalse(cable.has("nextStep"));
    }

    @Test
    @DisplayName("RETURN-05: an approved return gives the date of every change and says what to do next")
    void approvedReturnSaysWhatToDoNext() throws Exception {
        long id = at(DAY_4).requestReturn(customer, CABLE.orderLineId()).id();
        at(DAY_5).moveTo(staff, id, ReturnStatus.APPROVED);

        JsonObject cable = onlyReturn();

        assertEquals("APPROVED", cable.get("status").getAsString());
        assertEquals("[" + change("REQUESTED", DAY_4) + "," + change("APPROVED", DAY_5) + "]",
                cable.get("changes").toString());
        assertEquals("Send the item or bring it to the store. If it doesn't arrive, the return is closed.",
                cable.get("nextStep").getAsString());
    }

    @Test
    @DisplayName("RETURN-05: a rejected return gives the reason, and nothing to do next")
    void rejectedReturnGivesTheReason() throws Exception {
        long id = at(DAY_4).requestReturn(customer, CABLE.orderLineId()).id();
        at(DAY_5).moveTo(staff, id, ReturnStatus.REJECTED, Optional.of("Requested by mistake"));

        JsonObject cable = onlyReturn();

        assertEquals("REJECTED", cable.get("status").getAsString());
        assertEquals("Requested by mistake", cable.get("reason").getAsString());
        assertFalse(cable.has("nextStep"));
    }

    @Test
    @DisplayName("RETURN-05: a closed return says why it was closed, and nothing to do next")
    void closedReturnSaysWhy() throws Exception {
        long id = at(DAY_4).requestReturn(customer, CABLE.orderLineId()).id();
        at(DAY_5).moveTo(staff, id, ReturnStatus.APPROVED);
        at(DAY_9).moveTo(staff, id, ReturnStatus.CLOSED, Optional.of("The item was never received"));

        JsonObject cable = onlyReturn();

        assertEquals("CLOSED", cable.get("status").getAsString());
        assertEquals("The item was never received", cable.get("reason").getAsString());
        assertFalse(cable.has("nextStep"));
    }

    @Test
    @DisplayName("RETURN-05: the customer doesn't see which member of staff decided")
    void customerDoesNotSeeWhoDecided() throws Exception {
        long id = at(DAY_4).requestReturn(customer, CABLE.orderLineId()).id();
        at(DAY_5).moveTo(staff, id, ReturnStatus.APPROVED);

        JsonObject cable = onlyReturn();

        assertEquals(Set.of("status", "at"),
                cable.getAsJsonArray("changes").get(1).getAsJsonObject().keySet());
        assertFalse(cable.toString().contains(String.valueOf(staff.id())));
        assertFalse(cable.toString().contains(staff.email()));
    }

    @Test
    @DisplayName("RETURN-05: a customer's list needs a signed-in customer: anonymous 401, staff 403")
    void onlyCustomersHaveTheirOwnList() throws Exception {
        assertEquals(401, send("GET", own, null).statusCode());
        assertEquals(403, send("GET", own, staff).statusCode());
    }

    @Test
    @DisplayName("RETURN-05: staff see every Requested return with its customer, order and item, and no decided one")
    void staffSeeTheReturnsWaitingForADecision() throws Exception {
        long decided = at(DAY_4).requestReturn(customer, CABLE.orderLineId()).id();
        at(DAY_5).moveTo(staff, decided, ReturnStatus.APPROVED);
        long undecided = at(DAY_5).requestReturn(otherCustomer, LAPTOP.orderLineId()).id();

        JsonArray returns = list(waiting, staff);

        assertEquals(1, returns.size());
        JsonObject laptop = returns.get(0).getAsJsonObject();
        assertEquals(undecided, laptop.get("id").getAsLong());
        assertEquals(8, laptop.get("customerId").getAsLong());
        assertEquals(6, laptop.get("orderId").getAsLong());
        assertEquals(12, laptop.get("orderLineId").getAsLong());
        assertEquals(8, laptop.get("productId").getAsLong());
        assertEquals("14-inch laptop", laptop.get("productName").getAsString());
        assertEquals(1, laptop.get("quantity").getAsInt());
        assertEquals("2027-03-06T10:30:00Z", laptop.get("requestedAt").getAsString());
    }

    @Test
    @DisplayName("RETURN-05: only staff see the waiting list: anonymous 401, customer 403")
    void onlyStaffSeeTheWaitingList() throws Exception {
        assertEquals(401, send("GET", waiting, null).statusCode());
        assertEquals(403, send("GET", waiting, customer).statusCode());
    }

    @Test
    @DisplayName("RETURN-05: a longer path such as /returnsabc gets 404 and saves nothing, and another method on the waiting list 405")
    void otherPathsAndMethodsAreRefused() throws Exception {
        assertEquals(404, send("POST", own.resolve("/returnsabc"), customer).statusCode());
        assertTrue(repository.savedRequests().isEmpty());
        assertEquals(404, send("GET", own.resolve("/returns/waiting/abc"), staff).statusCode());

        HttpResponse<String> post = send("POST", waiting, staff);
        assertEquals(405, post.statusCode());
        assertEquals(Optional.of("GET"), post.headers().firstValue("Allow"));
    }
}
