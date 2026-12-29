package com.techone.user;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.techone.TestDatabase;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * ORDER-02: {@link JdbcUserRepository} against the real PostgreSQL database in CI. These are tests
 * of behaviour USER-01 and SETUP-05 already have; here the SQL is checked.
 */
class JdbcUserRepositoryTest {

    private static TestDatabase database;
    private static JdbcUserRepository repository;

    @BeforeAll
    static void connect() {
        database = TestDatabase.migrated();
        repository = new JdbcUserRepository(database.url(), database.user(), database.password());
    }

    @Test
    @DisplayName("ORDER-02: an account without a password can't be found until the start-up step sets one; then it is found in any letter case")
    void missingPasswordIsSetOnce() throws Exception {
        String email = "test-" + UUID.randomUUID() + "@techone.test";
        long id = database.insert("INSERT INTO app_user (email, role) VALUES (?, 'STAFF') RETURNING id", email);
        PasswordHasher hasher = new PasswordHasher();
        assertEquals(Optional.empty(), repository.findByEmail(email));

        assertTrue(repository.setMissingPasswords("change-me", hasher) >= 1);

        StoredUser found = repository.findByEmail(email.toUpperCase()).orElseThrow();
        assertEquals(new User(id, email, Role.STAFF), found.toUser());
        assertTrue(hasher.matches("change-me", found.passwordHash()));

        repository.setMissingPasswords("another", hasher);
        assertEquals(found.passwordHash(), repository.findByEmail(email).orElseThrow().passwordHash());
    }

    @Test
    @DisplayName("ORDER-02: when the database can't be reached, both methods fail with IllegalStateException (503 at sign-in)")
    void unreachableDatabaseFails() {
        JdbcUserRepository down = new JdbcUserRepository("jdbc:postgresql://localhost:1/none", "none", "none");

        assertThrows(IllegalStateException.class, () -> down.findByEmail("customer1@techone.test"));
        assertThrows(IllegalStateException.class, () -> down.setMissingPasswords("change-me", new PasswordHasher()));
    }
}
