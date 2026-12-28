package com.techone;

import static org.junit.jupiter.api.Assertions.fail;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Assumptions;

/**
 * ORDER-02: the real PostgreSQL database that integration tests use. CI starts one for each run
 * (docs/ci.md) and gives its address in TEST_DB_URL, TEST_DB_USER and TEST_DB_PASSWORD.
 *
 * <p>Without TEST_DB_URL, for example in a plain {@code mvn verify} on your own computer, the
 * integration tests are skipped. CI also sets TEST_DB_REQUIRED=true: then a missing database fails
 * the run instead, so a green CI run always means the integration tests ran.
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
}
