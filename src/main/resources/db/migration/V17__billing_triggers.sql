-- V17 — Database triggers for bill and payment notifications
CREATE OR REPLACE FUNCTION fn_notify_bill_generated()
RETURNS TRIGGER AS $$
DECLARE
    v_customer_name VARCHAR(120);
    v_month_label   VARCHAR(20);
BEGIN
    SELECT CONCAT(c.first_name, ' ', c.last_name)
    INTO v_customer_name
    FROM customers c
    WHERE c.id = NEW.customer_id;

    v_month_label := TO_CHAR(MAKE_DATE(NEW.billing_year, NEW.billing_month, 1), 'Month YYYY');

    INSERT INTO notifications (
        customer_id, user_id, message, notification_type, related_bill_id,
        created_at, updated_at, created_by, updated_by, deleted, status
    )
    SELECT
        NEW.customer_id,
        c.user_id,
        FORMAT('Dear %s, Your %s utility bill of %s FRW has been successfully processed.',
               v_customer_name, v_month_label, NEW.total_amount),
        'BILL_GENERATED',
        NEW.id,
        NOW(), NOW(), 'system', 'system', FALSE, 'ACTIVE'
    FROM customers c
    WHERE c.id = NEW.customer_id;

    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

DROP TRIGGER IF EXISTS trg_bill_generated ON bills;
CREATE TRIGGER trg_bill_generated
    AFTER INSERT ON bills
    FOR EACH ROW
    EXECUTE FUNCTION fn_notify_bill_generated();

CREATE OR REPLACE FUNCTION fn_process_payment()
RETURNS TRIGGER AS $$
DECLARE
    v_total_paid    NUMERIC(12, 2);
    v_bill_total    NUMERIC(12, 2);
    v_customer_id   BIGINT;
    v_billing_month INT;
    v_billing_year  INT;
    v_customer_name VARCHAR(120);
    v_month_label   VARCHAR(20);
    v_user_id       BIGINT;
BEGIN
    SELECT total_amount, customer_id, billing_month, billing_year
    INTO v_bill_total, v_customer_id, v_billing_month, v_billing_year
    FROM bills
    WHERE id = NEW.bill_id;

    SELECT COALESCE(SUM(amount), 0)
    INTO v_total_paid
    FROM payments
    WHERE bill_id = NEW.bill_id AND deleted = FALSE;

    UPDATE bills
    SET amount_paid         = v_total_paid,
        outstanding_balance = GREATEST(v_bill_total - v_total_paid, 0),
        bill_status         = CASE
                                WHEN v_total_paid >= v_bill_total THEN 'PAID'
                                ELSE bill_status
                              END,
        updated_at          = NOW(),
        updated_by          = 'system'
    WHERE id = NEW.bill_id;

    IF v_total_paid >= v_bill_total THEN
        SELECT CONCAT(c.first_name, ' ', c.last_name), c.user_id
        INTO v_customer_name, v_user_id
        FROM customers c
        WHERE c.id = v_customer_id;

        v_month_label := TO_CHAR(MAKE_DATE(v_billing_year, v_billing_month, 1), 'Month YYYY');

        INSERT INTO notifications (
            customer_id, user_id, message, notification_type, related_bill_id,
            created_at, updated_at, created_by, updated_by, deleted, status
        ) VALUES (
            v_customer_id,
            v_user_id,
            FORMAT('Dear %s, Your %s utility bill of %s FRW has been successfully processed.',
                   v_customer_name, v_month_label, v_bill_total),
            'PAYMENT_RECEIVED',
            NEW.bill_id,
            NOW(), NOW(), 'system', 'system', FALSE, 'ACTIVE'
        );
    END IF;

    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

DROP TRIGGER IF EXISTS trg_payment_processed ON payments;
CREATE TRIGGER trg_payment_processed
    AFTER INSERT ON payments
    FOR EACH ROW
    EXECUTE FUNCTION fn_process_payment();
