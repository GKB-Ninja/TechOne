package com.techone.catalog;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalInt;
import java.util.Properties;

/**
 * CATALOG-01: reads products and their category names from PostgreSQL. INVENTORY-01: changes their
 * stock.
 */
public final class JdbcProductRepository implements ProductRepository, StockRepository {

    private static final String FIND_ALL = """
            SELECT p.id, p.name, c.name AS category, p.price, p.available_stock
            FROM product p
            JOIN category c ON c.id = p.category_id
            ORDER BY c.name, p.name
            """;

    // Architecture note D1: the database checks and changes the stock in one step, so an order placed
    // at the same moment is never overwritten. The sum is a BIGINT, so a stock too large for the
    // INTEGER column changes no row, like one below 0, instead of failing with a database error.
    private static final String CHANGE_STOCK = """
            UPDATE product
            SET available_stock = available_stock + ?
            WHERE id = ? AND available_stock + CAST(? AS BIGINT) BETWEEN 0 AND 2147483647
            RETURNING available_stock
            """;

    private static final String EXISTS = "SELECT 1 FROM product WHERE id = ?";

    private final String url;
    private final Properties settings;

    public JdbcProductRepository(String url, String user, String password) {
        this.url = url;
        this.settings = new Properties();
        settings.setProperty("user", user);
        settings.setProperty("password", password);
    }

    @Override
    public List<Product> findAll() {
        try (Connection connection = DriverManager.getConnection(url, settings);
                PreparedStatement statement = connection.prepareStatement(FIND_ALL);
                ResultSet rows = statement.executeQuery()) {
            List<Product> products = new ArrayList<>();
            while (rows.next()) {
                products.add(new Product(
                        rows.getLong("id"),
                        rows.getString("name"),
                        rows.getString("category"),
                        rows.getBigDecimal("price"),
                        rows.getInt("available_stock")));
            }
            return products;
        } catch (SQLException e) {
            throw new IllegalStateException("Could not read the products: " + e.getMessage(), e);
        }
    }

    @Override
    public OptionalInt change(long productId, int change) {
        try (Connection connection = DriverManager.getConnection(url, settings);
                PreparedStatement statement = connection.prepareStatement(CHANGE_STOCK)) {
            statement.setInt(1, change);
            statement.setLong(2, productId);
            statement.setInt(3, change);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next() ? OptionalInt.of(rows.getInt("available_stock")) : OptionalInt.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Could not change the stock of product " + productId + ": " + e.getMessage(), e);
        }
    }

    @Override
    public boolean exists(long productId) {
        try (Connection connection = DriverManager.getConnection(url, settings);
                PreparedStatement statement = connection.prepareStatement(EXISTS)) {
            statement.setLong(1, productId);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not read product " + productId + ": " + e.getMessage(), e);
        }
    }
}
