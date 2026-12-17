package com.techone.order;

import java.math.BigDecimal;

/** ORDER-01: one line of a placed order, with the product's price at the time of ordering. */
public record OrderLine(long productId, int quantity, BigDecimal unitPrice) {
}
