package com.techone;

import com.sun.net.httpserver.HttpServer;
import com.techone.catalog.CatalogHandler;
import com.techone.catalog.CatalogService;
import com.techone.catalog.InventoryService;
import com.techone.catalog.JdbcProductRepository;
import com.techone.catalog.StockHandler;
import com.techone.order.JdbcOrderRepository;
import com.techone.order.OrderHandler;
import com.techone.order.OrderService;
import com.techone.order.OrderStepHandler;
import com.techone.order.SimulatedPaymentGateway;
import com.techone.returns.JdbcReturnRepository;
import com.techone.returns.ReturnDecisionHandler;
import com.techone.returns.ReturnEligibility;
import com.techone.returns.ReturnHandler;
import com.techone.returns.ReturnService;
import com.techone.returns.WaitingReturnsHandler;
import com.techone.user.JdbcUserRepository;
import com.techone.user.PasswordHasher;
import com.techone.user.Sessions;
import com.techone.user.SignInHandler;
import com.techone.user.SignInService;
import com.techone.user.StaffOnly;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.Clock;
import java.util.Properties;
import java.util.logging.Logger;
import org.flywaydb.core.Flyway;

/**
 * Starts TechOne: reads its settings from environment variables, brings the database
 * schema up to date with Flyway, then starts the HTTP server.
 *
 * <p>Settings: DB_URL, DB_USER, DB_PASSWORD, SEED_PASSWORD, and PORT (default 4567).
 */
public final class App {

    private static final Logger LOG = Logger.getLogger(App.class.getName());

    private App() {
    }

    public static void main(String[] args) throws IOException {
        String url = required("DB_URL");
        String user = required("DB_USER");
        String password = required("DB_PASSWORD");
        String seedPassword = required("SEED_PASSWORD");
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "4567"));
        start(url, user, password, seedPassword, port, Clock.systemUTC());
    }

    /**
     * Starts the whole app and returns its server, which is already listening. {@link #main} calls it
     * with the settings from the environment. The acceptance tests (TEST-01) call it with the test
     * database, a free port (0) and a clock they control, so they check the app as it is wired here.
     */
    public static HttpServer start(String url, String user, String password, String seedPassword, int port,
            Clock clock) throws IOException {
        // Runs every migration in src/main/resources/db/migration that hasn't run yet.
        Flyway.configure().dataSource(url, user, password).load().migrate();

        // USER-01: the seed accounts come without a password. Each one that has none yet gets a
        // hash of SEED_PASSWORD, so the repository never holds a password or a hash.
        PasswordHasher hasher = new PasswordHasher();
        JdbcUserRepository users = new JdbcUserRepository(url, user, password);
        int accounts = users.setMissingPasswords(seedPassword, hasher);
        if (accounts > 0) {
            LOG.info("Set the password of " + accounts + " seed account(s) from SEED_PASSWORD");
        }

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

        // One Sessions for the whole app: /sign-in starts a session, and later requests use it.
        Sessions sessions = new Sessions();

        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/health", new HealthHandler(database));
        JdbcProductRepository products = new JdbcProductRepository(url, user, password);
        server.createContext("/products", new CatalogHandler(new CatalogService(products)));
        server.createContext("/stock/", new StaffOnly(sessions, new StockHandler(new InventoryService(products))));
        server.createContext("/sign-in", new SignInHandler(
                new SignInService(users, hasher), sessions));
        OrderService orders = new OrderService(new JdbcOrderRepository(url, user, password),
                new SimulatedPaymentGateway(), clock);
        server.createContext("/orders", new OrderHandler(orders, sessions, ReturnEligibility::lastReturnDay));
        // The longer path wins, so /orders/<id>/ship and /orders/<id>/deliver come here.
        server.createContext("/orders/", new StaffOnly(sessions, new OrderStepHandler(orders)));
        ReturnService returns = new ReturnService(
                new JdbcReturnRepository(url, user, password), clock);
        server.createContext("/returns", new ReturnHandler(returns, sessions));
        // The longer path wins, so /returns/<id>/approve, /reject and /record come here.
        server.createContext("/returns/", new StaffOnly(sessions, new ReturnDecisionHandler(returns, sessions)));
        server.createContext("/returns/waiting", new StaffOnly(sessions, new WaitingReturnsHandler(returns)));
        // UI-01: the browser pages. Every path that no other context takes comes here; a path that
        // isn't a page in the folder gets 404, as before.
        server.createContext("/", new PageHandler("/pages"));
        server.start();
        LOG.info("TechOne is listening on port " + server.getAddress().getPort());
        return server;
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
