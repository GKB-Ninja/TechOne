package com.techone.user;

import java.util.Optional;

/**
 * Remembers who is signed in. Signing in starts a session and gives the user a token; later
 * requests send the token, and the session says which user it belongs to.
 */
public final class Sessions {

    /** Starts a session for the user and returns its token. */
    public String start(User user) {
        // Not implemented yet.
        return "";
    }

    /** The user the token belongs to, or empty when the token is unknown. */
    public Optional<User> find(String token) {
        // Not implemented yet.
        return Optional.empty();
    }
}
