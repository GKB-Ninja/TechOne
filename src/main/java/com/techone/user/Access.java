package com.techone.user;

import java.util.Optional;

/** The staff-only rule. Staff-only actions call this first, before they change anything. */
public final class Access {

    private Access() {
    }

    /**
     * Returns normally only when the user is signed in and is staff.
     * Otherwise throws {@link AccessDeniedException} with the reason.
     *
     * @param user the signed-in user, or empty when nobody is signed in
     */
    public static void requireStaff(Optional<User> user) {
        // Not implemented yet.
    }
}
