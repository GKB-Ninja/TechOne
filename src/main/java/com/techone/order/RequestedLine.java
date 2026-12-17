package com.techone.order;

/** ORDER-01: one line of an order as the customer asks for it: a product and how many. */
public record RequestedLine(long productId, int quantity) {
}
