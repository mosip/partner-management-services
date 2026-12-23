-- Local mosip_ida schema for the run (local-only). Idempotent: run-local start re-applies it to an existing volume.
-- Only the tables the API TestRig cleanup touches (api-test partnerRevampDataDeleteQueriesForIDA.txt):
--   delete from ida.ca_cert_store where cert_subject like '...';
--   delete from ida.oidc_client_data where partner_id = '...';
-- Executed against mosip_ida by init.sh.

CREATE SCHEMA IF NOT EXISTS ida;
ALTER DATABASE mosip_ida SET search_path TO ida,pg_catalog,public;

CREATE TABLE IF NOT EXISTS ida.ca_cert_store (
    cert_id character varying(36) NOT NULL,
    cert_subject character varying(500) NOT NULL,
    cert_issuer character varying(500) NOT NULL,
    issuer_id character varying(36) NOT NULL,
    cert_not_before timestamp,
    cert_not_after timestamp,
    crl_uri character varying(120),
    cert_data character varying,
    cert_thumbprint character varying(100),
    cert_serial_no character varying(50),
    partner_domain character varying(36),
    cr_by character varying(256),
    cr_dtimes timestamp,
    upd_by character varying(256),
    upd_dtimes timestamp,
    is_deleted boolean DEFAULT FALSE,
    del_dtimes timestamp,
    CONSTRAINT pk_cacs_id PRIMARY KEY (cert_id)
);

CREATE TABLE IF NOT EXISTS ida.oidc_client_data (
    oidc_client_id character varying(100) NOT NULL,
    oidc_client_name character varying(100),
    partner_id character varying(36),
    policy_id character varying(36),
    logo_uri character varying(2048),
    redirect_uris character varying,
    grant_types character varying,
    client_auth_methods character varying,
    client_status character varying(20),
    cr_by character varying(256),
    cr_dtimes timestamp,
    upd_by character varying(256),
    upd_dtimes timestamp,
    is_deleted boolean DEFAULT FALSE,
    del_dtimes timestamp,
    CONSTRAINT pk_oidcc_id PRIMARY KEY (oidc_client_id)
);

-- Tables IDA fills after it consumes the PMS WebSub events; the local websub-stub writes them (see websub-stub/hub.js).
-- Columns follow the PMS publish DTOs (PartnerDataPublishDto, PolicyPublishDto, APIKeyDataPublishDto,
-- MISPDataPublishDto, ClientPublishDto), not a copy of the IDA DDL.
ALTER TABLE ida.oidc_client_data ADD COLUMN IF NOT EXISTS user_claims character varying;
ALTER TABLE ida.oidc_client_data ADD COLUMN IF NOT EXISTS auth_context_refs character varying;

CREATE TABLE IF NOT EXISTS ida.partner_data (
    partner_id character varying(36) NOT NULL,
    partner_name character varying(128),
    certificate_data character varying,
    partner_status character varying(36),
    cr_by character varying(256),
    cr_dtimes timestamp,
    upd_by character varying(256),
    upd_dtimes timestamp,
    is_deleted boolean DEFAULT FALSE,
    del_dtimes timestamp,
    CONSTRAINT pk_partner_data_id PRIMARY KEY (partner_id)
);

CREATE TABLE IF NOT EXISTS ida.policy_data (
    policy_id character varying(36) NOT NULL,
    policy_data character varying,
    policy_name character varying(128),
    policy_description character varying(256),
    policy_status character varying(36),
    policy_commence_on timestamp,
    policy_expires_on timestamp,
    cr_by character varying(256),
    cr_dtimes timestamp,
    upd_by character varying(256),
    upd_dtimes timestamp,
    is_deleted boolean DEFAULT FALSE,
    del_dtimes timestamp,
    CONSTRAINT pk_policy_data_id PRIMARY KEY (policy_id)
);

CREATE TABLE IF NOT EXISTS ida.api_key_data (
    api_key_id character varying(36) NOT NULL,
    api_key_commence_on timestamp,
    api_key_expires_on timestamp,
    api_key_status character varying(36),
    cr_by character varying(256),
    cr_dtimes timestamp,
    upd_by character varying(256),
    upd_dtimes timestamp,
    is_deleted boolean DEFAULT FALSE,
    del_dtimes timestamp,
    CONSTRAINT pk_api_key_data_id PRIMARY KEY (api_key_id)
);

CREATE TABLE IF NOT EXISTS ida.partner_mapping (
    api_key_id character varying(36) NOT NULL,
    partner_id character varying(36) NOT NULL,
    policy_id character varying(36) NOT NULL,
    cr_by character varying(256),
    cr_dtimes timestamp,
    upd_by character varying(256),
    upd_dtimes timestamp,
    is_deleted boolean DEFAULT FALSE,
    del_dtimes timestamp,
    CONSTRAINT pk_partner_mapping_id PRIMARY KEY (api_key_id)
);

CREATE TABLE IF NOT EXISTS ida.misp_license_data (
    license_key character varying(255) NOT NULL,
    misp_id character varying(36),
    misp_commence_on timestamp,
    misp_expires_on timestamp,
    misp_status character varying(36),
    cr_by character varying(256),
    cr_dtimes timestamp,
    upd_by character varying(256),
    upd_dtimes timestamp,
    is_deleted boolean DEFAULT FALSE,
    del_dtimes timestamp,
    CONSTRAINT pk_misp_license_data_id PRIMARY KEY (license_key)
);
