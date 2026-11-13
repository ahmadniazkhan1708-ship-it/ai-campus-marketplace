# Team Division

**AI-Assisted Campus Marketplace / AI智能校园生活商城**

---

## Document Information

| Item | Value |
| --- | --- |
| Project name | AI-Assisted Campus Marketplace |
| Chinese project name | AI智能校园生活商城 |
| Document name | Team Division |
| File | `docs/11_Team_Division.md` |
| Version | 0.1 |
| Status | Week 1 Planning |
| Inspection result | **No team member names, student IDs, or agreed individual responsibilities were found** in the existing project documents or repository. |
| Implementation status | Not started. This file is a placeholder structure for later team agreement. |

**Inspection performed**

The following were checked for team identity or named ownership: `docs/01_Project_Overview.md`, `docs/02_Requirements_Specification.md` through `docs/12_Development_Setup.md`, and the repository file list.

**Found:** the project is a university student team; individual defense must later cover each member’s contribution; Git is the planned version-control tool.

**Not found:** member names, student IDs, team size, role titles assigned to people, or any signed responsibility matrix.

This document therefore uses **placeholders only**. It does not invent people or assign work as if it had already been agreed.

---

## 1. Team Overview

| Item | Status |
| --- | --- |
| Project | AI-Assisted Campus Marketplace / AI智能校园生活商城 |
| Team type | University software engineering / Comprehensive Training student team |
| Team size | **Not recorded** — do not assume a number |
| Named members | **None in project evidence** |
| Agreed division of labour | **None in project evidence** |
| Week 1 work type | Planning documents only; application implementation has not started |

When the team agrees real names, student IDs, and assignments, replace every `TBD` in this file. Until then, all ownership rows remain unassigned.

---

## 2. Team Members

**Placeholder — not real people.**

| Placeholder | Name | Student ID | Contact | Notes |
| --- | --- | --- | --- | --- |
| TBD — Member 1 | TBD | TBD | TBD | Replace with an actual member. Do not treat this row as a person. |
| TBD — Member 2 | TBD | TBD | TBD | Replace with an actual member. Do not treat this row as a person. |
| TBD — Member 3 | TBD | TBD | TBD | Replace with an actual member. Do not treat this row as a person. |
| TBD — additional members | TBD | TBD | TBD | Add or delete rows to match the real team size once known. |

No names or student IDs are recorded here because none exist in the source documents.

---

## 3. Responsibility Allocation

**Status: not agreed.** The table is a fill-in template. Cells are not assignments.

| Member | Main Responsibility | Supporting Responsibility | Planned Contribution |
| --- | --- | --- | --- |
| TBD — Member 1 | To be agreed by the team | To be agreed by the team | To be agreed by the team |
| TBD — Member 2 | To be agreed by the team | To be agreed by the team | To be agreed by the team |
| TBD — Member 3 | To be agreed by the team | To be agreed by the team | To be agreed by the team |
| TBD — additional members | To be agreed by the team | To be agreed by the team | To be agreed by the team |

Work that **must eventually be owned** (from existing design documents), but is **not assigned to anyone** in Week 1:

| Work area | Why it exists | Assigned to |
| --- | --- | --- |
| React + TypeScript frontend | Locked stack; shopping and admin pages | Unassigned |
| Java / Spring Boot backend and REST APIs | Locked stack; business rules and authorisation | Unassigned |
| MySQL persistence | Designed seven-entity schema; not implemented | Unassigned |
| Gemini AI integration (backend-mediated) | Three planned AI capabilities; assistant is primary | Unassigned |
| Security (authn/authz, validation, secret handling) | NFR-003, NFR-004, NFR-007 | Unassigned |
| Testing (JUnit + appropriate frontend tests) | NFR-008 | Unassigned |
| Docker demonstration deployment | NFR-009 | Unassigned |
| Documentation, report, defense evidence | Assessment deliverables | Unassigned |

These rows describe **project needs**, not an agreed split. Do not read them as Member 1 = frontend, Member 2 = backend, and so on.

---

## 4. Module Ownership

Logical modules from `docs/07_System_Modules.md`. **Owner column is placeholder only.**

| Module | Planned scope (from existing docs) | Owner (Week 1) |
| --- | --- | --- |
| User and Authentication | Student registration/login; guest entry pages; role distinction | TBD — unassigned |
| Product Catalogue | Categories, list/detail, administrator create/update/hide | TBD — unassigned |
| Product Search | Ordinary product search | TBD — unassigned |
| Shopping Cart | Add in-stock items; view; quantity; remove | TBD — unassigned |
| Checkout and Orders | PENDING order; Simulated Payment; campus pickup; student order management | TBD — unassigned |
| Administrator Management | Product admin; order view/status update | TBD — unassigned |
| AI Shopping Assistant | Campus Shopping Assistant (primary); Gemini from Spring Boot only | TBD — unassigned |
| AI Natural-Language Search | Natural-language product search | TBD — unassigned |
| AI Product Explanation | Product Explanation and Light Comparison | TBD — unassigned |
| Common / API Infrastructure | REST, validation, secrets | TBD — unassigned |
| Frontend pages/components | Pages listed in NFR-001 | TBD — unassigned |
| Database (design → later implementation) | User, Category, Product, Cart, CartItem, Order, OrderItem | TBD — unassigned |

No module is claimed as completed. No module has an agreed owner.

---

## 5. Documentation Responsibilities

Week 1 planning files exist in the repository. **Authorship is not recorded** in those files. This document does **not** attribute them to named students.

| Document | Status | Documentation owner |
| --- | --- | --- |
| `docs/01_Project_Overview.md` | Present (planning) | TBD — unassigned |
| `docs/02_Requirements_Specification.md` | Present (planning) | TBD — unassigned |
| `docs/03_User_Roles.md` | Present (planning) | TBD — unassigned |
| `docs/04_Functional_Requirements.md` | Present (planning) | TBD — unassigned |
| `docs/05_AI_Requirements.md` | Present (planning) | TBD — unassigned |
| `docs/06_Non_Functional_Requirements.md` | Present (planning) | TBD — unassigned |
| `docs/07_System_Modules.md` | Present (planning) | TBD — unassigned |
| `docs/08_Technology_Stack.md` | Present (planning) | TBD — unassigned |
| `docs/09_System_Architecture.md` | Present (planning) | TBD — unassigned |
| `docs/10_Database_Design.md` | Present (design, not implemented) | TBD — unassigned |
| `docs/11_Team_Division.md` | This placeholder file | TBD — unassigned |
| `docs/12_Development_Setup.md` | Present (planning) | TBD — unassigned |
| Later: API design, test plan, security notes, deployment notes, training report, individual defense materials | Planned in the project overview; detailed API design during the detailed system design/development stage; not claimed complete | TBD — unassigned |

Existence of a file is not evidence that a particular member finished a personal task.

---

## 6. Testing Responsibilities

Testing is a project requirement (JUnit for Java/back end; appropriate front-end tests; NFR-008). **No tester has been named or agreed.**

| Test area | Planned (from existing docs) | Responsible member |
| --- | --- | --- |
| Back-end service / API tests (JUnit) | Core shopping-loop APIs and rules | TBD — unassigned |
| Front-end tests for critical pages | Browse, details, cart, checkout, orders | TBD — unassigned |
| AI-boundary tests | Failure isolation; no fake AI; credentials not in frontend | TBD — unassigned |
| Role/access tests | Guest / student / administrator boundaries | TBD — unassigned |
| Test evidence for assessment | Later execution records | TBD — unassigned |

No tests have been written or run in Week 1. Nothing here is a completed testing assignment.

---

## 7. Collaboration and Version Control

These practices are **project-level** (from the technology stack and overview). They are not assigned to a named member.

| Practice | Planned rule | Personal owner |
| --- | --- | --- |
| Version control | Git | Whole team; individual owner TBD |
| History | Incremental commits; not a single dump of finished code | Whole team |
| Secrets | Do not commit Gemini API keys or other secrets | Whole team |
| Remote hosting | Not locked | TBD |
| Branching / review workflow | **Not agreed** in existing documents | TBD |

Until the team records a workflow, this section only restates Git as the intended tool.

---

## 8. Individual Contribution Recording

The project overview requires, at the **end** of the project, individual defense materials covering each member’s contribution. That evidence does not exist yet.

**Planned recording method (process only, not started as a filled log):**

| What to record later | Source of evidence | Week 1 status |
| --- | --- | --- |
| Name, student ID, agreed modules | This document, once placeholders are replaced | Not filled |
| Design and documentation work | Git history and document history | Planning files exist; personal attribution not recorded |
| Implementation work | Git commits in later weeks | Not started |
| Tests written or executed | Test records in later weeks | Not started |
| AI / security / deployment contribution | Later evidence with secrets removed | Not started |

Do not invent contribution percentages or claim that any placeholder member completed implementation.

---

## 9. Week 1 Responsibility Status

| Item | Status |
| --- | --- |
| Team roster | Missing — placeholders only |
| Agreed responsibility matrix | Missing |
| Module ownership | Unassigned |
| Implementation tasks | Not started |
| Testing tasks | Not started |
| Named completion claims | None — not supported by project evidence |

**Known Week 1 project evidence (not personalised):** planning/design documents listed in Section 5. Application code, database, APIs, Gemini integration, tests, and deployment are **not** started.

---

## Week 1 Planning Boundary

This document is a **Week 1 planning placeholder**.

- It does not invent team member names or student IDs.
- It does not invent an agreed division of labour.
- It does not assign frontend, backend, AI, database, testing, or documentation to fictional people.
- It does not claim that anyone has completed implementation or testing.
- Real names, IDs, and responsibilities must be filled in by the actual team before this file can be used as a contribution record.

Replace every `TBD` when the team has agreed the roster and the split. Until then, treat all ownership as **unassigned**.

---

## Document Status

| Item | Value |
| --- | --- |
| Artifact type | Week 1 planning artifact (placeholder roster) |
| Document version | 0.1 |
| Team data | Not available in source documents |
| Assignments | None agreed |

This Team Division document is a Week 1 planning artifact. Individual responsibilities have not been agreed or recorded.
