#!/usr/bin/env bash
# Repo-side checks of the local-run setup (MOSIP-45836). Local-only tooling: changes nothing in any environment deployment.
# Usage: local-dev-setup/tests/check-setup.sh [--live]     (or: run-local.sh check [--live])
# Static checks read files only (no stack needed). --live also queries a running stack (read-only) and skips
# those checks with a message when the stack is down.
# Exit codes: 0 all checks passed, 1 at least one failed, 64 bad option. Output: one PASS/FAIL line per check.
# CHECK_SETUP_ROOT=<dir> points the checks at another copy of the repo (used to prove that the checks can fail).

HERE="$(cd "$(dirname "$0")" && pwd)"
ROOT="${CHECK_SETUP_ROOT:-$(cd "$HERE/../.." && pwd)}"
LDS="$ROOT/local-dev-setup"
COMPOSE="$LDS/deps/docker-compose.yml"
CONFIG_DIR="$LDS/deps/mosip-config"
INIT_SH="$LDS/deps/db/init.sh"
LOCAL_README="$LDS/README.md"
ROOT_README="$ROOT/README.md"

LIVE=""
for a in "$@"; do
  case "$a" in
    --live) LIVE=1 ;;
    *) printf 'check-setup: unknown option %s (use --live)\n' "$a" >&2; exit 64 ;;
  esac
done

FAILS=0; PASSES=0
pass() { printf 'PASS  %s\n' "$1"; PASSES=$((PASSES + 1)); }
fail() { printf 'FAIL  %s (%s)\n' "$1" "$2"; FAILS=$((FAILS + 1)); }
# check <description> <detail-if-failed> <command...>
check() { local d="$1" w="$2"; shift 2; if "$@" >/dev/null 2>&1; then pass "$d"; else fail "$d" "$w"; fi; }
# section <file> <heading> : the lines of a '## <heading>' section, up to the next '## ' heading (CR stripped)
section() { tr -d '\r' < "$1" | awk -v h="## $2" '$0 == h {on=1; next} /^## / {on=0} on'; }

# ---- 1. every published port in the compose file is bound to 127.0.0.1 ----
published_ports() {
  tr -d '\r' < "$COMPOSE" | awk '
    /^[[:space:]]*ports:[[:space:]]*$/ { match($0, /[^ ]/); ind=RSTART; inports=1; next }
    inports {
      if ($0 ~ /^[[:space:]]*-[[:space:]]/) { sub(/^[[:space:]]*-[[:space:]]*/, ""); gsub(/["'\'']/, ""); print; next }
      if ($0 ~ /^[[:space:]]*(#.*)?$/) next
      inports=0
    }'
}
if [ ! -f "$COMPOSE" ]; then
  fail "compose file present" "missing $COMPOSE"
else
  ports="$(published_ports)"
  n="$(printf '%s\n' "$ports" | grep -c .)"
  unbound="$(printf '%s\n' "$ports" | grep -v '^127\.0\.0\.1:' | grep .)"
  if [ "$n" -lt 1 ]; then fail "published ports are bound to 127.0.0.1" "no published ports found in docker-compose.yml"
  elif [ -n "$unbound" ]; then fail "published ports are bound to 127.0.0.1" "not bound: $(printf '%s' "$unbound" | tr '\n' ' ')"
  else pass "all $n published ports in docker-compose.yml are bound to 127.0.0.1"; fi
fi

# ---- 2. config server mounts the bundled mosip-config, which holds the two PMS files ----
check "config-server mounts ./mosip-config read-only at /mosip-config" "mount line missing in docker-compose.yml" \
  grep -Eq '^[[:space:]]*-[[:space:]]*\./mosip-config:/mosip-config:ro' "$COMPOSE"
check "config-server native search location is file:/mosip-config" "SPRING_CLOUD_CONFIG_SERVER_NATIVE_SEARCH_LOCATIONS not set to file:/mosip-config" \
  grep -Eq 'NATIVE_SEARCH_LOCATIONS:[[:space:]]*file:/mosip-config[[:space:]]*$' "$COMPOSE"
check "bundled mosip-config directory exists (local-dev-setup/deps/mosip-config)" "directory missing" test -d "$CONFIG_DIR"
for f in partner-management-default.properties application-default.properties; do
  check "mosip-config/$f exists and is not empty" "file missing or empty" test -s "$CONFIG_DIR/$f"
done

# ---- 3. the postgres init script creates the four databases ----
check "init.sh creates mosip_pms (db.sql with mosipdbname=mosip_pms)" "no mosip_pms creation" \
  grep -Eq 'psql_su .*-f db\.sql .*-v mosipdbname=mosip_pms' "$INIT_SH"
check "init.sh creates mosip_keymgr" "no CREATE DATABASE mosip_keymgr" grep -q 'CREATE DATABASE mosip_keymgr' "$INIT_SH"
loop_names="$(sed -n 's/^for d in \(.*\); do[[:space:]]*$/\1/p' "$INIT_SH" 2>/dev/null | head -n 1)"
for d in ida audit; do
  if printf ' %s ' "$loop_names" | grep -q " $d " && grep -q 'CREATE DATABASE mosip_\${d}' "$INIT_SH" && [ -s "$LDS/deps/db/$d.sql" ]; then
    pass "init.sh creates mosip_$d (loop entry, CREATE DATABASE, and deps/db/$d.sql present)"
  else
    fail "init.sh creates mosip_$d" "not in the 'for d in ...' loop, no CREATE DATABASE mosip_\${d}, or deps/db/$d.sql missing"
  fi
done

# ---- 4. documentation facts ----
check "root README: 'Run locally' section links to local-dev-setup/README.md" "link missing in the section" \
  bash -c "$(declare -f section); section '$ROOT_README' 'Run locally' | grep -Fq '(local-dev-setup/README.md)'"
check "local-dev-setup/README.md says 'local-only; changes nothing in environment deployment'" "sentence missing" \
  grep -Fq 'local-only; changes nothing in environment deployment' "$LOCAL_README"
check "root README names mosip-config as the configuration source" "no mosip-config link in its Configuration section" \
  bash -c "$(declare -f section); section '$ROOT_README' 'Configuration' | grep -Eq '\\[mosip-config\\]\\(https://github.com/mosip/mosip-config'"

# ---- 5. live checks (opt-in; read-only) ----
if [ -n "$LIVE" ]; then
  DB_PORT="${DB_PORT:-5455}"; CONFIG_PORT="${CONFIG_PORT:-51000}"
  if ! command -v docker >/dev/null 2>&1 || ! docker info >/dev/null 2>&1; then
    printf 'SKIP  live checks: Docker is not running (start the stack with run-local.sh start)\n'
  else
    dbs="$(docker compose -p pms-local -f "$COMPOSE" exec -T postgres sh -c \
      'PGPASSWORD="$POSTGRES_PASSWORD" psql -h 127.0.0.1 -U postgres -tAc "select datname from pg_database"' 2>/dev/null < /dev/null | tr -d '\r')"
    if [ -z "$dbs" ]; then
      printf 'SKIP  live database checks: the postgres container is not running (start the stack with run-local.sh start)\n'
    else
      for d in mosip_pms mosip_keymgr mosip_ida mosip_audit; do
        if printf '%s\n' "$dbs" | grep -qx "$d"; then pass "live: database $d exists"; else fail "live: database $d exists" "not in pg_database"; fi
      done
    fi
    cfg="$(curl -s --connect-timeout 3 --max-time 10 "http://localhost:${CONFIG_PORT}/config/partner-management/default" 2>/dev/null)"
    if [ -z "$cfg" ]; then
      printf 'SKIP  live config checks: the config server does not answer on port %s\n' "$CONFIG_PORT"
    else
      for k in mosip.pms.required.roles mosip.pms.misp.partner.type mosip.pms.ca.signed.partner.certificate.available; do
        if printf '%s' "$cfg" | grep -Fq "\"$k\""; then pass "live: config server serves $k"; else fail "live: config server serves $k" "key not in /config/partner-management/default"; fi
      done
    fi
  fi
fi

printf 'check-setup: %d passed, %d failed\n' "$PASSES" "$FAILS"
[ "$FAILS" -eq 0 ] && exit 0
exit 1
