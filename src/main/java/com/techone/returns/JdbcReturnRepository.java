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
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Properties;
import java.util.function.Function;

/** RETURN-01, RETURN-05: reads order lines and saves return requests and their status in PostgreSQL. */
public final class JdbcReturnRepository implements ReturnRepository {

    private static final String FIND_LINE = """
            SELECT l.id, o.customer_id, o.status, o.delivered_at, c.name AS category
            FROM order_line l
            JOIN customer_order o ON o.id = l.order_id
            JOIN product p ON p.id = l.product_id
            JOIN category c ON c.id = p.category_id
            WHERE l.id = ?
            """;

    private static final String HAS_REQUEST = "SELECT 1 FROM return_request WHERE order_line_id = ?";

    private static final String SAVE = """
            INSERT INTO return_request (order_line_id, customer_id, status, requested_at)
            VALUES (?, ?, 'REQUESTED', ?)
            RETURNING id
            """;

    // RETURN-05: a return with its item, one row for each change in its history.
    private static final String TRACKED = """
            SELECT r.id, r.customer_id, r.status,
                   l.order_id, l.id AS line_id, l.product_id, p.name AS product_name, l.quantity,
                   c.from_status, c.to_status, c.changed_at, c.changed_by, c.reason
            FROM return_request r
            JOIN order_line l ON l.id = r.order_line_id
            JOIN product p ON p.id = l.product_id
            JOIN return_status_change c ON c.return_id = r.id
            """;

    private static final String RETURNS_OF_CUSTOMER = TRACKED + "WHERE r.customer_id = ? ORDER BY r.id, c.id";

    private static final String RETURNS_WITH_STATUS = TRACKED + "WHERE r.status = ? ORDER BY r.id, c.id";

    // RETURN-05: the status only changes when the return is at the step before it.
    private static final String CHANGE_STATUS = """
            UPDATE return_request
            SET status = ?
            WHERE id = ? AND status = ?
            """;

    // RETURN-04, architecture note D1: the database adds to the stock it has at that moment, so an
    // order or a stock change at the same time still counts.
    private static final String ADD_TO_STOCK = """
            UPDATE product p
            SET available_stock = p.available_stock + l.quantity
            FROM return_request r
            JOIN order_line l ON l.id = r.order_line_id
            WHERE r.id = ? AND p.id = l.product_id
            """;

    private static final String SAVE_CHANGE = """
            INSERT INTO return_status_change (return_id, from_status, to_status, changed_at, changed_by, reason)
            VALUES (?, ?, ?, ?, ?, ?)
            """;

    private static final String EXISTS = "SELECT 1 FROM return_request WHERE id = ?";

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
                        OrderStatus.valueOf(rows.getString("status")), deliveredAt, rows.getString("category")));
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

    @Override
    public List<TrackedReturn> returnsOf(long customerId) {
        try (Connection connection = DriverManager.getConnection(url, settings);
                PreparedStatement statement = connection.prepareStatement(RETURNS_OF_CUSTOMER)) {
            statement.setLong(1, customerId);
            return readTracked(statement);
        } catch (SQLException e) {
            throw new IllegalStateException("Could not read the returns: " + e.getMessage(), e);
        }
    }

    @Override
    public List<TrackedReturn> withStatus(ReturnStatus status) {
        try (Connection connection = DriverManager.getConnection(url, settings);
                PreparedStatement statement = connection.prepareStatement(RETURNS_WITH_STATUS)) {
            statement.setString(1, status.name());
            return readTracked(statement);
        } catch (SQLException e) {
            throw new IllegalStateException("Could not read the returns: " + e.getMessage(), e);
        }
    }

    private static List<TrackedReturn> readTracked(PreparedStatement statement) throws SQLException {
        List<TrackedReturn> list = new ArrayList<>();
        try (ResultSet rows = statement.executeQuery()) {
            while (rows.next()) {
                long id = rows.getLong("id");
                // One row per change: a new return starts when the id changes.
                if (list.isEmpty() || list.getLast().id() != id) {
                    ReturnedItem item = new ReturnedItem(rows.getLong("order_id"), rows.getLong("line_id"),
                            rows.getLong("product_id"), rows.getString("product_name"), rows.getInt("quantity"));
                    list.add(new TrackedReturn(id, rows.getLong("customer_id"), item,
                            ReturnStatus.valueOf(rows.getString("status")), new ArrayList<>()));
                }
                list.getLast().changes().add(new ReturnStatusChange(
                        Optional.ofNullable(rows.getString("from_status")).map(ReturnStatus::valueOf),
                        ReturnStatus.valueOf(rows.getString("to_status")),
                        rows.getObject("changed_at", OffsetDateTime.class).toInstant(),
                        rows.getLong("changed_by"),
                        Optional.ofNullable(rows.getString("reason"))));
            }
        }
        return list;
    }

    @Override
    public <T> T inTransaction(Function<ReturnTransaction, T> work) {
        try (Connection connection = DriverManager.getConnection(url, settings)) {
            connection.setAutoCommit(false);
            try {
                T result = work.apply(new JdbcReturnTransaction(connection));
                connection.commit();
                return result;
            } catch (RuntimeException e) {
                connection.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not save the return: " + e.getMessage(), e);
        }
    }

    /** The steps of one change, all on the same connection and so in the same transaction. */
    private record JdbcReturnTransaction(Connection connection) implements ReturnTransaction {

        /**
         * Saves the request. If another request for the same line was saved in the meantime, the
         * UNIQUE constraint refuses this one, and the answer is the same as for a line that already
         * had a request (architecture note D5).
         */
        @Override
        public ReturnRequest save(long orderLineId, long customerId, Instant requestedAt) {
            try (PreparedStatement statement = connection.prepareStatement(SAVE)) {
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
                throw new IllegalStateException(
                        "Could not save the return of line " + orderLineId + ": " + e.getMessage(), e);
            }
        }

        @Override
        public boolean changeStatus(long returnId, ReturnStatus from, ReturnStatus to) {
            try (PreparedStatement statement = connection.prepareStatement(CHANGE_STATUS)) {
                statement.setString(1, to.name());
                statement.setLong(2, returnId);
                statement.setString(3, from.name());
                return statement.executeUpdate() == 1;
            } catch (SQLException e) {
                throw new IllegalStateException("Could not change return " + returnId + ": " + e.getMessage(), e);
            }
        }

        @Override
        public void addToStock(long returnId) {
            try (PreparedStatement statement = connection.prepareStatement(ADD_TO_STOCK)) {
                statement.setLong(1, returnId);
                statement.executeUpdate();
            } catch (SQLException e) {
                throw new IllegalStateException(
                        "Could not add the item of return " + returnId + " to the stock: " + e.getMessage(), e);
            }
        }

        @Override
        public boolean exists(long returnId) {
            try (PreparedStatement statement = connection.prepareStatement(EXISTS)) {
                statement.setLong(1, returnId);
                try (ResultSet rows = statement.executeQuery()) {
                    return rows.next();
                }
            } catch (SQLException e) {
                throw new IllegalStateException("Could not read return " + returnId + ": " + e.getMessage(), e);
            }
        }

        @Override
        public void saveChange(long returnId, ReturnStatusChange change) {
            try (PreparedStatement statement = connection.prepareStatement(SAVE_CHANGE)) {
                statement.setLong(1, returnId);
                statement.setString(2, change.from().map(ReturnStatus::name).orElse(null));
                statement.setString(3, change.to().name());
                statement.setObject(4, change.changedAt().atOffset(ZoneOffset.UTC));
                statement.setLong(5, change.changedBy());
                statement.setString(6, change.reason().orElse(null));
                statement.executeUpdate();
            } catch (SQLException e) {
                throw new IllegalStateException(
                        "Could not save the change of return " + returnId + ": " + e.getMessage(), e);
            }
        }
    }
}
