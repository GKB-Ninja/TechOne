package com.techone.catalog;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;

/**
 * INVENTORY-01: an in-memory stand-in for the products in the database. The catalogue and the stock
 * changes use the same products, as they do in the real one.
 */
final class FakeProductRepository implements ProductRepository, StockRepository {

    private final Map<Long, Product> products = new LinkedHashMap<>();

    void addProduct(Product product) {
        products.put(product.id(), product);
    }

    @Override
    public List<Product> findAll() {
        return List.copyOf(products.values());
    }

    @Override
    public OptionalInt change(long productId, int change) {
        Product product = products.get(productId);
        if (product == null) {
            return OptionalInt.empty();
        }
        // Same condition as the UPDATE (architecture note D1): 0 or more, and not too large to store.
        long newStock = (long) product.availableStock() + change;
        if (newStock < 0 || newStock > Integer.MAX_VALUE) {
            return OptionalInt.empty();
        }
        products.put(productId, new Product(
                product.id(), product.name(), product.category(), product.price(), (int) newStock));
        return OptionalInt.of((int) newStock);
    }

    @Override
    public boolean exists(long productId) {
        return products.containsKey(productId);
    }
}
