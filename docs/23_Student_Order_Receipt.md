# Student Order Receipt

**AI-Assisted Campus Marketplace / AI智能校园生活商城**

This note records the Stage 5C student receipt confirmation for FR-025. It does not replace the Week 1 design documents.

## Endpoint

`POST /api/orders/{userId}/{orderId}/receive`

No request body. On success the API returns HTTP 200 and the existing `OrderResponse`, with `status` set to `COMPLETED`.

The route is under `/api/orders/**`, so it requires `ROLE_STUDENT_SHOPPER`. The authenticated user id must match `userId`. A mismatch returns HTTP 403, `You cannot access another user's resources`. A guest receives HTTP 401. POST requires the existing CSRF cookie and `X-XSRF-TOKEN` header.

## Rules

The user must exist. The order must exist and belong to that student. The status must be `READY_FOR_PICKUP` and `simulatedPaymentCompleted` must be true. The order row is locked with the existing pessimistic write lock before the status changes.

Only `status` changes, to `COMPLETED`. The payment flag, `products.stock`, order items, snapshots, and owner stay as they were.

| Case | HTTP |
| --- | --- |
| Guest | 401, `Authentication required` |
| Signed-in user id does not match the path | 403 |
| Order belongs to another student | 403, `Order does not belong to this user` |
| User not found | 404 |
| Order not found | 404, `Order not found` |
| Pending, confirmed, cancelled, already completed, or not ready for pickup | 409, `Order cannot be marked received` |
| Missing or invalid CSRF token | 403 |

A rejected request does not change the order.

## Verification

`mvn -B test` and `mvn -B package` on 2026-11-13: **167 tests, 0 failures**, **BUILD SUCCESS**. The previous baseline was 153 tests.
