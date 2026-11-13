# Functional Requirements

**AI-Assisted Campus Marketplace / AI智能校园生活商城**

---

## 1. Document Information

| Item | Value |
| --- | --- |
| Project name | AI-Assisted Campus Marketplace |
| Chinese project name | AI智能校园生活商城 |
| Document name | Functional Requirements |
| File | `docs/04_Functional_Requirements.md` |
| Version | 0.1 |
| Status | Week 1 Planning |
| Source documents | `docs/01_Project_Overview.md`, `docs/02_Requirements_Specification.md`, `docs/03_User_Roles.md` |
| Implementation status | Not started. These are planned functional requirements only. |

**Purpose**

This document restates Version 1 functional requirements in a form that can be designed, implemented, and tested in later weeks. It does not add features, change role permissions, or replace the requirements specification.

Requirement identifiers **FR-001** to **FR-038** are used. FR-038 is the stock-integrity rule for the closed shopping loop. Identifiers FR-001 to FR-037 remain those used in `docs/02_Requirements_Specification.md`.

---

## 2. Functional Requirement Identification Method

| Item | Convention |
| --- | --- |
| Identifier format | `FR-XXX` (three-digit number, for example FR-001) |
| Source of IDs | `docs/02_Requirements_Specification.md` |
| Actors | Guest visitor, student shopper, campus administrator, or the system (Java back end / Gemini) where the source documents assign a system responsibility |
| Status of every FR in this file | Planned. Not implemented. |

**Priority levels** (unchanged from the requirements specification):

| Priority | Meaning |
| --- | --- |
| P0 | Essential for the closed shopping loop, or for access/security without which the loop cannot be assessed safely |
| P1 | Important supporting functionality |
| P2 | Planned AI / supporting enhancement |

P2 items are required for the completed project’s AI demonstration. They are not required to complete the shopping loop itself.

Where `docs/03_User_Roles.md` marks a permission as **To be finalized during detailed design**, this document does not convert that gap into a new functional requirement.

---

## 3. Guest Functions

A guest visitor is unauthenticated and has limited public access.

| ID | Functional requirement | Priority |
| --- | --- | --- |
| FR-001 | A guest visitor shall be able to view the public campus catalogue, including the catalogue landing page and category/list pages. | P1 |
| FR-002 | A guest visitor shall be able to view public product detail pages. | P1 |
| FR-003 | A guest visitor shall not be able to use the shopping cart, checkout, order functions, or AI features that require an account. Opening student registration and login entry pages does not grant those privileges. | P0 |

Guest visitors **may** use ordinary product search (FR-012) and **may** open student registration and login entry pages (FR-004).

Guest functions explicitly **not** included:

- Cart, checkout, simulated payment, and order management.
- Campus Shopping Assistant, natural-language product search, and product explanation / light comparison (specified for a student / signed-in student).
- Campus administrator functions.

---

## 4. Student Functions

Student shopper functions require a registered, authenticated student except where a public catalogue page is also available to guests.

### 4.1 Account access

| ID | Functional requirement | Priority |
| --- | --- | --- |
| FR-004 | A student shall be able to register and log in. Unauthenticated visitors may access the student registration and login entry pages. This does not give guests student shopping privileges. | P0 |
| FR-005 | The system shall distinguish the student shopper role from the campus administrator role. | P0 |
| FR-006 | Cart, checkout, order management, administrator functions, and AI features that require an account shall be available only to authenticated users with the appropriate role. The exact authentication mechanism (session or token) will be decided in detailed design. | P0 |
| FR-007 | A signed-in student shall have access to a minimal account / profile page. | P1 |

### 4.2 Catalogue browsing

| ID | Functional requirement | Priority |
| --- | --- | --- |
| FR-008 | The system shall provide a home / campus catalogue landing page showing featured items and campus categories. | P0 |
| FR-009 | The catalogue shall use these campus-life categories: textbooks and course materials, dormitory essentials, stationery, campus snacks, and a small second-hand zone. | P0 |
| FR-010 | Guest visitors and student shoppers shall be able to browse products by category and view a product list. | P0 |

### 4.3 Ordinary product search

| ID | Functional requirement | Priority |
| --- | --- | --- |
| FR-012 | Guest visitors and student shoppers shall be able to perform ordinary product search and receive a list of matching campus catalogue products. Ordinary product search does not require Gemini. | P0 |
| FR-013 | Ordinary product search results shall be displayed on a product search results page. | P1 |

### 4.4 Product details

| ID | Functional requirement | Priority |
| --- | --- | --- |
| FR-011 | Guest visitors and student shoppers shall be able to open a product detail page that shows at least: price, stock, campus pickup notes, and description. | P0 |

### 4.5 Natural-language product search

| ID | Functional requirement | Priority |
| --- | --- | --- |
| FR-014 | A student shall be able to search with ordinary sentences, not only exact product names. | P2 |
| FR-015 | The system shall use the Gemini API to interpret the query into campus categories, constraints, and keywords, then retrieve matching products from the project database. | P2 |
| FR-016 | Natural-language product search shall return products from this project’s catalogue only. | P2 |

### 4.6 Cart

| ID | Functional requirement | Priority |
| --- | --- | --- |
| FR-017 | A signed-in student shall be able to add one or more in-stock products to the shopping cart. The system shall not allow adding or ordering more than available stock. | P0 |
| FR-018 | A signed-in student shall be able to view the cart, update item quantities, and remove items. | P0 |

### 4.7 Checkout, Simulated Payment, and campus pickup ordering

Version 1 order model (not a real payment gateway):

1. The student reviews the cart.
2. The student enters checkout.
3. The system creates a PENDING (unpaid) order.
4. The student completes simulated campus payment.
5. The PENDING order becomes a paid/confirmed order.
6. The order enters order management.

| ID | Functional requirement | Priority |
| --- | --- | --- |
| FR-019 | A signed-in student shall be able to confirm cart items, choose a campus pickup point, optionally leave a remark, and have the system create a PENDING unpaid order. | P0 |
| FR-020 | The student shall complete simulated campus payment for the PENDING order. On success, the order becomes paid/confirmed. Version 1 is not a real payment system and shall not connect to a production payment gateway. | P0 |
| FR-021 | Fulfilment shall be campus pickup only. The system shall not provide courier delivery. | P0 |
| FR-038 | When simulated payment succeeds, the ordered quantity is deducted from available stock. If the order is cancelled while PENDING/unpaid, reserved/held quantity is released and does not cause permanent stock loss. Ordering more than available stock is not allowed. | P0 |

### 4.8 Order management

| ID | Functional requirement | Priority |
| --- | --- | --- |
| FR-022 | A signed-in student shall be able to view their own order list and order detail. | P0 |
| FR-023 | An order shall have at least the statuses: PENDING (unpaid), CONFIRMED (paid via simulated payment), ready for pickup, completed, and cancelled. | P0 |
| FR-024 | A signed-in student shall be able to cancel an eligible PENDING/unpaid order. | P1 |
| FR-025 | A signed-in student shall be able to mark an order as received after pickup. | P1 |

Students manage only their own orders and shall not use administrator functions.

### 4.9 Campus Shopping Assistant

| ID | Functional requirement | Priority |
| --- | --- | --- |
| FR-029 | A signed-in student shall be able to ask natural-language campus shopping questions. | P2 |
| FR-030 | The Java back end shall retrieve relevant catalogue information and provide it to Gemini with a controlled prompt. | P2 |
| FR-031 | Gemini shall produce a response based on the supplied catalogue context, grounded in this project’s catalogue. | P2 |
| FR-032 | The assistant shall not invent products or catalogue information. | P2 |
| FR-034 | The assistant shall use real Gemini API calls. Fake AI is not acceptable. | P2 |

FR-033 (Gemini credentials remain on the back end) applies to all AI functions and is listed in Section 11.

### 4.10 Product explanation and light comparison

| ID | Functional requirement | Priority |
| --- | --- | --- |
| FR-035 | On a product detail page, a signed-in student shall be able to request a short campus-context explanation of the product. | P2 |
| FR-036 | A signed-in student shall be able to request a comparison of the current product against one or two similar catalogue items. | P2 |
| FR-037 | Gemini shall generate the explanation or comparison from product fields supplied by the back end and shall not invent products. | P2 |

This is not an advanced recommendation system.

---

## 5. Administrator Functions

Only the administrator functions named in the source documents are in scope.

| ID | Functional requirement | Priority |
| --- | --- | --- |
| FR-026 | A campus administrator shall be able to create, update, and hide product records in the campus catalogue. | P1 |
| FR-027 | A campus administrator shall be able to view orders for demonstration and operations. | P1 |
| FR-028 | A campus administrator shall be able to update order status for demonstration, including marking an order as ready for pickup. | P1 |

These functions require the campus administrator role. They are not available to guest visitors or student shoppers.

Not included (not in the source documents): user-account administration, merchant onboarding, payment administration, courier management, refund/dispute tools, analytics dashboards, or special administrator AI capabilities.

Whether an administrator may also use student shopping or AI functions remains **to be finalized during detailed design**. Administrator account provisioning also remains **to be finalized during detailed design**.

---

## 6. Product Catalogue Functions

Version 1 is a single-campus, curated catalogue of tens of products, not thousands.

### 6.1 Catalogue viewing

- FR-001, FR-008, FR-010: guests and students can view the public catalogue, landing page, featured items, and category/list pages (guest access as defined in Section 3).
- Campus administrator use of public catalogue pages remains **to be finalized during detailed design**.

### 6.2 Categories

- FR-009: textbooks and course materials; dormitory essentials; stationery; campus snacks; a small second-hand zone.

### 6.3 Product information

- FR-011: product detail shows at least price, stock, campus pickup notes, and description.

### 6.4 Product availability / information as supported

- FR-011 requires stock to be shown on the product detail page.
- FR-017 allows a signed-in student to add **in-stock** products to the cart. Ordering more than available stock is not allowed.
- FR-038: when simulated payment succeeds, ordered quantity is deducted from available stock. Cancelling a PENDING/unpaid order releases reserved/held quantity without permanent stock loss.
- FR-026 allows an administrator to **hide** a product record. Whether a hidden product remains visible on public catalogue pages is not specified in the source documents and is left to detailed design.

### 6.5 Product administration

- FR-026: campus administrator create, update, and hide product records.
- Guest visitors and student shoppers shall not administer the catalogue.

---

## 7. Search Functions

### 7.1 Ordinary product search

| ID | Functional requirement | Priority |
| --- | --- | --- |
| FR-012 | Guest visitors and student shoppers can perform ordinary product search. It does not call Gemini. | P0 |
| FR-013 | Results are shown on a product search results page. | P1 |

Ordinary product search is part of the closed shopping loop. Guest visitors may use it. They may not use natural-language product search.

### 7.2 Natural-language product search

| ID | Functional requirement | Priority |
| --- | --- | --- |
| FR-014 | A student can search with ordinary sentences. | P2 |
| FR-015 | Gemini interprets the query; matching products are retrieved from the project database. | P2 |
| FR-016 | Results are limited to this project’s catalogue. | P2 |

Natural-language product search is one of the three planned AI capabilities. Guest visitors shall not use it. Campus administrator access remains **to be finalized during detailed design**.

---

## 8. Shopping Cart Functions

Cart functions require a signed-in student shopper. Guest visitors cannot use the cart.

| Function | Supported by source documents? | Requirement |
| --- | --- | --- |
| Add | Yes | FR-017: add one or more in-stock products. |
| View | Yes | FR-018: view the cart. |
| Quantity changes | Yes | FR-018: update item quantities. |
| Remove | Yes | FR-018: remove items. |
| Cart summary (UI) | Yes, as a planned shared component | `docs/02_Requirements_Specification.md` NFR-001 lists a cart summary among planned UI components. This is not a new product feature. |
| Cart totals | Not specified as a separate functional requirement | A calculated cart total (sum of line prices or similar) is **not** defined in the source documents. It is **not added** here and remains **to be finalized during detailed design**. |

No other cart functions (save-for-later, coupon application, multi-cart, guest cart) are in scope.

---

## 9. Checkout and Ordering Functions

Planned Version 1 flow:

**Browse/Search → Product Details → Add to Cart → Checkout → Simulated Payment → Order → Order Management**

Within checkout:

**Cart review → Checkout → PENDING order created → Simulated Payment → paid/confirmed Order**

| Step | Functional requirement | Notes |
| --- | --- | --- |
| Cart | FR-017, FR-018 | Signed-in student reviews items before checkout. Must not order more than available stock. |
| Checkout | FR-019 | Confirm items, choose a campus pickup point, optionally leave a remark. System creates a PENDING unpaid order. |
| Simulated Payment | FR-020, FR-038 | Completes the assessment loop. **This is not a real payment gateway.** On success the order is paid/confirmed and stock is deducted. Cancel of PENDING/unpaid releases held quantity. |
| Order | FR-021, FR-022, FR-023 | Campus pickup only. The student can view the order and its status. |

Checkout requires a signed-in student shopper. Guest visitors cannot check out.

---

## 10. Order Management Functions

Order statuses required by FR-023: **PENDING** (unpaid), **CONFIRMED** (paid via simulated payment), **ready for pickup**, **completed**, **cancelled**.

### 10.1 Student functions

| ID | Functional requirement | Priority |
| --- | --- | --- |
| FR-022 | View own order list and order detail. | P0 |
| FR-024 | Cancel an eligible PENDING/unpaid order. | P1 |
| FR-025 | Mark an order as received after pickup. | P1 |

Students manage only their own orders.

### 10.2 Administrator functions

| ID | Functional requirement | Priority |
| --- | --- | --- |
| FR-027 | View orders for demonstration and operations. | P1 |
| FR-028 | Update order status for demonstration, including marking an order as ready for pickup. | P1 |

No other order-administration functions are in scope.

---

## 11. AI Functions

Version 1 has **three** planned AI capabilities. The **Campus Shopping Assistant** is the **primary** AI feature. All three use the Gemini API through the Java back end. They are planned, not implemented.

### 11.1 Campus Shopping Assistant (primary)

FR-029, FR-030, FR-031, FR-032, FR-034: a signed-in student asks campus shopping questions; the back end supplies relevant catalogue information to Gemini; the response is catalogue-grounded and must not invent products; calls must be real Gemini API calls.

### 11.2 Natural-language product search

FR-014, FR-015, FR-016: a student searches with ordinary sentences; Gemini interprets the query; matching catalogue products are retrieved from the database.

### 11.3 Product explanation and light comparison

FR-035, FR-036, FR-037: on a product detail page, a signed-in student may request a short campus-context explanation and a comparison against one or two similar catalogue items, generated from back-end product fields.

### 11.4 Rules that apply to all three capabilities

| ID | Functional requirement | Priority |
| --- | --- | --- |
| FR-033 | Gemini API credentials shall remain on the back end and shall not be exposed to the browser or front end. | P0 |

Also already established in the source documents and not expanded here:

- AI assists browse/search and product details; it does not replace cart, checkout, or order management.
- AI shall not automatically place orders.
- If Gemini is unavailable, the shopping loop must still work, and the UI shall show a clear AI-service error rather than fake results (NFR-002).
- Guest visitors shall not use these AI capabilities.
- Campus administrator AI access remains **to be finalized during detailed design**. No special administrator AI capability is added.

---

## 12. Functional Requirement Table

| ID | Actor | Functional Requirement | Priority | Related Module | Acceptance Summary |
| --- | --- | --- | --- | --- | --- |
| FR-001 | Guest visitor | View public campus catalogue (landing and category/list pages) | P1 | Guest / Catalogue | Guest can open public catalogue pages. |
| FR-002 | Guest visitor | View public product details | P1 | Guest / Catalogue | Guest can open a public product detail page. |
| FR-003 | Guest visitor | Cannot use cart, checkout, orders, or account-required AI | P0 | Guest / Security | Guest is blocked from those functions. |
| FR-004 | Student shopper / guest visitor (entry pages only) | Register and log in; guests may open entry pages only | P0 | Account | Visitor can open register/login; student can authenticate. |
| FR-005 | System | Distinguish student shopper from campus administrator | P0 | Account | The two authenticated roles are distinct. |
| FR-006 | System | Protected actions require authentication and the correct role | P0 | Account / Security | Unauthorised users cannot complete protected actions. |
| FR-007 | Student shopper | Minimal account / profile page | P1 | Account | Signed-in student can open a minimal profile page. |
| FR-008 | Student shopper / guest visitor | Home / catalogue landing page with featured items and categories | P0 | Catalogue | Landing page shows featured items and campus categories. |
| FR-009 | System | Campus-life categories as defined | P0 | Catalogue | Catalogue uses the five defined categories. |
| FR-010 | Student shopper / guest visitor | Browse by category and view product list | P0 | Catalogue | User can open a category product list. |
| FR-011 | Student shopper / guest visitor | Product details: price, stock, campus pickup notes, description | P0 | Catalogue | Detail page shows the required fields. |
| FR-012 | Guest visitor / student shopper | Ordinary product search | P0 | Search | Guest visitors and student shoppers receive matching catalogue products. |
| FR-013 | Guest visitor / student shopper | Ordinary product search results page | P1 | Search | Results appear on a search results page. |
| FR-014 | Student shopper | Natural-language product search with ordinary sentences | P2 | AI Search | Student can submit a sentence query. |
| FR-015 | System | Gemini interprets the query; products retrieved from the database | P2 | AI Search | Results come from interpreted query plus catalogue retrieval. |
| FR-016 | System | Natural-language product search does not present non-catalogue products | P2 | AI Search | No invented products in search results. |
| FR-017 | Student shopper | Add in-stock products to the cart; not more than available stock | P0 | Cart | Signed-in student can add an in-stock product. |
| FR-018 | Student shopper | View cart, update quantity, remove items | P0 | Cart | Signed-in student can view, change quantity, and remove. |
| FR-019 | Student shopper | Checkout creates a PENDING unpaid order | P0 | Checkout | Signed-in student can create a PENDING campus-pickup order. |
| FR-020 | Student shopper / system | Simulated campus payment; PENDING becomes paid/confirmed | P0 | Checkout | Order is confirmed without a real payment gateway. |
| FR-021 | Student shopper / system | Campus pickup only; no courier delivery | P0 | Checkout | Order uses campus pickup, not courier shipping. |
| FR-038 | System | Deduct stock on successful payment; release hold on PENDING cancel | P0 | Catalogue / Orders | Stock is consistent with paid and cancelled orders. |
| FR-022 | Student shopper | View own order list and order detail | P0 | Orders | Student can open an existing own order. |
| FR-023 | System | Order statuses: PENDING, CONFIRMED, ready for pickup, completed, cancelled | P0 | Orders | An order shows one of the required statuses. |
| FR-024 | Student shopper | Cancel an eligible PENDING/unpaid order | P1 | Orders | Student can cancel when the order is PENDING/unpaid. |
| FR-025 | Student shopper | Mark an order as received after pickup | P1 | Orders | Student can mark received after pickup. |
| FR-026 | Campus administrator | Create, update, and hide product records | P1 | Administration | Administrator can create, update, and hide a product. |
| FR-027 | Campus administrator | View orders for demonstration and operations | P1 | Administration | Administrator can view orders. |
| FR-028 | Campus administrator | Update order status for demonstration | P1 | Administration | Administrator can mark an order ready for pickup. |
| FR-029 | Student shopper | Ask campus shopping questions (Campus Shopping Assistant, primary) | P2 | AI Assistant | Signed-in student can send a shopping question. |
| FR-030 | System | Back end sends relevant catalogue information to Gemini | P2 | AI Assistant | Catalogue context is supplied from the back end. |
| FR-031 | System | Gemini response is based on supplied catalogue context | P2 | AI Assistant | Answer is grounded in the local catalogue. |
| FR-032 | System | Assistant does not invent products or catalogue information | P2 | AI Assistant | Answers do not invent products. |
| FR-033 | System | Gemini credentials remain on the back end | P0 | Security / AI | Credentials are not exposed to the front end. |
| FR-034 | System | Real Gemini API calls; no fake AI | P2 | AI Assistant | Assistant uses a real Gemini call. |
| FR-035 | Student shopper | Short campus-context product explanation | P2 | AI Comparison | Signed-in student can request an explanation on a detail page. |
| FR-036 | Student shopper | Light comparison against one or two similar catalogue items | P2 | AI Comparison | Signed-in student can request a limited comparison. |
| FR-037 | System | Explanation/comparison uses back-end product fields; no invented products | P2 | AI Comparison | Output is based on catalogue fields only. |

This table contains FR-001–FR-038. FR-038 is the stock-integrity rule added to support the closed shopping loop. No other new product features are added.

---

## 13. Functional Acceptance Criteria

These criteria apply to the **completed project**, not to Week 1. They are not test results.

- A guest can browse the public campus catalogue, use ordinary product search, and open public product details, and cannot use cart, checkout, order management, or AI features that require an account.
- An unauthenticated visitor can open student registration and login entry pages without receiving student shopping privileges.
- A student can register, log in, and then use protected shopping functions.
- A student can browse featured items and campus categories and open a product detail page showing price, stock, campus pickup notes, and description.
- Guest visitors and student shoppers can use ordinary product search and see matching catalogue products on a search results page.
- A signed-in student can add an in-stock product to the cart, view the cart, change a quantity, and remove an item.
- A signed-in student can create a PENDING order at checkout, complete simulated campus payment without a real payment gateway, and obtain a paid/confirmed campus-pickup order. Successful payment deducts stock.
- A student can view an existing own order and its status.
- A student can cancel an eligible PENDING/unpaid order (held stock is released) and can mark an order as received after pickup.
- A campus administrator can create, update, and hide a product record.
- A campus administrator can view orders and update an order status for demonstration.
- A signed-in student can use the Campus Shopping Assistant, natural-language product search, and product explanation / light comparison.
- AI responses are grounded in available catalogue information and do not invent products.
- Gemini credentials are not exposed to the front end.
- If Gemini is unavailable, browse, ordinary product search, cart, checkout, simulated payment, and order management still work, and the UI shows a clear AI-service error rather than fake results.

---

## 14. Closed Shopping Loop

The central Version 1 functional loop is:

**Browse/Search → Product Details → Add to Cart → Checkout → Simulated Payment → Order → Order Management**

| Step | Required functions |
| --- | --- |
| Browse/Search | FR-008, FR-009, FR-010, FR-012, FR-013. Natural-language product search (FR-014–FR-016) may assist signed-in students. |
| Product Details | FR-011. Optional Product Explanation and Light Comparison (FR-035–FR-037) may assist this step. |
| Add to Cart | FR-017, FR-018 |
| Checkout | FR-019 (PENDING unpaid order created) |
| Simulated Payment | FR-020, FR-038. Not a real payment gateway. Stock deducted on success. |
| Order | FR-021, FR-022, FR-023. Campus pickup order is created. |
| Order Management | FR-022, FR-024, FR-025 (student); FR-027, FR-028 (administrator demonstration/operations) |

This closed loop is the assessment backbone. Catalogue browsing without checkout, or checkout without order records, would not satisfy Version 1.

AI functions may assist browse/search and product details. They must not skip cart, checkout, simulated payment, order creation, or order management. If Gemini is unavailable, this loop must still be usable.

Student account access (FR-004, FR-005, FR-006) is required before cart, checkout, and order management.

---

## 15. Week 1 Boundary

This document defines **planned functional requirements only**.

- Implementation has not started.
- No application code, database tables, APIs, pages, authentication, cart, checkout, or Gemini calls are claimed as completed.
- Identifiers FR-001 to FR-037 are unchanged from the requirements specification.
- Permissions left open in `docs/03_User_Roles.md` remain open.
- No feature outside the existing project scope has been added.

Design and implementation of these functions belong to later weeks.

---

## Document Status

| Item | Value |
| --- | --- |
| Artifact type | Week 1 planning artifact |
| Document version | 0.1 |
| Implementation | Not started |
| Testing | Not started |
| Source of requirements | Project overview, requirements specification, and user roles documents only |

This Functional Requirements document is a Week 1 planning artifact. Implementation has not yet started.
