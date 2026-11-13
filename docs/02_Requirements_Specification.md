# Requirements Specification

**AI-Assisted Campus Marketplace / AI智能校园生活商城**

---

## 1. Document Information

| Item | Value |
| --- | --- |
| Project name | AI-Assisted Campus Marketplace |
| Chinese project name | AI智能校园生活商城 |
| Document name | Requirements Specification |
| File | `docs/02_Requirements_Specification.md` |
| Version | 0.1 |
| Status | Week 1 Planning |
| Primary reference | `docs/01_Project_Overview.md` |
| Implementation status | Not started. This document defines planned requirements only. |

**Purpose of this document**

This specification records the Version 1 requirements for the AI-Assisted Campus Marketplace. It translates the project overview into testable functional, non-functional, and AI requirements for later design, implementation, testing, and assessment.

This document does not describe completed work. No application code, database, API, Gemini integration, tests, or deployment has been produced in Week 1.

---

## 2. System Overview

The AI-Assisted Campus Marketplace is a small, full-stack web application for **one university campus**. It provides a curated catalogue of campus-life products and a complete closed-loop shopping process: browse, search, view details, add to cart, checkout, and order management.

The system is a campus shopping channel, not a general-purpose commercial marketplace. Fulfilment is limited to campus pickup. Checkout uses a simulated campus payment step so the order loop can be demonstrated without a real payment gateway.

Version 1 will also include three planned Gemini-based AI capabilities. The **Campus Shopping Assistant** is the primary AI feature. AI assistance supports product discovery and understanding; it does not replace cart, checkout, or order management.

Intended later implementation (not part of Week 1) includes a Java back end, a web front end, a relational database, REST APIs, tests, basic security controls, and a deployed demonstration environment.

---

## 3. Target Users and Roles

Version 1 has three user roles. Permissions below match the project overview and are not extended.

| Role | Description | Version 1 access |
| --- | --- | --- |
| Student shopper | A registered university student. Primary user. | Browse, search, view products, use AI assistance, add items to a cart, place orders, and manage their own orders. |
| Campus administrator | A staff or student-admin account. Secondary user. | Maintain the small campus product catalogue and view orders for demonstration and operations. Update order status for demonstration (for example, mark an order as ready for pickup). |
| Guest visitor | An unauthenticated visitor. Limited public access. | View the public catalogue, use ordinary product search, and view product details. May open student registration and login entry pages. Cannot use cart, checkout, order, or AI features that require an account. |

Version 1 assumes a single campus. Users are not the general public beyond guest browsing, merchants on other campuses, or logistics companies.

---

## 4. Functional Requirements

All requirements in this section are **planned**. They are derived from the project overview and are not implemented in Week 1.

### 4.1 Guest Access

| ID | Requirement | Priority |
| --- | --- | --- |
| FR-001 | A guest visitor shall be able to view the public campus catalogue, including public product pages such as the catalogue landing page and category/list pages. | P1 |
| FR-002 | A guest visitor shall be able to view public product detail pages. | P1 |
| FR-003 | A guest visitor shall not be able to use the shopping cart, checkout, order functions, or AI features that require an account. Opening student registration and login entry pages does not grant these privileges. | P0 |

Guest visitors may also use ordinary product search (FR-012) and may open student registration and login entry pages (FR-004).

### 4.2 Student Account and Access

| ID | Requirement | Priority |
| --- | --- | --- |
| FR-004 | A student shall be able to register and log in. Unauthenticated visitors may access the student registration and login entry pages. This does not give guest visitors student shopping privileges. | P0 |
| FR-005 | The system shall distinguish the student shopper role from the campus administrator role. | P0 |
| FR-006 | Cart, checkout, order management, administrator functions, and AI features that require an account shall be available only to authenticated users with the appropriate role. Authentication may use a session or token mechanism; the exact mechanism will be decided in detailed design. | P0 |
| FR-007 | A signed-in student shall have access to a minimal account / profile page. | P1 |

### 4.3 Product Browsing

Version 1 shall present a small, curated catalogue of campus-life products (tens of products, not thousands) for a single campus.

| ID | Requirement | Priority |
| --- | --- | --- |
| FR-008 | The system shall provide a home / campus catalogue landing page showing featured items and campus categories. | P0 |
| FR-009 | The catalogue shall use the following campus-life categories: textbooks and course materials, dormitory essentials, stationery, campus snacks, and a small second-hand zone. | P0 |
| FR-010 | Guest visitors and student shoppers shall be able to browse products by category and view a product list. | P0 |
| FR-011 | Guest visitors and student shoppers shall be able to open a product detail page that shows at least: price, stock, campus pickup notes, and description. | P0 |

### 4.4 Product Search

| ID | Requirement | Priority |
| --- | --- | --- |
| FR-012 | Guest visitors and student shoppers shall be able to perform ordinary product search and receive a list of matching campus catalogue products. | P0 |
| FR-013 | Ordinary product search results shall be displayed on a product search results page. | P1 |

Ordinary product search is a closed-loop function. It does not require Gemini. Guest visitors may use ordinary product search. They may not use natural-language product search.

### 4.5 Natural-Language Product Search

This is one of the three planned Version 1 AI capabilities.

| ID | Requirement | Priority |
| --- | --- | --- |
| FR-014 | A student shall be able to search with ordinary sentences, not only exact product names. Example: “quiet snack for late-night dorm study”. | P2 |
| FR-015 | The system shall use the Gemini API to interpret the natural-language query into campus categories, constraints, and keywords, then retrieve matching products from the project database. | P2 |
| FR-016 | Natural-language product search shall return products from this project’s catalogue. It shall not present products that do not exist in the catalogue. | P2 |

### 4.6 Shopping Cart

Cart functions require a signed-in student shopper. Guest visitors cannot use the cart.

| ID | Requirement | Priority |
| --- | --- | --- |
| FR-017 | A signed-in student shall be able to add one or more in-stock products to the shopping cart. The system shall not allow adding or ordering more than available stock. | P0 |
| FR-018 | A signed-in student shall be able to view the cart, update item quantities, and remove items. | P0 |

### 4.7 Checkout and Ordering

Checkout requires a signed-in student shopper.

Version 1 order model (not a real payment gateway):

1. The student reviews the cart.
2. The student enters checkout.
3. The system creates a **PENDING** (unpaid) order.
4. The student completes simulated campus payment.
5. The PENDING order becomes a paid/confirmed order.
6. The order enters order management.

| ID | Requirement | Priority |
| --- | --- | --- |
| FR-019 | A signed-in student shall be able to confirm cart items, choose a campus pickup point, optionally leave a remark, and have the system create a PENDING unpaid order. | P0 |
| FR-020 | The student shall complete a simulated campus payment step for the PENDING order. On success, the order becomes paid/confirmed. The system shall not process real money or connect to a production payment gateway. | P0 |
| FR-021 | Fulfilment shall be campus pickup only (for example, a campus service point or dorm collection window). The system shall not provide courier delivery. | P0 |
| FR-038 | When simulated payment succeeds, the ordered quantity is deducted from the product’s available stock. While the order is PENDING/unpaid, quantity may be reserved/held but must not cause permanent stock loss if the order is cancelled. The system shall not allow ordering more than available stock. | P0 |

### 4.8 Order Management

| ID | Requirement | Priority |
| --- | --- | --- |
| FR-022 | A signed-in student shall be able to view their own order list and order detail. | P0 |
| FR-023 | An order shall have at least the following statuses: PENDING (unpaid, before successful simulated payment), CONFIRMED (paid via simulated payment), ready for pickup, completed, and cancelled. | P0 |
| FR-024 | A signed-in student shall be able to cancel an eligible PENDING/unpaid order. | P1 |
| FR-025 | A signed-in student shall be able to mark an order as received after pickup. | P1 |

Students manage only their own orders.

### 4.9 Campus Administrator Functions

| ID | Requirement | Priority |
| --- | --- | --- |
| FR-026 | A campus administrator shall be able to create, update, and hide product records in the campus catalogue. | P1 |
| FR-027 | A campus administrator shall be able to view orders for demonstration and operations. | P1 |
| FR-028 | A campus administrator shall be able to update order status for demonstration, including marking an order as ready for pickup. | P1 |

Administrator functions require the campus administrator role. They are not available to guest visitors or student shoppers.

### 4.10 Campus Shopping Assistant

This is the **primary AI feature** and one of the three planned Version 1 AI capabilities. It is planned, not implemented.

The assistant is an aid around the shopping loop. It does not place orders, skip checkout, or replace browsing, cart, or order management.

| ID | Requirement | Priority |
| --- | --- | --- |
| FR-029 | A signed-in student shall be able to ask natural-language campus shopping questions, such as what to buy for dorm move-in, which stationery fits a course or lab, or whether a cheaper catalogue alternative exists. | P2 |
| FR-030 | The Java back end shall retrieve relevant catalogue information and provide that product information to Gemini with a controlled prompt. | P2 |
| FR-031 | Gemini shall produce a response based on the supplied catalogue context. The assistant shall be grounded in this project’s product catalogue, not in the open internet. | P2 |
| FR-032 | The assistant shall not invent products or catalogue information. Answers that point to products shall refer only to products that exist in the system. | P2 |
| FR-033 | Gemini API credentials shall remain on the back end and shall not be exposed to the browser or front end. | P0 |
| FR-034 | The assistant shall use real Gemini API calls. Fake AI, locally hard-coded Q&A, or pre-written replies that never call a model are not acceptable. | P2 |

### 4.11 Product Explanation and Light Comparison

This is the third planned Version 1 AI capability. It is not an advanced recommendation engine, ranking system, or personalisation platform.

| ID | Requirement | Priority |
| --- | --- | --- |
| FR-035 | On a product detail page, a signed-in student shall be able to request a short explanation of what the product is for in a campus context. | P2 |
| FR-036 | A signed-in student shall be able to request a comparison of the current product against one or two similar catalogue items. | P2 |
| FR-037 | Gemini shall generate the explanation or comparison from product fields supplied by the back end. It shall not invent products that are not in the catalogue. | P2 |

---

## 5. Core Shopping Process

Version 1 must support this closed shopping loop:

**Browse/Search → Product Details → Add to Cart → Checkout → Simulated Payment → Order → Order Management**

Simulated Payment is a stage within checkout. It is not a real payment gateway.

| Step | Required behaviour |
| --- | --- |
| Browse/Search | Guest visitors and student shoppers view featured items and categories and may use ordinary product search. Natural-language product search may assist signed-in students. |
| Product Details | Guest visitors and student shoppers open a product page showing price, stock, campus pickup notes, and description. Optional Product Explanation and Light Comparison may be requested by a signed-in student. |
| Add to Cart | The signed-in student adds in-stock items, then reviews, updates, or removes cart lines. Ordering more than available stock is not allowed. |
| Checkout | The signed-in student confirms items, chooses a campus pickup point, optionally leaves a remark. The system creates a PENDING unpaid order. |
| Simulated Payment | The student completes simulated campus payment. On success the PENDING order becomes paid/confirmed and stock is deducted. Cancel of a PENDING/unpaid order releases reserved/held quantity without permanent stock loss. |
| Order | The paid/confirmed campus-pickup order exists in the system. |
| Order Management | The student views order status and history, may cancel an eligible PENDING/unpaid order, and may mark an order as received after pickup. The administrator may update status for demonstration. |

Maintaining this closed loop is essential to the project. It is the assessment backbone. A catalogue without checkout, or checkout without order records, would not satisfy the required shopping process.

AI features may assist Browse/Search and Product Details. They must not skip Add to Cart, Checkout, Simulated Payment, Order, or Order Management. If Gemini is unavailable, the loop above must still be usable.

---

## 6. Non-Functional Requirements

These non-functional requirements are limited to what the project overview already established. They are not enterprise-scale targets.

| ID | Area | Requirement | Priority |
| --- | --- | --- | --- |
| NFR-001 | Usability | The web application shall provide the basic pages and shared components needed for campus shopping: home/catalogue, product list and category pages, search results, product detail, cart, checkout, order list and detail, minimal profile, and administrator product and order pages, with shared elements such as header, navigation, product card, cart summary, and form controls. | P1 |
| NFR-002 | Reliability | If Gemini is unavailable, browsing, ordinary product search, cart, checkout, simulated payment, and order management shall continue to work. The user interface shall show a clear AI-service error rather than fake AI results. | P0 |
| NFR-003 | Security | Protected actions shall require authentication and role-based authorisation. Passwords shall be hashed. User input shall be validated. | P0 |
| NFR-004 | Security | Secrets, including Gemini API credentials, shall be kept in environment variables or equivalent server-side configuration, not in front-end code. | P0 |
| NFR-005 | Security | The deployed demonstration environment shall use HTTPS. | P1 |
| NFR-006 | API / back-end separation | The system shall expose documented REST JSON APIs from a Java back end. The front end shall call these APIs rather than embedding business rules that belong on the server. | P0 |
| NFR-007 | AI credential protection | All Gemini API calls shall be made from the Java back end. API keys shall not be sent to or stored in the browser. | P0 |
| NFR-008 | Maintainability | Core back-end behaviour and critical front-end paths shall be covered by automated tests at a student-project level (back-end service/API tests and selected front-end tests). | P1 |
| NFR-009 | Deployment | The completed project shall be deployable as a demonstrable environment (planned as Docker images plus one cloud or campus-accessible host). Exact host selection is deferred to later design. | P1 |
| NFR-010 | Performance | Version 1 shall remain usable as a single-campus demonstration system for a curated catalogue of tens of products, without specialised performance infrastructure. Exact numeric latency SLAs are not specified. | P1 |
| NFR-011 | Scalability boundaries | Version 1 is designed for one campus, tens of products, three user roles, campus pickup, simulated campus payment, and one demonstration environment. It is not designed for multi-campus operation or horizontally scaled infrastructure. | P1 |
| NFR-012 | Error handling | If a user is not allowed to perform an action, or submitted input fails validation, the requested action shall not complete. Exact message catalogues remain detailed design. | P1 |

NFR-010, NFR-011, and NFR-012 match `docs/06_Non_Functional_Requirements.md`. They do not add enterprise infrastructure.

The following are **not** Version 1 non-functional requirements: high-availability clusters, microservices, message queues, big-data analytics, production payment SLAs, or multi-region operations. Detailed API endpoint, request/response payload, and error-contract design will be completed during the detailed system design/development stage.

---

## 7. AI-Specific Requirements

Version 1 AI requirements are summarised here for assessment traceability. They do not add capabilities beyond Sections 4.5, 4.10, and 4.11.

| Topic | Requirement |
| --- | --- |
| Model / API | AI features shall use the **Gemini API** with real model calls. |
| Planned capabilities | Version 1 has **three** planned AI capabilities: (1) Campus Shopping Assistant, (2) Natural-Language Product Search, and (3) Product Explanation and Light Comparison. |
| Primary AI feature | The **Campus Shopping Assistant** is the primary AI feature. |
| Catalogue grounding | Responses and search interpretations shall be grounded in this project’s product catalogue, not in the open internet. |
| No fabricated products | AI output shall not invent products or catalogue information. |
| Backend-mediated calls | Prompts and catalogue context shall be assembled on the Java back end. |
| API key protection | Gemini credentials shall remain on the back end and shall not be exposed to the front end. |
| Failure isolation | AI failure shall not break the normal shopping loop. The UI shall show a clear AI-service error rather than fake results. |
| Role of AI | AI assists around the shopping loop. It does not replace browsing, cart, checkout, or order management, and it shall not automatically place orders. |

Version 1 AI shall not include image generation, voice shopping, open-ended chat about non-campus topics, fully automatic ordering by the model, or an advanced recommendation system.

---

## 8. Scope Boundaries

### 8.1 In Scope

Only Version 1 features already defined in the project overview:

- One university campus and one curated campus-life catalogue.
- Three user roles: student shopper, campus administrator, and guest visitor, with the permissions in Section 3.
- The closed shopping loop: Browse/Search → Product Details → Add to Cart → Checkout → Simulated Payment → Order → Order Management.
- Campus pickup fulfilment and simulated campus payment.
- The three planned Gemini capabilities listed in Section 7.
- Java back end, React + TypeScript front end, MySQL database, and REST APIs. Detailed API endpoint, request/response payload, and error-contract design will be completed during the detailed system design/development stage.
- Automated tests for core business paths.
- Basic security for accounts, orders, and secrets.
- Deployment of a demonstrable environment.
- Documentation, training report, and defense evidence.

### 8.2 Out of Scope

The following are excluded from Version 1, matching the project overview:

- Multi-campus operation, franchise, or a platform for many universities.
- Open merchant onboarding or a Taobao-style store-in-store model.
- Nationwide or city-wide courier logistics, live map tracking, or third-party shipping APIs.
- Real WeChat Pay, Alipay, bank card, or other production payment gateways.
- Complex after-sales: returns warehouse, refund orchestration, dispute tribunal, or invoice tax engine.
- Social features: live chat between buyers, reviews with media feeds, followers, or community posts.
- Recommendation advertising, membership growth hacking, or coupon campaign engines.
- Native iOS / Android applications.
- Image generation, voice assistants, or multimodal Gemini features beyond text.
- Automatic AI ordering, AI price setting, or unattended catalogue generation.
- High-availability clusters, microservices, message queues, or big-data analytics.
- Full ERP, inventory forecasting, or supplier management.

These exclusions are Version 1 boundaries, not a backlog of promised later work.

---

## 9. Requirement Priority

| Priority | Meaning | Typical Version 1 content |
| --- | --- | --- |
| P0 | Essential for the closed shopping loop, or for security without which the loop cannot be assessed safely | Account access for shoppers; browse; ordinary product search; product details; cart; checkout; simulated payment; campus pickup; order viewing and status; stock integrity; authentication/authorisation; Gemini credential protection; shopping loop still works if AI fails |
| P1 | Important supporting function | Guest browsing and ordinary product search; category structure; search results page; minimal profile; cancel of PENDING/unpaid orders; received-after-pickup; administrator catalogue and order operations; basic pages/components; HTTPS in deployment; student-level automated tests; demonstration-scale performance and scale envelope |
| P2 | Planned AI / supporting enhancement | Campus Shopping Assistant (primary AI feature); natural-language product search; product explanation and light comparison; real Gemini calls and catalogue grounding for those features |

P2 items are required for the completed course project’s AI demonstration, but they are not required to complete the shopping loop itself.

---

## 10. Requirements Traceability

| Requirement ID | Requirement | Related Module | Priority |
| --- | --- | --- | --- |
| FR-001 | Guest can view the public campus catalogue | Guest Access | P1 |
| FR-002 | Guest can view public product details | Guest Access | P1 |
| FR-003 | Guest cannot use cart, checkout, orders, or account-required AI | Guest Access / Security | P0 |
| FR-004 | Student registration and login; unauthenticated visitors may open registration/login entry pages | Account | P0 |
| FR-005 | Distinction between student shopper and campus administrator | Account | P0 |
| FR-006 | Protected actions require authentication and the correct role | Account / Security | P0 |
| FR-007 | Minimal student account / profile page | Account | P1 |
| FR-008 | Home / catalogue landing page with featured items and categories | Catalogue | P0 |
| FR-009 | Campus-life product categories as defined in the overview | Catalogue | P0 |
| FR-010 | Browse by category and view product list | Catalogue | P0 |
| FR-011 | Product details: price, stock, campus pickup notes, description | Catalogue | P0 |
| FR-012 | Guest visitors and student shoppers can perform ordinary product search | Search | P0 |
| FR-013 | Search results page | Search | P1 |
| FR-014 | Student natural-language search using ordinary sentences | AI Search | P2 |
| FR-015 | Gemini interprets the query; matching products are retrieved from the database | AI Search | P2 |
| FR-016 | Natural-language product search does not present non-catalogue products | AI Search | P2 |
| FR-017 | Signed-in student can add in-stock products to the cart | Cart | P0 |
| FR-018 | Signed-in student can view, update quantity, and remove cart items | Cart | P0 |
| FR-019 | Checkout creates a PENDING unpaid order (pickup point, optional remark) | Checkout | P0 |
| FR-020 | Simulated campus payment; PENDING becomes paid/confirmed; no real payment system | Checkout | P0 |
| FR-021 | Campus pickup only; no courier delivery | Checkout | P0 |
| FR-038 | Deduct stock on successful simulated payment; release hold if PENDING/unpaid order is cancelled; do not order more than available stock | Catalogue / Orders | P0 |
| FR-022 | Student can view own order list and order detail | Orders | P0 |
| FR-023 | Order statuses: PENDING, CONFIRMED, ready for pickup, completed, cancelled | Orders | P0 |
| FR-024 | Student can cancel an eligible PENDING/unpaid order | Orders | P1 |
| FR-025 | Student can mark an order as received after pickup | Orders | P1 |
| FR-026 | Administrator can create, update, and hide product records | Administration | P1 |
| FR-027 | Administrator can view orders for demonstration and operations | Administration | P1 |
| FR-028 | Administrator can update order status for demonstration | Administration | P1 |
| FR-029 | Signed-in student can ask campus shopping questions | AI Assistant | P2 |
| FR-030 | Back end retrieves catalogue information and sends it to Gemini | AI Assistant | P2 |
| FR-031 | Gemini response is based on supplied catalogue context | AI Assistant | P2 |
| FR-032 | Assistant does not invent products or catalogue information | AI Assistant | P2 |
| FR-033 | Gemini credentials remain on the back end | Security / AI | P0 |
| FR-034 | Real Gemini API calls; no fake AI | AI Assistant | P2 |
| FR-035 | Short campus-context product explanation on the detail page | AI Comparison | P2 |
| FR-036 | Light comparison against one or two similar catalogue items | AI Comparison | P2 |
| FR-037 | Explanation/comparison uses back-end product fields and invents no products | AI Comparison | P2 |
| NFR-001 | Basic pages and shared UI components for the shopping flow | Front End | P1 |
| NFR-002 | AI unavailability does not break the shopping loop | Reliability / AI | P0 |
| NFR-003 | Authentication, authorisation, password hashing, input validation | Security | P0 |
| NFR-004 | Secrets stored server-side, not in front-end code | Security | P0 |
| NFR-005 | HTTPS in the deployed demonstration environment | Security / Deployment | P1 |
| NFR-006 | Documented REST JSON APIs on a Java back end | API / Back End | P0 |
| NFR-007 | Gemini calls only from the Java back end | Security / AI | P0 |
| NFR-008 | Automated tests for core back-end and critical front-end behaviour | Testing | P1 |
| NFR-009 | Deployable demonstration environment | Deployment | P1 |
| NFR-010 | Demonstration-scale performance; no invented latency SLA | Performance | P1 |
| NFR-011 | Version 1 scale envelope (single campus, small catalogue) | Scalability | P1 |
| NFR-012 | Unauthorised or invalid actions do not complete | Error handling | P1 |

---

## 11. Acceptance Criteria Summary

The following criteria apply to the **completed project**, not to Week 1. They are written so they can be tested later. None of them is claimed as already satisfied.

| Related IDs | Acceptance criterion |
| --- | --- |
| FR-001, FR-008, FR-010 | A user can browse the available campus catalogue, including featured items and campus categories. |
| FR-002, FR-011 | A user can open a product detail page and see price, stock, campus pickup notes, and description. |
| FR-003 | A guest visitor cannot use cart, checkout, order management, or AI features that require an account. |
| FR-004, FR-006 | An unauthenticated visitor can open registration/login entry pages. After login, a student can access protected shopping actions. |
| FR-012 | Guest visitors and student shoppers can perform ordinary product search and receive matching campus products. |
| FR-017 | A student can add an available in-stock product to the cart. |
| FR-018 | A student can view the cart, change a quantity, and remove a product. |
| FR-019, FR-020, FR-021 | A student can create a PENDING order at checkout, complete simulated campus payment without a real payment gateway, and obtain a paid/confirmed campus-pickup order. |
| FR-038 | Successful simulated payment deducts stock; cancelling a PENDING/unpaid order does not permanently lose reserved quantity. |
| FR-022, FR-023 | A student can view an existing order and its status. |
| FR-024, FR-025 | A student can cancel an eligible PENDING/unpaid order, and can mark an order as received after pickup. |
| FR-026 | A campus administrator can create, update, and hide a product record. |
| FR-027, FR-028 | A campus administrator can view orders and update an order status for demonstration. |
| FR-014, FR-015 | A student can submit a natural-language search sentence and receive matching catalogue products. |
| FR-029 | The Campus Shopping Assistant can receive a shopping-related question from a signed-in student. |
| FR-030, FR-031, FR-032, FR-037 | AI responses are grounded in available catalogue information and do not invent products. |
| FR-033, NFR-004, NFR-007 | Gemini credentials are not exposed to the front end. |
| FR-034 | AI features use real Gemini API calls rather than hard-coded answers. |
| FR-035, FR-036 | A signed-in student can request a short product explanation and a comparison with one or two similar catalogue items. |
| NFR-002 | If Gemini is unavailable, the user can still browse, use the cart, check out, and manage orders, and sees a clear AI-service error rather than fake results. |

---

## 12. Week 1 Requirement Boundary

This document defines **requirements only**.

It does not represent completed implementation. In particular, Week 1 has not produced:

- application source code;
- React + TypeScript frontend;
- Spring Boot controllers, services, or entities;
- MySQL tables;
- Gemini API calls;
- login, cart, checkout, or any other running functionality;
- tests or deployment.

Design, implementation, testing, and deployment will be carried out in later weeks, using this specification and the project overview as the scope baseline.

---

## Document Status

| Item | Value |
| --- | --- |
| Artifact type | Week 1 planning artifact |
| Document version | 0.1 |
| Implementation | Not started |
| Testing | Not started |
| Deployment | Not started |
| Source of requirements | Project overview only; no additional product scope added |

This Requirements Specification is a Week 1 planning artifact. Implementation has not yet started.
