# Run PMS locally with mocked dependencies

Tooling for running PMS on your machine (MOSIP-45836): local-only; changes nothing in environment deployment. It runs `partner-management-service` (partner APIs `/v1/partnermanager` and policy
APIs `/v1/policymanager`, one service) on your machine. All secrets,
keys and tokens are dummy, test-only values; every published port is bound to `127.0.0.1`.

- Real: PostgreSQL, config server (serving the bundled [deps/mosip-config](deps/mosip-config/README.md)), Key Manager (full mode).
- Mocked: IAM / Keycloak / auth manager, audit manager, notifier, masterdata, datashare, eSignet, WebSub hub, and the IDA tables.

## Prerequisites

| Need | Detail |
|------|--------|
| JDK 21 | `run-local` requires major version 21 (exit 2 otherwise). JDK 22+ breaks Lombok in policy-validator. Set `JAVA_HOME` to a JDK 21 if your default `java` is newer. |
| Maven 3.9+ | older versions exit 2. On Windows the script calls `mvn.cmd` next to `mvn`. |
| Docker | Docker Desktop (or an engine) with Compose v2, daemon running. |
| Shell | Linux/macOS: bash. Windows: Git Bash (`./run-local.sh`). |
| Free ports | 9109, 5455, 51000, 8090, 8088 (not in low-mem), 9191 (all overridable, see below). |

Windows note: `run-local.bat` is a thin wrapper that runs `run-local.sh` with Git Bash for every command, passing
arguments and environment through and returning its exit code. Git for Windows is required (WSL bash is not used);
without it the wrapper exits 2.

## Quick start

```
./run-local.sh all            # init, start, smoke, test (smoke level); stops at the first failure
./run-local.sh all --low-mem  # same, without the Key Manager container
```

## Commands

| Command | What it does |
|---------|--------------|
| `init` | checks JDK 21 / Maven 3.9 / Docker, writes `.local/testrig/local.env`, builds the `partner` reactor with `mvn clean install` (tests skipped; `clean` removes jars of older versions) |
| `start [--low-mem]` | starts the dependency containers, waits for them to be healthy, launches the PMS JVM, waits for `/v1/partnermanager/actuator/health` UP, registers the WireMock ingress, prints endpoints. No-op if PMS already runs. Refuses to start (exit 2) when the PMS jar is not `partner-management-service-<reactor version>.jar` (stale or several jars in `target/`) or when a file under `partner/*/src` or a `partner` pom is newer than the jar: run `init` to rebuild. `PMS_JAR` skips these checks. |
| `smoke` | HTTP checks: health, Swagger UI, both api-docs, policy groups with admin token (200), without token (401), with FTM token (403), partners list has the seeded partner, no `UnknownHost` / `Connection refused` in the PMS log |
| `check [--live]` | static checks of the setup, no stack needed (`local-dev-setup/tests/check-setup.sh`): published ports bound to `127.0.0.1`, config server mounts the bundled `mosip-config` with the two PMS files, the postgres init creates `mosip_pms`, `mosip_keymgr`, `mosip_ida`, `mosip_audit`, README facts. `--live` also queries a running stack (the four databases, PMS keys on the config server) and skips those checks with a message when it is down. Exit 0 all passed, 1 a check failed |
| `test [smoke\|smokeAndRegression]` | runs the API TestRig (default `smoke`); builds `api-test` first if its jar is missing |
| `restart [pms\|deps]` | restarts one part without wiping the DB (default `pms`). `pms`: stops the PMS JVM and starts it again (no rebuild; in docker mode restarts the PMS container). `deps`: restarts the dependency containers, keeping their volumes (DB data stays), then brings PMS up healthy again and re-registers the ingress. Needs a stack started by `start` or `docker` (exit 5 otherwise). Run `smoke` afterwards. `run-local.bat restart ...` works the same |
| `docker` | starts everything as containers, including PMS (image `pms-local:dev`), then runs `smoke` |
| `stop [--pms-only] [--purge]` | stops the PMS JVM; unless `--pms-only`, also removes the containers; `--purge` also deletes the DB volume |
| `all [--low-mem]` | `init`, `start`, `smoke`, `test`; stops at the first failing step with its exit code |
| `help` | usage |

`--low-mem` skips the real Key Manager and answers its calls from `deps/wiremock-keymanager-stub` (canned values, no
real certificate handling), lowers container memory limits and uses `-Xmx384m` for PMS (default `-Xmx768m`). Use full
mode to exercise real certificate handling.

RAM needed on top of what Docker and your OS use (container limits from `deps/docker-compose*.yml`, plus the PMS JVM heap):

| Mode | Containers (memory limit) | PMS JVM | Total, about |
|------|---------------------------|---------|--------------|
| full (default) | postgres 384m, config-server 384m, token-stub 96m, mock-service 384m, websub-stub 64m, audit-stub 64m, keymanager 1g | `-Xmx768m` | 2.4 GB containers + 0.8 GB PMS = 3.2 GB |
| `--low-mem` | postgres 256m, config-server 256m, token-stub 64m, mock-service 192m, websub-stub 48m, audit-stub 48m (no keymanager) | `-Xmx384m` | 0.9 GB containers + 0.4 GB PMS = 1.3 GB |
| `docker` | the full set above, plus the `pms` container at 1200m | - | 3.6 GB |

### Exit codes

| Code | Meaning |
|------|---------|
| 0 | ok |
| 1 | failure (smoke/test failed, build, compose, Key Manager unhealthy, PMS exited during start) |
| 2 | prerequisite missing (JDK, Maven, Docker, PMS jar, keystore) |
| 3 | PMS did not become healthy within `START_TIMEOUT` |
| 4 | the TestRig produced no `testng-results.xml`, or no readable report with a total above 0 and parsed passed/failed/skipped counts |
| 5 | port in use, Docker daemon down (`start`), or PMS not UP (`test`) |
| 6 | api-test build failed or no TestNG suite files |
| 64 | invalid command, option or non-numeric env value |

`test` exits 1 if the report shows any failed or skipped test (the rig process itself exits 0 regardless).

## Ports and environment overrides

| Variable | Default | Used by |
|----------|---------|---------|
| `PORT` | 9109 | PMS |
| `DB_PORT` | 5455 | PostgreSQL (`mosip_pms`, `mosip_keymgr`, `mosip_ida`, `mosip_audit`) |
| `CONFIG_PORT` | 51000 | config server (`/config/...`) |
| `MOCK_PORT` | 8090 | WireMock ingress + token stub |
| `KEYMANAGER_PORT` | 8088 | real Key Manager (full mode) |
| `WEBSUB_PORT` | 9191 | WebSub hub stub |
| `START_TIMEOUT` | 240 | seconds to wait for PMS health |
| `SKIP_BUILD=1` | unset | `init` does not run Maven; still requires a jar |
| `PMS_JAR=<path>` | built jar under `partner/partner-management-service/target` | run that jar instead (use with `SKIP_BUILD=1`) |
| `KM_STATIC_SEED` | `true` | `true`: committed test-only keystore + static seed; `false`: fresh keystore via keytool (empty keymgr DB only) |
| `LOW_MEM=1` | unset | same as `--low-mem` |
| `JAVA_OPTS` | `-Xmx768m` / `-Xmx384m` | JVM options for PMS |
| `JAVA_HOME` | - | JDK used for build and run |
| `SPRING_CLOUD_CONFIG_URI` | `http://localhost:<CONFIG_PORT>/config` | config server URL PMS uses (host mode); `start` prints it |
| `JDK_JAVA_OPTIONS` | unset | JVM options picked up by the JVM itself; when set (and `JAVA_OPTS` is not) no default `-Xmx` is added |

`smoke`, `test` and `stop` reuse the ports of the running stack from `.local/state.env` unless you set them explicitly.

`.local/` (generated, untracked):

| Path | Content |
|------|---------|
| `state.env` | mode, low-mem flag and ports of the running stack |
| `pms.pid`, `pms.winpid` | PMS JVM process ids |
| `pms/pms.jar` | copy of the PMS jar the host JVM runs from (refreshed on each fresh `start`), so `init` can rebuild `target/` while PMS runs (Windows locks a running jar). `start` is a no-op while PMS runs, so use `restart pms` (or `stop` then `start`) to run a new build; `all` restarts a running PMS itself after rebuilding |
| `logs/` | `pms.log`, `build.log`, `apitest-build.log`, `keytool.log` |
| `keymanager/` | working Key Manager keystore copy and `.km-ready` |
| `testrig/` | `local.env`, staged TestNG suites, `testng-report/` |

## Architecture

```
client / API TestRig  ->  WireMock ingress :8090  ->  PMS :9109
                              |  (mock answered at the ingress; no match -> proxied to PMS)
                              +-> token-stub, audit-stub, canned stubs
PMS -> PostgreSQL, config server, Key Manager (real) or WireMock (low-mem), WebSub stub
```

WireMock (`MOCK_PORT`) is the single ingress, like a real deployment. `/auth/*` and `/v1/authmanager/*` go to the token
stub, `/v1/auditmanager/audits` to the audit stub, other stubs answer from `deps/wiremock/mappings`; anything no stub
matches is proxied to PMS by the `ingress-to-pms` mapping that `start`/`test` register at runtime.

| Dependency | Real or mock | How | Mirrors real behaviour of |
|------------|--------------|-----|---------------------------|
| PostgreSQL | real (`postgres:18.7`) | `deps/db/init.sh` runs `db_scripts/mosip_pms` (ddl, grants, dml); also creates `mosip_keymgr`, `mosip_ida`, `mosip_audit` | the PMS DB scripts |
| Config server | real (`mosipid/config-server`) | native mode serving `deps/mosip-config` (mosip-config `develop` @ `1a773e26`, local changes marked `# upstream:` / `# local:`) | mosip-config |
| Key Manager | real in full mode (`mosipid/kernel-keymanager-service`); WireMock canned answers in low-mem | `deps/keymanager/bootstrap.sh`; keystore + static seed (below) | kernel-keymanager-service |
| IAM / Keycloak + auth manager | mock, `deps/token-stub` (Node) | RS256 JWTs signed with the test key; JWKS at `/auth/realms/<realm>/protocol/openid-connect/certs`; token, userinfo, admin users/roles, `clientidsecretkey`, `useridPwd`, `validateToken` | clients and roles in `clients.json` copied from the MOSIP keycloak-init values (`mosip-resident-client`, `mosip-regproc-client` service-account roles); rig users matched by id suffix in `users.json` |
| Audit manager | mock, `deps/audit-stub` (Node) | validates the request and inserts into `mosip_audit.audit.app_audit_log` | kernel-auditmanager `AuditRequestDto` field constraints |
| eSignet | mock, WireMock (`mappings/esignet`) | client create/update/validation, well-known; invalid redirect URIs rejected | eSignet client-management validation |
| WebSub hub | mock, `deps/websub-stub` (Node) | accepts register/subscribe/publish with 202; on publish also writes the event into `mosip_ida` tables (`partner_data`, `policy_data`, `api_key_data`, `partner_mapping`, `misp_license_data`, `oidc_client_data`) | IDA as WebSub subscriber |
| Notifier, masterdata, datashare | mock, WireMock (`mappings/notifier`, `masterdata`, `datashare`) | canned JSON | - |

PMS settings come from the config server; `start` passes `-D` options that point the service URLs at the mock ports
(the served config sets `spring.cloud.config.override-none=false` and `override-system-properties=false`, so these
system properties win over the served values; see `deps/mosip-config/application-default.properties`).

## Tokens

PMS reads the token from the `Authorization` cookie (a bearer header is also sent by the smoke checks).

| Source | How |
|--------|-----|
| Static role tokens | `deps/token-stub/static-tokens/partner-admin.jwt` (user `pms-111777`: PARTNER_ADMIN, POLICYMANAGER) and `ftm-provider.jwt` (user `pms-111888`: FTM_PROVIDER); expire 2100-01-01 |
| Client credentials | `POST http://localhost:8090/auth/realms/mosip/protocol/openid-connect/token` with `grant_type=client_credentials`, `client_id`, `client_secret` (clients and dummy secrets in `deps/token-stub/clients.json`) |
| Password | same endpoint, `grant_type=password`, `username`, `password`, plus a valid client |
| Auth manager | `POST http://localhost:8090/v1/authmanager/authenticate/clientidsecretkey` or `.../useridPwd` |

Tokens issued at run time expire after 24 hours. Example:

```
T=$(cat local-dev-setup/deps/token-stub/static-tokens/partner-admin.jwt)
curl -H "Cookie: Authorization=$T" http://localhost:9109/v1/policymanager/policies/group/all
```

Details: [deps/token-stub/TOKENS.md](deps/token-stub/TOKENS.md).

## Swagger

Open `http://localhost:9109/v1/partnermanager/swagger-ui.html` and choose `partner` or `policy` in the
"Select a definition" drop-down.

| Definition | api-docs |
|------------|----------|
| partner | `http://localhost:9109/v1/partnermanager/v3/api-docs/partner` |
| policy | `http://localhost:9109/v1/partnermanager/v3/api-docs/policy` |

The server URL in both definitions is `mosip.api.internal.url`, which `start` points at the ingress
(`http://localhost:8090`), so "Try it out" goes through WireMock. Calls need the `Authorization` cookie (set it in the
browser to a token from above) or the Authorize button.

## API tests

```
./run-local.sh test smokeAndRegression
```

Uses the `api-test` rig (`apitest-commons` 1.8.0-SNAPSHOT), sends every call through the ingress `:8090`, and writes the
report to `.local/testrig/testng-report`. Last full run: 1955 of 1955 passed, 0 skipped. The rig's environment file is
`.local/testrig/local.env` (generated by `init`, dummy values).

## Key Manager keys

The committed `deps/keys/TEST-ONLY-pms-keymanager-ks.p12` is paired with `deps/db/keymgr-dml/keymgr-static-seed.sql`
(`KM_STATIC_SEED=true`). Keep the two together: replace one and you must replace the other in the same commit. Keep
`.local/keymanager/local-keystore.p12` and the keymgr DB together as well. The regenerate and re-seed recipes are in
[deps/keys/README.md](deps/keys/README.md). The token signing key (`TEST-ONLY-jwt-signing.pem`) is also committed on
purpose; secret scanners may flag it, see that file. Never reuse any of these outside a laptop.

## Limits

| Topic | Behaviour |
|-------|-----------|
| Repo path with spaces | Supported: the Maven build runs from inside `partner/` (no `-f`) because `mvn.cmd` mis-parses a quoted argument beside a quoted program path, and paths given to native Windows programs go through `cygpath -m`. Tests are skipped in the build because policy-validator's test cannot load a resource from a path with spaces. |
| Maven under `Program Files` | the `mvn` sh launcher breaks there; `run-local` uses `mvn.cmd` when present |
| JDK | 21 only |
| Line endings | `db/init.sh` normalises CRLF in the SQL/CSV files it loads (a checkout with `core.autocrlf=true` is fine) |
| Windows `.bat` | delegates to `run-local.sh` via Git Bash; Git for Windows required (see above) |

### Known local gaps

- Full mode: none. The `pms` container service (`docker` profile) starts only after the real Key Manager is `service_healthy`.
- `--low-mem`: the API test command is unsupported (Key Manager is answered by canned WireMock stubs, so Key Manager dependent cases cannot pass).

## Troubleshooting

| Symptom | Action |
|---------|--------|
| Exit 5, "Port conflict: NAME port is already in use" | free the port or set that variable (e.g. `PORT=9110`) |
| Exit 2, "JDK 21 required (found N)" | set `JAVA_HOME` to a JDK 21 |
| Exit 5 on `test`, "PMS is not UP" | run `start`; check `.local/logs/pms.log` |
| Exit 3, PMS not healthy in time | read the log tail printed; raise `START_TIMEOUT`; containers stay up, `stop` removes them |
| Ingress returns WireMock 404 for PMS URLs after a WireMock mappings reset | `start` or `test` re-registers the `ingress-to-pms` mapping |
| Key Manager errors after deleting `.local/keymanager` or on a stale keystore/DB pair | `stop --purge` then `start`, or follow the re-seed steps in [deps/keys/README.md](deps/keys/README.md) |
| PMS still rejects tokens after the JWKS or signing key changed | `restart pms`; PMS caches the JWKS |
| Need a clean database | `stop --purge` |
