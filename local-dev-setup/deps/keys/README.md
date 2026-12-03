# TEST-ONLY keys of the local-run stack (token stub signing key, Key Manager keystore)

**Test-only, never deploy.** These files belong to the local-run stack of partner-management-service and have no
meaning anywhere else. Do not copy them to an environment, and do not reuse the key for anything.

| File | What it is |
|------|-----------|
| `TEST-ONLY-jwt-signing.pem` | RSA-2048 private key the token stub (`../token-stub/server.js`) signs JWTs with |
| `TEST-ONLY-jwks.json` | the matching public key as a JWKS; served at `/auth/realms/<realm>/protocol/openid-connect/certs` |

The committed static tokens in `../token-stub/static-tokens/` are signed with this key (see `../token-stub/TOKENS.md`).

## Why a private key is committed

PMS validates every token against the JWKS of its issuer, so the stack needs a fixed key pair that anyone can start
with. A committed test key keeps `run-local start` repeatable and the static tokens valid after a clean checkout.

## GitHub push protection

Secret scanners (GitHub push protection, secret-scan gates) can flag the private key. It is a known test-only value.
If a push is blocked, review the alert, mark it as "used in tests" in the GitHub prompt, or ask a repository admin to
allow it. Do not rename the file to hide it and do not weaken the scanner.

## Regenerating

```
node ../token-stub/server.js --regen-keys
```

This writes a fresh key pair into this folder and re-mints the static tokens (they verify against the new key).
Run it directly with node from `local-dev-setup/deps/keys`; `run-local init` takes no arguments and does not
regenerate keys. The Key Manager keystore pair is regenerated separately, see "Regenerating the pair" below. Commit nothing from a regeneration unless the team agrees to
replace the shared test key.

# TEST-ONLY Key Manager keystore (paired with a static DB seed)

| File | What it is |
|------|-----------|
| `TEST-ONLY-pms-keymanager-ks.p12` | PKCS12 keystore (password `local-test-only`) holding the ROOT, PMS and PMS/PII-DATA keys the real Key Manager generated once |
| `../db/keymgr-dml/keymgr-static-seed.sql` | the matching `mosip_keymgr` rows: `key_alias` (3) and `key_store` (1); idempotent (`ON CONFLICT DO NOTHING`) |

**The two files are a pair.** `key_alias` rows name keys that exist only inside this keystore (and the `key_store`
private key is wrapped by them). Replace one and you must replace the other, in the same commit. Same pattern as the
id-repository `mosip-idrepo-ks.p12` + static seed. `key_policy_def` still comes from `../db/keymgr-dml/keymgr-key_policy_def.csv`.

How it is used (`KM_STATIC_SEED=true`, the default):

- `deps/db/init.sh` applies the seed when it creates `mosip_keymgr` (empty data volume only).
- the compose `keymanager` service mounts the committed file read-only; `deps/keymanager/bootstrap.sh` copies it to
  `.local/keymanager/local-keystore.p12` on first start (Key Manager writes into its keystore, so the committed file
  is never modified) and skips master-key generation because ROOT and PMS are already served.
- `run-local init` creates no keystore and needs no keytool. `run-local start` only checks that the committed file exists.
- Key Manager starts with the same keys every time: same `key_alias` ids, same certificate thumbprints.

**Keep `.local/keymanager/local-keystore.p12` and the keymgr DB together.** Keys Key Manager generates later (for
example another reference id) exist in both. If you delete the working keystore, also reset the key tables and re-seed:

```
PSQL="docker exec -i -e PGPASSWORD=local-dummy-postgres pms-local-postgres-1 psql -v ON_ERROR_STOP=1 -h 127.0.0.1 -U postgres -d mosip_keymgr"
$PSQL -c "truncate keymgr.key_alias, keymgr.key_store, keymgr.ca_cert_store, keymgr.partner_cert_store"
$PSQL < local-dev-setup/deps/db/keymgr-dml/keymgr-static-seed.sql
rm .local/keymanager/local-keystore.p12 .local/keymanager/.km-ready
```

then `run-local start` (stop Key Manager first). `run-local stop --purge` followed by `start` does the same from scratch.

## Fresh keys instead (`KM_STATIC_SEED=false`)

`KM_STATIC_SEED=false run-local init` creates an empty keystore with keytool, db init applies no seed, and Key Manager
generates new ROOT/PMS keys. Use it only on an empty keymgr DB (`run-local stop --purge` first). Not needed normally.

## Regenerating the pair

1. `run-local stop --purge`, delete `.local/keymanager/`, run with `KM_STATIC_SEED=false` so a fresh keystore is made and Key Manager generates ROOT, PMS and one `getCertificate?applicationId=PMS&referenceId=PII-DATA` call.
2. Copy `.local/keymanager/local-keystore.p12` over `TEST-ONLY-pms-keymanager-ks.p12`.
3. Dump `keymgr.key_alias` and `keymgr.key_store` with `pg_dump --data-only --column-inserts --on-conflict-do-nothing` into `keymgr-static-seed.sql`
   (keep the header comment; do not drop the `-----END CERTIFICATE-----` line when filtering comment lines).
4. Commit both files together.

The same push-protection note as above applies: the keystore holds test-only private keys. Never use it anywhere else.
