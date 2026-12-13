package com.techone.user;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Turns a password into a salted hash that can be stored, and checks a password against a
 * stored hash. The plain password is never stored.
 *
 * <p>Uses PBKDF2 with HMAC-SHA256, which is built into Java. A stored hash looks like
 * {@code pbkdf2-sha256$600000$<salt>$<hash>}, with the salt and hash in Base64.
 */
public final class PasswordHasher {

    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final String PREFIX = "pbkdf2-sha256";
    private static final int ITERATIONS = 600_000;
    private static final int SALT_BYTES = 16;
    private static final int HASH_BITS = 256;

    private final SecureRandom random = new SecureRandom();

    /**
     * Returns a hash of the password that is safe to store. Hashing the same password twice gives
     * different results, because each hash has its own random salt.
     */
    public String hash(String password) {
        byte[] salt = new byte[SALT_BYTES];
        random.nextBytes(salt);
        return new StoredHash(ITERATIONS, salt, pbkdf2(password, salt, ITERATIONS)).format();
    }

    /** Returns true only when the password is the one the stored hash was made from. */
    public boolean matches(String password, String storedHash) {
        StoredHash stored = StoredHash.parse(storedHash);
        byte[] actual = pbkdf2(password, stored.salt(), stored.iterations());
        // Compares in constant time, so the time taken does not reveal how much of the hash matched.
        return MessageDigest.isEqual(stored.hash(), actual);
    }

    private static byte[] pbkdf2(String password, byte[] salt, int iterations) {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, iterations, HASH_BITS);
        try {
            return SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("PBKDF2 is not available", e);
        } finally {
            spec.clearPassword();
        }
    }

    /** The parts of a stored hash. Writing and reading the stored text happen only here. */
    private record StoredHash(int iterations, byte[] salt, byte[] hash) {

        String format() {
            Base64.Encoder base64 = Base64.getEncoder();
            return PREFIX + "$" + iterations + "$" + base64.encodeToString(salt) + "$" + base64.encodeToString(hash);
        }

        static StoredHash parse(String text) {
            String[] parts = text.split("\\$");
            Base64.Decoder base64 = Base64.getDecoder();
            return new StoredHash(Integer.parseInt(parts[1]), base64.decode(parts[2]), base64.decode(parts[3]));
        }
    }
}
