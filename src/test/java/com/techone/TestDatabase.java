package com.techone;

import static org.junit.jupiter.api.Assertions.fail;

import com.techone.user.Role;
import com.techone.user.User;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Properties;
import java.util.UUID;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Assumptions;

/**
 * ORDER-02: the real PostgreSQL database that integration tests use. CI starts one for each run
 * (docs/ci.md) and gives its address in TEST_DB_URL, TEST_DB_USER and TEST_DB_PASSWORD.
 *
 * <p>Without TEST_DB_URL, for example in a plain {@code mvn verify} on your own computer, the
 * integration tests are skipped. CI also sets TEST_DB_REQUIRED=true: then a missing database fails
 * the run instead, so a green CI run always means the integration tests ran.
 *
 * <p>The tests share one database, also with earlier runs on your own computer. So each test makes
 * its own accounts and products, with names nobody else uses, and never changes the seed rows.
 */
public final class TestDatabase {

    private final String url;
    private final String user;
    private final String password;

    private TestDatabase(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    /** The test database with the schema brought up to date by Flyway, as the app does at start-up. */
    public static TestDatabase migrated() {
        String url = System.getenv("TEST_DB_URL");
        if (url == null || url.isBlank()) {
            if ("true".equals(System.getenv("TEST_DB_REQUIRED"))) {
                fail("TEST_DB_REQUIRED is true, but TEST_DB_URL is not set");
            }
            Assumptions.abort("No test database: set TEST_DB_URL, TEST_DB_USER and TEST_DB_PASSWORD to run this test");
        }
        TestDatabase database = new TestDatabase(url,
                System.getenv().getOrDefault("TEST_DB_USER", "techone"),
                System.getenv().getOrDefault("TEST_DB_PASSWORD", ""));
        Flyway.configure().dataSource(url, database.user, database.password).load().migrate();
        return database;
    }

    public String url() {
        return url;
    }

    public String user() {
        return user;
    }

    public String password() {
        return password;
    }

    public Connection connect() throws SQLException {
        Properties settings = new Properties();
        settings.setProperty("user", user);
        settings.setProperty("password", password);
        return DriverManager.getConnection(url, settings);
    }

    /**
     * A new account with this role. It has a stand-in password hash, so it can't sign in, and the
     * start-up step that sets missing passwords leaves it alone.
     */
    public User newUser(Role role) throws SQLException {
        String email = "test-" + UUID.randomUUID() + "@techone.test";
        long id = insert("INSERT INTO app_user (email, password_hash, role) VALUES (?, 'not-a-hash', ?) RETURNING id",
                email, role.name());
        return new User(id, email, role);
    }

    /** A new product in the seed category Accessories, priced 10.00, with this much stock. */
    public long newProduct(int stock) throws SQLException {
        return newProduct(stock, "Accessories");
    }

    /** RETURN-06: a new product in this seed category, priced 10.00, with this much stock. */
    public long newProduct(int stock, String category) throws SQLException {
        return insert("INSERT INTO product (name, category_id, price, available_stock) "
                + "SELECT ?, id, 10.00, ? FROM category WHERE name = ? RETURNING id",
                "Test product " + UUID.randomUUID(), stock, category);
    }

    /** Runs an INSERT ... RETURNING id with these values and returns the id. */
    public long insert(String sql, Object... values) throws SQLException {
        return queryLong(sql, values);
    }

    /** UI-01: runs a query whose first row's first column is text, and returns it. */
    public String queryString(String sql, Object... values) throws SQLException {
        try (Connection connection = connect();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < values.length; i++) {
                statement.setObject(i + 1, values[i]);
            }
            try (ResultSet rows = statement.executeQuery()) {
                rows.next();
                return rows.getString(1);
            }
        }
    }

    /** Runs a query whose first row's first column is a number, and returns it. */
    public long queryLong(String sql, Object... values) throws SQLException {
        try (Connection connection = connect();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < values.length; i++) {
                statement.setObject(i + 1, values[i]);
            }
            try (ResultSet rows = statement.executeQuery()) {
                rows.next();
                return rows.getLong(1);
            }
        }
    }
}
