# UniFinanzas — Architecture (backend)

Two independent microservices in Kotlin + Spring Boot, behind an **nginx reverse proxy** as the single entry point, authorized with the **access_token** AWS Cognito issues. Each service owns its own PostgreSQL database — no shared tables, no service-to-service calls for authorization.

```
unifinanzas-architecture/
├── nginx/                   -> reverse proxy config, single entry point (port 8080)
├── users-service/           -> user profiles, admin actions (port 8081)
├── unifinanzas-service/     -> transactions, goals, contributions (port 8082)
└── docker-compose.yml       -> 2x Postgres + pgAdmin + nginx + both services
```

| Route (via nginx :8080) | Service | What it does |
|---|---|---|
| `/users/me` | users-service | Your own profile (auto-created on first call) |
| `/admin/users` | users-service | List/enable/disable accounts — `ADMIN` role only |
| `/finance/goals/{id}/contributions` | unifinanzas-service | Full contribution history for one of your goals |
| `/finance/transactions` | unifinanzas-service | CRUD for your own transactions (logical delete) |
| `/finance/goals` | unifinanzas-service | CRUD + contributions for your own savings goals (logical delete) |

Without `Authorization: Bearer <access_token>`, everything responds `401`. On purpose.

## How authentication and authorization work

- **The mobile app authenticates directly with AWS Cognito.** Neither microservice sends or requests a login — there is no login endpoint in this backend at all.
- **Both microservices are pure OAuth2 Resource Servers**: they only validate the token that arrives (signature + expiration, checked against Cognito's public JWKS).
- **Authorized with the `access_token`, not the `id_token`.**
  - `access_token` — proves *what you're allowed to call* (a key)
  - `id_token` — proves *who you are*, with profile attributes like email (an ID card)
  - Because of this, `email` is **not guaranteed** on the token — `GET /users/me` can legitimately return `email: null`. Expected, not a bug. **`sub`** (a stable UUID present in every Cognito token) is what actually identifies the user everywhere in this system — transactions and goals store `ownerSub`, never an email, never an id passed by the client.
- **Role comes from Cognito Groups** (the `cognito:groups` claim) — neither microservice calls the other to find out who's an admin.
- **Authenticating ≠ authorizing.** Spring Security validates the JWT signature and says "come in"; knowing *whose row this is* is each service's own job — done in the service layer (ownership checks on every transaction/goal, by `ownerSub`).
- **Even with no roles at all, there is still authorization**: two students have identical permissions, and still neither can touch the other's transactions or goals, because access is scoped by `sub`, not by role.
- **First-time users get created automatically** ("Just-In-Time provisioning", keyed by `sub`) — no Lambda trigger, no separate registration call.

## Logical delete

`DELETE /finance/transactions/{id}` and `DELETE /finance/goals/{id}` never remove a row. They flip a `deleted` flag; every read query filters those out. Nothing is ever actually dropped from the database.

## One-time setup in AWS Cognito

Two **Groups** in your User Pool (Cognito console → your pool → **Groups** → **Create group**):

1. Create group **`ADMIN`**
2. Create group **`STUDENT`**
3. Add your demo admin user to `ADMIN`, your demo student user to `STUDENT`

## How to run everything

```bash
docker compose up --build
```

One command starts: PostgreSQL for `users-service` (5433), PostgreSQL for `unifinanzas-service` (5434), pgAdmin (5050), both microservices (8081, 8082), and **nginx** (8080) as the single entry point. Nothing needs to exist beforehand. Data persists across restarts (Docker volumes, not in-memory).

Nothing needs to exist beforehand — the database and its tables are created automatically on first startup.

## Database explorer (pgAdmin)

1. `http://localhost:5050` → log in with `admin@unifinanzas.com` / `admin123`
2. Add two servers:
   - `postgres-users` : 5432 / `users_db` / `users_service` / `changeme`
   - `postgres-finance` : 5432 / `finance_db` / `finance_service` / `changeme`

## Postman

Import `postman/UniFinanzas.postman_collection.json`. It already comes with the OAuth 2.0 config filled in (Auth URL, Token URL, Client ID, scope, callback) at the collection level — every request inherits the token automatically once you get it. Folders: **Users Service** and **Finance Service** (Categories, Transactions, Goals), matching every endpoint in the table above.

Get the token once (collection → Authorization tab → **Get New Access Token** → log in with your demo user), then every request just works.

## Testing (through nginx, port 8080)

You'll need a Cognito **access_token** (not id_token) — for now, before the mobile app exists, get one manually, e.g. via `aws cognito-idp initiate-auth` with the `USER_PASSWORD_AUTH` flow, and read `AccessToken` from the response.

```bash
# Profile (auto-created on first call)
curl -H "Authorization: Bearer <ACCESS_TOKEN>" http://localhost:8080/users/me

# Create a transaction
curl -X POST http://localhost:8080/finance/transactions \
  -H "Authorization: Bearer <ACCESS_TOKEN>" -H "Content-Type: application/json" \
  -d '{"category": "Food", "type": "EXPENSE", "amount": 8.5, "date": "2026-08-01", "description": "Lunch"}'

# Create a goal
curl -X POST http://localhost:8080/finance/goals \
  -H "Authorization: Bearer <ACCESS_TOKEN>" -H "Content-Type: application/json" \
  -d '{"name": "Certification course", "goalType": "ACADEMIC", "targetAmount": 200, "targetDate": "2026-12-01"}'

# Contribution history for a goal
curl -H "Authorization: Bearer <ACCESS_TOKEN>" http://localhost:8080/finance/goals/1/contributions

# Admin-only
curl -H "Authorization: Bearer <ADMIN_ACCESS_TOKEN>" http://localhost:8080/admin/users
```

## Resetting the database after a schema change

The `Transaction` and `Contribution` entities changed shape recently (category went from its own table back to a plain text field, and `contributions` is new). Hibernate's `ddl-auto=update` only *adds* things — it won't cleanly remove the old `category_id` column or its foreign key. If you already ran this before, wipe the finance database and start clean:

```bash
docker compose down
docker volume rm unifinanzas-architecture_postgres_finance_data
docker compose up --build
```

(This only removes the *finance* database — `users-service`'s data and your Cognito users are untouched.)

If you'd rather just start everything from zero (also fine, `users-service` just re-creates profiles automatically on next login):
```bash
docker compose down -v
docker compose up --build
```

## Status

- [x] Phase 1 — repo skeleton, docker-compose, PostgreSQL, pgAdmin
- [x] Phase 2 — `users-service` (profile by `sub`, JIT provisioning, admin enable/disable, Cognito Groups for role)
- [x] nginx reverse proxy as single entry point
- [x] Phase 3 — `unifinanzas-service` (Transaction, Goal, Contribution entities, logical delete)
- [ ] Phase 4 — Jira backlog + Git branch conventions
