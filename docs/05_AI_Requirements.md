# AI Requirements

**AI-Assisted Campus Marketplace / AI智能校园生活商城**

---

## 1. Document Information

| Item | Value |
| --- | --- |
| Project name | AI-Assisted Campus Marketplace |
| Chinese project name | AI智能校园生活商城 |
| Document name | AI Requirements |
| File | `docs/05_AI_Requirements.md` |
| Version | 0.1 |
| Status | Week 1 Planning |
| Source documents | `docs/01_Project_Overview.md`, `docs/02_Requirements_Specification.md`, `docs/03_User_Roles.md`, `docs/04_Functional_Requirements.md` |
| Implementation status | Not started. AI functionality is planned only. No Gemini calls have been made. |

**Purpose of this document**

This document records the Version 1 AI requirements for later design and implementation. It does not implement Gemini, create API keys, make API calls, or add AI capabilities beyond the three already defined in the source documents.

Requirement identifiers used here are the existing **FR-XXX** / **NFR-XXX** identifiers. New product features are not introduced.

---

## 2. Purpose of AI

AI is an assistant around the campus shopping loop. It helps a signed-in student discover and understand products in **this project’s campus catalogue**.

AI is not a replacement for browsing, cart, checkout, simulated campus payment, or order management. It shall not automatically place orders, set prices, or generate the catalogue.

Version 1 uses the **Gemini API** with real model calls. Fake AI, locally hard-coded Q&A, or pre-written replies that never call a model are not acceptable for the completed project.

If Gemini is unavailable, the normal marketplace loop must still work.

---

## 3. AI Capability Overview

Version 1 has exactly **three** planned AI capabilities. The **Campus Shopping Assistant** is the **primary** AI feature.

| # | Capability | Role in Version 1 | Actor in source documents | Priority |
| --- | --- | --- | --- | --- |
| 1 | Campus Shopping Assistant | **Primary** AI feature | Signed-in student shopper | P2 |
| 2 | Natural-Language Product Search | Planned AI capability | Student shopper | P2 |
| 3 | Product Explanation and Light Comparison | Planned AI capability | Signed-in student shopper, on a product detail page | P2 |

Related access rules already defined:

- Guest visitors shall not use AI features that require an account. All three capabilities above are specified for a student / signed-in student.
- Campus administrator access to these AI features remains **to be finalized during detailed design**. No special administrator AI capability is added.
- FR-033 (P0): Gemini credentials remain on the Java back end.
- NFR-002 (P0): AI failure must not break the shopping loop.

P2 means these capabilities are planned AI enhancements. They are required for the completed project’s AI demonstration, but they are not required to complete the closed shopping loop.

Version 1 AI shall not include image generation, voice shopping, open-ended chat about non-campus topics, fully automatic ordering, AI price setting, unattended catalogue generation, multimodal Gemini features beyond text, or an advanced recommendation system.

---

## 4. Campus Shopping Assistant

This is the **primary** AI feature (FR-029, FR-030, FR-031, FR-032, FR-034).

### 4.1 Shopping-related user questions

A signed-in student may ask natural-language campus shopping questions, for example:

- “What do I need for dorm move-in?”
- “I have a programming lab next week. What stationery should I buy?”
- “Find a cheaper alternative to this textbook in the campus catalogue.”

The assistant answers shopping questions about this campus catalogue. It is not a general chatbot.

### 4.2 Catalogue-grounded responses

The assistant must be grounded in **this project’s product catalogue**, not in the open internet. Answers that point to products shall refer only to products that exist in the system.

### 4.3 Product discovery assistance

The assistant may help the student find relevant catalogue items. It does not skip cart, checkout, or order management, and it does not place an order.

### 4.4 Backend-mediated Gemini calls

The Java back end shall retrieve relevant catalogue information, assemble a controlled prompt plus that product data, call the Gemini API, and return the response. The front end shall not call Gemini directly.

### 4.5 No fabricated catalogue products

The assistant shall not invent products or catalogue information. Fake AI that never calls Gemini is not acceptable.

---

## 5. Natural-Language Product Search

This is the second planned AI capability (FR-014, FR-015, FR-016). It is not a complicated AI search engine.

Planned behaviour:

1. A student submits an ordinary sentence, not only an exact product name. Example: “quiet snack for late-night dorm study”.
2. The Java back end sends the query to Gemini so the model can interpret it into campus categories, constraints, and keywords.
3. The system retrieves matching products from **this project’s database / catalogue**.
4. Matching catalogue products are shown on the search results path already required for product search.

This capability shall not present products that do not exist in the catalogue. Ordinary product search remains available for the closed shopping loop (FR-012, FR-013), including for guest visitors. Natural-language product search may assist Browse/Search for signed-in students; it does not replace ordinary product search.

Guest visitors shall not use this capability. Campus administrator access remains **to be finalized during detailed design**.

---

## 6. Product Explanation and Light Comparison

This is the third planned AI capability (FR-035, FR-036, FR-037). It is not an advanced recommendation algorithm, ranking system, or personalisation platform.

On a product detail page, a signed-in student may request:

- a short explanation of what the product is for in a campus context;
- a comparison of the current product against **one or two** similar catalogue items.

Gemini shall generate the explanation or comparison from product fields supplied by the Java back end. It shall not invent products that are not in the catalogue.

No recommendation engine, collaborative filtering, advertising ranker, or automatic “you may also like” system is added.

---

## 7. Catalogue Grounding

All three planned AI capabilities must be **catalogue-grounded**.

| Rule | Meaning |
| --- | --- |
| Source of truth | This project’s campus product catalogue (and the product fields supplied by the back end). |
| Not a source of truth | The open internet, invented SKUs, or products that are not in the system. |
| Product references | If an AI response points to a product, that product must exist in the catalogue. |
| Comparison set | Light comparison uses one or two similar **catalogue** items, not invented alternatives. |
| Search results | Natural-language search returns products retrieved from the project database. |

Catalogue grounding is a Version 1 requirement, not an optional quality target.

---

## 8. Gemini Integration Boundary

Planned call path:

**Frontend → Java / Spring Boot backend → Gemini API**

| Boundary | Requirement |
| --- | --- |
| Front end | May send the student’s question, search sentence, or explanation/comparison request to the project’s own back-end API. Must not call Gemini directly. Must not contain or expose Gemini credentials. |
| Java / Spring Boot back end | Assembles a controlled prompt and relevant catalogue information. Makes the Gemini API call. Returns the result to the front end. |
| Gemini API | Used for real model calls for the three planned capabilities only. |
| Credentials | Stored in environment variables or equivalent server-side configuration (NFR-004, NFR-007, FR-033). |

The front end must not directly expose Gemini credentials. API keys shall not be sent to or stored in the browser.

This section is an integration boundary for later implementation. It is not an implemented client, service, or key.

---

## 9. AI Failure Handling

The normal marketplace must continue to work if Gemini is unavailable (NFR-002).

Required behaviour when Gemini fails or is unreachable:

- Browse, ordinary product search, product details, cart, checkout, simulated payment, and order management remain usable.
- The user interface shall show a **clear AI-service error**.
- The system shall **not** substitute fake AI results, hard-coded answers, or invented products.

AI is optional assistance around the loop. Failure of the assistant, natural-language search, or explanation/comparison shall not block the closed shopping process.

---

## 10. AI Security Requirements

Planning-level security requirements from the source documents. None of these is claimed as implemented.

| Area | Requirement |
| --- | --- |
| API key protection | Gemini credentials remain on the back end, in environment variables or equivalent server-side configuration. They must not appear in front-end code or in the browser (FR-033, NFR-004, NFR-007). |
| Backend mediation | All Gemini calls are made from the Java back end. Prompts and catalogue context are assembled server-side. |
| Input validation | User input, including AI questions and search sentences, shall be validated as part of the project’s existing input-validation requirement (NFR-003). This document does not add a separate AI-security subsystem. |
| Output handling | AI output shown to the user must follow catalogue grounding: no invented products, and no fake results if Gemini fails. A clear AI-service error is shown instead of fabricated answers. Further output-policy detail is left to detailed design and is not invented here. |
| Unauthorized access prevention | Guest visitors cannot use AI features that require an account. Cart, checkout, order management, administrator functions, and account-required AI are limited to authenticated users with the appropriate role (FR-003, FR-006). Campus administrator AI access is not granted in this document. |

---

## 11. AI Acceptance Criteria

These criteria apply to the **completed project**, not to Week 1. They are not test results. AI is not claimed to be working.

- A signed-in student can send a campus shopping question to the Campus Shopping Assistant.
- The assistant path uses a real Gemini API call from the Java back end, not a hard-coded reply.
- Assistant answers that refer to products refer only to products in this project’s catalogue.
- A student can submit a natural-language search sentence and receive matching catalogue products retrieved from the project database.
- Natural-language product search does not present products that do not exist in the catalogue.
- On a product detail page, a signed-in student can request a short campus-context explanation and a comparison against one or two similar catalogue items.
- Explanation and comparison are generated from product fields supplied by the back end and do not invent products.
- Gemini credentials are not exposed to the front end.
- A guest visitor cannot use the three planned AI capabilities.
- If Gemini is unavailable, the student can still browse, use ordinary product search, use the cart, check out, complete simulated payment, and manage orders, and sees a clear AI-service error rather than fake results.
- AI does not place an order or skip checkout.

---

## 12. AI Requirement Traceability

| ID | AI Requirement | Capability | Priority | Acceptance Summary |
| --- | --- | --- | --- | --- |
| FR-029 | Signed-in student can ask campus shopping questions | Campus Shopping Assistant (primary) | P2 | Assistant receives a shopping-related question. |
| FR-030 | Back end retrieves catalogue information and sends it to Gemini | Campus Shopping Assistant (primary) | P2 | Catalogue context is supplied server-side. |
| FR-031 | Response is based on supplied catalogue context | Campus Shopping Assistant (primary) | P2 | Answer is grounded in the local catalogue. |
| FR-032 | Assistant does not invent products or catalogue information | Campus Shopping Assistant (primary) | P2 | No fabricated products in the answer. |
| FR-034 | Real Gemini API calls; no fake AI | Campus Shopping Assistant (primary) | P2 | A real Gemini call is used. |
| FR-014 | Student can search with ordinary sentences | Natural-Language Product Search | P2 | Student can submit a sentence query. |
| FR-015 | Gemini interprets the query; products are retrieved from the database | Natural-Language Product Search | P2 | Results come from interpreted query plus catalogue retrieval. |
| FR-016 | Search does not present non-catalogue products | Natural-Language Product Search | P2 | No invented products in search results. |
| FR-035 | Short campus-context product explanation | Product Explanation and Light Comparison | P2 | Signed-in student can request an explanation on a detail page. |
| FR-036 | Comparison against one or two similar catalogue items | Product Explanation and Light Comparison | P2 | Comparison is limited to one or two catalogue items. |
| FR-037 | Uses back-end product fields; invents no products | Product Explanation and Light Comparison | P2 | Output is based on catalogue fields only. |
| FR-033 | Gemini credentials remain on the back end | All three capabilities | P0 | Credentials are not exposed to the front end. |
| FR-003 | Guest cannot use account-required AI | All three capabilities | P0 | Guest is blocked from the three AI capabilities. |
| NFR-002 | AI unavailability does not break the shopping loop | All three capabilities | P0 | Marketplace still works; clear AI-service error, no fake results. |
| NFR-007 | Gemini calls only from the Java back end | All three capabilities | P0 | Front end does not call Gemini directly. |

---

## 13. Week 1 Boundary

This document defines **planned AI requirements only**.

- Gemini integration has not been implemented.
- No source code, API keys, Gemini API calls, database tables, or working AI features are claimed.
- Version 1 still has exactly three AI capabilities; the Campus Shopping Assistant remains primary.
- No advanced AI features have been added.

Implementation of these requirements belongs to later weeks.

---

## Document Status

| Item | Value |
| --- | --- |
| Artifact type | Week 1 planning artifact |
| Document version | 0.1 |
| Gemini integration | Not implemented |
| API keys / API calls | None created or made |
| Source of requirements | Existing project documents only |

This AI Requirements document is a Week 1 planning artifact. AI functionality has not been implemented.
