# Project Overview

**Document status:** Week 1 planning document
**Implementation status:** Not started. This document describes intended scope, not completed work.
**Course context:** University software engineering project, Week 1 of the development cycle

---

## 1. Project Title

**AI-Assisted Campus Marketplace**

## 2. Chinese Project Title

**AI智能校园生活商城**

## 3. Project Type

A small-scale, full-stack web application for a single university campus.

The system is an AI-assisted online shopping platform for everyday campus life, not a general-purpose e-commerce marketplace. It will include a Java back end, a React + TypeScript front end, a relational database, REST APIs, Gemini-based AI assistance, automated tests, basic security controls, and a deployed demonstration environment.

This overview is a planning artefact for Week 1. No application code, database, API, AI integration, tests, or deployment have been produced yet.

---

## 4. Project Background

University students regularly buy a narrow set of goods related to campus life: textbooks and course materials, dormitory supplies, snacks, stationery, and a limited amount of second-hand student goods. These purchases are usually small, time-sensitive, and geographically local. Students often need the item before a class, a lab, or a move-in date, and they prefer pickup on campus rather than long-distance delivery.

Existing shopping options do not fit this setting well:

- Large commercial platforms are designed for city-wide or nationwide retail. Their catalogues, logistics, and search behaviour are not organised around campus life.
- Informal campus buying (group chats, campus forums, notice boards) is fragmented, unsearchable, and hard to track after a purchase is agreed.
- A full commercial marketplace would be too large for a university software engineering team to design, implement, test, secure, and deploy within one course.

The project therefore aims at a deliberately small campus marketplace: one university, a curated catalogue of campus-life products, a complete but simple shopping loop, and a small number of genuine AI features that help students choose and buy those products.

---

## 5. Problem Statement

Students on campus lack a single, trustworthy, easy-to-use shopping channel for campus-life goods.

Typical difficulties include:

- Finding the right textbook, dorm item, or campus snack quickly.
- Comparing similar products without reading long unstructured descriptions.
- Completing a purchase with a clear cart, checkout, and order record.
- Asking practical questions such as “what do I need for dorm move-in?” or “which stationery is suitable for this course?” without browsing the entire catalogue.

A student team cannot solve this by building a general shopping mall. The problem to be addressed is narrower: **how to provide a complete, verifiable campus shopping process, supported by real AI assistance, within a scope that a university team can finish, test, secure, and defend.**

---

## 6. Project Goal

Design, implement, test, and deploy a small AI-assisted campus marketplace that:

1. Serves university students buying campus-life products.
2. Supports a complete closed-loop shopping process from browsing to order management.
3. Integrates the Gemini API for real AI-assisted shopping help, not simulated or hard-coded answers.
4. Demonstrates professional software engineering practice: database and API design, front-end and Java back-end development, testing, security, deployment, and documented project evidence.

The first version is a course deliverable and a working demonstration system. It is not intended to replace commercial platforms or to support multi-campus, multi-vendor retail at scale.

---

## 7. Target Users

Version 1 has exactly three user roles: student shopper, campus administrator, and guest visitor.

| User role | Description | Access in Version 1 |
| --- | --- | --- |
| Student shopper | A registered university student who browses, uses ordinary product search, views products, uses AI assistance, adds items to a cart, places orders, and manages their own orders | Primary user |
| Campus administrator | A staff or student-admin account that maintains the small campus product catalogue and views orders for demonstration and operations | Secondary user |
| Guest visitor | An unauthenticated visitor who can view the public catalogue, use ordinary product search, view product details, and open student registration and login entry pages, but cannot use cart, checkout, order, or AI features that require an account | Limited public access |

Version 1 assumes a **single campus**. Users are not the general public, merchants on other campuses, or logistics companies.

---

## 8. Main User Problems

1. **Campus goods are hard to find in one place.** Students must switch between chats, forums, and large shopping apps to locate textbooks, dorm supplies, and daily campus items.
2. **Search is not campus-oriented.** Search on general platforms does not understand course names, dorm scenarios, or campus slang.
3. **Product information is tiring to compare.** Students spend time reading similar listings and still feel unsure what to buy.
4. **Informal purchases have no clear record.** After buying through a chat or campus group, students often have no order history, status, or proof of purchase.
5. **Students want quick advice, not a huge catalogue.** Common questions are practical and local: what to buy for a new dorm, which item fits a course, or whether two products are interchangeable.
6. **A full marketplace is too complex.** Payment ecosystems, merchant onboarding, returns networks, and nationwide logistics are unnecessary for a campus demonstration and are beyond a student team’s reliable delivery capacity.

---

## 9. Proposed Solution

Build a **single-campus web marketplace** with a curated product catalogue and a complete shopping loop, assisted by a small set of Gemini-powered features.

The solution is intentionally constrained:

- One campus, one catalogue, and three Version 1 user roles: student shopper, campus administrator, and guest visitor.
- Products limited to campus-life categories: textbooks and course materials, dormitory essentials, stationery, campus snacks, and a small second-hand zone.
- Fulfilment limited to **campus pickup** (for example, a campus service point or dorm collection window). No courier network.
- Checkout uses a **simulated campus payment** flow sufficient to complete the order loop for assessment. Real bank or third-party payment integration is out of scope for Version 1.
- AI is used only where it clearly helps campus shopping: the **Campus Shopping Assistant** (primary), natural-language product search, and product explanation and light comparison, all grounded in the local catalogue.

The system will be implemented as a Java back-end service with a React + TypeScript front end, a relational database, documented APIs, tests, security controls, and a deployed demo.

---

## 10. Main Features

The following features are **planned for the completed project**. They are not implemented in Week 1.

### 10.1 Account and access

- Student registration and login. Unauthenticated visitors may open the student registration and login entry pages; this does not grant guest visitors student shopping privileges.
- Role distinction between student shopper and campus administrator.
- Session or token-based authentication for protected actions.
- Guest browsing of public product pages, ordinary product search, and product details.

### 10.2 Basic pages and components

- Home / campus catalogue landing page.
- Product list and category pages.
- Product search results page.
- Product detail page.
- Shopping cart page.
- Checkout page.
- Order list and order detail pages.
- Account / profile page (minimal).
- Administrator product and order management pages.
- Shared UI components such as header, navigation, product card, cart summary, and form controls.

### 10.3 Closed-loop shopping process

The Version 1 closed shopping loop is:

**Browse/Search → Product Details → Add to Cart → Checkout → Simulated Payment → Order → Order Management**

- Browse products by campus category.
- Ordinary product search (guest visitors and student shoppers). Natural-language product search may assist signed-in students.
- View product details.
- Add to cart, update quantity, and remove items.
- Checkout: the student reviews the cart, enters checkout, and the system creates a **PENDING** (unpaid) order with a campus pickup point.
- Simulated Payment: the student completes simulated campus payment; the PENDING order becomes a paid/confirmed order. This is not a real payment gateway.
- Order management: view and manage personal orders.

### 10.4 Catalogue and administration

- A small, curated catalogue of campus-life products.
- Administrator create / update / hide product records.
- Administrator view of orders for demonstration and operations.

### 10.5 Engineering requirements (planned, not yet delivered)

- Relational database design and persistence.
- REST APIs. Detailed API endpoint, request/response payload, and error-contract design will be completed during the detailed system design/development stage.
- Automated tests for core back-end and critical front-end behaviour.
- Deployment of a working demonstration environment.
- Basic security controls (authentication, authorisation, input validation, protection of secrets, HTTPS in deployment).
- Project evidence: design documents, screenshots, test records, API samples, and deployment evidence.
- Final training report and preparation for individual defense.

---

## 11. AI Features Using Gemini

AI features will use the **Gemini API** with real model calls. Fake AI, locally hard-coded Q&A, or pre-written “assistant” replies that never call a model are not acceptable for this project.

All AI features below are **planned**. No Gemini integration exists yet.

Version 1 has three planned AI capabilities:

1. **Campus Shopping Assistant** — primary AI feature
2. **Natural-Language Product Search**
3. **Product Explanation and Light Comparison**

### 11.1 Campus Shopping Assistant (primary AI feature)

A signed-in student can ask natural-language questions about campus shopping, such as:

- “What do I need for dorm move-in?”
- “I have a programming lab next week. What stationery should I buy?”
- “Find a cheaper alternative to this textbook in the campus catalogue.”

The Campus Shopping Assistant must be grounded in **this project’s product catalogue**, not in the open internet. The back end will send a controlled prompt plus relevant product data to Gemini and return an answer that can point to actual products in the system.

### 11.2 Natural-Language Product Search

Students can search with ordinary sentences, not only exact product names. Example: “quiet snack for late-night dorm study”. The system will use Gemini to interpret the query into campus categories, constraints, and keywords, then retrieve matching products from the database.

### 11.3 Product Explanation and Light Comparison

On a product detail page, a student may request:

- a short explanation of what the product is for in a campus context;
- a comparison against one or two similar catalogue items.

Gemini will generate the explanation from product fields supplied by the back end. It will not invent products that are not in the catalogue.

### 11.4 AI design constraints

To keep the AI work real, small, and assessable:

- AI is an assistant around the shopping loop, not a replacement for browsing, cart, or checkout.
- Prompts and catalogue context will be assembled on the **Java back end**, so API keys are not exposed in the browser.
- If Gemini is unavailable, the shopping loop must still work; the UI will show a clear AI-service error rather than fake results.
- Version 1 will not include image generation, voice shopping, open-ended chat about non-campus topics, or fully automatic ordering by the model.

---

## 12. Core Shopping Process

The Version 1 closed shopping loop is:

**Browse/Search → Product Details → Add to Cart → Checkout → Simulated Payment → Order → Order Management**

Simulated Payment is a stage within checkout. Fulfilment is campus pickup only. There is no courier delivery.

1. **Browse/Search**
   The student or guest visitor opens the campus marketplace and views featured items and campus categories (textbooks, dorm essentials, stationery, snacks, second-hand). Guest visitors and student shoppers may use **ordinary product search**. Signed-in students may also use **natural-language product search**.

2. **Product Details**
   The user opens a product page (price, stock, campus pickup notes, description). Optional Product Explanation and Light Comparison may be requested here by a signed-in student.

3. **Add to Cart**
   The signed-in student adds one or more in-stock items, then reviews, updates, or removes cart lines. Ordering more than available stock is not allowed.

4. **Checkout**
   The signed-in student confirms items, chooses a campus pickup point, optionally leaves a remark, and the system creates a **PENDING** (unpaid) order.

5. **Simulated Payment**
   The student completes simulated campus payment. This is not a real payment gateway. On success, the PENDING order becomes a paid/confirmed order, and the ordered quantity is deducted from available stock. If the order is cancelled while still PENDING/unpaid, reserved/held quantity is released and does not cause permanent stock loss.

6. **Order**
   The paid/confirmed order exists as a campus-pickup order in the system.

7. **Order Management**
   The student sees order status and history, can cancel an eligible PENDING/unpaid order, and can mark an order as received after pickup. The administrator can update status for demonstration (for example, mark an order as ready for pickup).

This loop is the assessment backbone. AI features may assist Browse/Search and Product Details; they do not skip Add to Cart, Checkout, Simulated Payment, Order, or Order Management.

---

## 13. Planned Technology Stack

The stack below is the **intended** stack for later weeks. Week 1 does not install, configure, or implement it. React + TypeScript is locked for Version 1; exact library versions remain to be chosen during implementation.

| Layer | Planned choice | Reason |
| --- | --- | --- |
| Front end | React + TypeScript, plus a standard UI library (library not locked) | Locked Week 1 front-end decision; sufficient for the required pages and components |
| Back end | Java 17+, Spring Boot | Matches the Java back-end assessment requirement |
| API style | REST JSON APIs | Clear to document, test, and demonstrate |
| Database | MySQL | Suitable relational store for users, products, carts, and orders |
| Persistence | Spring Data JPA | Standard, teachable mapping from Java to MySQL |
| Authentication | JWT or server session, to be decided in detailed design | Protects cart, checkout, orders, admin, and AI endpoints |
| AI | Gemini API, called from the Java back end | Real AI assistance without exposing the API key on the client |
| Testing | JUnit for back-end service/API tests; front-end component or end-to-end tests for critical pages | Satisfies the testing requirement with a realistic student-team workload |
| Build and run | Maven (back end), npm (front end) | Conventional tooling |
| Deployment | Docker images plus one cloud or campus-accessible host (final host to be chosen later) | Makes deployment evidence reproducible |
| Security baseline | HTTPS in deployment, password hashing, role checks, input validation, secrets kept in environment variables | Covers the security requirement without over-building |

---

## 14. Project Scope

### In scope for Version 1

- One university campus and one curated catalogue.
- Three Version 1 user roles: student shopper, campus administrator, and guest visitor.
- The closed shopping loop listed in Section 12: Browse/Search → Product Details → Add to Cart → Checkout → Simulated Payment → Order → Order Management.
- The Gemini features listed in Section 11.
- Java back end, React + TypeScript front end, MySQL database, and REST APIs.
- Automated tests for core business paths.
- Basic security for accounts, orders, and secrets.
- Deployment of a demonstrable environment.
- Documentation, training report, and defense evidence.

### Explicitly small by design

- Catalogue size: tens of products, not thousands.
- Categories: campus life only.
- Fulfilment: campus pickup only.
- Payment: simulated campus payment, not a production payment gateway.
- AI: three focused Gemini features, not a general chatbot platform.

---

## 15. Features Intentionally Excluded from the First Version

The following are **out of scope** for Version 1. They are excluded to keep the project completable and campus-specific.

- Multi-campus operation, franchise, or platform-for-many-universities.
- Open merchant onboarding or a Taobao-style store-in-store model.
- Nationwide or city-wide courier logistics, live map tracking, or third-party shipping APIs.
- Real WeChat Pay, Alipay, bank card, or other production payment gateways.
- Complex after-sales: returns warehouse, refund orchestration, dispute tribunal, invoice tax engine.
- Social features: live chat between buyers, reviews with media feeds, followers, or community posts.
- Recommendation advertising, membership growth hacking, or coupon campaign engines.
- Native iOS / Android applications.
- Image generation, voice assistants, or multimodal Gemini features beyond text (unless a later week proves a small, necessary exception).
- Automatic AI ordering, AI price setting, or unattended catalogue generation.
- High-availability clusters, microservices, message queues, or big-data analytics.
- Full ERP, inventory forecasting, or supplier management.

These exclusions are not future promises. They are boundaries for the assessed first version.

---

## 16. Expected Final Deliverables

The following are **expected at the end of the project**, not in Week 1.

### 16.1 Running software

- A deployed web application implementing the campus marketplace and the closed shopping loop.
- Java back-end services and REST APIs.
- React + TypeScript front-end pages and reusable components (not implemented in Week 1).
- MySQL database with the designed schema and seed campus product data.
- Working Gemini-assisted features with verifiable API usage (not mocked answers in the final demonstration).

### 16.2 Design and engineering artefacts

- Project overview (this document).
- Requirements and scope records.
- Database design (conceptual/logical model and schema).
- API design. Detailed API endpoint, request/response payload, and error-contract design will be completed during the detailed system design/development stage.
- Security notes (authentication, authorisation, validation, secret handling).
- Test plan and test evidence.
- Deployment notes and evidence of a running environment.

### 16.3 Assessment evidence

- Screenshots or recordings of browsing, search, details, cart, checkout, and order management.
- Evidence of real Gemini calls (for example, request/response samples with secrets removed).
- Test execution records.
- Source repository history showing incremental work rather than a single dump of finished code.

### 16.4 Course documents and defense

- Final training report.
- Individual defense materials covering each member’s contribution, design decisions, AI integration, testing, security, and limitations.

### 16.5 Week 1 boundary

Week 1 produces planning documents only. It does **not** produce application source code, a database, running APIs, Gemini integration, tests, or deployment. React + TypeScript is the intended front end; it has not been implemented.

---

## Document control

| Item | Value |
| --- | --- |
| Document | `docs/01_Project_Overview.md` |
| Canonical path | `docs/01_Project_Overview.md` (single copy; no nested duplicate) |
| Week | 1 — project planning foundation |
| Related later documents (planned) | Requirements specification, system modules, system design, database design, API design (detailed endpoints during the detailed system design/development stage), test plan, security plan, deployment plan, weekly progress records |
| Implementation claim | None. All features, stack choices, and deliverables in this file are planned. |
