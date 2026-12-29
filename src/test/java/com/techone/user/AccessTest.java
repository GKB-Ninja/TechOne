package com.techone.user;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * USER-01: only staff may do staff-only actions. Anonymous users and customers are refused.
 */
class AccessTest {

    @Test
    @DisplayName("USER-01: an anonymous user is refused a staff-only action")
    void anonymousUserIsRefused() {
        AccessDeniedException e = assertThrows(AccessDeniedException.class,
                () -> Access.requireStaff(Optional.empty()));

        assertEquals(AccessDeniedException.Reason.NOT_SIGNED_IN, e.reason());
    }

    @Test
    @DisplayName("USER-01: a customer is refused a staff-only action")
    void customerIsRefused() {
        User customer = new User(1, "customer@techone.test", Role.CUSTOMER);

        AccessDeniedException e = assertThrows(AccessDeniedException.class,
                () -> Access.requireStaff(Optional.of(customer)));

        assertEquals(AccessDeniedException.Reason.NOT_STAFF, e.reason());
    }

    @Test
    @DisplayName("USER-01: a staff user is allowed a staff-only action")
    void staffIsAllowed() {
        User staff = new User(2, "staff@techone.test", Role.STAFF);

        assertDoesNotThrow(() -> Access.requireStaff(Optional.of(staff)));
    }

}