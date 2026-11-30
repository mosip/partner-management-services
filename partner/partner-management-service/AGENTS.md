# AGENTS.md — `partner-management-service`

> HTTP deployable: partner, device (SBI/FTM), OAuth/OIDC client, notification, MISP license APIs, and the policy / policy-group APIs (merged from the former `policy-management-service`, MOSIP-45834).
> Parent guide: [`partner/AGENTS.md`](../AGENTS.md). Root: [repo root `AGENTS.md`](../../AGENTS.md).
> Depends on: [`pms-common/AGENTS.md`](../pms-common/AGENTS.md), [`policy-validator/AGENTS.md`](../policy-validator/AGENTS.md).

---

## 1. Overview

- **Artifact**: `partner-management-service` (part of `io.mosip.pms:pms-parent` reactor, version `1.2.1-SNAPSHOT`)
- **Main class**: `io.mosip.pms.service.PartnerManagementService`
- **Port**: `9109` — **servlet context**: root; API prefixes `/v1/partnermanager` (partner APIs, actuator, Swagger UI) and `/v1/policymanager` (policy APIs) from `config/PmsApiPathConfig` (`mosip.pms.partner.path-prefix`, `mosip.pms.policy.path-prefix`)
- **Swagger**: `/v1/partnermanager/swagger-ui.html`, groups `partner` and `policy`; **actuator**: `/v1/partnermanager/actuator/...`
- **Application name**: `partner-management`

Package layout under `io.mosip.pms`:

```text
config/          # Spring config
service/         # PartnerManagementService — @SpringBootApplication entry point
partner/         # partner CRUD, constant, controller, dto, keycloak, manager, misp, request, response, service, util
device/          # SBI/device + FTM chip management: authdevice, controller, dto, request, response, validator
oauth/client/    # OAuth client management
oidc/client/     # OIDC client management (see mosip.pms.oidc.* properties)
notification/job/  # scheduled notification jobs (cert/SBI/API-key expiry, weekly summaries)
tasklets/service, util  # Spring Batch tasklets
user/controller, service  # user-facing endpoints
exception/       # shared exception types
policy/          # policy and policy-group APIs (former policy-management-service): config, controller, dto, errorMessages, service, util
```

Policy beans that clashed with partner ones were renamed or scoped: the policy `AuditUtil` bean is `policyAuditUtil`, the policy `ApiExceptionHandler` only advises `io.mosip.pms.policy` (highest precedence), the policy `ReqResFilter` (logs request bodies) is registered only on `/v1/policymanager/*`, and `partner/dto/AuthorizedRolesDto` (`authorizedRoles`) holds both partner and policy role keys.

Policy tests keep their own bootstrap (`io.mosip.pms.policy.test.PolicyServiceTest`); the partner test bootstrap and the application's component scan exclude that package through `PolicyTestSupportExcludeFilter` (test tree).

The `mosip.pms.batch.job.*` cron properties in `bootstrap.properties` drive the jobs under `notification/job` — expiry notifications for root/intermediate/partner certs, FTM chips, SBIs, API keys, MISP license keys, plus weekly summaries and past-notification cleanup.

---

## 2. Build & run

```shell
cd partner-management-service
mvn test
mvn install -DskipTests=true -Dmaven.javadoc.skip=true -Dgpg.skip=true
docker build -f Dockerfile .
```

Run locally (JVM system properties precede `-jar`):

```shell
java -Dspring.cloud.config.uri=<config-server-url> -Dspring.profiles.active=local \
  -jar target/partner-management-service-*.jar
```

Local overrides: `src/main/resources/application-dev.properties`, `bootstrap.properties`. Do not commit real credentials into either.

---

## 3. Agent rules

### Do

1. Keep shared entities/DTOs/repositories in [`pms-common`](../pms-common/AGENTS.md) rather than duplicating them here.
2. Gate behavior that depends on Key Manager capabilities behind the existing feature flags (`mosip.pms.ca.signed.partner.certificate.available`, `mosip.pms.oidc.client.available`, `mosip.pms.root.and.intermediate.certificates.available`) instead of assuming they're always `true`.
3. Preserve the `/v1/partnermanager` and `/v1/policymanager` API prefixes and port `9109` — other MOSIP components and `api-test` assume them.
4. Keep policy validation in [`policy-validator`](../policy-validator/AGENTS.md); call into it from `io.mosip.pms.policy`.
5. When adding a scheduled job, follow the existing `notification/job` pattern and add a corresponding `mosip.pms.batch.job.*.cron.schedule` property.
6. Rebuild the full `partner` reactor (not just this module) after changing `pms-common` or `policy-validator`.

### Do not

1. Duplicate DTOs/entities that already exist in `pms-common`.
2. Assume all Key Manager feature flags are enabled in every deployment.

---

*Last updated: 2026-08-10.*
