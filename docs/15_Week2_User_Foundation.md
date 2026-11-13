# Week 2 User Foundation Implementation Record

**AI-Assisted Campus Marketplace / AI智能校园生活商城**

This file records the user registration/login foundation. It does not replace Week 1 documents.

## Implemented

- `UserRepository` (`findByLoginIdentifier`, `existsByLoginIdentifier`)
- BCrypt password hashing via Spring Security Crypto (`BCryptPasswordEncoder`)
- `UserService`: register student shopper, find by `login_identifier`, verify login
- `POST /api/auth/register` (HTTP 201)
- `POST /api/auth/login` (HTTP 200)

Public registration always creates `STUDENT_SHOPPER`. A `role` field in the register body is ignored.

## Authentication persistence decision

`docs/03_User_Roles.md`, `docs/04_Functional_Requirements.md` (FR-006), and `docs/06_Non_Functional_Requirements.md` (NFR-003) leave session vs token **unchosen**. This step does **not** implement JWT, server sessions, cookies, or OAuth. Login only verifies the password hash and returns `{id, loginIdentifier, role, displayName}`. Protected shopping actions are not added here.

## Not done

- No seed users or administrator provisioning
- No cart, orders, Gemini, or frontend work
- Week 1 documents unchanged
