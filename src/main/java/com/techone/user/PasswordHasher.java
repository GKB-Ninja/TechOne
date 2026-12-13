package com.techone.user;

/**
 * Turns a password into a salted hash that can be stored, and checks a password against a
 * stored hash. The plain password is never stored.
 */
public final class PasswordHasher {

    /**
     * Returns a hash of the password that is safe to store. Hashing the same password twice gives
     * different results, because each hash has its own random salt.
     */
    public String hash(String password) {
        // Not implemented yet.
        return password;
    }

    /** Returns true only when the password is the one the stored hash was made from. */
    public boolean matches(String password, String storedHash) {
        // Not implemented yet.
        return false;
    }
}
