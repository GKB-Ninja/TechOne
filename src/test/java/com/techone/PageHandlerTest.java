package com.techone;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.sun.net.httpserver.HttpServer;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * UI-01: the app serves the browser pages from one folder, and nothing else. The test uses its own
 * folder of small pages, {@code test-pages} in the test resources.
 */
class PageHandlerTest {

    private HttpServer server;
    private int port;

    @BeforeEach
    void startServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        server.createContext("/", new PageHandler("/test-pages"));
        server.start();
        port = server.getAddress().getPort();
    }

    @AfterEach
    void stopServer() {
        server.stop(0);
    }

    @Test
    @DisplayName("UI-01: the start page is served as HTML")
    void startPageIsServed() throws Exception {
        HttpResponse<String> response = get("/");

        assertEquals(200, response.statusCode());
        assertEquals("text/html; charset=utf-8", response.headers().firstValue("Content-Type").orElse(null));
        assertTrue(response.body().contains("<title>TechOne test page</title>"), response.body());
    }

    @Test
    @DisplayName("UI-01: the script and the style sheet of the pages are served with their types")
    void scriptAndStyleAreServed() throws Exception {
        HttpResponse<String> script = get("/app.js");
        HttpResponse<String> style = get("/style.css");

        assertEquals(200, script.statusCode());
        assertEquals("text/javascript; charset=utf-8", script.headers().firstValue("Content-Type").orElse(null));
        assertEquals("console.log(\"test script\");\n", script.body());
        assertEquals(200, style.statusCode());
        assertEquals("text/css; charset=utf-8", style.headers().firstValue("Content-Type").orElse(null));
    }

    @Test
    @DisplayName("UI-01: pages are only read, so other methods get 405")
    void otherMethodsGet405() throws Exception {
        HttpResponse<String> response = HttpClient.newHttpClient().send(
                HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/"))
                        .POST(HttpRequest.BodyPublishers.noBody()).build(),
                HttpResponse.BodyHandlers.ofString());

        assertEquals(405, response.statusCode());
    }

    @Test
    @DisplayName("UI-01: a page that isn't in the folder gets 404")
    void missingPageGets404() throws Exception {
        assertEquals(404, get("/missing.html").statusCode());
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"/../pom.xml", "/%2e%2e/pom.xml", "/..%2fpom.xml", "/test-pages/../pom.xml",
        "/com/techone/App.class", "/index.html/../../pom.xml", "/%2fetc%2fpasswd"})
    @DisplayName("UI-01: a path outside the pages folder gets 404, even if the file exists")
    void pathOutsideTheFolderGets404(String path) throws Exception {
        assertEquals(404, statusOfRawRequest(path));
    }

    private HttpResponse<String> get(String path) throws IOException, InterruptedException {
        return HttpClient.newHttpClient().send(
                HttpRequest.newBuilder(URI.create("http://localhost:" + port + path)).GET().build(),
                HttpResponse.BodyHandlers.ofString());
    }

    /** Sends the path exactly as written, because an HTTP client would clean up the dots. */
    private int statusOfRawRequest(String path) throws IOException {
        try (Socket socket = new Socket("localhost", port)) {
            OutputStream out = socket.getOutputStream();
            out.write(("GET " + path + " HTTP/1.1\r\nHost: localhost\r\nConnection: close\r\n\r\n")
                    .getBytes(StandardCharsets.US_ASCII));
            out.flush();
            String statusLine = new BufferedReader(new InputStreamReader(socket.getInputStream(),
                    StandardCharsets.US_ASCII)).readLine();
            return Integer.parseInt(statusLine.split(" ")[1]);
        }
    }
}
