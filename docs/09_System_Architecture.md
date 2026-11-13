# System Architecture

**AI-Assisted Campus Marketplace / AI智能校园生活商城**

---

## Document Information

| Item | Value |
| --- | --- |
| Project name | AI-Assisted Campus Marketplace |
| Chinese project name | AI智能校园生活商城 |
| Document name | System Architecture |
| File | `docs/09_System_Architecture.md` |
| Version | 0.1 |
| Status | Week 1 Planning / design |
| Source documents | `docs/01_Project_Overview.md` through `docs/08_Technology_Stack.md`, `docs/07_System_Modules.md`, `docs/10_Database_Design.md` |
| Implementation status | Not started. This architecture is planned, not implemented. |

**Purpose**

This document describes the intended Version 1 system architecture. It does not create application code, Docker files, APIs, or database tables, and it does not claim that any layer is running.

---

## 1. Architecture Overview

Version 1 is a **single-campus web application** with a React front end, a Java/Spring Boot back end, a MySQL database, and backend-mediated calls to the Google Gemini API.

Planned high-level structure:

```mermaid
flowchart TD
    User["User<br/>Guest visitor / Student shopper / Campus administrator"]
    React["React + TypeScript Frontend"]
    REST["REST API"]
    Boot["Java / Spring Boot Backend"]
    MySQL["MySQL Database"]
    Gemini["Google Gemini API"]

    User --> React
    React --> REST
    REST --> Boot
    Boot --> MySQL
    Boot --> Gemini
```

Text form of the same structure:

```
User
  → React + TypeScript Frontend
      → REST API
          → Java / Spring Boot Backend
              → MySQL Database

Java / Spring Boot Backend
  → Gemini API
```

The front end never calls MySQL or Gemini directly. **Gemini credentials stay on the backend.**

---

## 2. Architectural Style

| Decision | Choice |
| --- | --- |
| Style | Layered client–server system |
| Front end | Single React + TypeScript web application |
| Back end | **One** Java/Spring Boot application |
| Integration | REST JSON APIs |
| Persistence | One MySQL database |
| AI | External Gemini API, called only from Spring Boot |

This is **not** a microservice architecture. Version 1 does not split catalogue, cart, order, or AI into separately deployed services. Microservices, Kubernetes, message queues, and distributed-system patterns are out of scope unless a later approved document requires them. None currently does.

The style matches a university project: few moving parts, clear layers, and a closed shopping loop that can be demonstrated on one Docker-based host later.

---

## 3. Frontend Layer

| Item | Planned design |
| --- | --- |
| Technology | React + TypeScript |
| Responsibility | Render Version 1 pages and shared components; send user actions to the project REST API; display API and AI-service results or errors |
| Planned pages | Home/catalogue, product list and category, search results, product detail, cart, checkout, order list and detail, minimal profile, administrator product and order pages |
| Planned shared components | Header, navigation, product card, cart summary, form controls |
| Does not do | Direct MySQL access; direct Gemini calls; storing Gemini credentials; skipping checkout by ordering through the UI alone |

Actors use this layer according to `docs/03_User_Roles.md`:

- **Guest visitor:** public catalogue, ordinary product search, and product details; may open student registration and login entry pages. No cart, checkout, orders, or account-required AI.
- **Student shopper:** shopping loop and the three planned AI capabilities, after authentication.
- **Campus administrator:** product create/update/hide and order view/status update. Administrator use of student shopping or AI screens remains **to be finalized during detailed design**.

The front end talks **only** to the REST API layer.

---

## 4. REST API Layer

| Item | Planned design |
| --- | --- |
| Style | REST, JSON bodies |
| Hosted by | The same Spring Boot application (not a separate API gateway product) |
| Responsibility | Expose documented HTTP endpoints for catalogue, ordinary product search, product details, cart, checkout, orders, administrator functions, and AI requests that the front end is allowed to make to **this project** |
| Responsibility not included | Public proxying of the Gemini API; exposing API keys |

Logical API groups (paths and payloads are **not** designed in this document):

| Group | Typical consumers |
| --- | --- |
| Public catalogue / product details / ordinary product search | Guest visitor, student shopper |
| Ordinary product search | Guest visitor, student shopper |
| Account / session | Unauthenticated visitors may open registration/login entry pages; student shopper after authentication; administrator authentication method of provisioning still to be finalized |
| Cart, checkout, own orders | Student shopper |
| Administrator catalogue and orders | Campus administrator |
| AI assistant, natural-language search, explanation/comparison | Signed-in student shopper |

NFR-006: the front end calls these APIs rather than embedding server-side business rules.

---

## 5. Backend / Application Layer

| Item | Planned design |
| --- | --- |
| Technology | Java + Spring Boot |
| Shape | One application process |
| Responsibility | Authentication/authorisation checks, input validation, catalogue and order business rules, simulated campus payment step, campus-pickup order creation, administrator operations, assembling catalogue context for Gemini, calling Gemini, mapping AI output back to API responses |
| Persistence access | MySQL (planned via Spring Data JPA) |
| External I/O | Google Gemini API only, for the three planned AI capabilities |

The Version 1 **module catalogue** is `docs/07_System_Modules.md`. Logical modules inside the **same** Spring Boot application (not separate deployables) are:

1. User and Authentication
2. Product Catalogue
3. Product Search (ordinary product search)
4. Shopping Cart
5. Checkout and Orders
6. Administrator Management
7. AI Shopping Assistant (Campus Shopping Assistant — primary)
8. AI Natural-Language Search
9. AI Product Explanation
10. Common / API Infrastructure

Maven is the planned build tool. Exact package structure is left to later implementation. Detailed API endpoint, request/response payload, and error-contract design will be completed during the detailed system design/development stage.

---

## 6. Database Layer

| Item | Planned design |
| --- | --- |
| Technology | MySQL |
| Responsibility | Durable storage for users/roles, campus catalogue products, carts, and orders |
| Consumers | Spring Boot only |
| Schema | Designed in `docs/10_Database_Design.md` but **not yet implemented**. This architecture document does not leave schema design as an open Week 1 gap. |
| Module catalogue | `docs/07_System_Modules.md` |

The database does not call Gemini. Gemini does not write products into MySQL. Catalogue grounding means Spring Boot **reads** relevant product records and sends those fields to Gemini.

Version 1 scale envelope (NFR-011): one campus, tens of products, one database. No separate search cluster or cache tier is part of this architecture.

---

## 7. AI Integration Layer

This is a **logical** layer inside Spring Boot, not a second service.

Three planned capabilities:

1. **Campus Shopping Assistant** — primary
2. **Natural-Language Product Search**
3. **Product Explanation and Light Comparison**

Planned AI integration:

```
Java / Spring Boot Backend
        ↓
   Catalogue context from MySQL
        ↓
   Google Gemini API
        ↓
   Spring Boot interprets / filters result
        ↓
   REST response to React
```

Rules already fixed in AI requirements:

- Real Gemini calls for the completed project; no fake AI.
- Catalogue-grounded responses; no fabricated products.
- Gemini credentials stay on the backend (environment variables or equivalent).
- Front end must not call Gemini and must not contain the API key.
- AI does not place orders or skip cart/checkout/order management.

---

## 8. Authentication and Authorization Boundary

Planning only. Authentication is not implemented.

```
Public (guest visitor)
  Catalogue landing, category/list, ordinary product search, product details
  Student registration and login entry pages (no student shopping privileges)

Authenticated, student shopper role
  Cart, checkout, Simulated Payment, own orders, minimal profile,
  Campus Shopping Assistant, natural-language product search,
  Product Explanation and Light Comparison

Authenticated, campus administrator role
  Create / update / hide products
  View orders; update order status for demonstration
```

| Boundary | Planned rule |
| --- | --- |
| Guest visitor | No cart, checkout, orders, or account-required AI |
| Student shopper | No administrator catalogue or order-admin functions |
| Campus administrator | Named admin functions only; shopping/AI access **to be finalized during detailed design** |
| Mechanism | Session or token; **not chosen** in this architecture |
| Password storage | Hashed, when implemented |

The REST API is the enforcement point. The React UI must hide or disable actions the role cannot use, but **authorisation is decided on the back end**.

---

## 9. Data Flow

Minimum required path:

```
User → React → REST API → Spring Boot → MySQL
```

```mermaid
sequenceDiagram
    actor User
    participant React as React Frontend
    participant API as REST API
    participant Boot as Spring Boot
    participant DB as MySQL

    User->>React: Browse, search, cart, checkout, orders
    React->>API: JSON request
    API->>Boot: Authenticate / authorise / validate
    Boot->>DB: Read or write
    DB-->>Boot: Data
    Boot-->>API: JSON result or error
    API-->>React: JSON result or error
    React-->>User: Page update
```

Gemini is not on this path for ordinary browse, cart, checkout, or order management.

---

## 10. Core Shopping Flow

Central Version 1 loop:

**Browse/Search → Product Details → Add to Cart → Checkout → Simulated Payment → Order → Order Management**

```mermaid
flowchart LR
    A[Browse/Search] --> B[Product Details]
    B --> C[Add to Cart]
    C --> D[Checkout]
    D --> E[Simulated Campus Payment]
    E --> F[Campus Pickup Order]
    F --> G[Order Management]
```

| Step | Layers involved | AI? |
| --- | --- | --- |
| Browse/Search | React → REST → Spring Boot → MySQL | Ordinary product search: no. Natural-language product search: optional yes |
| Product Details | React → REST → Spring Boot → MySQL | Optional Product Explanation and Light Comparison |
| Add to Cart | React → REST → Spring Boot → MySQL | No |
| Checkout | React → REST → Spring Boot → MySQL | Creates PENDING unpaid order. No |
| Simulated Payment | React → REST → Spring Boot → MySQL | Not a real gateway. On success: CONFIRMED + stock deducted. No |
| Order / Order Management | React → REST → Spring Boot → MySQL | No |

Simulated campus payment is **not** a real payment gateway and is not a third-party payment architecture.

If Gemini is down, the loop still uses the non-AI path.

---

## 11. AI Data Flow

Minimum required AI path:

```
User
  → React
      → Spring Boot
          → Catalogue Context
              → Gemini
                  → Spring Boot
                      → React
```

```mermaid
sequenceDiagram
    actor User
    participant React as React Frontend
    participant Boot as Spring Boot
    participant DB as MySQL
    participant Gemini as Gemini API

    User->>React: AI question, NL search, or explain/compare
    React->>Boot: Project REST request (no Gemini key)
    Boot->>Boot: Authenticate student; validate input
    Boot->>DB: Load relevant catalogue records
    DB-->>Boot: Product fields
    Boot->>Gemini: Controlled prompt + catalogue context
    Note over Boot,Gemini: API key stays on the backend
    Gemini-->>Boot: Model response
    Boot->>Boot: Do not accept invented products
    Boot-->>React: Grounded result or AI-service error
    React-->>User: Answer, product list, or error
```

| Capability | Extra notes |
| --- | --- |
| Campus shopping assistant (primary) | Signed-in student asks a campus shopping question; Spring Boot attaches relevant catalogue data. |
| Natural-language product search | Gemini interprets the sentence; Spring Boot retrieves matching rows from MySQL. |
| Product explanation and light comparison | Product fields from MySQL; comparison limited to one or two catalogue items. |

Guest visitors are not on this flow. Administrator AI access is not designed in this document.

---

## 12. Error and Failure Handling

Planned behaviour (not implemented):

| Failure | Architectural response |
| --- | --- |
| Gemini unavailable or AI call fails | Spring Boot returns a clear AI-service error to React. No fake AI, hard-coded Q&A, or invented products. Browse, ordinary product search, cart, checkout, simulated payment, and orders still use MySQL. |
| Validation failure | Requested action does not complete (NFR-012). Exact message catalogue later. |
| Unauthorised / unauthenticated access | REST API rejects the action. Guest cannot complete cart, checkout, orders, or account-required AI. |
| Ordinary MySQL or application error on the shopping path | Later design will define user-visible handling. Version 1 does not add an enterprise error platform. |

Secrets, including the Gemini key, must not appear in front-end error messages.

---

## 13. Security Boundaries

```
┌─────────────────────────────────────────────┐
│ Browser                                      │
│  React UI  |  no Gemini key  |  no DB creds  │
└─────────────────────┬───────────────────────┘
                      │ HTTPS in deployment
                      │ REST JSON
┌─────────────────────▼───────────────────────┐
│ Spring Boot                                  │
│  AuthN/AuthZ  |  validation  |  business     │
│  Gemini key (env / server-side only)         │
└───────────┬─────────────────────┬───────────┘
            │                     │
            ▼                     ▼
        MySQL                 Gemini API
```

| Boundary | Rule |
| --- | --- |
| Browser ↔ backend | HTTPS on the deployed demo (NFR-005). Front end holds no Gemini key and no MySQL credential. |
| Backend ↔ Gemini | Server-side credentials only (FR-033, NFR-004, NFR-007). |
| Backend ↔ MySQL | Only Spring Boot connects. |
| Role boundary | Enforced in Spring Boot, not only in React. |
| AI output boundary | Catalogue grounding; no fabricated products. |

---

## 14. Module Relationships

Logical relationships are defined in `docs/07_System_Modules.md`. All backend modules sit in one Spring Boot application.

```mermaid
flowchart TB
    subgraph FE[React Frontend]
        Pages[Pages and components]
    end

    subgraph API[REST API]
        Endpoints[HTTP JSON endpoints]
    end

    subgraph BE[Spring Boot]
        Access[User and Authentication]
        Cat[Product Catalogue]
        Search[Product Search]
        Cart[Shopping Cart]
        Checkout[Checkout and Orders]
        Admin[Administrator Management]
        AIAsst[AI Shopping Assistant]
        AINL[AI Natural-Language Search]
        AIExp[AI Product Explanation]
        Common[Common / API Infrastructure]
    end

    DB[(MySQL)]
    Gemini[Gemini API]

    Pages --> Endpoints
    Endpoints --> Common
    Common --> Access
    Common --> Cat
    Common --> Search
    Common --> Cart
    Common --> Checkout
    Common --> Admin
    Common --> AIAsst
    Common --> AINL
    Common --> AIExp

    Cat --> DB
    Search --> DB
    Cart --> DB
    Checkout --> DB
    Access --> DB
    Admin --> DB
    AIAsst --> DB
    AINL --> DB
    AIExp --> DB
    AIAsst --> Gemini
    AINL --> Gemini
    AIExp --> Gemini
```

| From | To | Relationship |
| --- | --- | --- |
| Product Catalogue | Shopping Cart | Student adds an in-stock product that exists in the catalogue |
| Shopping Cart | Checkout and Orders | Confirmed cart lines become a PENDING order, then paid/confirmed after Simulated Payment |
| Checkout and Orders | Administrator Management | Administrator may view orders and update status |
| Product Catalogue | AI modules | Product fields become Gemini catalogue context |
| Product Search | Product Catalogue | Ordinary product search without Gemini |
| AI Natural-Language Search | Product Catalogue | Gemini interprets a query, then catalogue rows are retrieved |
| User and Authentication | Restricted modules | Role checks before cart, checkout, orders, admin, and AI |

Docker packages these layers later for demonstration. Docker is deployment packaging, not an extra application module.

---

## 15. Architecture Decisions

| ID | Decision | Reason |
| --- | --- | --- |
| AD-001 | Layered client–server, not microservices | Matches Version 1 scope and NFR-011; fewer parts to test and defend |
| AD-002 | React + TypeScript as the only UI | Locked in `docs/08_Technology_Stack.md` |
| AD-003 | One Spring Boot backend exposing REST | Java assessment requirement; API/backend separation (NFR-006) |
| AD-004 | One MySQL database | Relational users, products, carts, orders; tens of products |
| AD-005 | Gemini called only from Spring Boot | Keep credentials off the browser; catalogue grounding on the server |
| AD-006 | AI is an optional path beside the shopping loop | Loop remains usable if Gemini fails (NFR-002) |
| AD-007 | Simulated payment inside checkout, not an external payment architecture | Version 1 is not a real payment system |
| AD-008 | Session vs token not chosen | Source documents leave this to detailed design |
| AD-009 | No API gateway, message bus, or extra AI platform | Would exceed a university Version 1 architecture |

---

## 16. Week 1 Design Boundary

This document is **Week 1 design/planning only**.

It does **not**:

- create application code;
- create REST controllers, React pages, or Spring Boot packages;
- create MySQL tables;
- create Docker or other deployment files;
- implement authentication;
- call Gemini;
- claim that the architecture has been implemented.

Still deferred: detailed API endpoint, request/response payload, and error-contract design (to be completed during the detailed system design/development stage); authentication mechanism (session vs token); exact package layout; Docker compose; and administrator shopping/AI permissions marked “to be finalized” in the user-roles document.

The database schema has been designed in `docs/10_Database_Design.md` but has not yet been implemented. The module catalogue is `docs/07_System_Modules.md`.

Implementation of this architecture belongs to later weeks.

---

## Document Status

| Item | Value |
| --- | --- |
| Artifact type | Week 1 planning / design artifact |
| Document version | 0.1 |
| Code / deployment / Gemini | Not implemented |
| Architecture claim | Planned only |

This System Architecture document is a Week 1 planning artifact. The architecture has not been implemented.
