\c mosip_pms

-- =====================================================================================
-- [1.3.0 → 1.4.0] Spring Batch 6 job instance sequence
-- =====================================================================================

-- Spring Batch 6 (Spring Boot 4) reads pms.batch_job_instance_seq; earlier versions used pms.batch_job_seq.
-- Renaming keeps the current value, so job instance ids continue and never repeat.
-- Safe to run again: nothing happens if the sequence is already renamed or missing.
DO $$
BEGIN
    IF to_regclass('pms.batch_job_seq') IS NOT NULL AND to_regclass('pms.batch_job_instance_seq') IS NULL THEN
        ALTER SEQUENCE pms.batch_job_seq RENAME TO batch_job_instance_seq;
    END IF;
END $$;
