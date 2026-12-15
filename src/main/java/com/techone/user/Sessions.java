package com.techone.user;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Remembers who is signed in. Signing in starts a session and gives the user a token; later
 * requests send the token, and the session says which user it belongs to.
 *
 * <p>Sessions are kept in memory, so they end when the app restarts.
 */
public final class Sessions {

    private static final int TOKEN_BYTES = 32;

    private final SecureRandom random = new SecureRandom();
    private final Map<String, User> usersByToken = new ConcurrentHashMap<>();

    /** Starts a session for the user and returns its token. */
    public String start(User user) {
        byte[] bytes = new byte[TOKEN_BYTES];
        random.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        usersByToken.put(token, user);
        return token;
    }

    /** The user the token belongs to, or empty when the token is unknown. */
    public Optional<User> find(String token) {
        return Optional.ofNullable(usersByToken.get(token));
    }
}
