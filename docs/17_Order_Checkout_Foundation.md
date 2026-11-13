# Order Checkout Foundation

**AI-Assisted Campus Marketplace / AI智能校园生活商城**

This note records the Stage 1 checkout implementation. It does not replace the Week 1 design documents.

## Implemented

`POST /api/orders/{userId}/checkout`

Request body:

```json
{
  "pickupPoint": "Campus Gate A",
  "remark": "Please contact me when ready"
}
```

`pickupPoint` is required. `remark` is optional.

On success the API returns HTTP 201 with the new order: id, user id, status, pickup point, remark, `simulatedPaymentCompleted`, and order lines. Lines include the product id, name snapshot, unit price snapshot, and quantity.

## Checkout rules that are implemented

- The user must exist.
- The user must already have a cart with at least one item. A missing cart is treated as an empty cart.
- The order is created as `PENDING`.
- `simulatedPaymentCompleted` is false.
- Each cart line is copied to an order line. The name and unit price are copied from the product at checkout time.
- `products.stock` is not changed.
- Simulated payment is not performed.
- After the order is saved, the cart's items are removed. The cart row itself remains.
- Order creation and cart clearing run in one transaction.

## Stock reservation

Available quantity is `products.stock` minus the sum of quantities on existing `PENDING` order lines for that product where simulated payment is not completed.

Checkout locks each affected product row with a pessimistic write lock, in ascending product id order, before that calculation. If the requested quantity is greater than the remaining amount, checkout is rejected and the cart is left unchanged.

Hidden products are not eligible and return the same not-found response as a missing product.

`StockAvailability` holds the remaining-quantity calculation so later payment and cart checks can use the same rule. Cart add and update still compare against physical `products.stock` only. They were not changed in this stage.

## HTTP errors

| Case | HTTP |
| --- | --- |
| Blank or missing pickup point | 400 |
| Empty or missing cart | 400, message `Cart is empty` |
| User not found | 404 |
| Missing or hidden product | 404 |
| Quantity above remaining stock | 400 |

## Not implemented

- Simulated payment and stock deduction
- Order list, order detail, and cancellation
- Administrator order status changes
- Session or JWT authentication
- Seed data and frontend changes

## Verification

`mvn -B test` on 2026-11-12: **56 tests, 0 failures**, including the previous 43 tests plus `OrderServiceTest` (8) and `OrderControllerTest` (5).
