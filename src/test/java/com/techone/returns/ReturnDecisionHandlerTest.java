package com.techone.returns;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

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
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * RETURN-03: staff decide a return with POST /returns/&lt;id&gt;/approve and
 * POST /returns/&lt;id&gt;/reject (SR-15). The addresses are set up as in the app. The database is
 * replaced with {@link FakeReturnRepository}.
 */
class ReturnDecisionHandlerTest {

    private static final Instant NOW = Instant.parse("2027-03-05T09:00:00Z");
    private static final ReturnedItem CABLE = new ReturnedItem(5, 11, 3, "USB-C cable 1 m", 2);
    private static final String REASON = "{\"reason\":\"Requested by mistake\"}";

    private final FakeReturnRepository repository = new FakeReturnRepository();
    private final ReturnService returns =
            new ReturnService(repository, Clock.fixed(NOW, ReturnEligibility.STORE));
    private final Sessions sessions = new Sessions();
    private final User customer = new User(7, "customer1@techone.test", Role.CUSTOMER);
    private final User staff = new User(2, "staff1@techone.test", Role.STAFF);
    private HttpServer server;
    private long id;

    @BeforeEach
    void startServerWithARequestedReturn() throws IOException {
        repository.addDeliveredItem(customer.id(), Instant.parse("2027-03-01T08:00:00Z"), CABLE);
        id = returns.requestReturn(customer, CABLE.orderLineId()).id();
        server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        server.createContext("/returns", new ReturnHandler(returns, sessions));
        server.createContext("/returns/", new StaffOnly(sessions, new ReturnDecisionHandler(returns, sessions)));
        server.createContext("/returns/waiting", new StaffOnly(sessions, new WaitingReturnsHandler(returns)));
        server.start();
    }

    @AfterEach
    void stopServer() {
        server.stop(0);
    }

    /** Sends the request as this user, or without signing in when the user is null. */
    private HttpResponse<String> send(String method, String path, User user, String body) throws Exception {
        HttpRequest.Builder request = HttpRequest.newBuilder(
                        URI.create("http://localhost:" + server.getAddress().getPort() + path))
                .method(method, HttpRequest.BodyPublishers.ofString(body));
        if (user != null) {
            request.header("Authorization", "Bearer " + sessions.start(user));
        }
        return HttpClient.newHttpClient().send(request.build(), HttpResponse.BodyHandlers.ofString());
    }

    private String approve() {
        return "/returns/" + id + "/approve";
    }

    private String reject() {
        return "/returns/" + id + "/reject";
    }

    /** The return still waits for a decision, and its history has only the request itself. */
    private void assertStillRequested() {
        assertEquals(ReturnStatus.REQUESTED, repository.statusOf(id));
        assertEquals(1, repository.historyOf(id).size());
    }

    private static JsonObject json(HttpResponse<String> response) {
        return JsonParser.parseString(response.body()).getAsJsonObject();
    }

    @Test
    @DisplayName("RETURN-03: staff approve a return: 200 with its new status, saved with the user who decided")
    void staffApprove() throws Exception {
        HttpResponse<String> response = send("POST", approve(), staff, "");

        assertEquals(200, response.statusCode());
        assertEquals(id, json(response).get("id").getAsLong());
        assertEquals("APPROVED", json(response).get("status").getAsString());
        assertEquals(new ReturnStatusChange(Optional.of(ReturnStatus.REQUESTED), ReturnStatus.APPROVED,
                NOW, staff.id(), Optional.empty()), repository.historyOf(id).getLast());
        assertEquals("[]", send("GET", "/returns/waiting", staff, "").body());
    }

    @Test
    @DisplayName("RETURN-03: staff reject a return with a reason, and the customer sees it in their list")
    void customerSeesTheReason() throws Exception {
        HttpResponse<String> response = send("POST", reject(), staff, REASON);

        assertEquals(200, response.statusCode());
        assertEquals("REJECTED", json(response).get("status").getAsString());
        assertEquals(staff.id(), repository.historyOf(id).getLast().changedBy());
        JsonObject seen = JsonParser.parseString(send("GET", "/returns", customer, "").body())
                .getAsJsonArray().get(0).getAsJsonObject();
        assertEquals("REJECTED", seen.get("status").getAsString());
        assertEquals("Requested by mistake", seen.get("reason").getAsString());
    }

    @ParameterizedTest(name = "body: {0}")
    @ValueSource(strings = {"", "{}", "{\"reason\":\"  \"}", "{\"reason\":null}", "not JSON", "[]"})
    @DisplayName("RETURN-03: a rejection without a reason gets 400, and the return stays Requested")
    void rejectionWithoutAReasonGets400(String body) throws Exception {
        assertEquals(400, send("POST", reject(), staff, body).statusCode());

        assertStillRequested();
    }

    @Test
    @DisplayName("RETURN-03: a customer gets 403 and an anonymous user 401, and nothing changes; staff can still decide")
    void onlyStaffDecide() throws Exception {
        for (String decision : List.of(approve(), reject())) {
            assertEquals(403, send("POST", decision, customer, REASON).statusCode());
            assertEquals(401, send("POST", decision, null, REASON).statusCode());
        }
        assertStillRequested();

        assertEquals(200, send("POST", approve(), staff, "").statusCode());
    }

    @Test
    @DisplayName("RETURN-03: deciding a return that is already decided gets 409, and the first decision stays")
    void decidedReturnGets409() throws Exception {
        assertEquals(200, send("POST", approve(), staff, "").statusCode());

        assertEquals(409, send("POST", reject(), staff, REASON).statusCode());
        assertEquals(409, send("POST", approve(), staff, "").statusCode());

        assertEquals(ReturnStatus.APPROVED, repository.statusOf(id));
        assertEquals(2, repository.historyOf(id).size());
    }

    @Test
    @DisplayName("RETURN-03: a return that doesn't exist, or another path under /returns/, gets 404")
    void unknownReturnGets404() throws Exception {
        assertEquals(404, send("POST", "/returns/999/approve", staff, "").statusCode());
        assertEquals(404, send("POST", "/returns/999/reject", staff, REASON).statusCode());
        assertEquals(404, send("POST", "/returns/" + id + "/restock", staff, "").statusCode());
        assertEquals(404, send("POST", "/returns/abc/approve", staff, "").statusCode());
        assertEquals(404, send("POST", approve() + "/again", staff, "").statusCode());

        assertStillRequested();
    }

    @Test
    @DisplayName("RETURN-03: an address under /returns/ that doesn't exist is staff-only too: customer 403, anonymous 401, staff 404")
    void unknownAddressIsStaffOnly() throws Exception {
        assertEquals(403, send("POST", "/returns/abc", customer, "").statusCode());
        assertEquals(401, send("POST", "/returns/abc", null, "").statusCode());
        assertEquals(404, send("POST", "/returns/abc", staff, "").statusCode());
    }

    @Test
    @DisplayName("RETURN-03: another method than POST gets 405, and nothing changes")
    void getGets405() throws Exception {
        HttpResponse<String> response = send("GET", approve(), staff, "");

        assertEquals(405, response.statusCode());
        assertEquals(Optional.of("POST"), response.headers().firstValue("Allow"));
        assertStillRequested();
    }

    @Test
    @DisplayName("RETURN-03: when the decision can't be saved, staff get 503 and nothing changes")
    void databaseDownGets503() throws Exception {
        repository.failOnHistory();

        HttpResponse<String> response = send("POST", approve(), staff, "");

        assertEquals(503, response.statusCode());
        assertFalse(response.body().contains("connection refused"));
        assertStillRequested();
    }
}
