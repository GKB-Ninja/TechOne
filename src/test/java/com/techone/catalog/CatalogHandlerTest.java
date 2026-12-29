package com.techone.catalog;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * CATALOG-01: GET /products returns the catalogue as JSON.
 *
 * <p>The database is replaced with a fake repository, so these tests run in CI without Docker.
 */
class CatalogHandlerTest {

    private HttpServer server;

    @AfterEach
    void stopServer() {
        if (server != null) {
            server.stop(0);
        }
    }

    @Test
    @DisplayName("CATALOG-01: GET /products returns every product with its stock as JSON")
    void returnsCatalogueAsJson() throws Exception {
        URI products = startServer(() -> List.of(
                new Product(1, "USB-C cable", "Accessories", new BigDecimal("9.90"), 12),
                new Product(2, "Wireless \"Pro\" mouse", "Accessories", new BigDecimal("24.50"), 0)));

        HttpResponse<String> response = get(products);

        assertEquals(200, response.statusCode());
        assertEquals("application/json; charset=utf-8",
                response.headers().firstValue("Content-Type").orElse(""));
        assertEquals("["
                + "{\"id\":1,\"name\":\"USB-C cable\",\"category\":\"Accessories\",\"price\":9.90,"
                + "\"availableStock\":12,\"outOfStock\":false},"
                + "{\"id\":2,\"name\":\"Wireless \\\"Pro\\\" mouse\",\"category\":\"Accessories\",\"price\":24.50,"
                + "\"availableStock\":0,\"outOfStock\":true}"
                + "]", response.body());
    }

    @Test
    @DisplayName("CATALOG-01: GET /products returns 503 when the products can't be read")
    void returns503WhenProductsCannotBeRead() throws Exception {
        URI products = startServer(() -> {
            throw new IllegalStateException("database is down");
        });

        HttpResponse<String> response = get(products);

        assertEquals(503, response.statusCode());
    }

    @Test
    @DisplayName("CATALOG-01: /products only answers GET requests")
    void rejectsOtherMethods() throws Exception {
        URI products = startServer(List::of);

        HttpResponse<String> response = HttpClient.newHttpClient().send(
                HttpRequest.newBuilder(products).POST(HttpRequest.BodyPublishers.noBody()).build(),
                HttpResponse.BodyHandlers.ofString());

        assertEquals(405, response.statusCode());
    }

    private URI startServer(ProductRepository repository) throws IOException {
        server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        server.createContext("/products", new CatalogHandler(new CatalogService(repository)));
        server.start();
        return URI.create("http://localhost:" + server.getAddress().getPort() + "/products");
    }

    private static HttpResponse<String> get(URI uri) throws IOException, InterruptedException {
        return HttpClient.newHttpClient().send(
                HttpRequest.newBuilder(uri).GET().build(),
                HttpResponse.BodyHandlers.ofString());
    }
}
