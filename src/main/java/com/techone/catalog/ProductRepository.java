package com.techone.catalog;

import java.util.List;

/** CATALOG-01: reads products from the database. Tests replace it with a fake. */
@FunctionalInterface
public interface ProductRepository {

    /** Every product, ordered by category and then by name. */
    List<Product> findAll();
}
