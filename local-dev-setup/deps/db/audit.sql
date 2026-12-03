-- Minimal mosip_audit schema for the local run (local-only).
-- Only the table the API TestRig AuditValidator cleans up:
--   delete from audit.app_audit_log where cr_by = '...';
-- Executed against mosip_audit by init.sh.

CREATE SCHEMA IF NOT EXISTS audit;
ALTER DATABASE mosip_audit SET search_path TO audit,pg_catalog,public;

CREATE TABLE IF NOT EXISTS audit.app_audit_log (
    log_id character varying(64) NOT NULL,
    log_dtimes timestamp NOT NULL,
    log_desc character varying(2048),
    event_id character varying(64) NOT NULL,
    event_type character varying(64) NOT NULL,
    event_name character varying(128) NOT NULL,
    action_dtimes timestamp NOT NULL,
    host_name character varying(128) NOT NULL,
    host_ip character varying(256) NOT NULL,
    session_user_id character varying(256) NOT NULL,
    session_user_name character varying(128),
    app_id character varying(64) NOT NULL,
    app_name character varying(128) NOT NULL,
    module_id character varying(64),
    module_name character varying(128),
    ref_id character varying(64),
    ref_id_type character varying(64),
    cr_by character varying(256) NOT NULL,
    cr_dtimes timestamp NOT NULL DEFAULT now(),
    CONSTRAINT pk_audit_log_id PRIMARY KEY (log_id)
);
