# Week 2 Cart Foundation Implementation Record

**AI-Assisted Campus Marketplace / AI智能校园生活商城**

This file records the shopping-cart foundation. It does not replace Week 1 documents.

## Implemented

- `CartRepository`, `CartItemRepository`
- `CartService`: get or create one cart per user; add item; update quantity; remove item
- REST:
  - `GET /api/cart/{userId}`
  - `POST /api/cart/{userId}/items`
  - `PUT /api/cart/{userId}/items/{itemId}`
  - `DELETE /api/cart/{userId}/items/{itemId}`

## Rules applied

- One cart per user (`carts.user_id` unique).
- Adding the same product increases quantity on the existing line.
- Quantity must be ≥ 1.
- Quantity cannot exceed `products.stock` (FR-017). Available stock is `products.stock` in this step because orders are not implemented yet.
- Cart operations do not change `products.stock`.
- Hidden products are treated as not found (same public-catalogue rule as the catalogue API).
- No checkout, payment, or order creation.
- Session/token auth is still not chosen; `userId` in the path identifies the cart owner.

## Not done

- Cart totals (still open in Week 1)
- Seed data
- Checkout / orders / Gemini / frontend
