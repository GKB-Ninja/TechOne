package com.techone.user;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * USER-01: after signing in, the user's token says who they are and whether they are staff.
 */
class SessionsTest {

    private final Sessions sessions = new Sessions();
    private final User customer = new User(1, "customer@techone.test", Role.CUSTOMER);
    private final User staff = new User(2, "staff@techone.test", Role.STAFF);

    @Test
    @DisplayName("USER-01: a session's token finds the signed-in user")
    void tokenFindsItsUser() {
        String token = sessions.start(customer);

        assertEquals(Optional.of(customer), sessions.find(token));
    }

    @Test
    @DisplayName("USER-01: an unknown token finds nobody")
    void unknownTokenFindsNobody() {
        assertEquals(Optional.empty(), sessions.find("no-such-token"));
    }

    @Test
    @DisplayName("USER-01: each session gets its own token")
    void eachSessionGetsItsOwnToken() {
        String first = sessions.start(customer);
        String second = sessions.start(staff);

        assertNotEquals(first, second);
    }

}