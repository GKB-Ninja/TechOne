package com.techone.catalog;

import java.util.List;

/** CATALOG-01: builds the product catalogue the customer sees. */
public final class CatalogService {

    private final ProductRepository products;

    public CatalogService(ProductRepository products) {
        this.products = products;
    }

    public List<CatalogItem> catalogue() {
        return products.findAll().stream()
                .map(p -> new CatalogItem(
                        p.id(), p.name(), p.category(), p.price(), p.availableStock(),
                        p.availableStock() == 0))
                .toList();
    }
}
