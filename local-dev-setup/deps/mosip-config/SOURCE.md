# Provenance of the bundled config

LOCAL-ONLY. These files are served by the local config server container (`config-server` in
`../docker-compose.yml`) and are never used by any environment deployment.

| Item | Value |
|------|-------|
| Upstream repository | https://github.com/mosip/mosip-config |
| Branch | `develop` |
| Commit | `1a773e26781245760d2926a0718ce7818d4f45ef` (short `1a773e26`, merge of PR #10981, 2026-11-26) |
| Copied on | 2026-11-30 |

## Files

| File | Origin | Local changes |
|------|--------|---------------|
| `partner-management-default.properties` | upstream, unchanged except below | DB host/port defaults; trailer with the keys that real deployments inject through config-server environment overrides |
| `application-default.properties` | upstream, unchanged except below | service URLs point at `localhost` (WireMock `mock-service`, Key Manager, WebSub stub); trailer with `spring.cloud.config.allow-override`, `override-none`, `loadbalancer.enabled=false` |
| `kernel-default.properties` | upstream, unchanged except below | used only by the real Key Manager container: PKCS12 keystore, container DB host, test-only passwords |
| `auth-policy-schema.json`, `data-share-policy-schema.json`, `misp-policy-schema.json` | upstream, byte for byte | none |
| `identity-mapping.json`, `amr-acr-mapping.json` | upstream, byte for byte | none |

`binding-policy-schema.json` is intentionally absent: it does not exist upstream at this commit.

## Override convention

Every changed line is preceded by two comment lines:

```
# upstream: <the original line>
# local: <why it is changed>
<the local line>
```

Keys that do not exist upstream are added at the end of the file, each with its own `# local:` line.
Values are test-only and start with `local-dummy-` or `local-test-only`. No environment host name (the cluster domain suffix) remains in a
non-comment line.

## Refreshing

See [README.md](README.md).
