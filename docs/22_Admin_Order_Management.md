# Administrator Order Management

**AI-Assisted Campus Marketplace / AI智能校园生活商城**

This note records the Stage 5B administrator order implementation. It does not replace the Week 1 design documents. Student mark-received (FR-025) is not implemented.

## Endpoints

All three routes are under `/api/admin/**`, which requires `ROLE_CAMPUS_ADMINISTRATOR`. Production CSRF protection stays enabled. `ApiSecurity` is test-only.

| Method | Path | Success |
| --- | --- | --- |
| GET | `/api/admin/orders` | HTTP 200, every student's orders, newest first |
| GET | `/api/admin/orders/{orderId}` | HTTP 200, that order |
| POST | `/api/admin/orders/{orderId}/status` | HTTP 200, after the one allowed status change |

An empty order table returns `[]`.

`OrderResponse` stays the student order representation and still identifies the owner only by `userId`. Administrator responses use `AdminOrderResponse` so the owner can be distinguished without changing student JSON. The student object contains `id`, `loginIdentifier`, and `displayName`. Password and password hash are not included.

Each administrator order also includes `status`, `pickupPoint`, `remark`, `simulatedPaymentCompleted`, `createdAt`, `updatedAt`, and item snapshots (`productNameSnapshot`, `unitPriceSnapshot`, `quantity`, plus the item and product ids).

The list and detail queries join the order, its user, its items, and each item's product in one query.

## Status update

Request body:

```json
{"status": "READY_FOR_PICKUP"}
```

The only permitted transition is `CONFIRMED` to `READY_FOR_PICKUP`, and only when `simulatedPaymentCompleted` is true. The order row is locked with the existing pessimistic write lock before the check.

On success, only `status` changes to `READY_FOR_PICKUP`. The payment flag, `products.stock`, order items, snapshots, owner, pickup point, and remark stay as they were.

| Case | HTTP |
| --- | --- |
| Guest | 401, `Authentication required` |
| Student shopper | 403 |
| POST without a valid CSRF cookie and `X-XSRF-TOKEN` header | 403 |
| Missing order | 404, `Order not found` |
| Missing or unrecognized `status` | 400 |
| Any other transition, including pending, unpaid confirmed, cancelled, or an order already `READY_FOR_PICKUP` | 409, `Order cannot be marked ready for pickup` |

A rejected update does not change the order.

## Not in this stage

There is no transition to `COMPLETED`, no student mark-received action, no administrator cancellation, and no stock or payment change on this endpoint.

## Verification

`mvn -B test` and `mvn -B package` on 2026-11-13: **153 tests, 0 failures**, **BUILD SUCCESS**. The previous baseline was 132 tests.
