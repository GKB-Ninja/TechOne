package com.techone.returns;

import com.techone.order.OrderStatus;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.Properties;

/** RETURN-01: reads order lines and saves return requests in PostgreSQL. */
public final class JdbcReturnRepository implements ReturnRepository {

    private static final String FIND_LINE = """
            SELECT l.id, o.customer_id, o.status, o.delivered_at
            FROM order_line l
            JOIN customer_order o ON o.id = l.order_id
            WHERE l.id = ?
            """;

    private static final String HAS_REQUEST = "SELECT 1 FROM return_request WHERE order_line_id = ?";

    private static final String SAVE = """
            INSERT INTO return_request (order_line_id, customer_id, status, requested_at)
            VALUES (?, ?, 'REQUESTED', ?)
            RETURNING id
            """;

    /** PostgreSQL's code for a broken UNIQUE constraint. */
    private static final String UNIQUE_VIOLATION = "23505";

    private final String url;
    private final Properties settings;

    public JdbcReturnRepository(String url, String user, String password) {
        this.url = url;
        this.settings = new Properties();
        settings.setProperty("user", user);
        settings.setProperty("password", password);
    }

    @Override
    public Optional<ReturnableLine> findLine(long orderLineId) {
        try (Connection connection = DriverManager.getConnection(url, settings);
                PreparedStatement statement = connection.prepareStatement(FIND_LINE)) {
            statement.setLong(1, orderLineId);
            try (ResultSet rows = statement.executeQuery()) {
                if (!rows.next()) {
                    return Optional.empty();
                }
                Optional<Instant> deliveredAt = Optional
                        .ofNullable(rows.getObject("delivered_at", OffsetDateTime.class))
                        .map(OffsetDateTime::toInstant);
                return Optional.of(new ReturnableLine(rows.getLong("id"), rows.getLong("customer_id"),
                        OrderStatus.valueOf(rows.getString("status")), deliveredAt));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not read order line " + orderLineId + ": " + e.getMessage(), e);
        }
    }

    @Override
    public boolean hasRequest(long orderLineId) {
        try (Connection connection = DriverManager.getConnection(url, settings);
                PreparedStatement statement = connection.prepareStatement(HAS_REQUEST)) {
            statement.setLong(1, orderLineId);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not read the returns of line " + orderLineId + ": " + e.getMessage(), e);
        }
    }

    /**
     * Saves the request. If another request for the same line was saved in the meantime, the
     * UNIQUE constraint refuses this one, and the answer is the same as for a line that already had
     * a request (architecture note D5).
     */
    @Override
    public ReturnRequest save(long orderLineId, long customerId, Instant requestedAt) {
        try (Connection connection = DriverManager.getConnection(url, settings);
                PreparedStatement statement = connection.prepareStatement(SAVE)) {
            statement.setLong(1, orderLineId);
            statement.setLong(2, customerId);
            statement.setObject(3, requestedAt.atOffset(ZoneOffset.UTC));
            try (ResultSet rows = statement.executeQuery()) {
                rows.next();
                return new ReturnRequest(rows.getLong("id"), orderLineId, customerId, ReturnStatus.REQUESTED,
                        requestedAt);
            }
        } catch (SQLException e) {
            if (UNIQUE_VIOLATION.equals(e.getSQLState())) {
                throw new ReturnRefusedException(ReturnRefusedException.Reason.ALREADY_REQUESTED,
                        "This item already has a return request");
            }
            throw new IllegalStateException("Could not save the return of line " + orderLineId + ": " + e.getMessage(), e);
        }
    }

    // RETURN-05: the SQL for these two comes with the status history table, later on this branch.
    @Override
    public boolean changeStatus(long returnId, ReturnStatus from, ReturnStatus to) {
        throw new UnsupportedOperationException("Not in the database yet");
    }

    @Override
    public boolean exists(long returnId) {
        throw new UnsupportedOperationException("Not in the database yet");
    }
}
