# Simulated Payment

**AI-Assisted Campus Marketplace / AI智能校园生活商城**

This note records the Stage 2 simulated payment implementation. It does not replace the Week 1 design documents.

## Implemented

`POST /api/orders/{userId}/{orderId}/pay`

No request body.

On success the API returns HTTP 200 with the same order representation used by checkout. The order status is `CONFIRMED` and `simulatedPaymentCompleted` is true.

Simulated payment always succeeds when the validations below pass. It does not call a payment gateway.

## Payment rules

- The user must exist.
- The order must exist.
- The order must belong to that user.
- The order status must be `PENDING`.
- `simulatedPaymentCompleted` must be false.
- An already confirmed order, an already paid order, or an order in any other status is rejected.
- Each order line's quantity is deducted from `products.stock` only after every line has passed the stock check.
- The order status and payment flag change in the same transaction as the stock deduction.

## Stock check

Available quantity is `products.stock` minus quantities on other unpaid `PENDING` orders for that product. The order being paid is excluded from that reserved total, because its own quantity is about to be deducted from physical stock.

`StockAvailability` performs the comparison. Payment locks the order row, then locks each affected product row with the existing pessimistic write lock, in ascending product id order, before the check.

## HTTP errors

| Case | HTTP |
| --- | --- |
| User not found | 404 |
| Order not found | 404 |
| Order belongs to another user | 403 |
| Already confirmed, already paid, or not pending | 409 |
| Missing product | 404 |
| Quantity above remaining stock | 400 |

A rejected payment does not deduct stock and does not change the order status or payment flag.

## Not implemented

- Order list, order detail, and cancellation
- Administrator order status changes
- Session or JWT authentication
- Real payment gateways
- Frontend changes

## Verification

`mvn -B test` and `mvn -B package` on 2026-11-13: **71 tests, 0 failures**, **BUILD SUCCESS**. That total includes the previous 56 tests plus 9 payment service tests and 6 payment controller tests.
