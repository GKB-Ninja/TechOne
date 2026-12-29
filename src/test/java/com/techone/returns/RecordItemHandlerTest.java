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
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * RETURN-04: staff record the item of an approved return with POST /returns/&lt;id&gt;/record (SR-16,
 * form FS-2). The addresses are set up as in the app. The database is replaced with
 * {@link FakeReturnRepository}. In every test the product has 3 units in stock and the return is of
 * one unit.
 */
class RecordItemHandlerTest {

    private static final Instant NOW = Instant.parse("2027-03-05T09:00:00Z");
    private static final ReturnedItem MONITOR = new ReturnedItem(6, 12, 5, "27-inch monitor", 1);

    private final FakeReturnRepository repository = new FakeReturnRepository();
    private final ReturnService returns =
            new ReturnService(repository, Clock.fixed(NOW, ReturnEligibility.STORE));
    private final Sessions sessions = new Sessions();
    private final User customer = new User(7, "customer1@techone.test", Role.CUSTOMER);
    private final User staff = new User(2, "staff1@techone.test", Role.STAFF);
    private HttpServer server;
    private long id;

    @BeforeEach
    void startServerWithAnApprovedReturn() throws IOException {
        repository.setStock(MONITOR.productId(), 3);
        repository.addDeliveredItem(customer.id(), Instant.parse("2027-03-01T08:00:00Z"), MONITOR);
        id = returns.requestReturn(customer, MONITOR.orderLineId()).id();
        returns.approve(staff, id);
        server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        server.createContext("/returns", new ReturnHandler(returns, sessions));
        server.createContext("/returns/", new StaffOnly(sessions, new ReturnDecisionHandler(returns, sessions)));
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

    private String record() {
        return "/returns/" + id + "/record";
    }

    private static String outcome(ItemOutcome outcome) {
        return "{\"outcome\":\"" + outcome + "\"}";
    }

    private int stock() {
        return repository.stockOf(MONITOR.productId());
    }

    /** Nothing is recorded: the stock is 3, and the last change is still the approval. */
    private void assertNothingRecorded() {
        assertEquals(3, stock());
        assertEquals(ReturnStatus.APPROVED, repository.statusOf(id));
        assertEquals(2, repository.historyOf(id).size());
    }

    private static JsonObject json(HttpResponse<String> response) {
        return JsonParser.parseString(response.body()).getAsJsonObject();
    }

    /** The return as the customer sees it in GET /returns. */
    private JsonObject customersReturn() throws Exception {
        return JsonParser.parseString(send("GET", "/returns", customer, "").body())
                .getAsJsonArray().get(0).getAsJsonObject();
    }

    @Test
    @DisplayName("RETURN-04: staff record a good item: 200 Restocked, the stock goes from 3 to 4, saved with who did it")
    void goodItemIsRestocked() throws Exception {
        HttpResponse<String> response = send("POST", record(), staff, outcome(ItemOutcome.GOOD));

        assertEquals(200, response.statusCode());
        assertEquals(id, json(response).get("id").getAsLong());
        assertEquals("RESTOCKED", json(response).get("status").getAsString());
        assertEquals(4, stock());
        assertEquals(new ReturnStatusChange(Optional.of(ReturnStatus.APPROVED), ReturnStatus.RESTOCKED,
                NOW, staff.id(), Optional.empty()), repository.historyOf(id).getLast());
        assertEquals("RESTOCKED", customersReturn().get("status").getAsString());
        assertFalse(customersReturn().has("reason"));
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "DAMAGED, The item was damaged or incomplete",
            "NEVER_RECEIVED, The item was never received"})
    @DisplayName("RETURN-04: staff record another outcome: 200 Closed, the stock stays 3 and the customer sees why")
    void otherOutcomesCloseTheReturn(ItemOutcome outcome, String reason) throws Exception {
        HttpResponse<String> response = send("POST", record(), staff, outcome(outcome));

        assertEquals(200, response.statusCode());
        assertEquals("CLOSED", json(response).get("status").getAsString());
        assertEquals(3, stock());
        assertEquals("CLOSED", customersReturn().get("status").getAsString());
        assertEquals(reason, customersReturn().get("reason").getAsString());
    }

    @ParameterizedTest(name = "recorded again as {0}")
    @EnumSource(ItemOutcome.class)
    @DisplayName("RETURN-04: recording a restocked return again gets 409, and the stock stays 4")
    void recordingAgainGets409(ItemOutcome again) throws Exception {
        assertEquals(200, send("POST", record(), staff, outcome(ItemOutcome.GOOD)).statusCode());

        assertEquals(409, send("POST", record(), staff, outcome(again)).statusCode());

        assertEquals(4, stock());
        assertEquals(ReturnStatus.RESTOCKED, repository.statusOf(id));
        assertEquals(3, repository.historyOf(id).size());
    }

    @ParameterizedTest(name = "body: {0}")
    @ValueSource(strings = {"", "{}", "{\"outcome\":null}", "{\"outcome\":\"LOST\"}", "{\"outcome\":\"good\"}",
            "{\"outcome\":1}", "not JSON", "[]"})
    @DisplayName("RETURN-04: an unknown or missing outcome gets 400, and nothing changes")
    void unknownOutcomeGets400(String body) throws Exception {
        assertEquals(400, send("POST", record(), staff, body).statusCode());

        assertNothingRecorded();
    }

    @Test
    @DisplayName("RETURN-04: a customer gets 403 and an anonymous user 401 for every outcome, and nothing changes; staff can still record it")
    void onlyStaffRecordTheItem() throws Exception {
        for (ItemOutcome outcome : ItemOutcome.values()) {
            assertEquals(403, send("POST", record(), customer, outcome(outcome)).statusCode());
            assertEquals(401, send("POST", record(), null, outcome(outcome)).statusCode());
        }
        assertNothingRecorded();

        assertEquals(200, send("POST", record(), staff, outcome(ItemOutcome.GOOD)).statusCode());
    }

    @Test
    @DisplayName("RETURN-04: a return that doesn't exist, or a longer path, gets 404, and nothing changes")
    void unknownReturnGets404() throws Exception {
        HttpResponse<String> unknown = send("POST", "/returns/999/record", staff, outcome(ItemOutcome.GOOD));

        assertEquals(404, unknown.statusCode());
        assertEquals("No return 999", json(unknown).get("error").getAsString());
        assertEquals(404, send("POST", record() + "/again", staff, outcome(ItemOutcome.GOOD)).statusCode());
        assertNothingRecorded();
    }

    @Test
    @DisplayName("RETURN-04: another method than POST gets 405, and nothing changes")
    void getGets405() throws Exception {
        HttpResponse<String> response = send("GET", record(), staff, "");

        assertEquals(405, response.statusCode());
        assertEquals(Optional.of("POST"), response.headers().firstValue("Allow"));
        assertNothingRecorded();
    }

    @Test
    @DisplayName("RETURN-04: when the change can't be saved, staff get 503 and nothing changes")
    void databaseDownGets503() throws Exception {
        repository.failOnHistory();

        HttpResponse<String> response = send("POST", record(), staff, outcome(ItemOutcome.GOOD));

        assertEquals(503, response.statusCode());
        assertFalse(response.body().contains("connection refused"));
        assertNothingRecorded();
    }
}
