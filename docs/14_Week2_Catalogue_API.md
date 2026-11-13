# Week 2 Catalogue API Implementation Record

**AI-Assisted Campus Marketplace / AI智能校园生活商城**

This file records the catalogue read API implemented after the database foundation. It does not replace Week 1 documents.

## Implemented

Public, unauthenticated catalogue browsing:

- `GET /api/categories`
- `GET /api/products` (optional `categoryId`)
- `GET /api/products/{id}`

Repositories: `CategoryRepository`, `ProductRepository` only.

Service: `CatalogueService` — list categories, list visible products, list visible products by category, get one visible product.

No seed data, authentication, cart, orders, or Gemini.

## Hidden products

`docs/04_Functional_Requirements.md` left public visibility of hidden products to detailed design. This step treats **visible** as `products.is_hidden = false` for list and detail. A hidden or missing product returns HTTP 404 with the same "Product not found" body.
