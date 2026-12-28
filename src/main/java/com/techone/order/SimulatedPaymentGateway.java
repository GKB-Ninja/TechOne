package com.techone.order;

import java.math.BigDecimal;

/** ORDER-03: stands in for a real payment service. A payment always succeeds (assumption A-04). */
public final class SimulatedPaymentGateway implements PaymentGateway {

    @Override
    public void charge(long orderId, BigDecimal total) {
        // Nothing to do: no money moves in the first version.
    }
}
