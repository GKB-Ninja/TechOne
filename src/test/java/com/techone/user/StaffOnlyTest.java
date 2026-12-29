package com.techone.user;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * USER-01: staff-only actions are refused for anonymous users and customers, and nothing changes.
 *
 * <p>A stand-in action records whether it ran. Each real staff-only address has its own 401 and 403
 * test (NFR-4).
 */
class StaffOnlyTest {

    private final Sessions sessions = new Sessions();
    private final AtomicBoolean actionRan = new AtomicBoolean(false);
    private HttpServer server;
    private URI url;

    @BeforeEach
    void startServer() throws IOException {
        HttpHandler standInAction = exchange -> {
            actionRan.set(true);
            exchange.sendResponseHeaders(204, -1);
            exchange.close();
        };
        server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        server.createContext("/staff-action", new StaffOnly(sessions, standInAction));
        server.start();
        url = URI.create("http://localhost:" + server.getAddress().getPort() + "/staff-action");
    }

    @AfterEach
    void stopServer() {
        server.stop(0);
    }

    /** Sends the request with this token, or with no token when it is null, and returns the status code. */
    private int post(String token) throws Exception {
        HttpRequest.Builder request = HttpRequest.newBuilder(url).POST(HttpRequest.BodyPublishers.noBody());
        if (token != null) {
            request.header("Authorization", "Bearer " + token);
        }
        return HttpClient.newHttpClient()
                .send(request.build(), HttpResponse.BodyHandlers.discarding())
                .statusCode();
    }

    @Test
    @DisplayName("USER-01: an anonymous user gets 401 and the staff-only action does not run")
    void anonymousUserGets401AndNothingRuns() throws Exception {
        assertEquals(401, post(null));
        assertFalse(actionRan.get());
    }

    @Test
    @DisplayName("USER-01: an unknown token gets 401 and the staff-only action does not run")
    void unknownTokenGets401AndNothingRuns() throws Exception {
        assertEquals(401, post("no-such-token"));
        assertFalse(actionRan.get());
    }

    @Test
    @DisplayName("USER-01: a customer gets 403 and the staff-only action does not run")
    void customerGets403AndNothingRuns() throws Exception {
        String token = sessions.start(new User(1, "customer@techone.test", Role.CUSTOMER));

        assertEquals(403, post(token));
        assertFalse(actionRan.get());
    }

    @Test
    @DisplayName("USER-01: a staff user runs the staff-only action")
    void staffRunsTheAction() throws Exception {
        String token = sessions.start(new User(2, "staff@techone.test", Role.STAFF));

        assertEquals(204, post(token));
        assertTrue(actionRan.get());
    }

}