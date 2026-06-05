# Utility Billing System — Technical Reference

WASAC / REG postpaid water & electricity billing backend.

## ERD

```mermaid
erDiagram
    USERS ||--o| CUSTOMERS : "portal login"
    CUSTOMERS ||--|{ METERS : has
    METERS ||--|{ METER_READINGS : records
    METERS ||--|{ BILLS : billed
    CUSTOMERS ||--|{ BILLS : receives
    METER_READINGS ||--|| BILLS : generates
    TARIFFS ||--|{ BILLS : applies
    BILLS ||--|{ PAYMENTS : paid_by
    CUSTOMERS ||--|{ NOTIFICATIONS : receives
    USERS ||--o{ METER_READINGS : captures
    USERS ||--o{ PAYMENTS : records

    USERS {
        bigint id PK
        string email UK
        enum role "ADMIN|OPERATOR|FINANCE|CUSTOMER"
        enum status "ACTIVE|INACTIVE"
    }

    CUSTOMERS {
        bigint id PK
        string national_id UK
        string email UK
        enum status
    }

    METERS {
        bigint id PK
        string meter_number UK
        enum meter_type "WATER|ELECTRICITY"
        enum status
    }

    BILLS {
        bigint id PK
        decimal total_amount
        decimal outstanding_balance
        enum bill_status "ISSUED|PAID|..."
    }

    PAYMENTS {
        bigint id PK
        bigint bill_id FK
        decimal amount
        enum payment_method
    }

    NOTIFICATIONS {
        bigint id PK
        text message
        enum notification_type
        boolean email_sent
    }
```

## Application Flow

```mermaid
flowchart TD
    A[Client / Postman / Swagger] --> B{JWT Valid?}
    B -->|No| C[401 Unauthorized]
    B -->|Yes| D{Role Check}
    D --> E[AuthController]
    D --> F[CustomerController]
    D --> G[MeterController]
    D --> H[MeterReadingController]
    D --> I[TariffController]
    D --> J[BillController]
    D --> K[PaymentController]
    D --> L[NotificationController]

    J --> M[(PostgreSQL)]
    K --> M
    M --> N[Trigger: trg_bill_generated]
    M --> O[Trigger: trg_payment_processed]
    N --> P[notifications table]
    O --> P
    P --> Q[NotificationEmailService]
    Q --> R[EmailService SMTP]
```

## Task 6 — Database Routines & Messaging

### Migrations

| File | Purpose |
|------|---------|
| `V16__create_notifications_table.sql` | Notifications table |
| `V17__billing_triggers.sql` | Trigger functions + triggers |
| `V20__notification_email_sent.sql` | `email_sent` flag for SMTP tracking |

### Trigger: Bill generation (`trg_bill_generated`)

- **Fires:** `AFTER INSERT` on `bills`
- **Function:** `fn_notify_bill_generated()`
- **Action:** Inserts `BILL_GENERATED` notification

### Trigger: Full payment (`trg_payment_processed`)

- **Fires:** `AFTER INSERT` on `payments`
- **Function:** `fn_process_payment()`
- **Actions:**
  - Updates `amount_paid`, `outstanding_balance`, `bill_status`
  - Sets `PAID` when total paid ≥ bill total
  - Inserts `PAYMENT_RECEIVED` notification on full payment

### Message format (both triggers)

```
Dear <CustomerName>, Your <Month/Year> utility bill of <Amount> FRW has been successfully processed.
```

### Email delivery

1. DB trigger inserts row into `notifications` (`email_sent = false`)
2. Java calls `NotificationEmailService.dispatchPendingForBill()` after bill/payment
3. `EmailService` sends HTML email asynchronously
4. Row marked `email_sent = true`

### Verify in PostgreSQL

```sql
\df fn_*

SELECT tgname, tgrelid::regclass FROM pg_trigger
WHERE tgname IN ('trg_bill_generated', 'trg_payment_processed');

SELECT id, notification_type, message, email_sent FROM notifications;
```

## Seeded Users

Password: **`Admin@1234`**

| Email | Role |
|-------|------|
| admin@javat.com | ADMIN |
| operator@wasac.rw | OPERATOR |
| finance@wasac.rw | FINANCE |
| customer@wasac.rw | CUSTOMER |

## Quick Test Flow

1. Login → `POST /api/v1/auth/login`
2. Capture reading (operator) → `POST /api/v1/meter-readings`
3. Generate bill (finance) → `POST /api/v1/bills/generate`
4. Record payment(s) → `POST /api/v1/payments`
5. View notifications (customer) → `GET /api/v1/notifications/me`

- **Swagger UI:** http://localhost:8080/swagger-ui.html
- **Postman:** `postman/WASAC-Utility-Billing.postman_collection.json`

## Admin Workflow

1. Users self-register → role **CUSTOMER**
2. Admin lists users: `GET /api/v1/users?role=CUSTOMER`
3. Admin promotes: `PATCH /api/v1/users/{id}/promote` → `{ "role": "OPERATOR" }` or `"FINANCE"`
4. Admin manages customers: `GET/POST/PATCH /api/v1/customers`
