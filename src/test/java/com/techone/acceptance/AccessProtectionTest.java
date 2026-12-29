package com.techone.acceptance;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.techone.user.Role;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Base64;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * TEST-01: NFR-4 in the running app. Each handler's own test wraps it in {@code StaffOnly} itself, so
 * only a test of the whole app shows that {@code App} wraps it too. A card that adds a staff-only
 * address adds it to the list here.
 */
class AccessProtectionTest {

    private static RunningApp app;
    private static String customer;

    @BeforeAll
    static void startTheApp() throws Exception {
        app = new RunningApp();
        customer = app.signInNew(Role.CUSTOMER);
    }

    @AfterAll
    static void stopTheApp() {
        if (app != null) {
            app.close();
        }
    }

    @ParameterizedTest(name = "{0} {1}")
    @CsvSource({
            "POST, /stock/1/add",
            "POST, /stock/1/subtract",
            "POST, /orders/1/ship",
            "POST, /orders/1/deliver",
            "POST, /returns/1/approve",
            "POST, /returns/1/reject",
            "POST, /returns/1/record",
            "GET, /returns/waiting"
    })
    @DisplayName("NFR-4: every staff-only address answers 401 without a valid session and 403 to a customer")
    void onlyStaffGetThrough(String method, String path) throws Exception {
        assertEquals(401, app.send(method, path, null, null).status());
        assertEquals(401, app.send(method, path, "no-such-token", null).status());
        assertEquals(403, app.send(method, path, customer, null).status());
    }

    @Test
    @DisplayName("NFR-4: each seed account's password is stored as a PBKDF2 hash with 600,000 iterations or more and its own salt of 16 bytes or more")
    void seedPasswordsAreStoredAsStrongHashes() throws Exception {
        Set<String> salts = new HashSet<>();
        int accounts = 0;
        try (Connection connection = app.database().connect();
                PreparedStatement statement = connection.prepareStatement("""
                        SELECT email, password_hash FROM app_user
                        WHERE email IN ('customer1@techone.test', 'customer2@techone.test', 'staff1@techone.test')
                        """);
                ResultSet rows = statement.executeQuery()) {
            while (rows.next()) {
                accounts++;
                String email = rows.getString("email");
                String[] parts = rows.getString("password_hash").split("\\$");
                assertEquals("pbkdf2-sha256", parts[0], email);
                assertTrue(Integer.parseInt(parts[1]) >= 600_000, email + " has " + parts[1] + " iterations");
                assertTrue(Base64.getDecoder().decode(parts[2]).length >= 16, email + " has a salt that is too short");
                salts.add(parts[2]);
            }
        }
        assertEquals(3, accounts);
        assertEquals(3, salts.size(), "each account has its own salt");
    }
}
