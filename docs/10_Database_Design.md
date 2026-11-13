# Database Design

**AI-Assisted Campus Marketplace / AI智能校园生活商城**

---

## Document Information

| Item | Value |
| --- | --- |
| Project name | AI-Assisted Campus Marketplace |
| Chinese project name | AI智能校园生活商城 |
| Document name | Database Design |
| File | `docs/10_Database_Design.md` |
| Version | 0.1 |
| Status | Week 1 database design only |
| Source documents | `docs/01_Project_Overview.md`, `docs/02_Requirements_Specification.md`, `docs/03_User_Roles.md`, `docs/04_Functional_Requirements.md`, `docs/07_System_Modules.md`, `docs/09_System_Architecture.md` |
| Note on `docs/07_System_Modules.md` | Module catalogue is `docs/07_System_Modules.md`. |
| Implementation status | Designed, **not implemented**. No MySQL database, SQL migrations, or Java entities have been created. |

**Purpose of this document**

Record a manageable relational schema for Version 1 so later weeks can implement MySQL persistence. This file is design only.

---

## 1. Database Purpose

The Version 1 MySQL database stores the durable data required for a **single-campus** marketplace:

- authenticated users and their roles (student shopper, campus administrator);
- the curated campus product catalogue and categories;
- a signed-in student’s cart;
- campus-pickup orders and order lines.

It must support the closed shopping loop:

**Product → Cart → CartItem → Order → OrderItem**

The database does **not** store Gemini API keys. AI catalogue grounding reads **product** rows in the application layer and sends selected fields to Gemini from Spring Boot. There is **no AI conversation table**: the source documents do not require persistent AI chat history.

Guest visitors are unauthenticated and have **no** database user row.

---

## 2. Design Principles

| Principle | Application |
| --- | --- |
| Small schema | Only entities required by documented functions. Seven entities. |
| One campus | No campus table. Version 1 is a single campus. |
| Relational integrity | Primary keys, foreign keys, and uniqueness constraints for users, catalogue, cart, and orders. |
| Application-enforced rules | Role permissions, “in-stock only” add-to-cart, cancel eligibility, and hidden-product visibility stay in Spring Boot where the source documents left them to design/application logic. |
| No secrets in tables | Passwords stored only as hashes. Gemini credentials stay in server-side environment configuration, not in MySQL. |
| No extra platforms | No payment-gateway tables, courier tables, review tables, or AI memory stores. |
| Snapshot order lines | `order_item` keeps quantity and unit price at order time so later catalogue edits do not rewrite history. |

---

## 3. Entity Overview

| Entity | Table name (planned) | Purpose |
| --- | --- | --- |
| User | `users` | Registered student shopper or campus administrator. |
| Category | `categories` | Campus-life product category. |
| Product | `products` | Catalogue item, including stock, price, pickup notes, hide/featured flags. |
| Cart | `carts` | One active cart per student shopper. |
| CartItem | `cart_items` | A product line in a cart, with quantity. |
| Order | `orders` | A campus-pickup order after checkout / simulated payment. |
| OrderItem | `order_items` | A product line on an order, with quantity and price snapshot. |

**Entities considered and not added**

| Candidate | Why not added |
| --- | --- |
| Role | A `role` column on `users` is enough for two stored roles. Guest is not stored. |
| PickupPoint | Source documents allow choosing a pickup point; they do not require administering a pickup-point master list. Stored as a field on `orders`. |
| Payment / transaction | Payment is **simulated**. Not a real gateway. A field on `orders` is enough. |
| AI conversation / prompt log | No documented requirement for persistent AI history. |
| Session | Authentication mechanism (session vs token) is not chosen yet. |
| Profile | Minimal profile uses `users` fields. |
| Gemini API key | Must not be stored in the database. |

---

## 4. Table / Entity Specifications

Field types below are design intent for later MySQL implementation. They are not a migration script.

### 4.1 User

| Item | Design |
| --- | --- |
| Purpose | Account for a registered **student shopper** or **campus administrator**. Supports registration, login, role distinction, own-order association, and (for students) a cart. |
| Primary key | `id` |
| Important fields | `id`; `username` or `email` (login identifier — exact identifier to be finalized in implementation, must be unique); `password_hash` (never plain text); `role` (`STUDENT_SHOPPER` \| `CAMPUS_ADMINISTRATOR`); optional display name for the minimal profile page; `created_at` |
| Relationships | 0..1 `Cart`; 0..* `Order` (orders the user placed) |
| Foreign keys | None |
| Important constraints | Unique login identifier; `role` only the two stored values; `password_hash` required; guest visitors are not rows |

Administrator account provisioning remains **to be finalized during detailed design**. When an administrator exists, they are a `users` row with `role = CAMPUS_ADMINISTRATOR`.

### 4.2 Category

| Item | Design |
| --- | --- |
| Purpose | Campus-life categories required by FR-009. |
| Primary key | `id` |
| Important fields | `id`; `code` (stable key); `name`; `sort_order` (optional display order) |
| Relationships | 1..* `Product` (a category may have zero products during seed/admin work) |
| Foreign keys | None |
| Important constraints | Unique `code`; Version 1 intended values: textbooks and course materials, dormitory essentials, stationery, campus snacks, small second-hand zone |

### 4.3 Product

| Item | Design |
| --- | --- |
| Purpose | Curated campus catalogue item. Supports browsing, details, stock for add-to-cart, administrator create/update/hide, and AI catalogue grounding (read-only source of product fields). |
| Primary key | `id` |
| Important fields | `id`; `category_id`; `name`; `description`; `price`; `stock`; `campus_pickup_notes`; `is_hidden` (administrator hide); `is_featured` (landing-page featured items, FR-008); `created_at`; `updated_at` |
| Relationships | Many-to-one `Category`; 0..* `CartItem`; 0..* `OrderItem` |
| Foreign keys | `category_id` → `categories.id` |
| Important constraints | `price` ≥ 0; `stock` ≥ 0 integer; `category_id` required; `is_hidden` default false; `is_featured` default false |

**Notes left to application logic (not extra tables):**

- Add-to-cart and checkout must not allow quantity greater than **available** stock (FR-017, FR-038).
- **Available stock** (simple Version 1 rule): `products.stock` minus quantities on **PENDING** unpaid `order_items`. PENDING lines **reserve/hold** quantity; they do not permanently reduce `stock`.
- When simulated payment **succeeds**, `products.stock` is reduced by the ordered quantity (FR-038) and the order becomes CONFIRMED.
- If a PENDING/unpaid order is **cancelled**, reservation is released (`stock` is unchanged) so there is no permanent stock loss.
- Whether hidden products appear on public catalogue pages remains **to be finalized during detailed design**.
- AI must not invent product rows; Gemini is not a writer of this table.

### 4.4 Cart

| Item | Design |
| --- | --- |
| Purpose | The signed-in student shopper’s shopping cart. |
| Primary key | `id` |
| Important fields | `id`; `user_id`; `updated_at` |
| Relationships | Many-to-one `User`; 0..* `CartItem` |
| Foreign keys | `user_id` → `users.id` |
| Important constraints | Unique `user_id` (one active cart per user); `user_id` required |

A campus administrator cart is **not** designed here (permission still to be finalized). Guest visitors have no cart row.

### 4.5 CartItem

| Item | Design |
| --- | --- |
| Purpose | A quantity of one product in a cart. Supports add, view, quantity change, and remove. |
| Primary key | `id` |
| Important fields | `id`; `cart_id`; `product_id`; `quantity` |
| Relationships | Many-to-one `Cart`; many-to-one `Product` |
| Foreign keys | `cart_id` → `carts.id`; `product_id` → `products.id` |
| Important constraints | `quantity` ≥ 1 integer; unique (`cart_id`, `product_id`) so one line per product per cart |

A calculated **cart total** is still not a documented functional requirement. Totals, if shown later, are computed in the application from `quantity` and current `products.price`, not stored as a required column.

### 4.6 Order

| Item | Design |
| --- | --- |
| Purpose | A campus-pickup order. Checkout creates a **PENDING** (unpaid) order. Simulated campus payment, on success, makes the order paid/confirmed. Supports student own-order management and administrator view/status update. |
| Primary key | `id` |
| Important fields | `id`; `user_id` (the student who placed the order); `status`; `pickup_point`; `remark` (optional); `simulated_payment_completed`; `created_at`; `updated_at` |
| Relationships | Many-to-one `User`; 1..* `OrderItem` |
| Foreign keys | `user_id` → `users.id` |
| Important constraints | `status` ∈ { `PENDING`, `CONFIRMED`, `READY_FOR_PICKUP`, `COMPLETED`, `CANCELLED` }; `pickup_point` required at checkout (FR-019); `remark` nullable; `user_id` required |

**Simulated payment:** `simulated_payment_completed` is false while the order is PENDING/unpaid, and true after successful simulated payment. There is no payment-provider table. This is not a real payment gateway.

**Order model:**

1. Student reviews cart.
2. Student enters checkout.
3. System creates a PENDING unpaid order (and order items). Quantity is **held** against available stock; `products.stock` is not permanently reduced yet.
4. Student completes simulated campus payment.
5. On success: `simulated_payment_completed = true`, status becomes **CONFIRMED**, and `products.stock` is deducted by the ordered quantity.
6. The order enters order management (administrator may later mark ready for pickup; student may mark received).

**Status usage:**

| Status | Meaning |
| --- | --- |
| `PENDING` | Order created; simulated payment not completed (unpaid). Eligible for cancel (FR-024). |
| `CONFIRMED` | Simulated payment succeeded; paid/confirmed; awaiting preparation/pickup. |
| `READY_FOR_PICKUP` | Administrator has updated status for demonstration. |
| `COMPLETED` | Student marked received after pickup. |
| `CANCELLED` | Student cancelled an eligible PENDING/unpaid order. Held quantity is released; `stock` is not permanently reduced. |

Fulfilment is campus pickup only. No shipping-address or courier tables.

### 4.7 OrderItem

| Item | Design |
| --- | --- |
| Purpose | One product line on an order, preserving quantity and unit price at order time for order detail. |
| Primary key | `id` |
| Important fields | `id`; `order_id`; `product_id`; `product_name_snapshot`; `unit_price_snapshot`; `quantity` |
| Relationships | Many-to-one `Order`; many-to-one `Product` |
| Foreign keys | `order_id` → `orders.id`; `product_id` → `products.id` |
| Important constraints | `quantity` ≥ 1; `unit_price_snapshot` ≥ 0; `order_id` and `product_id` required |

`product_id` keeps a link to the catalogue. Snapshots keep the student’s order record readable if the product is later renamed, repriced, or hidden.

---

## 5. Relationships

| From | Cardinality | To | Meaning |
| --- | --- | --- | --- |
| User | 1 → 0..1 | Cart | A student shopper has at most one active cart. |
| User | 1 → 0..* | Order | A student places zero or more orders. Students see only their own (`orders.user_id`). |
| Category | 1 → 0..* | Product | Each product belongs to one campus-life category. |
| Cart | 1 → 0..* | CartItem | Cart lines. |
| Product | 1 → 0..* | CartItem | A product may sit in many carts. |
| Order | 1 → 1..* | OrderItem | An order has one or more lines after checkout. |
| Product | 1 → 0..* | OrderItem | Historical order lines may reference a product. |

Administrator **view/update orders** uses the same `orders` table; there is no separate admin-order entity. Authorisation is enforced in Spring Boot, not by a second schema.

Closed-loop mapping:

```
Product
  → CartItem (in Cart)
      → OrderItem (in Order)
```

Checkout copies cart lines into order lines (application process) as a PENDING order. Simulated payment then confirms the order and deducts stock. Whether the cart is emptied after a successful order is application behaviour to finalize during implementation; it is not a separate table.

---

## 6. ERD

```mermaid
erDiagram
    USER ||--o| CART : "has active"
    USER ||--o{ ORDER : places
    CATEGORY ||--o{ PRODUCT : classifies
    CART ||--o{ CART_ITEM : contains
    PRODUCT ||--o{ CART_ITEM : "referenced by"
    ORDER ||--o{ ORDER_ITEM : contains
    PRODUCT ||--o{ ORDER_ITEM : "referenced by"

    USER {
        long id PK
        string login_identifier UK
        string password_hash
        string role
    }

    CATEGORY {
        long id PK
        string code UK
        string name
    }

    PRODUCT {
        long id PK
        long category_id FK
        string name
        string description
        decimal price
        int stock
        string campus_pickup_notes
        boolean is_hidden
        boolean is_featured
    }

    CART {
        long id PK
        long user_id FK_UK
    }

    CART_ITEM {
        long id PK
        long cart_id FK
        long product_id FK
        int quantity
    }

    ORDER {
        long id PK
        long user_id FK
        string status
        string pickup_point
        string remark
        boolean simulated_payment_completed
    }

    ORDER_ITEM {
        long id PK
        long order_id FK
        long product_id FK
        string product_name_snapshot
        decimal unit_price_snapshot
        int quantity
    }
```

---

## 7. Key Constraints

| Constraint | Where | Reason |
| --- | --- | --- |
| Primary key `id` | All tables | Stable identity |
| Unique login identifier | `users` | Registration / login |
| `role` domain | `users` | Student shopper vs campus administrator only |
| Unique `code` | `categories` | Stable category identity |
| FK `products.category_id` | `products` | Category browsing |
| Unique `carts.user_id` | `carts` | One active cart per user |
| FK `carts.user_id` | `carts` | Cart belongs to a user |
| Unique (`cart_id`, `product_id`) | `cart_items` | One line per product in a cart |
| FK `cart_items.cart_id`, `product_id` | `cart_items` | Loop: Product → CartItem |
| `quantity` ≥ 1 | `cart_items`, `order_items` | Meaningful lines |
| `stock` ≥ 0, `price` ≥ 0 | `products` | Catalogue integrity |
| FK `orders.user_id` | `orders` | Own-order listing |
| `status` domain | `orders` | PENDING, CONFIRMED, READY_FOR_PICKUP, COMPLETED, CANCELLED |
| FK `order_items.order_id`, `product_id` | `order_items` | Loop: Order → OrderItem |
| `unit_price_snapshot` ≥ 0 | `order_items` | Order history |

Referential actions (restrict vs cascade) will be chosen at implementation. Design intent: do not cascade-delete products that appear on historical `order_items`; hide or block delete in the application instead.

---

## 8. Data Integrity Considerations

| Topic | Design rule |
| --- | --- |
| Passwords | Store `password_hash` only. Never store plain-text passwords. |
| Gemini credentials | **Not** a database column, table, or seed row. Server-side environment / configuration only. |
| Guest access | No `users` row; public catalogue reads `categories` / `products` only. |
| Own orders | Student queries must filter `orders.user_id` = authenticated user. Administrators may read orders for demonstration/operations in the application layer. |
| In-stock add-to-cart / checkout | Must not exceed **available** stock (`stock` minus PENDING unpaid order-item quantities). |
| Simulated payment | Boolean on `orders`. False while PENDING; true after success. No bank, WeChat Pay, or Alipay records. |
| Stock after payment (FR-038) | On successful simulated payment, deduct ordered quantity from `products.stock`. On cancel of PENDING/unpaid, do not permanently reduce `stock` (release hold). |
| Hidden products | `is_hidden` supports FR-026. Public listing rules remain to be finalized. |
| AI grounding | Read `products` (and category names as needed) in Spring Boot. Do not persist Gemini output. Version 1 has no AI conversation table. |
| Catalogue size | Tens of products, not thousands. No partitioning or extra search index table. |
| Cart total | Not a required stored field. |

---

## 9. Requirement-to-Entity Traceability

| Requirement (examples) | Entity / field |
| --- | --- |
| FR-004, FR-005, FR-007 registration, login, role, minimal profile | `users` |
| FR-001, FR-008, FR-010 guest/student catalogue browse | `categories`, `products` |
| FR-009 campus-life categories | `categories` |
| FR-011 details: price, stock, pickup notes, description | `products` |
| FR-008 featured items | `products.is_featured` |
| FR-017, FR-018 cart add/view/quantity/remove | `carts`, `cart_items` |
| FR-019 pickup point, optional remark, PENDING order created | `orders` with `status = PENDING` |
| FR-020 simulated payment, not a real gateway | `orders.simulated_payment_completed`; status becomes CONFIRMED on success |
| FR-021 campus pickup only | `orders.pickup_point`; no shipping table |
| FR-022, FR-023 own orders and statuses | `orders`, `order_items` |
| FR-024 cancel PENDING/unpaid | `orders.status = PENDING`; release stock hold |
| FR-038 stock deducted on successful payment | `products.stock` reduced only after simulated payment succeeds |
| FR-026 create/update/hide products | `products` including `is_hidden` |
| FR-027, FR-028 admin view/update orders | same `orders` table |
| FR-014–FR-016, FR-029–FR-037 AI | **reads** `products` / `categories`; no AI tables |
| FR-033, NFR-004 Gemini key protection | keys **not** in MySQL |
| FR-003 guests cannot use cart/orders | no guest cart/order rows |

Ordinary search (FR-012) queries `products` (and categories). No separate search-engine table.

---

## 10. Future Implementation Boundary

This document **designs** the Version 1 schema. It does **not** implement it.

Week 1 has **not** produced:

- a running MySQL instance for this project;
- `CREATE TABLE` / migration files;
- Java/JPA entities;
- seed data loading;
- any Gemini-related database objects.

Later implementation (Spring Data JPA + MySQL, per the technology stack) must stay within these seven entities unless a later approved document justifies a new table.

---

## Document Status

| Item | Value |
| --- | --- |
| Artifact type | Week 1 database design |
| Document version | 0.1 |
| Tables implemented | None |
| SQL migrations | None |
| Java entities | None |
| Gemini keys in DB | Forbidden and not designed |

The database is **designed but not implemented**.
