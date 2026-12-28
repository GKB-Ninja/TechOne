-- ORDER-03: an order can also be Paid, Shipped or Delivered. The app only moves it one step at a
-- time (OrderService.moveTo); this check only keeps unknown statuses out.
ALTER TABLE customer_order DROP CONSTRAINT customer_order_status_check;
ALTER TABLE customer_order ADD CONSTRAINT customer_order_status_check
    CHECK (status IN ('CREATED', 'PAID', 'SHIPPED', 'DELIVERED'));
