package com.techone.returns;

/** RETURN-05: the item of a return: one whole order line and the product on it. */
public record ReturnedItem(long orderId, long orderLineId, long productId, String productName, int quantity) {
}
