package com.techone.catalog;

import java.math.BigDecimal;

/** CATALOG-01: one line of the catalogue as the customer sees it. */
public record CatalogItem(
        long id, String name, String category, BigDecimal price, int availableStock, boolean outOfStock) {
}
