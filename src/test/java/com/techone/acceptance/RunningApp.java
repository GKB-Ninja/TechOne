package com.techone.acceptance;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.sun.net.httpserver.HttpServer;
import com.techone.App;
import com.techone.TestDatabase;
import com.techone.user.PasswordHasher;
import com.techone.user.Role;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.sql.SQLException;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.UUID;

/**
 * TEST-01: the whole app for the acceptance tests, started by {@link App#start} as in production,
 * on a free port with the {@link TestDatabase}. The tests only use its HTTP API, as a client would.
 * Its clock stands still until a test moves it, so the 14 and 30 days of the return windows need no
 * waiting.
 */
final class RunningApp implements AutoCloseable {

    /** Only for the accounts made here, in the test database. */
    private static final String PASSWORD = "acceptance-test";

    private final TestDatabase database = TestDatabase.migrated();
    private final MovableClock clock = new MovableClock();
    private final HttpClient client = HttpClient.newHttpClient();
    private final String passwordHash = new PasswordHasher().hash(PASSWORD);
    private final HttpServer server;

    RunningApp() throws IOException {
        server = App.start(database.url(), database.user(), database.password(), PASSWORD, 0, clock);
    }

    @Override
    public void close() {
        server.stop(0);
        client.close();
    }

    TestDatabase database() {
        return database;
    }

    /** From now on it is this time in the app, for example 2027-03-01T10:00:00+03:00. */
    void timeIs(String time) {
        clock.now = Instant.parse(time);
    }

    /** Makes a new account with this role, signs it in through the API and returns its token. */
    String signInNew(Role role) throws Exception {
        String email = "acceptance-" + UUID.randomUUID() + "@techone.test";
        createAccount(email, role);
        Answer answer = send("POST", "/sign-in", null, Map.of("email", email, "password", PASSWORD));
        return answer.json().getAsJsonObject().get("token").getAsString();
    }

    private void createAccount(String email, Role role) throws SQLException {
        database.insert("INSERT INTO app_user (email, password_hash, role) VALUES (?, ?, ?) RETURNING id",
                email, passwordHash, role.name());
    }

    Answer get(String path, String token) throws Exception {
        return send("GET", path, token, null);
    }

    Answer post(String path, String token, Object body) throws Exception {
        return send("POST", path, token, body);
    }

    /** Sends a request. The token and the body are left out when they are null. */
    Answer send(String method, String path, String token, Object body) throws Exception {
        HttpRequest.Builder request = HttpRequest
                .newBuilder(URI.create("http://localhost:" + server.getAddress().getPort() + path))
                .method(method, body == null
                        ? HttpRequest.BodyPublishers.noBody()
                        : HttpRequest.BodyPublishers.ofString(new Gson().toJson(body)));
        if (body != null) {
            request.header("Content-Type", "application/json");
        }
        if (token != null) {
            request.header("Authorization", "Bearer " + token);
        }
        HttpResponse<String> response = client.send(request.build(), HttpResponse.BodyHandlers.ofString());
        return new Answer(response.statusCode(), response.body());
    }

    /** What the app answered. */
    record Answer(int status, String body) {

        JsonElement json() {
            return JsonParser.parseString(body);
        }

        JsonArray list() {
            return json().getAsJsonArray();
        }

        /** This field of a JSON object, as text. */
        String field(String name) {
            return json().getAsJsonObject().get(name).getAsString();
        }
    }

    private static final class MovableClock extends Clock {

        private volatile Instant now = Instant.parse("2027-03-01T07:00:00Z");

        @Override
        public Instant instant() {
            return now;
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return Clock.fixed(now, zone);
        }
    }
}
