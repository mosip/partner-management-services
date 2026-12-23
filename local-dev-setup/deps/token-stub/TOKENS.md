# Static tokens (LOCAL-ONLY)

**Test-only, never deploy.** The two tokens below are signed with `../keys/TEST-ONLY-jwt-signing.pem`, which is a
test key committed on purpose (see `../keys/README.md`). They are valid only against this local stack.

| File | User | Roles | Use |
|------|------|-------|-----|
| `static-tokens/partner-admin.jwt` | `pms-111777` | PARTNER_ADMIN, POLICYMANAGER | Swagger "Authorize" and curl against PMS |
| `static-tokens/ftm-provider.jwt` | `pms-111888` | FTM_PROVIDER | same, for FTM provider calls |

Claims: `iss` = `http://localhost/auth/realms/mosip`, `aud` = `mosip-pms-client`, `account`, `exp` = 4102444800
(2100-01-01). Tokens issued at run time by the stub expire after 24 hours.

Use one as a cookie or bearer token:

```
curl -H "Authorization: Bearer $(cat static-tokens/partner-admin.jwt)" http://localhost:9109/v1/partnermanager/...
```

Re-mint after changing keys, users or the issuer: `node server.js --mint-static` (run in this folder). The Key Manager
bootstrap does not use a static token: it runs with the filter disabled inside its own container.
