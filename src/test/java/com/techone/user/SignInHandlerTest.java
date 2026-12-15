package com.techone.user;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * USER-01: POST /sign-in signs a user in and answers with a session token and their role.
 *
 * <p>The database is replaced with a map, so these tests run without Docker.
 */
class SignInHandlerTest {

    private final PasswordHasher hasher = new PasswordHasher();
    private final StoredUser staffAccount =
            new StoredUser(2, "staff@techone.test", hasher.hash("staff-pass"), Role.STAFF);
    private final Map<String, StoredUser> accounts = Map.of(staffAccount.email(), staffAccount);
    private final Sessions sessions = new Sessions();
    private HttpServer server;
    private URI url;

    @BeforeEach
    void startServer() throws IOException {
        SignInService signIn = new SignInService(email -> Optional.ofNullable(accounts.get(email)), hasher);
        server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        server.createContext("/sign-in", new SignInHandler(signIn, sessions));
        server.start();
        url = URI.create("http://localhost:" + server.getAddress().getPort() + "/sign-in");
    }

    @AfterEach
    void stopServer() {
        server.stop(0);
    }

    /** Posts this body to /sign-in and returns the response. */
    private HttpResponse<String> postSignIn(String body) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(url)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        return HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
    }

    @Test
    @DisplayName("USER-01: staff signs in and gets a working token and their role")
    void staffSignsInAndGetsATokenAndRole() throws Exception {
        HttpResponse<String> response =
                postSignIn("{\"email\":\"staff@techone.test\",\"password\":\"staff-pass\"}");

        assertEquals(200, response.statusCode());
        JsonObject json = JsonParser.parseString(response.body()).getAsJsonObject();
        assertEquals("STAFF", json.get("role").getAsString());
        assertEquals(Optional.of(staffAccount.toUser()), sessions.find(json.get("token").getAsString()));
    }

    @Test
    @DisplayName("USER-01: a wrong password gets 401")
    void wrongPasswordGets401() throws Exception {
        HttpResponse<String> response =
                postSignIn("{\"email\":\"staff@techone.test\",\"password\":\"wrong-pass\"}");

        assertEquals(401, response.statusCode());
    }

    @Test
    @DisplayName("USER-01: a body that is not JSON gets 400")
    void notJsonGets400() throws Exception {
        HttpResponse<String> response = postSignIn("not json");

        assertEquals(400, response.statusCode());
    }

}
