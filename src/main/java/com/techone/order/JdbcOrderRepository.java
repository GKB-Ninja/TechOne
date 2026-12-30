package com.techone.order;

import java.math.BigDecimal;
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

/**
 * ORDER-01: places orders in PostgreSQL. Each order runs in one database transaction: if any
 * product is short, the transaction is rolled back, so no stock changes and no order is saved.
 */
public final class JdbcOrderRepository implements OrderRepository {

    // Architecture note D1: the stock only goes down when enough is left. If no row changes,
    // the product is short (or doesn't exist) and nothing is returned.
    private static final String RESERVE = """
            UPDATE product
            SET available_stock = available_stock - ?
            WHERE id = ? AND available_stock >= ?
            RETURNING price
            """;

    /** CR-12: the name and the stock of a product the order was short of. */
    private static final String SHORT_PRODUCT = """
            SELECT name, available_stock
            FROM product
            WHERE id = ?
            """;

    private static final String SAVE_ORDER = """
            INSERT INTO customer_order (customer_id, status)
            VALUES (?, ?)
            RETURNING id
            """;

    private static final String SAVE_LINE = """
            INSERT INTO order_line (order_id, product_id, quantity, unit_price)
            VALUES (?, ?, ?, ?)
            """;

    // ORDER-03: the status only changes when the order is at the step before it.
    private static final String CHANGE_STATUS = """
            UPDATE customer_order
            SET status = ?
            WHERE id = ? AND status = ?
            """;

    private static final String SAVE_DELIVERY_TIME = """
            UPDATE customer_order
            SET delivered_at = ?
            WHERE id = ?
            """;

    private static final String EXISTS = "SELECT 1 FROM customer_order WHERE id = ?";

    private static final String ORDERS_OF_CUSTOMER = """
            SELECT o.id AS order_id, o.status, o.delivered_at,
                   l.id AS line_id, l.product_id, l.quantity, l.unit_price, c.name AS category
            FROM customer_order o
            JOIN order_line l ON l.order_id = o.id
            JOIN product p ON p.id = l.product_id
            JOIN category c ON c.id = p.category_id
            WHERE o.customer_id = ?
            ORDER BY o.id, l.id
            """;

    private final String url;
    private final Properties settings;

    public JdbcOrderRepository(String url, String user, String password) {
        this.url = url;
        this.settings = new Properties();
        settings.setProperty("user", user);
        settings.setProperty("password", password);
    }

    @Override
    public <T> T inTransaction(Function<OrderTransaction, T> work) {
        try (Connection connection = DriverManager.getConnection(url, settings)) {
            connection.setAutoCommit(false);
            try {
                T result = work.apply(new JdbcOrderTransaction(connection));
                connection.commit();
                return result;
            } catch (RuntimeException e) {
                connection.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not place the order: " + e.getMessage(), e);
        }
    }

    @Override
    public List<CustomerOrder> ordersOf(long customerId) {
        try (Connection connection = DriverManager.getConnection(url, settings);
                PreparedStatement statement = connection.prepareStatement(ORDERS_OF_CUSTOMER)) {
            statement.setLong(1, customerId);
            List<CustomerOrder> orders = new ArrayList<>();
            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    long orderId = rows.getLong("order_id");
                    // One row per line: a new order starts when the order id changes.
                    if (orders.isEmpty() || orders.get(orders.size() - 1).id() != orderId) {
                        Optional<Instant> deliveredAt = Optional
                                .ofNullable(rows.getObject("delivered_at", OffsetDateTime.class))
                                .map(OffsetDateTime::toInstant);
                        orders.add(new CustomerOrder(orderId, OrderStatus.valueOf(rows.getString("status")),
                                deliveredAt, new ArrayList<>()));
                    }
                    orders.get(orders.size() - 1).lines().add(new CustomerOrder.Line(rows.getLong("line_id"),
                            rows.getLong("product_id"), rows.getInt("quantity"), rows.getBigDecimal("unit_price"), rows.getString("category")));
                }
            }
            return orders;
        } catch (SQLException e) {
            throw new IllegalStateException("Could not read the orders: " + e.getMessage(), e);
        }
    }

    /** The steps of one order, all on the same connection and so in the same transaction. */
    private record JdbcOrderTransaction(Connection connection) implements OrderTransaction {

        @Override
        public ShortProduct shortProduct(long productId) {
            try (PreparedStatement statement = connection.prepareStatement(SHORT_PRODUCT)) {
                statement.setLong(1, productId);
                try (ResultSet rows = statement.executeQuery()) {
                    return rows.next()
                            ? new ShortProduct(productId, rows.getString("name"), rows.getInt("available_stock"))
                            : new ShortProduct(productId, null, 0);
                }
            } catch (SQLException e) {
                throw new IllegalStateException("Could not read product " + productId + ": " + e.getMessage(), e);
            }
        }

        @Override
        public Optional<BigDecimal> reserve(long productId, int quantity) {
            try (PreparedStatement statement = connection.prepareStatement(RESERVE)) {
                statement.setInt(1, quantity);
                statement.setLong(2, productId);
                statement.setInt(3, quantity);
                try (ResultSet rows = statement.executeQuery()) {
                    return rows.next() ? Optional.of(rows.getBigDecimal("price")) : Optional.empty();
                }
            } catch (SQLException e) {
                throw new IllegalStateException("Could not reserve product " + productId + ": " + e.getMessage(), e);
            }
        }

        @Override
        public long save(long customerId, List<OrderLine> lines) {
            try (PreparedStatement order = connection.prepareStatement(SAVE_ORDER);
                    PreparedStatement line = connection.prepareStatement(SAVE_LINE)) {
                order.setLong(1, customerId);
                order.setString(2, OrderStatus.CREATED.name());
                long orderId;
                try (ResultSet rows = order.executeQuery()) {
                    rows.next();
                    orderId = rows.getLong("id");
                }
                for (OrderLine orderLine : lines) {
                    line.setLong(1, orderId);
                    line.setLong(2, orderLine.productId());
                    line.setInt(3, orderLine.quantity());
                    line.setBigDecimal(4, orderLine.unitPrice());
                    line.addBatch();
                }
                line.executeBatch();
                return orderId;
            } catch (SQLException e) {
                throw new IllegalStateException("Could not save the order: " + e.getMessage(), e);
            }
        }

        @Override
        public boolean changeStatus(long orderId, OrderStatus from, OrderStatus to) {
            try (PreparedStatement statement = connection.prepareStatement(CHANGE_STATUS)) {
                statement.setString(1, to.name());
                statement.setLong(2, orderId);
                statement.setString(3, from.name());
                return statement.executeUpdate() == 1;
            } catch (SQLException e) {
                throw new IllegalStateException("Could not change order " + orderId + ": " + e.getMessage(), e);
            }
        }

        @Override
        public boolean exists(long orderId) {
            try (PreparedStatement statement = connection.prepareStatement(EXISTS)) {
                statement.setLong(1, orderId);
                try (ResultSet rows = statement.executeQuery()) {
                    return rows.next();
                }
            } catch (SQLException e) {
                throw new IllegalStateException("Could not read order " + orderId + ": " + e.getMessage(), e);
            }
        }

        @Override
        public void saveDeliveryTime(long orderId, Instant deliveredAt) {
            try (PreparedStatement statement = connection.prepareStatement(SAVE_DELIVERY_TIME)) {
                statement.setObject(1, deliveredAt.atOffset(ZoneOffset.UTC));
                statement.setLong(2, orderId);
                statement.executeUpdate();
            } catch (SQLException e) {
                throw new IllegalStateException(
                        "Could not save the delivery of order " + orderId + ": " + e.getMessage(), e);
            }
        }
    }
}
