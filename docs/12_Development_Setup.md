# Development Setup

**AI-Assisted Campus Marketplace / AI智能校园生活商城**

---

## Document Information

| Item | Value |
| --- | --- |
| Project name | AI-Assisted Campus Marketplace |
| Chinese project name | AI智能校园生活商城 |
| Document name | Development Setup |
| File | `docs/12_Development_Setup.md` |
| Version | 0.1 |
| Status | Week 1 planning / setup |
| Source of stack | `docs/08_Technology_Stack.md` |
| Implementation status | Not started. This document records the **intended** development setup. |

**Repository inspection (Week 1)**

Present: planning/design Markdown files under `docs/`, with canonical overview at `docs/01_Project_Overview.md`.

Not present: `frontend/`, `backend/`, `database/`, `tests/`, `deployment/`, `reports/` application trees; `pom.xml`; `package.json`; Docker files; Java/TypeScript source; IDE project files committed as configuration.

Nothing in the repository shows that Java, Node.js, npm, React, MySQL, or Docker have been installed or configured for this project.

---

## Planned Environment

The following is the **intended** local and demonstration toolchain. It is not claimed as installed.

### Operating system

| Field | Content |
| --- | --- |
| Purpose | Host the local tools needed to edit, build, and later run the Version 1 demonstration. |
| Planned version / policy | **Not locked.** Any desktop OS that can run Java 17+, Node.js, MySQL, Git, and Docker is acceptable. The team OS is not recorded in project documents. |
| Role in the project | Developer workstations and, later, the single demonstration host (host choice remains deferred). |

### Java

| Field | Content |
| --- | --- |
| Purpose | Compile and run the Spring Boot back end. |
| Planned version / policy | **Java 17+** (project overview). A specific JDK distribution and patch version remain **to be locked during setup**. |
| Role in the project | Required runtime for the Java back end, JUnit, and Maven builds. |

### Spring Boot

| Field | Content |
| --- | --- |
| Purpose | Implement the single Version 1 back-end application (REST APIs, business rules, MySQL access, Gemini calls). |
| Planned version / policy | Spring Boot is **locked as the framework**. Exact Spring Boot release is **not locked** (`docs/08_Technology_Stack.md`). |
| Role in the project | Backend/application layer. Planned build tool: **Maven**. Planned persistence: **Spring Data JPA** talking to MySQL. |

### Node.js

| Field | Content |
| --- | --- |
| Purpose | Run the React + TypeScript toolchain (dev server, build scripts). |
| Planned version / policy | **Not locked.** Use a current Node.js LTS that supports the React + TypeScript versions chosen at implementation time. Exact version: **to be verified during setup.** |
| Role in the project | Front-end runtime for tooling only. Node.js is not the API server; Spring Boot is. |

### npm

| Field | Content |
| --- | --- |
| Purpose | Install and run front-end packages and scripts. |
| Planned version / policy | npm as shipped with the chosen Node.js LTS. Exact npm version: **to be verified during setup.** |
| Role in the project | Front-end package manager (`docs/08_Technology_Stack.md`). |

### React

| Field | Content |
| --- | --- |
| Purpose | Version 1 web UI: catalogue, search, details, cart, checkout, orders, minimal profile, administrator pages, and shared components. |
| Planned version / policy | React is **locked**. Exact React major/minor version is **not locked**. |
| Role in the project | Frontend layer. Calls project REST APIs only. Must not call Gemini or MySQL directly. |

### TypeScript

| Field | Content |
| --- | --- |
| Purpose | Typed front-end code and API client types. |
| Planned version / policy | TypeScript is **locked** with React. Exact compiler version is **not locked**. |
| Role in the project | Language for the `frontend/` application. |

### MySQL

| Field | Content |
| --- | --- |
| Purpose | Relational store for users, categories, products, carts, cart items, orders, and order items (`docs/10_Database_Design.md`). |
| Planned version / policy | MySQL is **locked**. Exact server version is **not locked**. |
| Role in the project | Database layer. Accessed only from Spring Boot. Not implemented in Week 1. |

### Git

| Field | Content |
| --- | --- |
| Purpose | Version control for documents and, later, source. Incremental history for assessment evidence. |
| Planned version / policy | Git is **locked**. Exact Git client version is **not locked**. |
| Role in the project | Team collaboration. Do not commit Gemini API keys or other secrets. Remote hosting is not locked. |

### Docker

| Field | Content |
| --- | --- |
| Purpose | Package the later demonstration (front end, Spring Boot, MySQL) for one cloud or campus-accessible host. Deployed demo shall use HTTPS. |
| Planned version / policy | Docker is **locked**. Exact Engine/Compose versions are **not locked**. Kubernetes is out of scope. |
| Role in the project | Deployment packaging (`deployment/`). Secrets via environment variables at run time, not baked into images committed to Git. |

### IDE / editor

| Field | Content |
| --- | --- |
| Purpose | Edit Markdown, Java, TypeScript, and later Docker/SQL files. |
| Planned version / policy | **Not locked.** Any editor/IDE that can work with Java 17+ and React + TypeScript is acceptable (for example a Java IDE plus a TypeScript-capable editor). The team tool is not recorded in project documents. |
| Role in the project | Local development only. No IDE is required in the deployed demonstration. |

### Related planned tools (already in the stack, not extra platforms)

| Tool | Planned role | Version policy |
| --- | --- | --- |
| Maven | Back-end build | To be verified during setup |
| JUnit | Java / back-end tests | To be verified during setup (with Spring Boot) |
| Appropriate front-end test library | Critical React pages/components | Library **not locked** |
| Google Gemini API | Three planned AI capabilities, called from Spring Boot | Credentials: server-side env only; **do not install a key in the repo** |

---

## Actual Environment Evidence

Evidence is limited to **what is in this repository**. Local machine installs that are not reflected here are not treated as project evidence.

| Item | Evidence in repository | Conclusion |
| --- | --- | --- |
| Operating system | No documented team OS | To be verified during setup. |
| Java | No JDK version file, no `pom.xml` toolchain | To be verified during setup. |
| Spring Boot | No Spring Boot project | To be verified during setup. |
| Node.js | No `.nvmrc`, `package.json`, or engine field | To be verified during setup. |
| npm | No `package-lock.json` / `package.json` | To be verified during setup. |
| React | No React application | To be verified during setup. |
| TypeScript | No `tsconfig.json` | To be verified during setup. |
| MySQL | No database instance config, no migrations | To be verified during setup. |
| Git | Planning files exist in the workspace; remote and client version are not recorded in project docs | To be verified during setup. |
| Docker | No `Dockerfile` or Compose file | To be verified during setup. |
| IDE / editor | No committed IDE configuration required by the project | To be verified during setup. |
| Maven | No `pom.xml` | To be verified during setup. |
| Gemini | No API client and **no keys** (correct for Week 1) | To be verified during later AI setup. Do not add keys to Git. |

**Installed / configured (claimed):** none.

---

## Planned Repository Structure

These directories are **intended**. They are **not** created by this document except for the existing `docs/` tree.

```
ai-campus-marketplace/
├── docs/              # Planning and design documents (present)
├── frontend/          # React + TypeScript application (planned)
├── backend/           # Java + Spring Boot application (planned)
├── database/          # Later SQL/schema/seed artefacts (planned)
├── tests/             # Cross-cutting or assessment test evidence (planned)
├── deployment/        # Docker and deployment notes/files (planned)
└── reports/           # Training report and assessment evidence (planned)
```

| Directory | Appropriate? | Planned contents |
| --- | --- | --- |
| `docs/` | Yes — already used | Week 1 planning/design Markdown. Keep design docs here; do not treat this folder as runtime config. |
| `frontend/` | Yes | React + TypeScript UI, npm project files (later). Front-end unit/component tests may live here in conventional React layout. |
| `backend/` | Yes | Spring Boot / Maven project, REST APIs, JUnit tests in the usual Maven `src/test` tree (later). |
| `database/` | Yes | Later MySQL scripts or seed notes implementing `docs/10_Database_Design.md`. Not a running database. |
| `tests/` | Yes | Optional top-level place for extra end-to-end or assessment test evidence. Does not replace backend JUnit or frontend tests inside `backend/` and `frontend/`. |
| `deployment/` | Yes | Later Docker files and deployment notes. HTTPS on the demo host. No Kubernetes. |
| `reports/` | Yes | Later training report, screenshots, test records, defense materials. |

**Not planned as extra top-level product trees:** mobile apps, microservices folders, or a separate Gemini service directory. AI integration belongs inside `backend/`.

Week 1 does **not** create `frontend/`, `backend/`, `database/`, `tests/`, `deployment/`, or `reports/`, and does not add `package.json`, `pom.xml`, Docker, or IDE config files.

---

## Setup Sequence (later weeks, not performed now)

1. Verify OS, JDK 17+, Node.js LTS, npm, Git, Docker, and an IDE/editor on each developer machine.
2. Lock exact Java, Spring Boot, Node, React, TypeScript, and MySQL versions in implementation files.
3. Create `frontend/` and `backend/` projects.
4. Add MySQL according to the designed schema.
5. Keep Gemini keys in environment variables on the back end only.
6. Add Docker under `deployment/` when the demo is ready.

None of these steps is claimed as done.

---

## Week 1 Boundary

This document records the **intended development setup**. It does **not** claim implementation.

- No packages were installed.
- No source code was created.
- No configuration files were created.
- No Java, Node.js, React, MySQL, or Docker environment is claimed as configured.
- Exact versions that the stack left unlocked remain unlocked, except the already documented policy **Java 17+**.
- Actual environment details that are not in the repository are: **To be verified during setup.**

---

## Document Status

| Item | Value |
| --- | --- |
| Artifact type | Week 1 planning / setup artifact |
| Document version | 0.1 |
| Tools installed via this task | None |
| Source / config created via this task | This Markdown file only |

This Development Setup document is a Week 1 planning artifact. Implementation and environment configuration have not started.
