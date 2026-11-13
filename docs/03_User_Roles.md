# User Roles and Permissions

**AI-Assisted Campus Marketplace / AI智能校园生活商城**

---

## 1. Document Information

| Item | Value |
| --- | --- |
| Project name | AI-Assisted Campus Marketplace |
| Chinese project name | AI智能校园生活商城 |
| Document name | User Roles and Permissions |
| File | `docs/03_User_Roles.md` |
| Version | 0.1 |
| Status | Week 1 Planning |
| Source of truth | `docs/01_Project_Overview.md` |
| Supporting context | `docs/02_Requirements_Specification.md` |
| Implementation status | Not started. This document describes planned roles and permissions only. |

**Purpose**

This document records the three Version 1 user roles and the permissions already defined in the project overview and requirements specification. It is a planning artefact for later authentication and authorisation design.

It does not implement authentication, create accounts, define database tables, or add features beyond the source documents.

---

## 2. Version 1 User Roles

Version 1 has exactly three user roles. No roles are renamed or added.

| # | Role | Overview classification |
| --- | --- | --- |
| 1 | Student shopper | Primary user |
| 2 | Campus administrator | Secondary user |
| 3 | Guest visitor | Limited public access |

Version 1 assumes a single campus. These roles do not include the general public beyond guest browsing, merchants on other campuses, or logistics companies.

---

## 3. Role Descriptions

### 3.1 Student shopper

| Item | Description |
| --- | --- |
| Who the role represents | A registered university student. |
| Main purpose | Complete the campus shopping loop and use the planned AI shopping assistance. |
| What the role needs from the system | Browse and search the campus catalogue, view product details, use AI assistance, add items to a cart, place orders through simulated campus-pickup checkout, and manage their own orders. |
| High-level access level | Authenticated primary user. |

### 3.2 Campus administrator

| Item | Description |
| --- | --- |
| Who the role represents | A staff or student-admin account. |
| Main purpose | Maintain the small campus product catalogue and support demonstration and operations through order viewing and status updates. |
| What the role needs from the system | Create, update, and hide product records; view orders; update order status for demonstration (for example, mark an order as ready for pickup). |
| High-level access level | Authenticated secondary user, limited to the administrator functions named in the source documents. |

### 3.3 Guest visitor

| Item | Description |
| --- | --- |
| Who the role represents | An unauthenticated visitor. |
| Main purpose | View public catalogue information before signing in. |
| What the role needs from the system | View the public catalogue, use ordinary product search, view product details, and open student registration and login entry pages. |
| High-level access level | Limited public access. Cannot use cart, checkout, order, or AI features that require an account. |

---

## 4. Permission Matrix

Legend:

| Mark | Meaning |
| --- | --- |
| Allowed | Explicitly supported by the project overview and/or requirements specification. |
| Not allowed | Explicitly denied by the source documents. |
| To be finalized during detailed design | The source documents do not define this permission for this role. No permission is invented here. |

| Function | Guest visitor | Student shopper | Campus administrator |
| --- | --- | --- | --- |
| View public catalogue (landing page, category/list pages) | Allowed | Allowed | To be finalized during detailed design |
| Browse products by category | Allowed | Allowed | To be finalized during detailed design |
| Ordinary product search | Allowed | Allowed | To be finalized during detailed design |
| View product details | Allowed | Allowed | To be finalized during detailed design |
| Open student registration / login entry pages | Allowed | Allowed | To be finalized during detailed design |
| Use natural-language product search | Not allowed | Allowed | To be finalized during detailed design |
| Use Campus Shopping Assistant | Not allowed | Allowed | To be finalized during detailed design |
| Use product explanation and light comparison | Not allowed | Allowed | To be finalized during detailed design |
| Add products to cart | Not allowed | Allowed | To be finalized during detailed design |
| Manage cart (view, update quantity, remove) | Not allowed | Allowed | To be finalized during detailed design |
| Checkout / Simulated Payment / Order (campus pickup, simulated campus payment) | Not allowed | Allowed | To be finalized during detailed design |
| View own orders | Not allowed | Allowed | To be finalized during detailed design |
| Cancel an eligible PENDING/unpaid order | Not allowed | Allowed | To be finalized during detailed design |
| Mark an order as received after pickup | Not allowed | Allowed | To be finalized during detailed design |
| Minimal account / profile page | Not allowed | Allowed | To be finalized during detailed design |
| Create / update / hide product records | Not allowed | Not allowed | Allowed |
| View orders for demonstration and operations | Not allowed | Not allowed | Allowed |
| Update order status for demonstration | Not allowed | Not allowed | Allowed |

Notes on cells marked for later design:

- Guest visitors **may** use ordinary product search. They may not use natural-language product search.
- Unauthenticated visitors may open student registration and login entry pages. That does not grant cart, checkout, order, or AI privileges.
- The source documents specify the three AI capabilities for a student / signed-in student. They do not define campus administrator access to those AI features. No special administrator AI capability is added.
- The source documents do not state whether a campus administrator may also use student shopping functions (public browsing, cart, checkout, or own-order management). Those permissions are not granted or denied here.

Administrator functions named above are the only administrator functions supported by the project overview and requirements specification. No other administrator functions are included.

---

## 5. Student Shopper Permissions

Planned student shopper capabilities, limited to the source documents:

- Register and log in.
- Browse the campus catalogue, including featured items and campus-life categories.
- Use ordinary product search and view search results.
- View product details (price, stock, campus pickup notes, and description).
- Use the three planned AI capabilities: Campus Shopping Assistant (primary AI feature), natural-language product search, and product explanation and light comparison.
- Add in-stock products to the cart; view the cart; update quantities; remove items. Ordering more than available stock is not allowed.
- Check out as a signed-in student: review cart, enter checkout, have a PENDING unpaid order created, then complete simulated campus payment so the order becomes paid/confirmed. This is not a real payment system. Successful payment deducts stock.
- View their own order list and order detail, with statuses at least: PENDING, CONFIRMED, ready for pickup, completed, and cancelled.
- Cancel an eligible PENDING/unpaid order (reserved/held stock is released).
- Mark an order as received after pickup.
- Use a minimal account / profile page.

Students manage only their own orders. Students shall not use campus administrator functions (product/catalogue administration or order administration).

---

## 6. Guest Visitor Permissions

A guest visitor is unauthenticated. Before authentication, a guest may:

- View the public campus catalogue, including the catalogue landing page and category/list pages.
- Use ordinary product search.
- View public product detail pages.
- Open student registration and login entry pages.

A guest visitor shall not:

- Use the shopping cart.
- Use checkout, simulated payment, or place/manage orders as a student shopper.
- View or manage orders.
- Use AI features that require an account. The three planned AI capabilities are specified for a student / signed-in student.

Opening registration/login entry pages does not give the guest student shopping privileges. After authentication, the student shopper may use student-only functions.

---

## 7. Campus Administrator Permissions

Planned campus administrator responsibilities, limited to the source documents:

- Create, update, and hide product records in the small campus catalogue.
- View orders for demonstration and operations.
- Update order status for demonstration, including marking an order as ready for pickup.

These functions require the campus administrator role. They are not available to guest visitors or student shoppers.

The following are not Version 1 administrator permissions in the source documents and are not added here: user-account administration, merchant onboarding, payment administration, courier/logistics management, refund/dispute tools, analytics dashboards, or other enterprise admin features.

Whether an administrator may also use student shopping or AI functions is not defined in the source documents and is left to detailed design (Section 4).

How a campus administrator account is created or provisioned is not specified in the source documents and is left to detailed design.

---

## 8. Authentication and Authorization Boundary

This section is planning only. Authentication is not implemented in Week 1.

**Roles that require authenticated access**

- Student shopper: authenticated registered student.
- Campus administrator: authenticated staff or student-admin account.

**Public / guest-accessible functions**

- View the public catalogue.
- Ordinary product search.
- View public product details.
- Student registration and login entry pages (does not grant student shopping privileges until authentication succeeds).

**Protected functions**

The requirements specification states that cart, checkout, order management, administrator functions, and AI features that require an account shall be available only to authenticated users with the appropriate role.

**Role-based authorisation**

- The system shall distinguish the student shopper role from the campus administrator role.
- Users must not access functions outside their assigned role.
- Guest visitors must not access student-only or administrator-only functions.

**Authentication method**

The project overview allows session or token-based authentication for protected actions. The requirements specification states that the exact mechanism will be decided in detailed design. This document does not choose JWT, server session, or any other specific method.

---

## 9. AI Feature Access

Version 1 has three planned AI capabilities. The **Campus Shopping Assistant** is the primary AI feature. All three are planned, not implemented.

| Planned AI capability | Guest visitor | Student shopper | Campus administrator |
| --- | --- | --- | --- |
| Campus Shopping Assistant (primary AI feature) | Not allowed. Specified for a signed-in student. Guests cannot use AI features that require an account. | Allowed. A signed-in student may ask catalogue-grounded campus shopping questions. | To be finalized during detailed design. The source documents do not define administrator access. No special administrator AI capability is added. |
| Natural-language product search | Not allowed. Specified as a student capability and treated as an AI feature that requires an account. | Allowed. A student may search with ordinary sentences. | To be finalized during detailed design. |
| Product explanation and light comparison | Not allowed. Specified for a signed-in student on a product detail page. | Allowed. A signed-in student may request a short campus-context explanation and a comparison against one or two similar catalogue items. | To be finalized during detailed design. |

AI access rules that apply regardless of role, already defined in the source documents:

- Gemini API calls are mediated by the Java back end.
- Gemini credentials must remain on the back end.
- Responses must be grounded in this project’s catalogue and must not invent products.
- AI must not replace cart, checkout, or order management.
- If Gemini is unavailable, the shopping loop must still work.

---

## 10. Security Considerations

Planning-level security considerations from the source documents. None of these protections is claimed as implemented.

- Role-based access control: protected actions require authentication and the correct role.
- Users cannot access unauthorised functions: guests cannot use cart, checkout, orders, or account-required AI; students cannot use administrator functions; administrators cannot be assumed to have unspecified extra powers.
- Protection of user information: passwords shall be hashed; students may view and manage only their own orders.
- Backend protection of Gemini credentials: API keys stay on the Java back end, in environment variables or equivalent server-side configuration, and must not be exposed to the front end.
- Input validation is required for protected and public inputs.
- The exact authentication mechanism remains a detailed-design decision.

---

## 11. Role-Based Acceptance Criteria

These are future acceptance criteria for later implementation and testing. They are not completed test results.

- A guest cannot access student-only account functions, including cart, checkout, order management, and AI features that require an account.
- A guest can view the public catalogue, use ordinary product search, and open public product details, and cannot use cart, checkout, order management, or AI features that require an account.
- An unauthenticated visitor can open student registration and login entry pages without receiving student shopping privileges.
- A student can access student shopping functions after authentication, including browse, ordinary product search, product details, cart, checkout, simulated payment, and own-order management.
- A signed-in student can use the three planned AI capabilities.
- An administrator can access authorised management functions: create/update/hide product records, view orders, and update order status for demonstration.
- A student shopper cannot perform campus administrator functions.
- A guest visitor cannot perform student shopper or campus administrator functions.
- A user cannot perform actions outside their assigned role.

---

## 12. Week 1 Boundary

This document defines **planned roles and permissions only**.

- Authentication and authorisation implementation will occur in later development weeks.
- No login, session, token, database role table, API, or front-end page is claimed as implemented.
- Permissions marked “To be finalized during detailed design” remain unresolved until later design; they are not hidden decisions.
- No implementation is claimed at this stage.

---

## Document Status

| Item | Value |
| --- | --- |
| Artifact type | Week 1 planning artifact |
| Document version | 0.1 |
| Implementation | Not started |
| Authentication / authorisation | Not implemented |
| Source of permissions | Project overview and requirements specification only |

This User Roles document is a Week 1 planning artifact. Implementation has not yet started.
