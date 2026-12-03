#!/bin/bash
# initdb.d entrypoint for the local PMS stack (local-only, runs once on an empty data volume).
# Mounts (docker-compose.yml): /pms-db = db_scripts/mosip_pms (read-only), /local-db = this db/ folder (read-only).
# mosip_pms follows db_scripts/mosip_pms/deploy.sh order: role_dbuser, db, ddl, grants, dml.
set -e

export PGPASSWORD="${POSTGRES_PASSWORD}"
DBUSER_PWD="${DBUSER_PWD:-local-dummy-dbuser}"
SU_USER="${POSTGRES_USER:-postgres}"

psql_su() {
  psql -v ON_ERROR_STOP=1 --username="$SU_USER" --dbname=postgres "$@"
}

now() { date "+%m/%d/%Y %H:%M:%S"; }

# A checkout with core.autocrlf=true has CRLF in db_scripts; quoted multi-line CSV fields would then
# carry a CR into the seeded data. Work on a LF-normalised copy (the /pms-db mount stays read-only).
WORK=/tmp/pms-db
rm -rf "$WORK" /tmp/local-db
cp -r /pms-db "$WORK"
cp -r /local-db /tmp/local-db
find "$WORK" /tmp/local-db -type f \( -name '*.sql' -o -name '*.csv' \) -exec sed -i 's/\r$//' {} +

# ---- mosip_pms (the PMS database) ---------------------------------------
echo "$(now): mosip_pms: creating role pmsuser"
cd "$WORK"
psql_su -f role_dbuser.sql -v dbuserpwd="'${DBUSER_PWD}'" -v dbuname=pmsuser

echo "$(now): mosip_pms: creating database"
psql_su -f db.sql -v mosipdbname=mosip_pms
psql_su -f ddl.sql -v mosipdbname=mosip_pms -v dbuname=pmsuser

echo "$(now): mosip_pms: grants"
psql_su -f grants.sql -v mosipdbname=mosip_pms -v dbuname=pmsuser

echo "$(now): mosip_pms: loading seed data (dml)"
psql_su -a -b -f dml.sql -v mosipdbname=mosip_pms

# ---- mosip_keymgr (Key Manager schema; used by the keymanager container and rig cleanup) ----
echo "$(now): mosip_keymgr: creating role, database, schema"
psql_su -c "CREATE ROLE keymgruser WITH INHERIT LOGIN PASSWORD '${DBUSER_PWD}'"
psql_su -c "CREATE DATABASE mosip_keymgr ENCODING = 'UTF8' TABLESPACE = pg_default OWNER = postgres"
psql_su -d mosip_keymgr <<'SQL'
CREATE SCHEMA keymgr;
ALTER SCHEMA keymgr OWNER TO postgres;
ALTER DATABASE mosip_keymgr SET search_path TO keymgr,pg_catalog,public;
GRANT CONNECT ON DATABASE mosip_keymgr TO keymgruser;
GRANT USAGE ON SCHEMA keymgr TO keymgruser;
SQL

for f in key_alias key_policy_def key_store data_encrypt_keystore ca_cert_store \
         partner_cert_store licensekey_list licensekey_permission tsp_licensekey_map fk; do
  psql_su -d mosip_keymgr -f "/tmp/local-db/keymgr/keymgr-${f}.sql"
done

psql_su -d mosip_keymgr <<'SQL'
GRANT SELECT,INSERT,UPDATE,DELETE,TRUNCATE,REFERENCES ON ALL TABLES IN SCHEMA keymgr TO keymgruser;
ALTER DEFAULT PRIVILEGES IN SCHEMA keymgr GRANT SELECT,INSERT,UPDATE,DELETE,REFERENCES ON TABLES TO keymgruser;
\COPY keymgr.key_policy_def (app_id,key_validity_duration,is_active,cr_by,cr_dtimes,pre_expire_days,access_allowed) FROM '/tmp/local-db/keymgr-dml/keymgr-key_policy_def.csv' delimiter ',' HEADER csv
SQL

# Static, idempotent key_alias/key_store seed paired with the committed keystore keys/TEST-ONLY-pms-keymanager-ks.p12
# (default). KM_STATIC_SEED=false skips it: Key Manager then generates fresh keys into a fresh keystore.
if [ "${KM_STATIC_SEED:-true}" = "true" ]; then
  echo "$(now): mosip_keymgr: applying the static Key Manager seed (paired with TEST-ONLY-pms-keymanager-ks.p12)"
  psql_su -d mosip_keymgr -f /tmp/local-db/keymgr-dml/keymgr-static-seed.sql
else
  echo "$(now): mosip_keymgr: KM_STATIC_SEED=false, no static seed (Key Manager generates fresh keys)"
fi

# ---- mosip_ida, mosip_audit (minimal tables for the TestRig cleanup queries) ----
for d in ida audit; do
  echo "$(now): mosip_${d}: creating database and tables"
  psql_su -c "CREATE DATABASE mosip_${d} ENCODING = 'UTF8' TABLESPACE = pg_default OWNER = postgres"
  psql_su -d "mosip_${d}" -f "/tmp/local-db/${d}.sql"
done

echo "$(now): local database initialisation complete"
