\c mosip_pms

-- =====================================================================================
-- [1.3.0 → 1.4.0] Rollback of the 1.4.0 changes
-- =====================================================================================

-- -------------------------------------------------------------------------------------------------
-- [1.3.0 → 1.4.0] Spring Batch 6 job instance sequence
-- -------------------------------------------------------------------------------------------------

-- Restore the sequence name read by Spring Batch 5, keeping its current value.
-- Safe to run again: nothing happens if the sequence is already renamed back or missing.
DO $$
BEGIN
    IF to_regclass('pms.batch_job_instance_seq') IS NOT NULL AND to_regclass('pms.batch_job_seq') IS NULL THEN
        ALTER SEQUENCE pms.batch_job_instance_seq RENAME TO batch_job_seq;
    END IF;
END $$;
