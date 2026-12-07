#!/usr/bin/env bash
# Shared helpers for run-local.sh (sourced, never executed directly).
# Local-only tooling: nothing here changes any environment deployment.

# Exit codes (DESIGN section 8)
RC_OK=0; RC_FAIL=1; RC_PREREQ=2; RC_TIMEOUT=3; RC_NO_REPORT=4; RC_NOT_UP=5; RC_BUILD=6; RC_USAGE=64

# Remember which settings the caller set explicitly (smoke/test/stop fall back to .local/state.env otherwise).
for _v in PORT DB_PORT CONFIG_PORT MOCK_PORT KEYMANAGER_PORT WEBSUB_PORT; do eval "_set_$_v=\${$_v+1}"; done

# Defaults, overridable from the environment
PORT="${PORT:-9109}"
DB_PORT="${DB_PORT:-5455}"
CONFIG_PORT="${CONFIG_PORT:-51000}"
MOCK_PORT="${MOCK_PORT:-8090}"
KEYMANAGER_PORT="${KEYMANAGER_PORT:-8088}"
WEBSUB_PORT="${WEBSUB_PORT:-9191}"
START_TIMEOUT="${START_TIMEOUT:-240}"
COMPOSE_PROJECT="pms-local"

# native <path> : path form for native Windows programs (keytool, mvn, java, docker); unchanged elsewhere
native() { if command -v cygpath >/dev/null 2>&1; then cygpath -m "$1"; else printf '%s' "$1"; fi; }
LOCAL_DIR="${ROOT}/.local"
PID_FILE="${LOCAL_DIR}/pms.pid"
STATE_FILE="${LOCAL_DIR}/state.env"
PMS_RUN_JAR="${LOCAL_DIR}/pms/pms.jar"   # host PMS runs from this copy so Maven can rebuild target/ while it runs
PMS_LOG="${LOCAL_DIR}/logs/pms.log"
TOKEN_DIR="${ROOT}/local-dev-setup/deps/token-stub/static-tokens"
# Key Manager keys (see local-dev-setup/deps/keys/README.md). KM_STATIC_SEED=true (default): the committed test-only
# keystore + the static keymgr seed are used. KM_STATIC_SEED=false: init creates a fresh empty keystore with keytool and
# Key Manager generates new keys (use only with an empty keymgr DB: run-local stop --purge first).
KM_STATIC_SEED="${KM_STATIC_SEED:-true}"
export KM_STATIC_SEED
KEYSTORE_SEED_FILE="${ROOT}/local-dev-setup/deps/keys/TEST-ONLY-pms-keymanager-ks.p12"
# Working copy Key Manager reads/writes (bootstrap.sh copies the committed file here on first start in static mode).
KEYSTORE_FILE="${LOCAL_DIR}/keymanager/local-keystore.p12"
KEYSTORE_PASS="local-test-only"
COMPOSE_FILE="$(native "${ROOT}/local-dev-setup/deps/docker-compose.yml")"
COMPOSE_LOWMEM_FILE="$(native "${ROOT}/local-dev-setup/deps/docker-compose.low-mem.yml")"

say() { printf '%s\n' "$*"; }
err() { printf '%s\n' "$*" >&2; }

usage() {
  cat <<'USAGE'
Usage: run-local <command> [options]

Commands:
  init                 check JDK 21 / Maven / Docker, build the jars, prepare .local/
  start [--low-mem]    start the dependency containers and the PMS service
  smoke                run the smoke checks against the running stack
  stop [--purge] [--pms-only]
                       stop PMS and the containers (--purge also removes DB data,
                       --pms-only stops only the PMS JVM)
  restart [pms|deps]   restart one part without wiping the DB (default pms):
                       pms = stop and start the PMS process again (no rebuild);
                       deps = restart the dependency containers (volumes kept), then PMS
  test [smoke|smokeAndRegression]
                       run the API TestRig against the local stack (default: smoke)
  all [--low-mem]      init, start, smoke, test (stops at the first failure);
                       a PMS running during the rebuild is restarted onto the new jar
                       (plain 'start' stays a no-op while PMS runs: stop it first to use a new build)
  check [--live]       static checks of the local-run setup (ports, config mount, databases, docs);
                       --live also queries a running stack, skipped when it is down
  docker               start everything as containers (including PMS) and run smoke
  help                 show this text

Environment overrides: PORT DB_PORT CONFIG_PORT MOCK_PORT KEYMANAGER_PORT
WEBSUB_PORT START_TIMEOUT JAVA_HOME SKIP_BUILD JAVA_OPTS PMS_JAR KM_STATIC_SEED
SPRING_CLOUD_CONFIG_URI (config server URL PMS uses; default http://localhost:<CONFIG_PORT>/config)
JDK_JAVA_OPTIONS (JVM options read by the JVM; when set, no default -Xmx is added)
KM_STATIC_SEED=true (default) uses the committed test-only Key Manager keystore + static DB seed
(local-dev-setup/deps/keys/README.md); false creates a fresh keystore with keytool (needs an empty keymgr DB)
PMS_JAR=<path> runs that PMS jar instead of the one built under partner/ (use with SKIP_BUILD=1)

Exit codes: 0 ok, 1 failure, 2 prerequisite missing, 3 start timeout,
4 no TestRig report, 5 port in use / Docker down / PMS not UP, 6 api-test build
failed, 64 invalid command, argument or value.
USAGE
}

die_usage() {
  [ -n "$1" ] && err "run-local: $1"
  usage >&2
  exit "$RC_USAGE"
}

is_number() { case "$1" in ''|*[!0-9]*) return 1 ;; *) return 0 ;; esac; }

# Numeric env values must be numbers (invalid value -> usage, exit 64).
validate_env_values() {
  local name val
  for name in PORT DB_PORT CONFIG_PORT MOCK_PORT KEYMANAGER_PORT WEBSUB_PORT START_TIMEOUT; do
    eval "val=\${$name}"
    is_number "$val" || die_usage "$name must be a number, got '$val'"
  done
}

# validate_args <command> [args...] : exit 64 on any unknown flag or value.
validate_args() {
  local cmd="$1" a; shift
  case "$cmd" in
    check) for a in "$@"; do [ "$a" = "--live" ] || die_usage "unknown option '$a' for check"; done ;;
    init|smoke|docker|help) [ "$#" -eq 0 ] || die_usage "'$cmd' takes no arguments (got '$1')" ;;
    start|all) for a in "$@"; do [ "$a" = "--low-mem" ] || die_usage "unknown option '$a' for $cmd"; done ;;
    restart)
      [ "$#" -le 1 ] || die_usage "restart takes at most one target"
      if [ "$#" -eq 1 ]; then
        case "$1" in pms|deps) ;; *) die_usage "unknown restart target '$1' (use pms or deps)" ;; esac
      fi ;;
    stop)  for a in "$@"; do case "$a" in --purge|--pms-only) ;; *) die_usage "unknown option '$a' for stop" ;; esac; done ;;
    test)
      [ "$#" -le 1 ] || die_usage "test takes at most one level"
      if [ "$#" -eq 1 ]; then
        case "$1" in smoke|smokeAndRegression) ;; *) die_usage "unknown test level '$1' (use smoke or smokeAndRegression)" ;; esac
      fi ;;
    *) die_usage "unknown command '$cmd'" ;;
  esac
}

# --- environment checks (used by init/start) -------------------------------
java_major() {
  local j="java"
  [ -n "${JAVA_HOME:-}" ] && [ -x "$JAVA_HOME/bin/java" ] && j="$JAVA_HOME/bin/java"
  "$j" -version 2>&1 | sed -n '1s/.*version "\([0-9]*\)[."].*/\1/p'
}

check_jdk() {
  local m; m="$(java_major)"
  if [ -z "$m" ]; then err "JDK not found: install JDK 21 or set JAVA_HOME"; return "$RC_PREREQ"; fi
  if [ "$m" -lt 21 ] || [ "$m" -ge 22 ]; then
    err "JDK 21 required (found $m); JDK 22+ breaks Lombok in policy-validator. Set JAVA_HOME to a JDK 21."
    return "$RC_PREREQ"
  fi
}

check_maven() {
  command -v mvn >/dev/null 2>&1 || { err "Maven not found: install Maven 3.9+"; return "$RC_PREREQ"; }
}

check_docker() {
  command -v docker >/dev/null 2>&1 || { err "docker not found: install Docker"; return "$RC_PREREQ"; }
  docker compose version >/dev/null 2>&1 || { err "docker compose v2 not found: install Docker Compose v2"; return "$RC_PREREQ"; }
}

docker_daemon_up() { docker info >/dev/null 2>&1; }

# port_in_use <port> : 0 when something listens on 127.0.0.1:<port>
port_in_use() {
  (exec 3<>"/dev/tcp/127.0.0.1/$1") >/dev/null 2>&1
}

# wait_http <url> <timeout-seconds> : 0 when the URL answers 2xx before the timeout
wait_http() {
  local url="$1" timeout="$2" waited=0
  while [ "$waited" -lt "$timeout" ]; do
    curl -fsS "$url" >/dev/null 2>&1 && return 0
    sleep 3; waited=$((waited + 3))
  done
  return 1
}

# --- helpers for init/start/stop/smoke/docker/test ------------------------------
LOW_MEM="${LOW_MEM:-}"
COMPOSE_WAIT_TIMEOUT="${COMPOSE_WAIT_TIMEOUT:-600}"
export PORT DB_PORT CONFIG_PORT MOCK_PORT KEYMANAGER_PORT WEBSUB_PORT

stamp() { date +%H:%M:%S; }
step() { say "[$(stamp)] $*"; }

# smoke/test/stop use the ports of the running stack (.local/state.env) unless the caller set them.
load_state() {
  [ -f "$STATE_FILE" ] || return 0
  local v sv set
  # shellcheck disable=SC1090
  . "$STATE_FILE"
  for v in PORT DB_PORT CONFIG_PORT MOCK_PORT KEYMANAGER_PORT WEBSUB_PORT; do
    eval "sv=\${STATE_$v:-}"
    eval "set=\${_set_$v:-}"
    if [ -z "$set" ] && [ -n "$sv" ]; then eval "$v=$sv"; fi
  done
  if [ -z "$LOW_MEM" ] && [ -n "${STATE_LOW_MEM:-}" ]; then LOW_MEM="$STATE_LOW_MEM"; fi
  export PORT DB_PORT CONFIG_PORT MOCK_PORT KEYMANAGER_PORT WEBSUB_PORT
}

# docker compose: dependency stack (full or low-mem) for a host PMS; stack_all adds the pms container service
compose() { docker compose -p "$COMPOSE_PROJECT" -f "$COMPOSE_FILE" "$@"; }
stack() {
  if [ "$LOW_MEM" = "1" ]; then
    docker compose -p "$COMPOSE_PROJECT" -f "$COMPOSE_FILE" -f "$COMPOSE_LOWMEM_FILE" "$@"
  else
    docker compose -p "$COMPOSE_PROJECT" -f "$COMPOSE_FILE" --profile full "$@"
  fi
}
stack_all() { docker compose -p "$COMPOSE_PROJECT" -f "$COMPOSE_FILE" --profile full --profile docker "$@"; }

# Maven: the sh launcher breaks when Maven lives below "Program Files" (Git Bash); use the mvn.cmd next to it.
run_mvn() {
  local m; m="$(command -v mvn)"
  if [ -n "$m" ] && [ -f "${m}.cmd" ]; then "${m}.cmd" "$@"; else mvn "$@"; fi
}

check_maven_version() {
  local line major minor
  line="$(run_mvn -v 2>/dev/null | sed -n '1p')"
  major="$(printf '%s' "$line" | sed -n 's/^Apache Maven \([0-9]*\)\.\([0-9]*\).*/\1/p')"
  minor="$(printf '%s' "$line" | sed -n 's/^Apache Maven \([0-9]*\)\.\([0-9]*\).*/\2/p')"
  if [ -z "$major" ] || [ "$major" -lt 3 ] || { [ "$major" -eq 3 ] && [ "$minor" -lt 9 ]; }; then
    err "Maven 3.9 or newer required (found: ${line:-none}); install Maven >= 3.9"
    return "$RC_PREREQ"
  fi
}

java_bin() {
  if [ -n "${JAVA_HOME:-}" ] && [ -x "$JAVA_HOME/bin/java" ]; then printf '%s' "$JAVA_HOME/bin/java"; else printf 'java'; fi
}
keytool_bin() {
  if [ -n "${JAVA_HOME:-}" ] && [ -x "$JAVA_HOME/bin/keytool" ]; then printf '%s' "$JAVA_HOME/bin/keytool"; else printf 'keytool'; fi
}

# find_jar <dir> <glob> : the one matching jar that is not -sources/-original/-javadoc.
# Fails (return 1, message on stderr) when none matches; fails loudly when more than one matches, because a
# leftover jar of an older build must never be picked silently (Boot 4 upgrade: 1.2.1-SNAPSHOT jars survive a build).
find_jar() {
  local f found="" n=0
  for f in "$1"/$2; do
    [ -f "$f" ] || continue
    case "$f" in *-sources.jar|*-original.jar|*-javadoc.jar) continue ;; esac
    found="$found${found:+ }$f"; n=$((n + 1))
  done
  [ "$n" -gt 0 ] || return 1
  if [ "$n" -gt 1 ]; then
    err "found $n jars matching $2 in $1 (stale build output?): $found"
    err "delete the old ones or rebuild with 'run-local init' (it runs 'mvn clean install')"
    return 1
  fi
  printf '%s' "$found"
}
# reactor_version: the <version> of partner/pom.xml (pms-parent), i.e. the version every PMS jar is built with
reactor_version() {
  sed -n '/<\/parent>/,/<name>/{s/^[[:space:]]*<version>\(.*\)<\/version>.*/\1/p}' "$ROOT/partner/pom.xml" | sed -n '1p'
}
# PMS_JAR=<path> runs that jar instead of the built one (e.g. a base build for comparison; use with SKIP_BUILD=1)
# Otherwise the jar must be partner-management-service-<reactor version>.jar: a jar of another version, or more
# than one jar, is an error (stale build output), never a silent pick.
pms_jar() {
  if [ -n "${PMS_JAR:-}" ]; then [ -f "$PMS_JAR" ] && printf '%s' "$PMS_JAR"; return; fi
  local dir="$ROOT/partner/partner-management-service/target" ver exp
  ver="$(reactor_version)"
  [ -n "$ver" ] || { err "cannot read the reactor version from partner/pom.xml"; return 1; }
  exp="$dir/partner-management-service-$ver.jar"
  if [ -f "$exp" ]; then
    find_jar "$dir" 'partner-management-service-*.jar' >/dev/null || return 1
    printf '%s' "$exp"
    return 0
  fi
  # no jar of the reactor version: say so, and name any jar of another version that is lying around
  local f others=""
  for f in "$dir"/partner-management-service-*.jar; do
    [ -f "$f" ] || continue
    case "$f" in *-sources.jar|*-original.jar|*-javadoc.jar) continue ;; esac
    others="$others $f"
  done
  [ -z "$others" ] || err "stale PMS jar:$others (reactor version is $ver, expected partner-management-service-$ver.jar); run 'run-local init' to rebuild"
  return 1
}
# stale_source <jar> : prints the first PMS source or pom file newer than the jar (exit 0), nothing and exit 1 when none
stale_source() {
  local f
  f="$(find "$ROOT"/partner/*/src "$ROOT"/partner/pom.xml "$ROOT"/partner/*/pom.xml -type f -newer "$1" 2>/dev/null | sed -n '1p')"
  [ -n "$f" ] && { printf '%s' "$f"; return 0; }
  return 1
}

# --- PMS JVM tracking --------------------------------------------------------------
pid_alive() {
  [ -n "$1" ] || return 1
  kill -0 "$1" 2>/dev/null
}
running_pid() {
  local p; p="$(cat "$PID_FILE" 2>/dev/null || true)"
  if [ -n "$p" ] && pid_alive "$p"; then printf '%s' "$p"; return 0; fi
  return 1
}
# TERM, then KILL after 20 s (Windows: taskkill /T /F on the native pid as fallback); always removes the pid files
kill_pms() {
  local p w n=0
  p="$(cat "$PID_FILE" 2>/dev/null || true)"
  w="$(cat "$LOCAL_DIR/pms.winpid" 2>/dev/null || true)"
  if [ -n "$p" ] && pid_alive "$p"; then
    kill -TERM "$p" 2>/dev/null || true
    while pid_alive "$p" && [ "$n" -lt 20 ]; do sleep 1; n=$((n + 1)); done
    if pid_alive "$p"; then kill -KILL "$p" 2>/dev/null || true; fi
  fi
  if [ -n "$w" ] && command -v taskkill >/dev/null 2>&1; then taskkill //PID "$w" //T //F >/dev/null 2>&1 || true; fi
  rm -f "$PID_FILE" "$LOCAL_DIR/pms.winpid"
}

# --- ports -------------------------------------------------------------------------
# published_by_stack <port> : 0 when a pms-local container publishes 127.0.0.1:<port>
published_by_stack() {
  docker ps --filter "label=com.docker.compose.project=$COMPOSE_PROJECT" --format '{{.Ports}}' 2>/dev/null \
    | grep -q "127.0.0.1:$1->"
}
# check_ports <host|docker>: a port in use by something other than the pms-local containers is a conflict.
# PORT is always a conflict in host mode (the container may not hold the port the JVM wants).
check_ports() {
  local mode="$1" name port list="PORT DB_PORT CONFIG_PORT MOCK_PORT WEBSUB_PORT"
  if [ "$mode" = docker ] || [ "$LOW_MEM" != "1" ]; then list="$list KEYMANAGER_PORT"; fi
  for name in $list; do
    eval "port=\$$name"
    port_in_use "$port" || continue
    if [ "$name" = PORT ] && [ "$mode" = host ]; then :
    elif published_by_stack "$port"; then continue; fi
    err "Port conflict: $name $port is already in use by another process. Free it or set $name to another port."
    return "$RC_NOT_UP"
  done
  return 0
}

# --- health / endpoints ------------------------------------------------------------
health_url() { printf 'http://localhost:%s/v1/partnermanager/actuator/health' "$PORT"; }
pms_up() { curl -s --connect-timeout 3 --max-time 10 "$(health_url)" 2>/dev/null | grep -q '"status" *: *"UP"'; }

print_endpoints() {
  local mode="$1"
  say ""
  say "PMS is running (${mode} mode)."
  say "  Service base URL : http://localhost:${PORT}"
  say "  Swagger UI       : http://localhost:${PORT}/v1/partnermanager/swagger-ui.html"
  say "  Partner api-docs : http://localhost:${PORT}/v1/partnermanager/v3/api-docs/partner"
  say "  Policy api-docs  : http://localhost:${PORT}/v1/partnermanager/v3/api-docs/policy"
  say "  Actuator health  : $(health_url)"
  say "  Config server    : ${SPRING_CLOUD_CONFIG_URI:-http://localhost:${CONFIG_PORT}/config}/partner-management/default/develop"
  say "  Mock service     : http://localhost:${MOCK_PORT} (WireMock + token stub)"
  say "  WebSub stub      : http://localhost:${WEBSUB_PORT}"
  say "  Postgres         : localhost:${DB_PORT} (databases mosip_pms, mosip_keymgr, mosip_ida, mosip_audit)"
  if [ "$LOW_MEM" = "1" ] && [ "$mode" = host ]; then
    say "  Key Manager      : not started (low-mem); stubbed by the mock service on http://localhost:${MOCK_PORT}"
  else
    say "  Key Manager      : http://localhost:${KEYMANAGER_PORT}/v1/keymanager/actuator/health"
  fi
  if [ "$mode" = host ]; then say "  PMS log          : .local/logs/pms.log"; else say "  PMS log          : docker compose -p ${COMPOSE_PROJECT} logs pms"; fi
  say "Stop with: run-local stop   (add --purge to also delete the database volume)"
}

write_state() {
  mkdir -p "$LOCAL_DIR"
  {
    echo "STATE_MODE=$1"
    echo "STATE_LOW_MEM=${LOW_MEM}"
    echo "STATE_PORT=$PORT"
    echo "STATE_DB_PORT=$DB_PORT"
    echo "STATE_CONFIG_PORT=$CONFIG_PORT"
    echo "STATE_MOCK_PORT=$MOCK_PORT"
    echo "STATE_KEYMANAGER_PORT=$KEYMANAGER_PORT"
    echo "STATE_WEBSUB_PORT=$WEBSUB_PORT"
  } > "$STATE_FILE"
}

# WireMock (MOCK_PORT) is the single local ingress, like a real deployment: anything no stub matches
# (the PMS APIs) is proxied to PMS. Registered at runtime (DELETE then POST by fixed id, idempotent) because the
# PMS port is configurable and the mapping files are static. A mappings reset drops it; start/test re-add it.
register_ingress() {
  local target body
  if [ "${STATE_MODE:-host}" = docker ]; then target="http://pms:9109"; else target="http://host.docker.internal:${PORT}"; fi
  body="{\"id\":\"5b1c2a10-0099-4a00-8000-0000000000ff\",\"name\":\"ingress-to-pms\",\"priority\":10,\"request\":{\"urlPathPattern\":\"/.*\"},\"response\":{\"proxyBaseUrl\":\"${target}\"}}"
  curl -s --connect-timeout 3 --max-time 10 -X DELETE "http://localhost:${MOCK_PORT}/__admin/mappings/5b1c2a10-0099-4a00-8000-0000000000ff" > /dev/null || true
  curl -s -f --connect-timeout 3 --max-time 10 -X POST -H 'Content-Type: application/json' -d "$body" "http://localhost:${MOCK_PORT}/__admin/mappings" > /dev/null     || { err "could not register the PMS ingress mapping on WireMock (port ${MOCK_PORT})"; return 1; }
}

# text of the PMS log: the host log file, or the pms container in docker mode
pms_log_text() {
  if [ "${STATE_MODE:-host}" = docker ]; then stack_all logs pms 2>&1; else cat "$PMS_LOG" 2>/dev/null; fi
}

# rig_counts <testng-results.xml> [marker]: sets RIG_TOTAL/RIG_PASSED/RIG_FAILED/RIG_SKIPPED.
# The rig rewrites testng-results.xml with only the failed/skipped methods, so the counts come from the
# *-full-report_T-<t>_P-<p>_S-<s>_F-<f>_I-..html next to it (newest, newer than the marker when given); fallback: the xml.
rig_counts() {
  local report="$1" marker="${2:-}" dir full="" head f
  RIG_TOTAL=""; RIG_PASSED=""; RIG_FAILED=""; RIG_SKIPPED=""; RIG_ERR=""
  dir="$(dirname "$report")"
  # newest first, safe for paths with spaces
  while IFS= read -r f; do
    [ -n "$f" ] || continue
    if [ -z "$marker" ] || [ "$f" -nt "$marker" ]; then full="$f"; break; fi
  done < <(ls -t "$dir"/*-full-report_T-*_P-*_S-*_F-*.html 2>/dev/null)
  if [ -n "$full" ]; then
    f="$(basename "$full")"
    RIG_TOTAL="$(printf '%s' "$f" | sed -n 's/.*_T-\([0-9]*\)_.*/\1/p')"
    RIG_PASSED="$(printf '%s' "$f" | sed -n 's/.*_P-\([0-9]*\)_.*/\1/p')"
    RIG_SKIPPED="$(printf '%s' "$f" | sed -n 's/.*_S-\([0-9]*\)_.*/\1/p')"
    RIG_FAILED="$(printf '%s' "$f" | sed -n 's/.*_F-\([0-9]*\)_.*/\1/p')"
  else
    head="$(sed -n '1,5p' "$report" 2>/dev/null | tr '
' ' ')"
    RIG_TOTAL="$(printf '%s' "$head" | sed -n 's/.*<testng-results[^>]* total="\([0-9]*\)".*/\1/p')"
    RIG_PASSED="$(printf '%s' "$head" | sed -n 's/.*<testng-results[^>]* passed="\([0-9]*\)".*/\1/p')"
    RIG_FAILED="$(printf '%s' "$head" | sed -n 's/.*<testng-results[^>]* failed="\([0-9]*\)".*/\1/p')"
    RIG_SKIPPED="$(printf '%s' "$head" | sed -n 's/.*<testng-results[^>]* skipped="\([0-9]*\)".*/\1/p')"
  fi
  if [ -z "$RIG_TOTAL" ] || [ -z "$RIG_PASSED" ] || [ -z "$RIG_FAILED" ] || [ -z "$RIG_SKIPPED" ]; then
    RIG_ERR="could not read total/passed/failed/skipped counts from the TestRig report"; return 1
  fi
  if [ "$RIG_TOTAL" -le 0 ]; then
    RIG_ERR="the TestRig ran no tests (total=0)"; return 1
  fi
  return 0
}
