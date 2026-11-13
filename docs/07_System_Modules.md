# System Modules

**AI-Assisted Campus Marketplace / AI智能校园生活商城**

---

## Document Information

| Item | Value |
| --- | --- |
| Project name | AI-Assisted Campus Marketplace |
| Chinese project name | AI智能校园生活商城 |
| Document name | System Modules |
| File | `docs/07_System_Modules.md` |
| Version | 0.1 |
| Status | Week 1 Planning |
| Source documents | `docs/01_Project_Overview.md`, `docs/02_Requirements_Specification.md`, `docs/03_User_Roles.md`, `docs/04_Functional_Requirements.md`, `docs/05_AI_Requirements.md`, `docs/09_System_Architecture.md` |
| Implementation status | Not started. This document catalogues planned modules. It is not code. |

**Purpose**

This file is the Version 1 **module catalogue**. It organises the logical modules already described in `docs/09_System_Architecture.md`. It does not add product features or extra deployable services. Version 1 remains **one** Spring Boot application plus a React + TypeScript front end.

---

## Module catalogue

All backend modules sit in the same Spring Boot process. The React front end is the UI for these modules. Gemini is an external API called only from the AI modules via the back end.

---

### 1. User and Authentication

| Item | Content |
| --- | --- |
| Purpose | Student registration/login, role distinction, and protection of restricted functions. |
| Main responsibilities | Register and log in students; distinguish student shopper from campus administrator; enforce authentication and role-based authorisation; expose a minimal student profile page; allow unauthenticated visitors to open registration/login **entry pages** only. |
| Actors | Guest visitor (entry pages only); student shopper; campus administrator (provisioning still to be finalized). |
| Major functions | Registration, login, session or token authentication (mechanism not chosen), role checks. |
| Inputs | Registration/login credentials; subsequent authenticated requests. |
| Outputs | Authenticated session/token (when implemented); authorisation allow/deny. |
| Dependencies | MySQL `users`; Common/API Infrastructure. |
| Related requirement IDs | FR-003, FR-004, FR-005, FR-006, FR-007, NFR-003 |

---

### 2. Product Catalogue

| Item | Content |
| --- | --- |
| Purpose | Curated campus-life catalogue for a single campus. |
| Main responsibilities | Landing page, categories, product list, product details (price, stock, campus pickup notes, description), featured items, hide/create/update by administrator. |
| Actors | Guest visitor and student shopper (view); campus administrator (maintain). Administrator use of public catalogue pages remains to be finalized. |
| Major functions | Browse by category; view details; administrator create/update/hide. |
| Inputs | Category/product identifiers; administrator product fields. |
| Outputs | Catalogue pages/API payloads; updated product records. |
| Dependencies | MySQL `categories`, `products`; Common/API Infrastructure. |
| Related requirement IDs | FR-001, FR-002, FR-008, FR-009, FR-010, FR-011, FR-026, FR-038 |

---

### 3. Product Search

| Item | Content |
| --- | --- |
| Purpose | **Ordinary product search** over the campus catalogue (not Gemini). |
| Main responsibilities | Accept a search query; return matching catalogue products on a search results page. |
| Actors | Guest visitor; student shopper. Campus administrator access to be finalized. |
| Major functions | Ordinary product search; search results page. |
| Inputs | Search query text. |
| Outputs | Matching `products` list. |
| Dependencies | Product Catalogue; MySQL; Common/API Infrastructure. |
| Related requirement IDs | FR-012, FR-013 |

Natural-language product search is a **separate** AI module (module 8).

---

### 4. Shopping Cart

| Item | Content |
| --- | --- |
| Purpose | Signed-in student cart for the closed shopping loop. |
| Main responsibilities | Add in-stock items; view; change quantity; remove. Must not allow ordering more than available stock. |
| Actors | Student shopper. Guest visitors cannot use the cart. Administrator cart access to be finalized. |
| Major functions | Add, view, quantity change, remove. |
| Inputs | Product id, quantity; authenticated student identity. |
| Outputs | Cart and cart lines. |
| Dependencies | Product Catalogue; User and Authentication; MySQL `carts`, `cart_items`. |
| Related requirement IDs | FR-017, FR-018, FR-003, FR-038 |

A calculated cart total remains **to be finalized** (not a separate FR). NFR-001 lists a cart summary UI component.

---

### 5. Checkout and Orders

| Item | Content |
| --- | --- |
| Purpose | Closed-loop checkout, simulated payment, campus-pickup orders, and student order management. |
| Main responsibilities | Review cart; create **PENDING** unpaid order; complete simulated campus payment; on success mark paid/confirmed (**CONFIRMED**), deduct stock (FR-038); campus pickup only; student view/cancel PENDING/unpaid / mark received. |
| Actors | Student shopper; campus administrator uses order **administration** in module 6. |
| Major functions | Checkout; Simulated Payment; Order; Order Management (student). |
| Inputs | Cart lines, pickup point, optional remark; simulated payment confirmation. |
| Outputs | PENDING then CONFIRMED (or CANCELLED) orders and order items. |
| Dependencies | Shopping Cart; Product Catalogue (stock); User and Authentication; MySQL `orders`, `order_items`. |
| Related requirement IDs | FR-019, FR-020, FR-021, FR-022, FR-023, FR-024, FR-025, FR-038 |

Not a real payment gateway. No courier module.

---

### 6. Administrator Management

| Item | Content |
| --- | --- |
| Purpose | Campus administrator catalogue and order operations for demonstration. |
| Main responsibilities | Create/update/hide products; view orders; update order status (for example ready for pickup). |
| Actors | Campus administrator only. |
| Major functions | Product administration; order view and status update. |
| Inputs | Product fields; order id and new status. |
| Outputs | Updated product and order records. |
| Dependencies | Product Catalogue; Checkout and Orders; User and Authentication. |
| Related requirement IDs | FR-026, FR-027, FR-028 |

No extra enterprise admin features.

---

### 7. AI Shopping Assistant

| Item | Content |
| --- | --- |
| Purpose | **Campus Shopping Assistant** — primary AI feature. |
| Main responsibilities | Accept a signed-in student’s campus shopping question; load catalogue context; call Gemini from Spring Boot; return a catalogue-grounded answer; invent no products. |
| Actors | Student shopper (signed-in). Guest not allowed. Administrator AI access to be finalized. |
| Major functions | Shopping Q&A grounded in this catalogue. |
| Inputs | Natural-language question; relevant product rows from MySQL. |
| Outputs | Grounded assistant response or AI-service error. |
| Dependencies | Product Catalogue; User and Authentication; Common/API Infrastructure; Google Gemini API. |
| Related requirement IDs | FR-029, FR-030, FR-031, FR-032, FR-033, FR-034, NFR-002, NFR-007 |

This is a logical module inside Spring Boot, not a second service. No AI conversation-history store.

---

### 8. AI Natural-Language Search

| Item | Content |
| --- | --- |
| Purpose | **Natural-Language Product Search**. |
| Main responsibilities | Interpret a student’s sentence via Gemini; retrieve matching products from this project’s database; do not present non-catalogue products. |
| Actors | Student shopper. Guest visitors use ordinary product search only. |
| Major functions | Sentence query → catalogue result list. |
| Inputs | Natural-language search sentence. |
| Outputs | Matching catalogue products or AI-service error. |
| Dependencies | Product Search / Product Catalogue; Gemini via Spring Boot. |
| Related requirement IDs | FR-014, FR-015, FR-016, FR-033, NFR-002 |

Does not replace ordinary product search.

---

### 9. AI Product Explanation

| Item | Content |
| --- | --- |
| Purpose | **Product Explanation and Light Comparison**. |
| Main responsibilities | On a product detail page, generate a short campus-context explanation and a comparison against one or two similar catalogue items from back-end product fields. |
| Actors | Signed-in student shopper. |
| Major functions | Explain; light compare. Not an advanced recommendation engine. |
| Inputs | Current product id; product fields from MySQL. |
| Outputs | Explanation/comparison text or AI-service error. |
| Dependencies | Product Catalogue; Gemini via Spring Boot. |
| Related requirement IDs | FR-035, FR-036, FR-037, FR-033, NFR-002 |

---

### 10. Common / API Infrastructure

| Item | Content |
| --- | --- |
| Purpose | REST JSON API surface, input validation, error handling, secret configuration, and (later) Docker packaging. |
| Main responsibilities | Expose documented REST endpoints on Spring Boot; validate input; keep Gemini keys in server-side environment variables; return AI-service errors without fake AI; HTTPS in deployment. |
| Actors | All roles, via the React front end. |
| Major functions | REST routing; validation; secret handling; mapping UI calls to modules 1–9. |
| Inputs | HTTP JSON requests from React. |
| Outputs | JSON responses or errors. |
| Dependencies | Java/Spring Boot; MySQL; Docker later. **Does not** call Gemini except by invoking modules 7–9 on the back end. |
| Related requirement IDs | NFR-001, NFR-002, NFR-003, NFR-004, NFR-005, NFR-006, NFR-007, NFR-008, NFR-009, NFR-012, FR-033 |

Detailed API endpoint, request/response payload, and error-contract design will be completed during the detailed system design/development stage. This module document does not define paths or payloads.

---

## Module-to-Requirement Traceability

| Module | Primary FR / NFR |
| --- | --- |
| User and Authentication | FR-004, FR-005, FR-006, FR-007 |
| Product Catalogue | FR-001, FR-002, FR-008–FR-011, FR-026, FR-038 |
| Product Search | FR-012, FR-013 |
| Shopping Cart | FR-017, FR-018 |
| Checkout and Orders | FR-019–FR-025, FR-038 |
| Administrator Management | FR-026, FR-027, FR-028 |
| AI Shopping Assistant | FR-029–FR-034 |
| AI Natural-Language Search | FR-014–FR-016 |
| AI Product Explanation | FR-035–FR-037 |
| Common / API Infrastructure | NFR-001–NFR-009, NFR-012, FR-033 |

---

## Core shopping-loop modules

These modules implement:

**Browse/Search → Product Details → Add to Cart → Checkout → Simulated Payment → Order → Order Management**

| Loop stage | Modules |
| --- | --- |
| Browse/Search | Product Catalogue; Product Search (ordinary product search). Natural-language product search may assist (module 8). |
| Product Details | Product Catalogue; optional AI Product Explanation (module 9) |
| Add to Cart | Shopping Cart |
| Checkout | Checkout and Orders |
| Simulated Payment | Checkout and Orders (not a real payment gateway) |
| Order | Checkout and Orders |
| Order Management | Checkout and Orders; Administrator Management (status for demonstration) |

User and Authentication and Common/API Infrastructure support the loop. If Gemini is unavailable, modules 7–9 fail closed with an AI-service error; modules 2–6 still operate.

---

## Supporting / AI modules

| Kind | Modules |
| --- | --- |
| Supporting | User and Authentication; Administrator Management; Common/API Infrastructure |
| AI (planned) | AI Shopping Assistant (primary); AI Natural-Language Search; AI Product Explanation |

AI modules must not skip cart, checkout, simulated payment, or order management. Gemini credentials stay on the backend. No AI conversation-history table.

---

## Week 1 Boundary

This document is a planning catalogue only.

- No application code, packages, or APIs were created.
- Modules are logical, not microservices.
- API path/payload design remains for the detailed system design/development stage.

---

## Document Status

| Item | Value |
| --- | --- |
| Artifact type | Week 1 planning artifact |
| Document version | 0.1 |
| Implementation | Not started |
