#!/usr/bin/env bash
# Local-only Key Manager bootstrap (MOSIP-45836). Entrypoint of the `keymanager` compose service.
#   1. starts the real kernel-keymanager-service jar with -D overrides (config comes from the bundled config-server),
#   2. waits for health, generates the ROOT and PMS master keys (force=false, so re-running is a no-op; skipped when the
#      the static seed already provides both certificates),
#   3. writes the ready marker the compose health check looks for.
# Re-run on a live container (idempotency check):  docker compose -p pms-local exec keymanager bash /bootstrap/bootstrap.sh
# mosip.auth.filter_disable=true is set HERE, via -D, for the Key Manager JVM only. It is not set in mosip-config and
# PMS keeps its auth filter ON. The published port is bound to 127.0.0.1 by the compose file.
set -euo pipefail

KEYS_DIR="${KM_KEYS_DIR:-/home/mosip/keys}"
KEYSTORE="${KEYS_DIR}/local-keystore.p12"
# KM_STATIC_SEED=true (default): the committed TEST-ONLY keystore (mounted read-only) is paired with the static keymgr seed
# applied by db/init.sh; see deps/keys/README.md. false: a fresh keystore from `run-local init` and fresh keys.
KM_STATIC_SEED="${KM_STATIC_SEED:-true}"
SEED_KEYSTORE="/keystore-seed/TEST-ONLY-pms-keymanager-ks.p12"
READY_MARKER="${KEYS_DIR}/.km-ready"
KM_URL="${KM_URL:-http://127.0.0.1:8088}"
LABEL="${SPRING_CLOUD_CONFIG_LABEL:-develop}"
MOCK="${MOCK_URL:-http://mock-service:8080}"
KM_PID=""

log() { echo "keymanager-bootstrap: $*"; }

healthy() { curl -sf "${KM_URL}/v1/keymanager/actuator/health" >/dev/null 2>&1; }

start_keymanager() {
  local jar
  jar="$(ls ./kernel-keymanager-service*.jar 2>/dev/null | grep -v -e '-sources' -e '-original' | head -n 1 || true)"
  if [[ -z "$jar" ]]; then
    log "ERROR: kernel-keymanager-service jar not found in $(pwd)"
    exit 1
  fi
  log "starting $jar"
  java -Dfile.encoding=UTF-8 \
    -Dspring.cloud.config.uri=http://config-server:51000/config \
    -Dspring.cloud.config.label="${LABEL}" \
    -Dspring.profiles.active=default \
    -Dspring.cloud.config.name=keymanager,kernel \
    -Dmosip.database.hostname.override=postgres \
    -Dmosip.database.port.override=5432 \
    -Dmosip.kernel.keymanager.hsm.keystore-type=PKCS12 \
    -Dmosip.kernel.keymanager.hsm.config-path="${KEYSTORE}" \
    -Dmosip.kernel.keymanager.hsm.keystore-pass=local-test-only \
    -Dmosip.kernel.authmanager.url="${MOCK}" \
    -Dauth.server.validate.url="${MOCK}/v1/authmanager/authorize/admin/validateToken" \
    -Dauth.server.admin.validate.url="${MOCK}/v1/authmanager/authorize/admin/validateToken" \
    -Dkeycloak.internal.url="${MOCK}" \
    -Dkeycloak.external.url="${MOCK}" \
    -Dauth.server.admin.issuer.internal.uri="${MOCK}/auth/realms/" \
    -Dauth.server.admin.issuer.uri="${MOCK}/auth/realms/" \
    -Dauth.server.admin.audience.claim.validate=false \
    -Dauth.server.admin.issuer.domain.validate=false \
    -Dmosip.iam.adapter.self-token-renewal-enable=false \
    -Dmosip.auth.filter_disable=true \
    -Dspring.autoconfigure.exclude=org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration,org.springframework.boot.actuate.autoconfigure.security.servlet.ManagementWebSecurityAutoConfiguration \
    -Dspring.security.csrf.enabled=false \
    -Dmosip.security.csrf-enable=false \
    -Dspring.cloud.loadbalancer.enabled=false \
    -jar "$jar" &
  KM_PID=$!
}

wait_health() {
  log "waiting for ${KM_URL}/v1/keymanager/actuator/health"
  local i
  for i in $(seq 1 150); do
    if healthy; then log "healthy"; return 0; fi
    if [[ -n "$KM_PID" ]] && ! kill -0 "$KM_PID" 2>/dev/null; then
      log "ERROR: keymanager process exited before it became healthy"
      wait "$KM_PID" || true
      exit 1
    fi
    sleep 2
  done
  log "ERROR: health timeout"
  exit 1
}

gen_master() {
  local app_id="$1" now code out
  now="$(date -u +%Y-%m-%dT%H:%M:%S.000Z)"
  out="$(mktemp)"
  code="$(curl -sS -o "$out" -w '%{http_code}' -X POST "${KM_URL}/v1/keymanager/generateMasterKey/certificate" \
    -H 'Content-Type: application/json' \
    -d "{\"id\":\"mosip.keymanager.generate\",\"version\":\"v1\",\"requesttime\":\"${now}\",\"request\":{\"applicationId\":\"${app_id}\",\"referenceId\":\"\",\"force\":false,\"commonName\":\"www.mosip.io\",\"organizationUnit\":\"MOSIP-TECH-CENTER\",\"organization\":\"IITB\",\"location\":\"BANGALORE\",\"state\":\"KA\",\"country\":\"IN\"}}" || echo 000)"
  log "generateMasterKey ${app_id}: HTTP ${code}"
  if [[ "$code" != "200" ]] || grep -q '"errors":\[{' "$out"; then
    head -c 600 "$out"; echo
    rm -f "$out"
    log "ERROR: generateMasterKey ${app_id} failed"
    exit 1
  fi
  rm -f "$out"
}

# true when Key Manager already serves a certificate for the app id (key_alias row present and key found in the keystore)
has_master() {
  local out
  out="$(curl -sf "${KM_URL}/v1/keymanager/getCertificate?applicationId=$1&referenceId=" 2>/dev/null || true)"
  [[ "$out" == *'BEGIN CERTIFICATE'* ]]
}

if [[ "$KM_STATIC_SEED" == "true" ]]; then
  if [[ ! -f "$KEYSTORE" ]]; then
    [[ -f "$SEED_KEYSTORE" ]] || { log "ERROR: committed keystore ${SEED_KEYSTORE} is not mounted"; exit 1; }
    cp "$SEED_KEYSTORE" "$KEYSTORE"
    log "static seed: copied the committed test-only keystore to ${KEYSTORE}"
  else
    log "static seed: keeping the existing working keystore ${KEYSTORE} (delete it only together with a keymgr DB re-seed)"
  fi
elif [[ ! -f "$KEYSTORE" ]]; then
  log "ERROR: missing ${KEYSTORE} (KM_STATIC_SEED=false: create it with 'run-local init'; see local-dev-setup/deps/keys/README.md)"
  exit 1
fi

rm -f "$READY_MARKER"
if healthy; then
  log "keymanager already running; skipping start (re-run mode)"
else
  start_keymanager
fi
wait_health
if [[ "$KM_STATIC_SEED" == "true" ]] && has_master ROOT && has_master PMS; then
  log "static seed present (ROOT and PMS certificates served): not generating master keys"
else
  gen_master ROOT
  gen_master PMS
fi
touch "$READY_MARKER"
log "ready marker written: ${READY_MARKER}"
if [[ -n "$KM_PID" ]]; then
  wait "$KM_PID"
fi
