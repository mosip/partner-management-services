# Partner Management Services (PMS)
[![Maven Package upon a push](https://github.com/mosip/partner-management-services/actions/workflows/push_trigger.yml/badge.svg?branch=develop)](https://github.com/mosip/partner-management-services/actions/workflows/push_trigger.yml)
[![Quality Gate Status](https://sonarcloud.io/api/project_badges/measure?branch=develop&project=mosip_partner-management-services&metric=alert_status)](https://sonarcloud.io/dashboard?branch=develop&id=mosip_partner-management-services)

## Table of contents
- [Overview](#overview)
- [Modules](#modules)
- [Prerequisites](#prerequisites)
- [Run locally](#run-locally)
- [Databases](#databases)
- [Build & run (for developers)](#build--run-for-developers)
- [Configuration](#configuration)
- [Deployment in K8 cluster with other MOSIP services](#deployment-in-k8-cluster-with-other-mosip-services)
- [Testing](#testing)
- [Troubleshooting](#troubleshooting)
- [APIs](#apis)
- [License](#license)

## Overview
This repository contains the source code MOSIP Partner Management module. For an overview refer [here](https://docs.mosip.io/1.2.0/modules/partner-management-services).  The module exposes API endpoints. For a reference front-end UI implementation refer to [Partner-management UI GitHub repo](https://github.com/mosip/partner-management-portal)

Partner management module contains one deployable service, `partner-management-service` (Helm chart `pms-partner`), which serves:
1. Partner management APIs under `/v1/partnermanager`
2. Policy management APIs under `/v1/policymanager` (formerly the separate policy management service; URLs unchanged)

Actuator and Swagger UI for both are under `/v1/partnermanager` (`/v1/partnermanager/actuator/health`, `/v1/partnermanager/swagger-ui.html` with groups `partner` and `policy`). See [helm/pms-partner/README.md](helm/pms-partner/README.md) for upgrade and rollback from the two-service deployment.

## Modules
| Path | What it is |
|------|------------|
| `partner/partner-management-service` | the deployable Spring Boot service: partner APIs under `/v1/partnermanager`, policy APIs under `/v1/policymanager` |
| `partner/pms-common` | shared library used by the service |
| `partner/policy-validator` | policy validation library |
| `api-test` | functional API tests (TestNG, "API TestRig"), see [api-test/CLAUDE.md](api-test/CLAUDE.md) |
| `db_scripts`, `db_upgrade_scripts` | `mosip_pms` database create and upgrade scripts |
| `helm`, `deploy` | Helm chart `pms-partner` and cluster install scripts |
| `performance-test` | JMeter load tests |
| `local-dev-setup`, `run-local.sh`, `run-local.bat` | local run with mocked dependencies, see [Run locally](#run-locally) |

## Prerequisites
| Need | Detail |
|------|--------|
| JDK 21 | the build sets `maven.compiler.source/target` to 21 (`partner/pom.xml`); newer JDKs (22+) break Lombok in `policy-validator`, so set `JAVA_HOME` to a JDK 21 if your default `java` is newer |
| Maven 3.9.6 | multi-module build rooted at `partner/pom.xml` |
| Docker | only for the local run (PostgreSQL, config server, Key Manager and mocks run as containers) |
| Git Bash | Windows only, for `run-local.bat` / `run-local.sh` |

## Run locally
Run the service on a laptop with real PostgreSQL, config server and Key Manager, and mocked IAM, audit, notifier, masterdata, datashare, eSignet and WebSub (local use only, dummy secrets). Requires JDK 21, Maven 3.9 and Docker. PMS listens on port 9109 (`http://localhost:9109/v1/partnermanager/actuator/health`); the other ports and all commands are in [local-dev-setup/README.md](local-dev-setup/README.md).
```
$ ./run-local.sh all
```
On Windows `run-local.bat` delegates to `run-local.sh` via Git Bash (Git for Windows required).

## Databases
Refer to [SQL scripts](db_scripts).

### Upgrading the database to 1.4.0 (Spring Boot 4)
Run the `1.3.0` to `1.4.0` upgrade ([db_upgrade_scripts](db_upgrade_scripts)) before deploying the Boot 4 image. Spring Boot 4 / Spring Batch 6 expects the batch sequence `pms.batch_job_instance_seq`; the upgrade renames the old `pms.batch_job_seq` (a no-op when already renamed), and the rollback script reverses it. Fresh installs get the new name from `db_scripts/mosip_pms/ddl/pms-partner_batch_job_sequence.sql`.

## Build & run (for developers)
The project requires JDK 21.0.3
and mvn version - 3.9.6

1. Build and install:
    ```
    $ cd partner
    $ mvn clean install -DskipTests=true -Dmaven.javadoc.skip=true -Dgpg.skip=true
    ```
   
### Remove the version-specific suffix (PostgreSQL95Dialect) from the Hibernate dialect configuration
```
mosip.datasource.authdevice.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect
mosip.datasource.regdevice.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect
hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect
```

### For Spring-boot 3.x we need to specify the ANT Path Matcher for using the existing ANT path patterns.
spring.mvc.pathmatch.matching-strategy=ANT_PATH_MATCHER

### Spring boot 3.x onwards we need to specify the below property to unmask values in actuator env url
management.endpoint.env.show-values=ALWAYS

1. Build Docker for a service:
    ```
    $ cd <service folder>
    $ docker build -f Dockerfile
    ```

## Configuration
PMS reads its settings from the centralized [mosip-config](https://github.com/mosip/mosip-config) repository; the local run serves a bundled copy ([local-dev-setup/deps/mosip-config](local-dev-setup/deps/mosip-config/README.md)).

[partner-management-default.properties](https://github.com/mosip/mosip-config/blob/master/partner-management-default.properties) 

[application-default.properties](https://github.com/mosip/mosip-config/blob/master/application-default.properties) 

defined here.

### Configuration for PMS Revamp with different Keymanager versions
These properties control the availability of features in the PMS system, depending on the Keymanager version. Features are enabled or disabled based on the specific Keymanager version in use. Please refer [here](https://docs.mosip.io/1.2.0/roadmap-and-releases/releases/pms-revamp-release-1.2.2.1-patch) for more details
  ```
  mosip.pms.ca.signed.partner.certificate.available=true
  mosip.pms.oidc.client.available=true
  mosip.pms.root.and.intermediate.certificates.available=true
  ```
  
### Add auth-adapter in a class-path to run a services
   ```
   <dependency>
       <groupId>io.mosip.kernel</groupId>
       <artifactId>kernel-auth-adapter</artifactId>
       <version>${kernel.auth.adapter.version}</version>
   </dependency>
   ```

## Deployment in K8 cluster with other MOSIP services:
### Pre-requisites
* Set KUBECONFIG variable to point to existing K8 cluster kubeconfig file:
    ```
    export KUBECONFIG=~/.kube/<k8s-cluster.config>
    ```
### Install
  ```
    $ cd deploy
    $ ./install.sh
   ```
### Delete
  ```
    $ cd deploy
    $ ./delete.sh
   ```
### Restart
  ```
    $ cd deploy
    $ ./restart.sh
   ```

## Testing
* Unit tests: `cd partner/<module> && mvn test` (modules: `partner-management-service`, `pms-common`, `policy-validator`).
* API TestRig (functional tests in [api-test](api-test)) against the local stack: `./run-local.sh test` (smoke level) or `./run-local.sh test smokeAndRegression`. See [local-dev-setup/README.md](local-dev-setup/README.md#api-tests).
* Repo-side checks of the local-run tooling: `./run-local.sh check` (see [local-dev-setup/README.md](local-dev-setup/README.md)).

## Troubleshooting
Common local-run problems (port in use, wrong JDK, PMS not healthy, Key Manager keys, clean database) and their fixes are in the table in [local-dev-setup/README.md](local-dev-setup/README.md#troubleshooting). A build that fails with Lombok errors usually means the JDK is not 21: check `java -version` and `JAVA_HOME`.

## APIs
API documentation is available [here](https://mosip.github.io/documentation/).

## License
This project is licensed under the terms of [Mozilla Public License 2.0](LICENSE)
