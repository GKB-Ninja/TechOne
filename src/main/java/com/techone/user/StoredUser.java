package com.techone.user;

/** A user account as it is stored: the password only as a hash from {@link PasswordHasher}. */
public record StoredUser(long id, String email, String passwordHash, Role role) {

    /** The signed-in user, without the password hash. */
    public User toUser() {
        return new User(id, email, role);
    }
}
