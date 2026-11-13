# Administrator Product Management

**AI-Assisted Campus Marketplace / AI智能校园生活商城**

This note records the Stage 5A administrator product implementation. It does not replace the Week 1 design documents. Administrator order management is not implemented.

## Endpoints

All three routes are under `/api/admin/**`, which already requires `ROLE_CAMPUS_ADMINISTRATOR`.

| Method | Path | Success |
| --- | --- | --- |
| GET | `/api/admin/products` | HTTP 200, every product, including hidden products |
| POST | `/api/admin/products` | HTTP 201, the created product |
| PUT | `/api/admin/products/{id}` | HTTP 200, the updated product |

There is no delete endpoint. Hiding a product sets `hidden` to true and leaves the row in place.

The administrator response is `AdminProductResponse`. The public `ProductResponse` is unchanged and still has no `hidden` field.

Administrator JSON fields:

- `id`
- `category` (`id`, `code`, `name`)
- `name`
- `description`
- `price`
- `stock`
- `campusPickupNotes`
- `featured`
- `hidden`

Create and update use the same request body:

- `categoryId` (required, must already exist)
- `name` (required, not blank)
- `description` (optional)
- `price` (required, greater than or equal to 0)
- `stock` (required integer, greater than or equal to 0)
- `campusPickupNotes` (optional)
- `featured` (required boolean)
- `hidden` (required boolean)

A blank description or pickup note is stored as null. Update replaces those fields on the existing product. It does not create a new product and does not delete the old one.

## Authorization and errors

| Case | HTTP |
| --- | --- |
| Guest | 401, `Authentication required` |
| Student shopper | 403 |
| Administrator | Allowed |
| POST or PUT without a valid CSRF token | 403 |
| Invalid body (blank name, negative price, negative stock, missing required field) | 400, `Validation failed` |
| Category id does not exist | 404, `Category not found` |
| Product id does not exist | 404, `Product not found` |

CSRF uses the existing cookie `XSRF-TOKEN` and header `X-XSRF-TOKEN`. GET does not require CSRF.

## Public catalogue

`GET /api/products` still returns only products with `hidden` false. `GET /api/products/{id}` still returns HTTP 404 when the product is missing or hidden. The administrator list still returns that hidden product.

## Category initialization

FR-009 names five categories and does not assign codes. The database design treats those names as the intended category values. On startup, `CampusCategoryInitializer` inserts a category only when its code is absent:

| Code | Name | Sort order |
| --- | --- | --- |
| `textbooks` | textbooks and course materials | 1 |
| `dormitory` | dormitory essentials | 2 |
| `stationery` | stationery | 3 |
| `snacks` | campus snacks | 4 |
| `second-hand` | a small second-hand zone | 5 |

The last name is the FR-009 wording. An existing row with the same code is left unchanged, including its name and sort order. No other categories are created. There is no category administration API and no schema change.

## Verification

`mvn -B test` and `mvn -B package` on 2026-11-13: **132 tests, 0 failures**, **BUILD SUCCESS**. The previous baseline was 115 tests.
