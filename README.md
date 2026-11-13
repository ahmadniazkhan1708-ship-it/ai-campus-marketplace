# AI-Assisted Campus Marketplace / AI智能校园生活商城

University software engineering project. Week 1 planning is in `docs/`. Week 2 currently contains only a frontend and backend **skeleton**. Application features are not implemented.

## Stack (intended)

- Frontend: React + TypeScript (`frontend/`)
- Backend: Java 22, Spring Boot, Maven (`backend/`)
- Database and Gemini: not connected yet

## Run the skeleton

Frontend:

```text
cd frontend
npm install
npm run dev
```

Backend (use the existing JDK 22; `JAVA_HOME` should point at `C:\Program Files\Java\jdk-22`).

Set MySQL connection values in the environment or a local `.env` file (copy `.env.example`). Do not commit a real password.

```text
cd backend
mvn spring-boot:run
```

## Documentation

See `docs/01_Project_Overview.md` and the other Week 1 files in `docs/`.
