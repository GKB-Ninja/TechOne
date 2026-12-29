package com.techone.user;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * USER-01: passwords are stored only as salted hashes, never as plain text.
 */
class PasswordHasherTest {

    private final PasswordHasher hasher = new PasswordHasher();

    @Test
    @DisplayName("USER-01: the stored hash does not contain the password")
    void hashDoesNotContainThePassword() {
        String stored = hasher.hash("correct horse");

        assertFalse(stored.contains("correct horse"));
    }

    @Test
    @DisplayName("USER-01: the right password matches its hash")
    void rightPasswordMatches() {
        String stored = hasher.hash("correct horse");

        assertTrue(hasher.matches("correct horse", stored));
    }

    @Test
    @DisplayName("USER-01: a wrong password does not match the hash")
    void wrongPasswordDoesNotMatch() {
        String stored = hasher.hash("correct horse");

        assertFalse(hasher.matches("wrong horse", stored));
    }

    @Test
    @DisplayName("USER-01: hashing the same password twice gives different hashes")
    void samePasswordGivesDifferentHashes() {
        String first = hasher.hash("correct horse");
        String second = hasher.hash("correct horse");

        assertNotEquals(first, second);
    }

}