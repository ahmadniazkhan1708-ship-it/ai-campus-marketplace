# Technology Stack

**AI-Assisted Campus Marketplace / AI智能校园生活商城**

---

## Document Information

| Item | Value |
| --- | --- |
| Project name | AI-Assisted Campus Marketplace |
| Chinese project name | AI智能校园生活商城 |
| Document name | Technology Stack |
| File | `docs/08_Technology_Stack.md` |
| Version | 0.1 |
| Status | Week 1 Planning |
| Source documents | `docs/01_Project_Overview.md`, `docs/02_Requirements_Specification.md`, `docs/03_User_Roles.md`, `docs/04_Functional_Requirements.md`, `docs/05_AI_Requirements.md`, `docs/06_Non_Functional_Requirements.md`, `docs/07_System_Modules.md` |
| Implementation status | Not started. Technologies listed here are intended, not installed or configured. |

**Purpose**

This document **locks** the intended Version 1 technology stack. The project overview left the exact front-end framework to later design documents. Version 1 front end is now **React + TypeScript**.

No libraries are installed in Week 1. No application code, Docker images, databases, or Gemini clients are claimed as configured.

Exact library **versions** (for example, a specific Spring Boot or React release) remain a later design choice unless a later document locks them.

---

## 1. Technology Overview

Intended Version 1 stack:

| Layer | Locked choice |
| --- | --- |
| Frontend | React + TypeScript |
| Backend | Java + Spring Boot |
| Database | MySQL |
| API | REST (JSON) |
| AI | Google Gemini API, called from the Java back end |
| Testing | JUnit for Java/back-end testing, plus appropriate front-end testing |
| Deployment | Docker |
| Version control | Git |

Related planned tooling already named in the project overview, not added as extra product platforms:

| Tool | Planned use |
| --- | --- |
| npm | Front-end package management and scripts |
| Maven | Back-end build |
| Spring Data JPA | Mapping Java persistence to MySQL |

Version 1 does not add Redis, Kafka, Elasticsearch, microservices, Kubernetes, or a production payment SDK.

Planned runtime relationships:

```
Git repository
    → React + TypeScript frontend
        → REST JSON calls
            → Java + Spring Boot backend
                → MySQL
                → Google Gemini API (AI features only)
    → JUnit and appropriate frontend tests
    → Docker images for demonstration deployment
```

---

## 2. Frontend

| Field | Content |
| --- | --- |
| Locked technology | React + TypeScript |
| Planned purpose | Implement the Version 1 web pages and shared components: home/catalogue, product list and category pages, search results, product detail, cart, checkout, order list and detail, minimal profile, and administrator product and order pages, with header, navigation, product card, cart summary, and form controls. |
| Why it is appropriate | The assessment requires front-end development. React + TypeScript is the locked Version 1 front-end stack (`docs/01_Project_Overview.md`, this document). |
| Relationship to other technologies | The front end calls the Java/Spring Boot REST APIs. It does not connect to MySQL. It does not call the Gemini API and must not contain Gemini credentials. It will be packaged for Docker deployment with the rest of the demonstration system. npm is the planned front-end toolchain. |

A specific UI component library is **not** locked here. The overview allowed “a standard UI library”; the exact library remains **to be finalized during detailed design**. No extra front-end state platform, SSR framework, or native mobile stack is added.

---

## 3. Backend

| Field | Content |
| --- | --- |
| Locked technology | Java + Spring Boot |
| Planned purpose | Implement business rules for accounts, catalogue, ordinary product search, cart, simulated campus-pickup checkout, orders, administrator functions, and backend-mediated Gemini calls. Expose documented REST JSON APIs. Enforce authentication, role-based authorisation, input validation, and secret handling. |
| Why it is appropriate | The assessment requires a Java back end. Spring Boot is the conventional, teachable way to build a single deployable Java web service for a university project. |
| Relationship to other technologies | Serves the React front end over REST. Persists data in MySQL (planned via Spring Data JPA). Calls the Google Gemini API for the three planned AI capabilities. Is the only place Gemini credentials belong. Is tested with JUnit. Is packaged with Docker. Maven is the planned back-end build tool. |

The project overview named Java 17+. A specific Java or Spring Boot version remains a later lock-in.

Authentication may use a session or a token. The exact mechanism remains **to be finalized during detailed design**. This document does not add Spring Security as a claimed installed dependency, and it does not choose JWT versus server session.

Version 1 is one Spring Boot application, not a set of microservices.

---

## 4. Database

| Field | Content |
| --- | --- |
| Locked technology | MySQL |
| Planned purpose | Relational storage for Version 1 data that the later database design will specify: users/roles, campus catalogue products, carts, and orders. |
| Why it is appropriate | Users, products, carts, and orders are relational. MySQL is a standard teaching database and matches the project overview. A catalogue of tens of products does not need a distributed data store. |
| Relationship to other technologies | Accessed only through the Java/Spring Boot back end. The React front end does not query MySQL directly. Gemini does not write the catalogue; catalogue grounding uses product data retrieved by the back end. The MySQL service is intended to run as part of Docker-based demonstration deployment. |

No database tables are created in Week 1. Schema design belongs to a later document.

Version 1 does not add a second database, a search engine, or a cache cluster.

---

## 5. REST API

| Field | Content |
| --- | --- |
| Locked technology | REST, JSON request/response bodies |
| Planned purpose | Documented HTTP APIs for catalogue browsing, search, product details, cart, checkout, orders, administrator functions, and AI requests that the front end is allowed to make to **this project’s back end**. |
| Why it is appropriate | REST JSON APIs are clear to document, test, and demonstrate for assessment. They keep the front end and back end separate (NFR-006). |
| Relationship to other technologies | React calls REST APIs. Spring Boot implements them. MySQL persists the results of business operations. AI endpoints on the project API trigger Gemini calls **inside** the back end; they are not a public proxy that exposes the Gemini key. |

Endpoint lists, paths, and payload shapes are **not** defined in this document. API design belongs to a later Week 1 or design artefact.

---

## 6. Gemini AI

| Field | Content |
| --- | --- |
| Locked technology | Google Gemini API |
| Planned purpose | Support exactly three Version 1 AI capabilities: (1) Campus Shopping Assistant — **primary**, (2) Natural-Language Product Search, (3) Product Explanation and Light Comparison. Calls must be real model calls for the completed project. |
| Why it is appropriate | The project requires real AI-assisted functionality. Gemini is the selected model API. Catalogue-grounded prompts plus product data are small enough for a student project. |
| Relationship to other technologies | Only the Java/Spring Boot back end calls Gemini. The back end reads relevant MySQL/catalogue data, assembles a controlled prompt, calls Gemini, and returns a result over REST to React. Credentials stay in server-side environment variables or equivalent, never in the front end. JUnit tests may cover back-end AI-boundary behaviour later; they must not require embedding secrets in the repository. |

Planned path:

**React frontend → Java/Spring Boot REST API → Google Gemini API**

If Gemini is unavailable, the shopping loop must still work. This document does not install an SDK, create an API key, or make a Gemini call.

No second AI vendor, vector database, RAG platform, or recommendation engine is added.

---

## 7. Testing

| Field | Content |
| --- | --- |
| Locked technology | JUnit for Java / back-end testing, plus appropriate front-end testing |
| Planned purpose | Automated tests for core back-end service/API behaviour and critical front-end pages/paths in the closed shopping loop, at a student-project level (NFR-008). |
| Why it is appropriate | Testing is an assessment requirement. JUnit is the standard choice with Java/Spring Boot. Front-end tests should exercise critical React pages or components without requiring an enterprise test grid. |
| Relationship to other technologies | JUnit tests run against Spring Boot services/APIs and must not need the React UI. Front-end tests target the React application and may call mocked or local REST APIs. Tests support later evidence; they are not written in Week 1. |

The exact front-end test library (for example, component tests versus a small end-to-end tool) remains **to be finalized during detailed design**. This document does not lock Cypress, Playwright, Jest, or Vitest by name, and it does not add a cloud device farm.

---

## 8. Docker / Deployment

| Field | Content |
| --- | --- |
| Locked technology | Docker |
| Planned purpose | Package the demonstration system so it can be deployed to one cloud or campus-accessible host. The deployed demo shall use HTTPS (NFR-005, NFR-009). |
| Why it is appropriate | Deployment is an assessment requirement. Docker makes a student-team demo reproducible without Kubernetes. One host is enough for Version 1. |
| Relationship to other technologies | Intended images/services wrap the React front end, the Spring Boot back end, and MySQL for demonstration. Gemini remains an external API; Docker must not bake Gemini keys into images committed to Git. Environment variables or equivalent supply secrets at run time. |

Exact compose layout, registry, and host are **not** chosen in this document. Kubernetes, service meshes, and multi-node clusters are out of scope.

---

## 9. Version Control

| Field | Content |
| --- | --- |
| Locked technology | Git |
| Planned purpose | Store project documents and, in later weeks, source code with incremental history. Assessment evidence requires repository history rather than a single dump of finished code. |
| Why it is appropriate | Git is the standard version-control tool for this kind of course project and matches the planned “Git-based version control” practice. |
| Relationship to other technologies | All later React, Java, Docker, and test files belong in the Git repository, excluding secrets. Gemini API keys must not be committed. |

Remote hosting (for example, GitHub) is not locked in this document.

---

## 10. Technology Selection Rationale

| Choice | Rationale |
| --- | --- |
| React + TypeScript | Locked Week 1 front-end stack. TypeScript supports typed API use without adding a second UI framework. |
| Java + Spring Boot | Satisfies the Java back-end requirement with one conventional application, not microservices. |
| MySQL | Fits users, products, carts, and orders; matches a tens-of-products campus catalogue. |
| REST JSON | Clear to document, test, and separate from the UI. |
| Google Gemini API | Provides real AI for the three planned capabilities, with calls confined to the back end. |
| JUnit + appropriate front-end tests | Meets the testing requirement at student-team scale. |
| Docker | Meets deployment with one demonstrable environment. |
| Git | Provides verifiable incremental project evidence. |

Technologies not selected, because they exceed Version 1:

- Native iOS/Android
- Production payment SDKs (WeChat Pay, Alipay, card gateways)
- Courier/shipping APIs
- Kubernetes, microservices, message queues
- Extra AI platforms, vector stores, or recommendation engines

---

## 11. Technology Boundaries

Version 1 **includes** only the locked stack in Section 1, plus the overview’s planned Maven, npm, and Spring Data JPA usage.

Version 1 **does not include**:

- A second front-end framework (Vue is not used)
- Direct browser access to MySQL or Gemini
- Real payment gateways
- Courier, map, or logistics APIs
- Redis, Elasticsearch, Kafka, or similar extra infrastructure
- Kubernetes or distributed-system platforms
- Native mobile applications
- Additional AI products beyond the Google Gemini API

**Not yet locked** (left to detailed design, not silently decided here):

- Exact React, Spring Boot, Java, and MySQL versions
- Exact UI component library
- Session versus token authentication
- Exact front-end test library
- Deployment host and Docker compose details
- Git remote hosting provider

Week 1 does not install npm packages, Maven dependencies, Docker images, MySQL, or a Gemini SDK.

---

Implementation status: Not started. This document records the intended technology stack for Week 1 planning.
