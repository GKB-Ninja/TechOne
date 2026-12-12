package com.techone.catalog;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/** CATALOG-01: reads products and their category names from PostgreSQL. */
public final class JdbcProductRepository implements ProductRepository {

    private static final String FIND_ALL = """
            SELECT p.id, p.name, c.name AS category, p.price, p.available_stock
            FROM product p
            JOIN category c ON c.id = p.category_id
            ORDER BY c.name, p.name
            """;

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
}
