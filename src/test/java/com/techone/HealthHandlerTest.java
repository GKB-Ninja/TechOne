package com.techone;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * SETUP-03: the health endpoint reports whether the app can reach its database.
 *
 * <p>The database is replaced with a fake check, so these tests run in CI without Docker.
 */
class HealthHandlerTest {

    private HttpServer server;

    @AfterEach
    void stopServer() {
        if (server != null) {
            server.stop(0);
        }
    }

    @Test
    @DisplayName("SETUP-03.AC4: health returns 200 and UP when the database is reachable")
    void returnsUpWhenDatabaseIsReachable() throws Exception {
        URI health = startServer(() -> true);

        HttpResponse<String> response = get(health);

        assertEquals(200, response.statusCode());
        assertEquals("{\"status\":\"UP\"}", response.body());
    }

    @Test
    @DisplayName("SETUP-03.AC4: health returns 503 and DOWN when the database is not reachable")
    void returnsDownWhenDatabaseIsNotReachable() throws Exception {
        URI health = startServer(() -> false);

        HttpResponse<String> response = get(health);

        assertEquals(503, response.statusCode());
        assertEquals("{\"status\":\"DOWN\"}", response.body());
    }

    @Test
    @DisplayName("SETUP-03.AC4: health only answers GET requests")
    void rejectsOtherMethods() throws Exception {
        URI health = startServer(() -> true);

        HttpResponse<String> response = HttpClient.newHttpClient().send(
                HttpRequest.newBuilder(health).POST(HttpRequest.BodyPublishers.noBody()).build(),
                HttpResponse.BodyHandlers.ofString());

        assertEquals(405, response.statusCode());
    }

    private URI startServer(DatabaseCheck database) throws IOException {
        server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        server.createContext("/health", new HealthHandler(database));
        server.start();
        return URI.create("http://localhost:" + server.getAddress().getPort() + "/health");
    }

    private static HttpResponse<String> get(URI uri) throws IOException, InterruptedException {
        return HttpClient.newHttpClient().send(
                HttpRequest.newBuilder(uri).GET().build(),
                HttpResponse.BodyHandlers.ofString());
    }
}
