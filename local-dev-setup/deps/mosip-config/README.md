# Bundled MOSIP config (local stack only)

The `config-server` container serves this folder (`./mosip-config` mounted read-only at `/mosip-config`) in
Spring Cloud Config native mode. Nothing here is read by any real environment, and nothing is fetched from
`mosip-config` at run time.

Provenance: [SOURCE.md](SOURCE.md) (mosip-config `develop` @ `1a773e26`).

## Files

| File | Role |
|------|------|
| `partner-management-default.properties` | PMS settings (DB, IAM, auth adapter, esignet, roles) |
| `application-default.properties` | shared service URLs and auth adapter settings |
| `kernel-default.properties` | Key Manager container only (PKCS12, DB) |
| `*-policy-schema.json`, `identity-mapping.json`, `amr-acr-mapping.json` | files PMS downloads from the config server (`xsdstorage-uri`, esignet mappings) |

## What is overridden and how it is marked

Only URLs, database settings, secrets and the Spring Cloud Config switches are changed. Each change has an
`# upstream:` line (the original) and a `# local:` line (the reason) directly above it.
`mosip.auth.filter_disable=false` is kept: PMS authenticates every request through the token stub.

URLs are host-mode defaults (`http://localhost:<default port>`). `run-local start` passes the URLs for the ports in
use as `-D` options, and `spring.cloud.config.override-none=true` lets them win over this folder.

## Refreshing from upstream

1. Copy the same file names from a `mosip-config` checkout of the commit you want into this folder.
2. Re-apply every `# upstream:` / `# local:` pair and the trailers (diff against the previous copy to find them).
3. Update `SOURCE.md` with the new commit.
4. Check: `grep -rn 'mosip\.net' . | grep -v ':\s*#'` prints nothing.
