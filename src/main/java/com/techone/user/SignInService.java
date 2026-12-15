package com.techone.user;

import java.util.Optional;

/** Checks a user's email and password. */
public final class SignInService {

    private final UserRepository users;
    private final PasswordHasher hasher;

    public SignInService(UserRepository users, PasswordHasher hasher) {
        this.users = users;
        this.hasher = hasher;
    }

    /**
     * Returns the user, with their role, when the email and password are right. Returns empty when
     * the email is unknown or the password is wrong.
     */
    public Optional<User> signIn(String email, String password) {
        return users.findByEmail(email)
                .filter(account -> hasher.matches(password, account.passwordHash()))
                .map(StoredUser::toUser);
    }
}
