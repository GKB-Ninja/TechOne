package com.techone.order;

import java.math.BigDecimal;

/** ORDER-03: the payment service, outside TechOne. The app uses a simulated one. */
public interface PaymentGateway {

    /** Charges the customer the total of this order. */
    void charge(long orderId, BigDecimal total);
}
