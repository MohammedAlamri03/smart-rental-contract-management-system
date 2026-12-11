-- Payment state (chosen by the landlord):
--   Auto      = paid automatically on the due date (default)
--   Paid      = recorded by the landlord
--   Late      = the tenant did not pay
--   Postponed = moved to a later due date
ALTER TABLE payments
    ADD COLUMN state VARCHAR(20) NOT NULL DEFAULT 'Auto'
        CHECK (state IN ('Auto', 'Paid', 'Late', 'Postponed'));

-- Payments that were already recorded stay recorded
UPDATE payments SET state = 'Paid' WHERE paid_date IS NOT NULL;
