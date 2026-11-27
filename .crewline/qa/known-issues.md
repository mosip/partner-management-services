# partner-management-services: known issues (baseline debt)

Recorded at onboarding, 2026-11-27, `microservice-merge` @ 12f3b08395. Existing debt is recorded, not fixed:
later tasks validate only what they change (`crewline testcase --scope changed`).

| ID | Finding | Evidence |
|---|---|---|
| KI-PMS-001 | API-test baseline: `crewline testcase --module-root api-test --scope all` = 959 blocking, 362 warnings (DEP-001 575, DEP-002 232, NAME-002 88, NAME-004 40, NAME-001 13; NAME-003 362 WARN) | command run 2026-11-27 with `.crewline/qa/profile.yaml` |
| KI-PMS-002 | 11 API-test YAML files do not parse (DSC-004), e.g. `pms/CreatePartner/CreatePartner.yml`, `pms/PublishPolicy/PublishPolicy.yml`, `pms/GetCertificate/GetCert.yml` | `crewline discover` (development/discovery.json) |
| KI-PMS-003 | 41 duplicate `uniqueIdentifier` values in API-test YAML | qa/module-context.md |
| KI-PMS-004 | 29 API-test YAML files not wired into `testNgXmlFiles/pmsSuite.xml` (listed under `ignore_yaml` in profile.yaml); includes an unnamed file `pms/PrintPartner/UpdatePrintPartner/.yml` | DSC-005 |
| KI-PMS-005 | Root AGENTS.md points at `api-test/CLAUDE.md`, which does not exist on this branch | AGENTS.md:19, `ls api-test/CLAUDE.md` |
| KI-PMS-006 | No coding-standard checker configured (DSC-010); proposal in development/standards-proposal.md, not adopted | `crewline discover` |
