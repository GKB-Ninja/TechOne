package com.techone.user;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Properties;

/** USER-01: reads accounts from PostgreSQL and sets the passwords of the seed accounts. */
public final class JdbcUserRepository implements UserRepository {

    // Accounts without a password hash yet can't sign in, so they are left out.
    private static final String FIND_BY_EMAIL = """
            SELECT id, email, password_hash, role
            FROM app_user
            WHERE email = ? AND password_hash IS NOT NULL
            """;

    private static final String WITHOUT_PASSWORD = """
            SELECT id
            FROM app_user
            WHERE password_hash IS NULL
            """;

    // The second check keeps a hash that was set in the meantime.
    private static final String SET_PASSWORD = """
            UPDATE app_user
            SET password_hash = ?
            WHERE id = ? AND password_hash IS NULL
            """;

    private final String url;
    private final Properties settings;

    public JdbcUserRepository(String url, String user, String password) {
        this.url = url;
        this.settings = new Properties();
        settings.setProperty("user", user);
        settings.setProperty("password", password);
    }

    @Override
    public Optional<StoredUser> findByEmail(String email) {
        try (Connection connection = DriverManager.getConnection(url, settings);
                PreparedStatement statement = connection.prepareStatement(FIND_BY_EMAIL)) {
            // Emails are stored in lower case (V3__users.sql), so the typed case doesn't matter.
            statement.setString(1, email.toLowerCase(Locale.ROOT));
            try (ResultSet rows = statement.executeQuery()) {
                if (!rows.next()) {
                    return Optional.empty();
                }
                return Optional.of(new StoredUser(
                        rows.getLong("id"),
                        rows.getString("email"),
                        rows.getString("password_hash"),
                        Role.valueOf(rows.getString("role"))));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not read the account: " + e.getMessage(), e);
        }
    }

    /**
     * Gives every account that has no password hash yet a hash of the given password, and returns
     * how many accounts got one. Each account gets its own salt. Accounts that already have a hash
     * keep it, so this is safe to run on every start.
     */
    public int setMissingPasswords(String password, PasswordHasher hasher) {
        try (Connection connection = DriverManager.getConnection(url, settings)) {
            List<Long> ids = new ArrayList<>();
            try (PreparedStatement statement = connection.prepareStatement(WITHOUT_PASSWORD);
                    ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    ids.add(rows.getLong("id"));
                }
            }
            int updated = 0;
            try (PreparedStatement statement = connection.prepareStatement(SET_PASSWORD)) {
                for (long id : ids) {
                    statement.setString(1, hasher.hash(password));
                    statement.setLong(2, id);
                    updated += statement.executeUpdate();
                }
            }
            return updated;
        } catch (SQLException e) {
            throw new IllegalStateException("Could not set the seed passwords: " + e.getMessage(), e);
        }
    }
}
