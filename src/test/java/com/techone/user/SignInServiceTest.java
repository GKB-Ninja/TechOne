package com.techone.user;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * USER-01: a user signs in with email and password, and the app knows whether they are a
 * customer or staff. The database is replaced with a map, so these tests run without Docker.
 */
class SignInServiceTest {

    private final PasswordHasher hasher = new PasswordHasher();

    private final Map<String, StoredUser> accounts = Map.of(
            "customer@techone.test",
            new StoredUser(1, "customer@techone.test", hasher.hash("customer-pass"), Role.CUSTOMER),
            "staff@techone.test",
            new StoredUser(2, "staff@techone.test", hasher.hash("staff-pass"), Role.STAFF));

    private final SignInService service =
            new SignInService(email -> Optional.ofNullable(accounts.get(email)), hasher);

    @Test
    @DisplayName("USER-01: a customer signs in with the right password and is known as a customer")
    void customerSignsIn() {
        assertEquals(Optional.of(new User(1, "customer@techone.test", Role.CUSTOMER)),
                service.signIn("customer@techone.test", "customer-pass"));
    }

    @Test
    @DisplayName("USER-01: a staff user signs in with the right password and is known as staff")
    void staffSignsIn() {
        assertEquals(Optional.of(new User(2, "staff@techone.test", Role.STAFF)),
                service.signIn("staff@techone.test", "staff-pass"));
    }

    @Test
    @DisplayName("USER-01: a wrong password does not sign in")
    void wrongPasswordDoesNotSignIn() {
        assertEquals(Optional.empty(), service.signIn("customer@techone.test", "wrong-pass"));
    }

    @Test
    @DisplayName("USER-01: an unknown email does not sign in")
    void unknownEmailDoesNotSignIn() {
        assertEquals(Optional.empty(), service.signIn("nobody@techone.test", "customer-pass"));
    }

}