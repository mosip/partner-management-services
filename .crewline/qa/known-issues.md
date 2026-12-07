# partner-management-services: known issues (baseline debt)

Recorded at onboarding, 2026-11-27, `microservice-merge` @ 12f3b08395. Existing debt is recorded, not fixed:
later tasks validate only what they change (`crewline testcase --scope changed`).

| ID | Finding | Evidence |
|---|---|---|
| KI-PMS-001 | API-test baseline with the reviewed profile: `crewline testcase --module-root api-test --scope all` = 829 blocking, 362 warnings (DEP-001 445, DEP-002 232, NAME-002 88, NAME-004 40, NAME-001 13, YAML-PARSE 11; NAME-003 362 WARN). All 445 DEP-001 reference producers inside the unparseable files of KI-PMS-002 | command run 2026-11-27 with `.crewline/qa/profile.yaml` (task PMS-ONBOARD evidence/testcase-baseline.json) |
| KI-PMS-002 | 11 API-test YAML files do not parse (DSC-004), e.g. `pms/CreatePartner/CreatePartner.yml`, `pms/PublishPolicy/PublishPolicy.yml`, `pms/GetCertificate/GetCert.yml` | `crewline discover` (development/discovery.json) |
| KI-PMS-003 | 41 duplicate `uniqueIdentifier` values in API-test YAML | qa/module-context.md |
| KI-PMS-004 | 29 API-test YAML files not wired into `testNgXmlFiles/pmsSuite.xml` (listed under `ignore_yaml` in profile.yaml); includes an unnamed file `pms/PrintPartner/UpdatePrintPartner/.yml` | DSC-005 |
| KI-PMS-005 | Root AGENTS.md names the API-test guide `api-test/CLAUDE.md`, which does not exist; the guide is `api-test/AGENTS.md` | AGENTS.md:17, 38, 72, 115; `ls api-test/` |
| KI-PMS-006 | No coding-standard checker configured (DSC-010); proposal in development/standards-proposal.md, not adopted | `crewline discover` |
| KI-PMS-007 | `-DskipTests=true` does not skip tests: every module's surefire config hard-codes `<skipTests>false</skipTests>`, so the AGENTS.md "skip tests" build always runs the unit tests | partner/policy-validator/pom.xml:87, partner/pms-common/pom.xml:112, partner/partner-management-service/pom.xml:251, partner/policy-management-service/pom.xml:254 |
| KI-PMS-008 | `PolicySchemaValidatorTest` fails (4 errors, FileNotFoundException) when the clone path contains a space: `new File(getResource(..).getFile())` keeps `%20` | partner/policy-validator/src/test/java/io/mosip/pms/policy/validator/test/impl/PolicySchemaValidatorTest.java:46; task PMS-ONBOARD evidence/spacepath-build-attempt*.json |
