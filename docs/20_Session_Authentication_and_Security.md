# Session Authentication and Security

**AI-Assisted Campus Marketplace / AI智能校园生活商城**

This note records the Stage 4 session authentication implementation. It does not replace the Week 1 design documents.

## What is implemented

Login still uses `UserService.verifyLogin` and BCrypt. After a successful login the API stores a server session. The session principal contains the user id, login identifier, display name, and role. It does not contain the password or the password hash.

The login response is unchanged: `id`, `loginIdentifier`, `role`, and `displayName`.

`POST /api/auth/logout` requires a logged-in session and a valid CSRF token. It invalidates the session, clears the security context, and returns `{"message":"Logged out"}`.

`GET /api/auth/csrf` is public. It sets the CSRF cookie so a browser client can read it.

## Authorization

| Request | Rule |
| --- | --- |
| `GET /api/categories`, `GET /api/products`, `GET /api/products/{id}` | Public |
| `POST /api/auth/register`, `POST /api/auth/login` | Public, CSRF required |
| `GET /api/auth/csrf` | Public |
| `/api/cart/**`, `/api/orders/**` | `ROLE_STUDENT_SHOPPER`, and the path user id must match the session user |
| `/api/admin/**` | `ROLE_CAMPUS_ADMINISTRATOR` |
| Every other request | Authenticated user |

A missing login returns HTTP 401. A student calling another user's cart or order URL returns HTTP 403. A student calling `/api/admin/**` returns HTTP 403. There is no guest database account. Public registration still creates only `STUDENT_SHOPPER`.

No administrator product or order endpoints are implemented. The `/api/admin/**` rule is in place for later routes.

## Session, CSRF, and CORS

The session timeout is 30 minutes. The session cookie is `HttpOnly` and `SameSite=Lax`. `SESSION_COOKIE_SECURE` controls the `Secure` flag and defaults to `false`, so local HTTP keeps working. Set it to `true` for HTTPS.

CSRF stays enabled. The CSRF cookie is `XSRF-TOKEN` and is readable by frontend JavaScript. State-changing requests send that value in the `X-XSRF-TOKEN` header. Login and logout issue a new CSRF cookie.

Credentialed CORS allows one exact origin from `FRONTEND_ORIGIN`. The default is `http://localhost:5173`. Allowed methods are GET, POST, PUT, PATCH, DELETE, and OPTIONS. Allowed headers are `Content-Type` and `X-XSRF-TOKEN`. A wildcard origin is rejected.

## Administrator provisioning

`CAMPUS_ADMIN_LOGIN` and `CAMPUS_ADMIN_PASSWORD` are optional environment variables.

- If both are absent, no administrator is created.
- If only one is set, startup fails.
- If both are set and the login does not exist, the account is created as `CAMPUS_ADMINISTRATOR` with a BCrypt hash.
- If that login is already an administrator, nothing changes.
- If that login belongs to a student, startup fails and the student is not promoted.

The password is not logged and is not returned by any API. There is no public administrator registration endpoint.

## Verification

`mvn -B test` and `mvn -B package` on 2026-11-13: **115 tests, 0 failures**, **BUILD SUCCESS**. That total includes the previous 97 tests.
