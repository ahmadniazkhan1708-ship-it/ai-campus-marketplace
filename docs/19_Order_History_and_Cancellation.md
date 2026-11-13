# Order History and Cancellation

**AI-Assisted Campus Marketplace / AI智能校园生活商城**

This note records the Stage 3 student order history, order detail, and cancellation implementation. It does not replace the Week 1 design documents.

## Implemented

`GET /api/orders/{userId}`

Returns that student's orders, newest `createdAt` first. Orders with the same creation time are ordered by descending id. Each order includes id, user id, status, pickup point, remark, `simulatedPaymentCompleted`, `createdAt`, `updatedAt`, and order lines. Lines include the saved product name snapshot, unit price snapshot, and quantity. A student with no orders receives an empty array.

`GET /api/orders/{userId}/{orderId}`

Returns the same order representation for one order.

`POST /api/orders/{userId}/{orderId}/cancel`

No request body. On success the API returns HTTP 200 with the order status set to `CANCELLED`.

Checkout and simulated payment responses now include `createdAt` and `updatedAt` as well.

## Ownership

The user must exist. History returns only orders whose user id matches the path. Order detail and cancellation require the order to exist and belong to that user. An order owned by someone else returns HTTP 403 and does not include the order body. A missing user or missing order returns HTTP 404.

History and detail load the order, its user, its lines, and each line's product in one query.

## Cancellation and stock

Cancellation is allowed only when the status is `PENDING` and `simulatedPaymentCompleted` is false. The order row is locked with the same pessimistic write lock used by payment before the status changes. Order lines and the order row are kept. `products.stock` is not changed.

A cancelled order is no longer `PENDING`, so it is excluded from the pending-quantity reservation used by checkout and payment. That releases the reservation without putting units back into physical stock.

Payment and cancellation both lock the order row. After one of them commits, the other is rejected. A confirmed or already paid order cannot be cancelled.

| Case | HTTP |
| --- | --- |
| User not found | 404 |
| Order not found | 404 |
| Order belongs to another user | 403 |
| Already confirmed, already paid, or not pending | 409 |

## Not implemented

- Administrator order management
- `READY_FOR_PICKUP` and `COMPLETED` transitions
- Session or JWT authentication
- Frontend changes

## Verification

`mvn -B test` and `mvn -B package` on 2026-11-13: **97 tests, 0 failures**, **BUILD SUCCESS**. That total includes the previous 71 tests.
