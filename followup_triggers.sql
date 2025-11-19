/* =========================================================================
   followup_triggers.sql
   Purpose: Add database-side follow-up scheduling rules via two triggers
   Author:  (your name)
   Date:    (today)
   Usage:   Run this as the schema owner that owns FOLLOW_UPS table
   ========================================================================= */

-- BEFORE INSERT: defaults + validate scheduled date + created_date
CREATE OR REPLACE TRIGGER trg_followup_before_insert
BEFORE INSERT ON FOLLOW_UPS
FOR EACH ROW
BEGIN
    -- Prevent scheduling in the past
    IF :NEW.SCHEDULED_DATE IS NOT NULL AND :NEW.SCHEDULED_DATE < SYSDATE THEN
        RAISE_APPLICATION_ERROR(-20001, 'Scheduled date cannot be in the past');
    END IF;

    -- Default status
    IF :NEW.STATUS IS NULL THEN
        :NEW.STATUS := 'PENDING';
    END IF;

    -- Default priority
    IF :NEW.PRIORITY IS NULL THEN
        :NEW.PRIORITY := 'MEDIUM';
    END IF;

    -- Default follow-up type
    IF :NEW.FOLLOWUP_TYPE IS NULL THEN
        :NEW.FOLLOWUP_TYPE := 'GENERAL';
    END IF;

    -- Auto-set created date
    IF :NEW.CREATED_DATE IS NULL THEN
        :NEW.CREATED_DATE := SYSDATE;
    END IF;
END;
/
SHOW ERRORS TRIGGER trg_followup_before_insert;
-- -------------------------------------------------------------------------

-- BEFORE UPDATE: validate scheduled date, set completed_date if status -> COMPLETED
CREATE OR REPLACE TRIGGER trg_followup_before_update
BEFORE UPDATE ON FOLLOW_UPS
FOR EACH ROW
BEGIN
    -- If scheduled date supplied and earlier than now, forbid
    IF :NEW.SCHEDULED_DATE IS NOT NULL AND :NEW.SCHEDULED_DATE < SYSDATE THEN
        RAISE_APPLICATION_ERROR(-20002, 'Scheduled date cannot be earlier than now');
    END IF;

    -- If status changes to COMPLETED, set completed date
    IF (:OLD.STATUS IS NULL OR :OLD.STATUS <> 'COMPLETED') AND :NEW.STATUS = 'COMPLETED' THEN
        :NEW.COMPLETED_DATE := SYSDATE;
    END IF;

    -- Default follow-up type if missing
    IF :NEW.FOLLOWUP_TYPE IS NULL THEN
        :NEW.FOLLOWUP_TYPE := 'GENERAL';
    END IF;
END;
/
SHOW ERRORS TRIGGER trg_followup_before_update;
-- -------------------------------------------------------------------------

-- OPTIONAL: quick check query (not executed automatically)
-- SELECT trigger_name, status FROM user_triggers WHERE trigger_name LIKE 'TRG_FOLLOWUP%';
