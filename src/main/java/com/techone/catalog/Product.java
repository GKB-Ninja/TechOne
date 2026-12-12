package com.techone.catalog;

import java.math.BigDecimal;

/** CATALOG-01: a product as it is stored, with the name of its category. */
public record Product(long id, String name, String category, BigDecimal price, int availableStock) {
}
