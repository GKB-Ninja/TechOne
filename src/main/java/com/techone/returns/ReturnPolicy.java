package com.techone.returns;

/**
 * RETURN-06, change CH-1: how many days after the delivery a line can be returned, by the
 * category of its product (architecture note D4). Laptops get 30 days, every other category 14.
 *
 * <p>The rule is in the code, not in the database, so that changing it is a requirement change
 * that goes through the change log and a pull request with its tests.
 */
final class ReturnPolicy {

    static final String LAPTOPS = "Laptops";

    /** The last day for a laptop: the delivery day is day 0 (CH-1). */
    static final int LAPTOP_LAST_DAY = 30;

    /** The last day for every other category (A-01). */
    static final int LAST_DAY = 14;

    private ReturnPolicy() {
    }

    /** The last day of the return window, counted from the delivery day, for this category. */
    static int lastDay(String category) {
        return LAPTOPS.equals(category) ? LAPTOP_LAST_DAY : LAST_DAY;
    }
}
