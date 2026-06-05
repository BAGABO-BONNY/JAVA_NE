# Utility Billing System

**WASAC / REG** postpaid utility billing backend for water and electricity. Built with Spring Boot 3.4, PostgreSQL, Flyway, JWT security, database triggers, and email notifications.

---

## Tech Stack

| Layer | Technology |
|---|---|
| Framework | Spring Boot 3.4.5 |
| Language | Java 21 |
| Security | Spring Security + JWT |
| Database | PostgreSQL |
| Migrations | Flyway (V1–V20) |
| API Docs | SpringDoc OpenAPI (Swagger UI) |
| Email | Spring Mail (async SMTP) |

---

## Prerequisites

- **Java 21+**
- **Maven 3.9+**
- **PostgreSQL 12+** (running locally or remote)
- **Gmail app password** (optional, for email notifications)

---

## How to Run — Step by Step

### Stage 1 — Clone the project

```bash
git clone <your-repo-url>
cd JavaT
```

### Stage 2 — Create the PostgreSQL database

Connect to PostgreSQL and run:

```sql
CREATE DATABASE javat;
```

Default connection in `application.properties`:

- Host: `127.0.0.1`
- Port: `5433`
- Database: `javat`
- User: `postgres`
- Password: `postgres`

Adjust port/credentials if your setup differs.

### Stage 3 — Configure local secrets (recommended)

Create `src/main/resources/application-local.properties` (gitignored):

```properties
# Database
spring.datasource.url=jdbc:postgresql://127.0.0.1:5433/javat
spring.datasource.username=postgres
spring.datasource.password=your_password

# JWT (generate: openssl rand -base64 32)
app.jwt.secret=your-base64-secret-here

# SMTP — required for Task 6 email notifications
spring.mail.username=your-email@gmail.com
spring.mail.password=your-16-char-gmail-app-password
app.mail.from=noreply@yourdomain.com
app.mail.from-name=Utility Billing System
app.mail.base-url=http://localhost:8080
```

> Gmail: enable 2FA, then create an **App Password** at Google Account → Security.

### Stage 4 — Build the project

```bash
mvn clean package -DskipTests
```

Or run tests:

```bash
mvn test
```

### Stage 5 — Start the application

```bash
mvn spring-boot:run
```

On startup, **Flyway** automatically applies all migrations (tables, seed data, **database triggers** for Task 6).

If port 8080 is busy:

```bash
mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=8081
```

### Stage 6 — Open Swagger UI

```
http://localhost:8080/swagger-ui.html
```

Click **Authorize** → enter `Bearer <token>` from login.

### Stage 7 — Import Postman collection

Import:

```
postman/WASAC-Utility-Billing.postman_collection.json
```

Run **Authentication → Login Admin/Operator/Finance/Customer** first (tokens auto-save).

### Stage 8 — End-to-end test flow

| Step | Role | Action |
|------|------|--------|
| 1 | Operator | Capture meter reading |
| 2 | Finance | Generate bill from reading |
| 3 | — | DB trigger inserts notification + **email sent** |
| 4 | Finance | Record partial payment |
| 5 | Finance | Record remaining payment → bill **PAID** |
| 6 | Customer | `GET /api/v1/notifications/me` |

### Stage 9 — Verify database triggers (optional)

```sql
-- Confirm trigger functions exist
\df fn_*

-- Confirm triggers on bills and payments
SELECT tgname, tgrelid::regclass FROM pg_trigger
WHERE tgname IN ('trg_bill_generated', 'trg_payment_processed');

-- View notifications and email delivery flag
SELECT id, notification_type, message, email_sent, related_bill_id
FROM notifications ORDER BY id DESC;
```

---

## Seeded Users

Password for all: **`Admin@1234`**

| Email | Role |
|-------|------|
| admin@javat.com | ADMIN |
| operator@wasac.rw | OPERATOR |
| finance@wasac.rw | FINANCE |
| customer@wasac.rw | CUSTOMER |

---

## Exam Tasks Summary

| Task | Feature | Key endpoints |
|------|---------|---------------|
| 1 | Auth & users | `/api/v1/auth/*`, `/api/v1/users/*` |
| 2 | Customers & meters | `/api/v1/customers/*`, `/api/v1/meters/*` |
| 3 | Meter readings | `/api/v1/meter-readings` |
| 4 | Tariffs & billing | `/api/v1/tariffs/*`, `/api/v1/bills/*` |
| 5 | Payments | `/api/v1/payments` |
| 6 | DB triggers + email | Triggers in `V17__billing_triggers.sql`, `/api/v1/notifications/*` |

See **UTILITY_BILLING.md** for ERD, flow diagrams, and admin workflow.

---

## Project Structure

```
src/main/java/com/spring/JavaT/
├── auth/           Task 1 — JWT login, register
├── user/           Task 1 — roles, promote staff
├── customer/       Task 2 — customer CRUD
├── meter/          Task 2 — meter install, activate/deactivate
├── reading/        Task 3 — meter readings
├── tariff/         Task 4 — tariff versions, calculator
├── billing/        Task 4/5 — bill generation
├── payment/        Task 5 — partial/full payments
└── notification/   Task 6 — in-app + email notifications

src/main/resources/db/migration/   Flyway SQL (V1–V20)
postman/                           Postman collection
```

---

## Troubleshooting

| Issue | Fix |
|-------|-----|
| Port 8080 in use | Use `--server.port=8081` or stop the other process |
| Flyway checksum error | Do not edit already-applied migration files |
| Login fails | Trim email whitespace; use seeded credentials above |
| No emails sent | Set SMTP credentials in `application-local.properties` |
| DB connection refused | Ensure PostgreSQL is running on the configured port |

---

## License

Academic / exam project — WASAC Utility Billing System.
"# JAVA_NE" 
"# JAVA_NE" 
