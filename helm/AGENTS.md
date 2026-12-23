# AGENTS.md — `helm/`

> Kubernetes Helm chart for the PMS deployable service (partner and policy APIs in one service).
> Parent guide: [repo root `AGENTS.md`](../AGENTS.md).
> Installers that use these charts: [`deploy/AGENTS.md`](../deploy/AGENTS.md). Java app: [`partner/AGENTS.md`](../partner/AGENTS.md).

---

## 1. Charts

| Chart | Path | Deploys | Service image |
|-------|------|---------|----------------|
| `pms-partner` | `helm/pms-partner/` | Partner management service | `partner/partner-management-service` |

`pms-partner` serves the partner APIs (`/v1/partnermanager`) and the policy APIs (`/v1/policymanager`): its VirtualService routes every prefix in `istio.prefixes`. The former `pms-policy` chart was removed when `policy-management-service` was merged into `partner-management-service` (MOSIP-45834); upgrade and rollback steps are in [`pms-partner/README.md`](pms-partner/README.md).

The chart has the shape (`Chart.yaml`, `values.yaml`, `templates/deployment.yaml`, `service.yaml`, `service-account.yaml`, `servicemonitor.yaml`, `virtualservice.yaml`, `extra-list.yaml`, `_helpers.tpl`) and depend on the Bitnami `common` chart for helper templates. Each is a standard single-container `Deployment` + `Service`, with a `VirtualService` for Istio routing and a `ServiceMonitor` for Prometheus scraping.

---

## 2. Install

```console
helm repo add mosip https://mosip.github.io
helm -n pms install pms-partner mosip/pms-partner --version <chart-version>
```

In practice, prefer [`deploy/pms/install.sh`](../deploy/AGENTS.md#3-deploypms-primary) over calling `helm install` directly — it also creates the namespace, sets Istio labels, and copies the ConfigMaps these charts expect.

Requires Kubernetes 1.12+ and Helm 3.1.0+ (per each chart's `README.md`).

---

## 3. Agent rules

### Do

1. Route any new API prefix of the service through `istio.prefixes` in `pms-partner/values.yaml`; keep probes and the ServiceMonitor on `/v1/partnermanager/actuator/...`.
2. Bump `Chart.yaml` `version` (not `appVersion`, which is left blank) when publishing a chart change; `deploy/pms/install.sh` pins to a specific `CHART_VERSION`, so keep that script's pinned version aligned when releasing.
3. Add new Helm values to `values.yaml` with sane defaults — installers may not set every value explicitly.
4. Lint charts locally (`helm lint helm/pms-partner`) before relying on CI's `chart-lint-publish.yml` workflow to catch issues.

### Do not

1. Hardcode environment-specific hosts/secrets into chart templates — pass them via `values.yaml` or `--set` from the installer scripts (see `deploy/pms/install.sh`'s `--set istio.corsPolicy...`).
2. Reintroduce a separate `pms-policy` chart or Kubernetes Service — in-cluster callers use `mosip.pms.policymanager.url=http://pms-partner.pms` (mosip-config).
3. Hand-edit `Chart.lock` — it is a generated lockfile for the `common` chart dependency.

---

*Last updated: 2026-08-10.*
