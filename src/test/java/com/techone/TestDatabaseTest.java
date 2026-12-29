package com.techone;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** ORDER-02: CI has a database of its own, and Flyway brings it to the app's schema. */
class TestDatabaseTest {

    @Test
    @DisplayName("ORDER-02: the test database has the app's schema and the seed products")
    void testDatabaseHasTheSchema() throws Exception {
        TestDatabase database = TestDatabase.migrated();

        try (Connection connection = database.connect();
                Statement statement = connection.createStatement();
                ResultSet rows = statement.executeQuery("SELECT count(*) FROM product")) {
            rows.next();
            assertTrue(rows.getInt(1) > 0, "the seed data should have added products");
        }
    }
}
