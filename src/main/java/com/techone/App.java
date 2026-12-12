package com.techone;

import com.sun.net.httpserver.HttpServer;
import com.techone.catalog.CatalogHandler;
import com.techone.catalog.CatalogService;
import com.techone.catalog.JdbcProductRepository;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.util.logging.Logger;
import org.flywaydb.core.Flyway;

/**
 * Starts TechOne: reads its settings from environment variables, brings the database
 * schema up to date with Flyway, then starts the HTTP server.
 *
 * <p>Settings: DB_URL, DB_USER, DB_PASSWORD, and PORT (default 4567).
 */
public final class App {

    private static final Logger LOG = Logger.getLogger(App.class.getName());

    private App() {
    }

    public static void main(String[] args) throws IOException {
        String url = required("DB_URL");
        String user = required("DB_USER");
        String password = required("DB_PASSWORD");
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "4567"));

        // Runs every migration in src/main/resources/db/migration that hasn't run yet.
        Flyway.configure().dataSource(url, user, password).load().migrate();

        // The health check must answer quickly, so it gives up on the database after 2 seconds.
        Properties connectionSettings = new Properties();
        connectionSettings.setProperty("user", user);
        connectionSettings.setProperty("password", password);
        connectionSettings.setProperty("connectTimeout", "2");
        connectionSettings.setProperty("loginTimeout", "2");
        DatabaseCheck database = () -> {
            try (Connection connection = DriverManager.getConnection(url, connectionSettings)) {
                return connection.isValid(2);
            } catch (SQLException e) {
                LOG.warning("Database check failed: " + e.getMessage());
                return false;
            }
        };

        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/health", new HealthHandler(database));
        server.createContext("/products", new CatalogHandler(
                new CatalogService(new JdbcProductRepository(url, user, password))));
        server.start();
        LOG.info("TechOne is listening on port " + port);
    }

    private static String required(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException(
                    "Missing environment variable " + name + ". See .env.example and the README.");
        }
        return value;
    }
}
