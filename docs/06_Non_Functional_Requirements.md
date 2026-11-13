# Non-Functional Requirements

**AI-Assisted Campus Marketplace / AI智能校园生活商城**

---

## Document Information

| Item | Value |
| --- | --- |
| Project name | AI-Assisted Campus Marketplace |
| Chinese project name | AI智能校园生活商城 |
| Document name | Non-Functional Requirements |
| File | `docs/06_Non_Functional_Requirements.md` |
| Version | 0.1 |
| Status | Week 1 Planning |
| Source documents | `docs/01_Project_Overview.md`, `docs/02_Requirements_Specification.md`, `docs/03_User_Roles.md`, `docs/04_Functional_Requirements.md`, `docs/05_AI_Requirements.md` |
| Implementation status | Not started. These are planned non-functional requirements only. |

**Purpose**

This document records realistic Version 1 non-functional requirements for a single-campus university project. Identifiers **NFR-001** to **NFR-009** are the same identifiers used in `docs/02_Requirements_Specification.md`. Additional identifiers in this file only cover topics the source documents already constrain but did not number separately.

This document does not add enterprise infrastructure. Version 1 does not require microservices, Kubernetes, distributed systems, high-availability clusters, message queues, or multi-region operations.

**Priority levels** (unchanged):

| Priority | Meaning |
| --- | --- |
| P0 | Essential for the closed shopping loop, or for security without which the loop cannot be assessed safely |
| P1 | Important supporting functionality |
| P2 | Planned AI / supporting enhancement |

Every requirement below is **planned**. None is claimed as implemented.

---

## 1. Usability

### NFR-001 Basic pages and shared components

| Field | Content |
| --- | --- |
| ID | NFR-001 |
| Requirement | The web application shall provide the basic pages and shared components needed for campus shopping: home/catalogue, product list and category pages, search results, product detail, cart, checkout, order list and detail, minimal profile, and administrator product and order pages, with shared elements such as header, navigation, product card, cart summary, and form controls. |
| Rationale | The project overview and requirements specification require these pages so a student can complete the closed shopping loop and an administrator can maintain the small catalogue. |
| Priority | P1 |
| Future verification | Inspect the completed application against the page/component list. Confirm a guest, a signed-in student, and a campus administrator can reach the pages allowed for their role. |

Usability is scoped to a small campus demonstration, not to a commercial design system or accessibility certification programme. Those are not Version 1 requirements in the source documents.

---

## 2. Performance

The source documents do not define numeric latency, throughput, or concurrent-user targets. This document does not invent them.

### NFR-010 Demonstration-scale responsiveness

| Field | Content |
| --- | --- |
| ID | NFR-010 |
| Requirement | Version 1 shall remain usable as a single-campus demonstration system for a curated catalogue of tens of products. Core shopping pages and the closed loop shall be operable in a course-demonstration setting without specialised performance infrastructure. |
| Rationale | The project is intentionally small: one campus, tens of products, one demonstration environment. Enterprise performance SLAs, CDNs, caching clusters, and load-balancer farms are out of scope. |
| Priority | P1 |
| Future verification | Complete the closed shopping loop on the deployed demonstration environment during a normal course demonstration. No production load test, soak test, or capacity-planning suite is required for Version 1. |

Exact page-load times, API latency budgets, and concurrent-user numbers remain **to be finalized during detailed design** if the team later needs them for testing. They are not added here as invented SLAs.

---

## 3. Reliability

### NFR-002 Shopping loop continues when Gemini is unavailable

| Field | Content |
| --- | --- |
| ID | NFR-002 |
| Requirement | If Gemini is unavailable, browsing, ordinary product search, product details, cart, checkout, simulated campus payment, and order management shall continue to work. The user interface shall show a clear AI-service error rather than fake AI results. |
| Rationale | AI assists the shopping loop; it does not replace it. Assessment of the closed loop must not depend on Gemini availability. |
| Priority | P0 |
| Future verification | Disable or block Gemini in a test configuration, then complete browse → details → cart → simulated checkout → order view. Confirm an AI-service error is shown for AI features and that no hard-coded or invented AI answer is substituted. |

Version 1 is not required to provide clustered failover, multi-region redundancy, or a defined uptime percentage.

---

## 4. Security

### NFR-003 Authentication, authorisation, password hashing, and input validation

| Field | Content |
| --- | --- |
| ID | NFR-003 |
| Requirement | Protected actions shall require authentication and role-based authorisation. Passwords shall be hashed. User input shall be validated. |
| Rationale | Cart, checkout, orders, administrator functions, and account-required AI must not be open to guests or to the wrong role. |
| Priority | P0 |
| Future verification | Attempt guest access to cart, checkout, orders, and account-required AI and confirm denial. Confirm a student cannot perform administrator functions. Confirm stored passwords are hashed, not plain text. Confirm invalid input is rejected for representative forms. |

### NFR-004 Server-side secrets

| Field | Content |
| --- | --- |
| ID | NFR-004 |
| Requirement | Secrets, including Gemini API credentials, shall be kept in environment variables or equivalent server-side configuration, not in front-end code. |
| Rationale | Front-end code is visible to the browser. Gemini keys and other secrets must not be shipped to clients. |
| Priority | P0 |
| Future verification | Inspect front-end source and built assets for API keys. Confirm Gemini credentials are supplied only to the Java back end via server-side configuration. |

### NFR-005 HTTPS in deployment

| Field | Content |
| --- | --- |
| ID | NFR-005 |
| Requirement | The deployed demonstration environment shall use HTTPS. |
| Rationale | The project overview includes HTTPS as part of the security baseline for the deployed demo. |
| Priority | P1 |
| Future verification | Open the deployed demonstration URL and confirm HTTPS is used. |

### NFR-007 Gemini calls only from the Java back end

| Field | Content |
| --- | --- |
| ID | NFR-007 |
| Requirement | All Gemini API calls shall be made from the Java back end. API keys shall not be sent to or stored in the browser. The planned path is Frontend → Java/Spring Boot backend → Gemini API. |
| Rationale | Backend mediation keeps credentials off the client and keeps catalogue grounding under server control. |
| Priority | P0 |
| Future verification | Confirm the front end calls only project APIs. Confirm Gemini requests originate from the back end. Confirm no Gemini key is present in browser storage or front-end bundles. |

No additional security products (WAF, SIEM, secrets vault clusters, zero-trust mesh) are Version 1 requirements.

---

## 5. Maintainability

### NFR-008 Student-level automated tests

| Field | Content |
| --- | --- |
| ID | NFR-008 |
| Requirement | Core back-end behaviour and critical front-end paths shall be covered by automated tests at a student-project level (back-end service/API tests and selected front-end tests). |
| Rationale | Testing is an assessment requirement. The test load must stay realistic for a university team. |
| Priority | P1 |
| Future verification | Run the project’s automated tests in later weeks and keep records for the core shopping path and selected API/service cases. Full commercial coverage metrics are not required. |

Maintainability also depends on documented REST APIs (NFR-006) and a conventional planned stack (Java/Spring Boot back end, web front end, MySQL). Exact library versions remain a later design choice.

---

## 6. Scalability Boundaries

These are **limits**, not scale-out requirements.

### NFR-011 Version 1 scale envelope

| Field | Content |
| --- | --- |
| ID | NFR-011 |
| Requirement | Version 1 shall be designed for one university campus, one curated catalogue of tens of products, three user roles, campus pickup only, simulated campus payment, and one demonstrable deployment environment. It shall not be designed for multi-campus operation, thousands of products, open merchant onboarding, production payment volume, or horizontally scaled infrastructure. |
| Rationale | The project overview and scope documents make Version 1 intentionally small so a student team can finish, test, secure, and defend it. |
| Priority | P1 |
| Future verification | Check the implemented system against this envelope: single campus, small catalogue, one demo deployment. Confirm that microservices, Kubernetes, message queues, and multi-region clusters were not introduced as Version 1 requirements. |

Out of scope for scalability: high-availability clusters, microservices, message queues, big-data analytics, and multi-campus platforms.

---

## 7. API / Backend Separation

### NFR-006 Documented REST JSON APIs on a Java back end

| Field | Content |
| --- | --- |
| ID | NFR-006 |
| Requirement | The system shall expose documented REST JSON APIs from a Java back end. The front end shall call these APIs rather than embedding business rules that belong on the server, including Gemini prompt assembly and catalogue-grounded AI calls. |
| Rationale | Assessment requires a Java back end, documented APIs, and a separate web front end. Server-side business rules protect orders, roles, and Gemini credentials. |
| Priority | P0 |
| Future verification | Review API documentation and confirm the front end uses project REST APIs for catalogue, cart, checkout, orders, administrator functions, and AI requests. Confirm Gemini is not called from the browser. |

The planned persistence approach is MySQL with Spring Data JPA. That stack is intended, not implemented, in Week 1.

---

## 8. AI Reliability

AI reliability requirements already defined in the source documents:

| ID | Requirement | Priority |
| --- | --- | --- |
| NFR-002 | If Gemini is unavailable, the shopping loop still works; show a clear AI-service error, not fake results. | P0 |
| NFR-007 | Gemini calls only from the Java back end. | P0 |
| FR-033 | Gemini credentials remain on the back end. | P0 |
| FR-032 / FR-016 / FR-037 | AI output must not invent catalogue products. | P2 |
| FR-034 | Real Gemini API calls; no fake AI for the completed demonstration. | P2 |

### NFR-002 and related AI reliability (summary)

| Field | Content |
| --- | --- |
| ID | NFR-002 (primary), with FR-033, FR-034, NFR-007 |
| Requirement | The three planned AI capabilities may fail without stopping browse, ordinary product search, cart, checkout, simulated payment, or order management. Failed AI shall not be replaced by hard-coded answers. Successful AI paths, when implemented later, shall use real Gemini calls, remain catalogue-grounded, and keep credentials on the back end. |
| Rationale | The Campus Shopping Assistant is the primary AI feature, but the closed shopping loop is the assessment backbone. |
| Priority | P0 for failure isolation and credential protection; P2 for the AI capabilities themselves |
| Future verification | Run the shopping loop with Gemini disabled. Later, when AI is implemented, verify real Gemini calls (with secrets removed from evidence) and catalogue-grounded answers. |

No AI high-availability replica, model fallback farm, or multi-provider routing is required.

---

## 9. Data Validation

### NFR-003 (validation portion) Input must be validated

| Field | Content |
| --- | --- |
| ID | NFR-003 |
| Requirement | User input shall be validated, including public forms, authenticated shopping actions, administrator product/order updates, and AI questions or natural-language search sentences. Invalid input shall not complete the requested action. |
| Rationale | The security baseline in the project overview and requirements specification includes input validation. AI inputs use the same rule; this document does not add a separate AI-security platform. |
| Priority | P0 |
| Future verification | Submit representative invalid or empty input for registration/login (when implemented), cart quantity, checkout, administrator product fields, and AI text fields. Confirm the action is rejected. Exact validation rules and message text remain detailed design. |

A calculated cart total is still **not** specified as a functional requirement. Validation of such a total is not added here.

---

## 10. Authentication and Authorization

### NFR-003 / FR-005 / FR-006 Role-based access to restricted functions

| Field | Content |
| --- | --- |
| ID | NFR-003, FR-005, FR-006 |
| Requirement | Unauthorized users must not access restricted functions. Guest visitors may view the public catalogue, use ordinary product search, view public product details, and open student registration and login entry pages. Cart, checkout, order management, administrator functions, and AI features that require an account shall be available only to authenticated users with the appropriate role. The system shall distinguish the student shopper role from the campus administrator role. |
| Rationale | `docs/03_User_Roles.md` and the requirements specification already define these boundaries. Students manage only their own orders. Guests cannot use account-required AI. |
| Priority | P0 |
| Future verification | For each restricted function, attempt access as guest, student shopper, and campus administrator. Confirm only the allowed role succeeds. Confirm a student cannot create/update/hide products or administer orders. |

**Authentication method:** the source documents allow session or token-based authentication. The exact mechanism remains **to be finalized during detailed design**. This document does not choose JWT or server session.

**Passwords** shall be hashed (NFR-003). How a campus administrator account is provisioned remains **to be finalized during detailed design**.

Permissions marked “to be finalized” in `docs/03_User_Roles.md` (for example, administrator use of student shopping or AI functions) are not resolved here. Guest ordinary product search and guest access to registration/login entry pages **are** resolved: they are allowed.

---

## 11. Deployment

### NFR-009 Demonstrable deployment environment

| Field | Content |
| --- | --- |
| ID | NFR-009 |
| Requirement | The completed project shall be deployable as a demonstrable environment. The planned approach is Docker images plus one cloud or campus-accessible host. Exact host selection is deferred to later design. |
| Rationale | Deployment is an assessment requirement. One reproducible demonstration environment is sufficient for Version 1. |
| Priority | P1 |
| Future verification | Deploy the application to the chosen demonstration host and complete the shopping loop there. Keep deployment notes and evidence. |

### NFR-005 HTTPS on the deployed demonstration environment

See Section 4. Verification: the public demonstration URL uses HTTPS.

Version 1 deployment does not require Kubernetes, service meshes, multi-node clusters, or blue-green infrastructure.

---

## 12. Error Handling

### NFR-002 AI-service errors

| Field | Content |
| --- | --- |
| ID | NFR-002 |
| Requirement | When Gemini is unavailable or an AI capability cannot complete, the UI shall show a clear AI-service error. The system shall not show fake AI results, invented products, or hard-coded assistant replies in place of a failure. The closed shopping loop shall remain usable. |
| Rationale | Clear failure is required so assessment evidence is honest and so shopping is not blocked by AI outage. |
| Priority | P0 |
| Future verification | Trigger Gemini unavailability and confirm the error is visible on the AI path while cart/checkout/orders still work. |

### NFR-012 Authorization and validation failures

| Field | Content |
| --- | --- |
| ID | NFR-012 |
| Requirement | If a user is not allowed to perform an action, or submitted input fails validation, the requested action shall not complete. Version 1 shall not require a centralised enterprise error platform. Exact user-facing message catalogues, logging format, and error codes remain **to be finalized during detailed design**. |
| Rationale | Restricted functions and validated input are already required. A full observability stack is not. |
| Priority | P1 |
| Future verification | Attempt unauthorized actions and invalid input; confirm the action does not succeed. Do not treat an unimplemented message catalogue as a failed Week 1 requirement. |

Error handling shall not leak Gemini credentials or other secrets into the front end (NFR-004, NFR-007, FR-033).

---

## Traceability Summary

| ID | Area | Priority | Source alignment |
| --- | --- | --- | --- |
| NFR-001 | Usability | P1 | Requirements specification Section 6 |
| NFR-010 | Performance (demonstration scale) | P1 | Overview: small campus catalogue; no numeric SLA invented |
| NFR-002 | Reliability / AI failure isolation / AI error handling | P0 | Requirements specification; AI requirements |
| NFR-003 | Security, validation, authentication/authorisation | P0 | Overview security baseline; user roles |
| NFR-004 | Secret storage | P0 | Overview; AI requirements |
| NFR-005 | HTTPS in deployment | P1 | Overview security baseline |
| NFR-007 | Backend-only Gemini calls | P0 | Overview; AI integration boundary |
| NFR-008 | Maintainability / tests | P1 | Overview testing requirement |
| NFR-011 | Scalability boundaries | P1 | Overview / scope exclusions |
| NFR-006 | API / back-end separation | P0 | Overview Java back end and REST APIs |
| NFR-009 | Deployment | P1 | Overview deployment plan |
| NFR-012 | Non-AI error handling (action does not complete) | P1 | Derived from NFR-003 / FR-006; no enterprise error platform |

---

## Week 1 Planning Boundary

This document defines **planned non-functional requirements only**.

- Implementation has not started.
- No code, configuration, tests, HTTPS endpoint, Docker image, or Gemini integration is claimed as completed.
- Gemini credentials must remain on the backend (planned; not implemented).
- Unauthorized users must not access restricted functions (planned; not implemented).
- Input must be validated (planned; not implemented).
- AI failure must not stop the normal shopping process (planned; not implemented).
- The application should remain maintainable through documented APIs, a conventional stack, and student-level tests (planned; not implemented).
- Numeric performance SLAs, Kubernetes, microservices, distributed systems, and other enterprise infrastructure are not Version 1 requirements.

Design, implementation, and verification of these NFRs belong to later weeks.

---

## Document Status

| Item | Value |
| --- | --- |
| Artifact type | Week 1 planning artifact |
| Document version | 0.1 |
| Implementation | Not started |
| Testing / deployment | Not started |
| Source of requirements | Existing project documents; no enterprise scope added |

This Non-Functional Requirements document is a Week 1 planning artifact. Implementation has not yet started.
