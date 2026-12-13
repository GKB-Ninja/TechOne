package com.techone.user;

import java.util.Optional;

/** Where user accounts are stored. */
public interface UserRepository {

    /** The account with this email, or empty when there is none. */
    Optional<StoredUser> findByEmail(String email);
}
