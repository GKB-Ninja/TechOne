package com.techone.user;

import java.util.Optional;

/** Who may do what by role. Actions call one of these first, before they change anything. */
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
        if (user.isEmpty()) {
            throw new AccessDeniedException(AccessDeniedException.Reason.NOT_SIGNED_IN);
        }
        if (user.get().role() != Role.STAFF) {
            throw new AccessDeniedException(AccessDeniedException.Reason.NOT_STAFF);
        }
    }

    /**
     * Returns normally only when the user is signed in and is a customer. Only customers order
     * (CR-4; the client decided on 2026-12-16 that staff accounts cannot order).
     * Otherwise throws {@link AccessDeniedException} with the reason.
     *
     * @param user the signed-in user, or empty when nobody is signed in
     */
    public static void requireCustomer(Optional<User> user) {
        if (user.isEmpty()) {
            throw new AccessDeniedException(AccessDeniedException.Reason.NOT_SIGNED_IN);
        }
        if (user.get().role() != Role.CUSTOMER) {
            throw new AccessDeniedException(AccessDeniedException.Reason.NOT_CUSTOMER);
        }
    }
}
